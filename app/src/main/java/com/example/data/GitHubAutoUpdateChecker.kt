package com.example.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed interface GitHubUpdateCheckResult {
    data object Idle : GitHubUpdateCheckResult
    data object Checking : GitHubUpdateCheckResult
    data object NotConfigured : GitHubUpdateCheckResult
    data class UpToDate(val repo: String, val latestTag: String) : GitHubUpdateCheckResult
    data class UpdateAvailable(
        val repo: String,
        val config: AppUpdateConfig,
        val tagName: String,
        val publishedAt: String
    ) : GitHubUpdateCheckResult
    data class Error(val message: String) : GitHubUpdateCheckResult
}

/**
 * Tracks installed/attempted release keys so the in-app update gate never enters
 * an infinite re-update loop after the user installs the latest release.
 */
object UpdateInstallTracker {
    private const val PREFS = "noor_update_tracker_prefs"
    private const val KEY_INSTALLED_RELEASE_KEY = "installed_release_key"
    private const val KEY_INSTALLED_AT_UPDATE_TIME = "installed_at_last_update_time"
    private const val KEY_PENDING_RELEASE_KEY = "pending_release_key"
    private const val KEY_PENDING_PREV_UPDATE_TIME = "pending_prev_update_time"
    private const val KEY_PENDING_VERSION_NAME = "pending_version_name"

    fun buildReleaseKey(config: AppUpdateConfig, tagName: String = "", apkSizeBytes: Long = 0L): String {
        val cleanTag = tagName.trim().lowercase(Locale.US).ifBlank { config.latestVersionName.trim().lowercase(Locale.US) }
        val cleanUrl = config.apkUrl.trim()
        return "$cleanTag|${config.latestVersionCode}|$apkSizeBytes|$cleanUrl"
    }

    @Suppress("DEPRECATION")
    fun currentPackageLastUpdateTime(context: Context): Long = runCatching {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0L))
        } else {
            pm.getPackageInfo(context.packageName, 0)
        }
        info.lastUpdateTime
    }.getOrDefault(0L)

    fun markInstallerLaunched(context: Context, releaseKey: String, versionName: String) {
        val currentUpdateTime = currentPackageLastUpdateTime(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PENDING_RELEASE_KEY, releaseKey)
            .putString(KEY_PENDING_VERSION_NAME, versionName)
            .putLong(KEY_PENDING_PREV_UPDATE_TIME, currentUpdateTime)
            .apply()
    }

    /**
     * Checks if Android updated the package after launching the installer.
     * If so, permanently marks the pending release as installed so the gate will not loop.
     */
    fun confirmPendingIfUpdated(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val pendingKey = prefs.getString(KEY_PENDING_RELEASE_KEY, null).orEmpty()
        if (pendingKey.isBlank()) return false
        val prevUpdateTime = prefs.getLong(KEY_PENDING_PREV_UPDATE_TIME, 0L)
        val currentUpdateTime = currentPackageLastUpdateTime(context)
        return if (currentUpdateTime > prevUpdateTime && prevUpdateTime > 0L) {
            prefs.edit()
                .putString(KEY_INSTALLED_RELEASE_KEY, pendingKey)
                .putLong(KEY_INSTALLED_AT_UPDATE_TIME, currentUpdateTime)
                .remove(KEY_PENDING_RELEASE_KEY)
                .remove(KEY_PENDING_PREV_UPDATE_TIME)
                .remove(KEY_PENDING_VERSION_NAME)
                .apply()
            true
        } else {
            false
        }
    }

    fun markReleaseAlreadyInstalled(context: Context, releaseKey: String) {
        val currentUpdateTime = currentPackageLastUpdateTime(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_INSTALLED_RELEASE_KEY, releaseKey)
            .putLong(KEY_INSTALLED_AT_UPDATE_TIME, currentUpdateTime)
            .remove(KEY_PENDING_RELEASE_KEY)
            .apply()
    }

    fun isReleaseAlreadyInstalled(context: Context, releaseKey: String): Boolean {
        confirmPendingIfUpdated(context)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val installedKey = prefs.getString(KEY_INSTALLED_RELEASE_KEY, null).orEmpty()
        return installedKey.isNotBlank() && installedKey == releaseKey
    }

    fun isInstalledVersionMatches(context: Context, remoteUrl: String, remoteVersionCode: Long): Boolean {
        confirmPendingIfUpdated(context)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val installedKey = prefs.getString(KEY_INSTALLED_RELEASE_KEY, null).orEmpty()
        if (installedKey.isBlank()) return false
        // Exact same APK URL and versionCode already installed from inside the app
        return installedKey.endsWith("|$remoteUrl") && installedKey.contains("|$remoteVersionCode|")
    }
}

/**
 * Automatically checks for newer releases so every update installs cleanly in-place
 * ("نسخة على نسخة") without looping on the same version after installation.
 */
object GitHubAutoUpdateChecker {
    private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$")
    private val GITHUB_URL_REPO_REGEX = Regex("github\\.com/([A-Za-z0-9._-]+/[A-Za-z0-9._-]+)")
    private val BODY_VERSION_CODE_REGEX = Regex("<!--\\s*versionCode\\s*:\\s*(\\d+)\\s*-->", RegexOption.IGNORE_CASE)
    private val BODY_COMMIT_SHA_REGEX = Regex("<!--\\s*commitSha\\s*:\\s*([A-Fa-f0-9]{6,40})\\s*-->", RegexOption.IGNORE_CASE)
    private val TAG_NUMBER_REGEX = Regex("(\\d+)")
    private val HTML_COMMENT_REGEX = Regex("<!--.*?-->", setOf(RegexOption.DOT_MATCHES_ALL))

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun resolveRepository(firestoreConfig: AppUpdateConfig?): String? {
        val baked = normalizeRepoSlug(BuildConfig.GITHUB_REPOSITORY)
        if (baked != null) return baked

        val configured = normalizeRepoSlug(firestoreConfig?.githubRepo.orEmpty())
        if (configured != null) return configured

        val fromUrl = extractRepoFromUrl(firestoreConfig?.apkUrl.orEmpty())
        if (fromUrl != null) return fromUrl

        return null
    }

    fun normalizeRepoSlug(raw: String): String? {
        val trimmed = raw.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .trim('/')
            .removeSuffix(".git")
        return trimmed.takeIf { REPO_SLUG_REGEX.matches(it) }
    }

    private fun extractRepoFromUrl(url: String): String? {
        val match = GITHUB_URL_REPO_REGEX.find(url.trim()) ?: return null
        return normalizeRepoSlug(match.groupValues[1])
    }

    suspend fun checkLatestRelease(
        firestoreConfig: AppUpdateConfig?,
        installedVersionCode: Int = BuildConfig.VERSION_CODE,
        installedVersionName: String = BuildConfig.VERSION_NAME,
        installedCommitSha: String = BuildConfig.BUILD_COMMIT_SHA,
        context: Context? = null
    ): GitHubUpdateCheckResult = withContext(Dispatchers.IO) {
        if (context != null) {
            UpdateInstallTracker.confirmPendingIfUpdated(context)
        }

        if (firestoreConfig?.autoCheckGitHub == false) {
            return@withContext GitHubUpdateCheckResult.Idle
        }

        val repo = resolveRepository(firestoreConfig)
            ?: return@withContext GitHubUpdateCheckResult.NotConfigured

        try {
            val latestResult = fetchReleaseJson(
                url = "https://api.github.com/repos/$repo/releases/latest",
                installedVersionName = installedVersionName
            )

            val releaseJson = when {
                latestResult.first != null -> latestResult.first
                latestResult.second == 404 -> {
                    fetchFirstReleaseFromList(repo, installedVersionName)
                }
                else -> {
                    val code = latestResult.second
                    return@withContext GitHubUpdateCheckResult.Error(
                        when (code) {
                            403 -> "خدمة التحقق من التحديثات مزدحمة مؤقتاً. أعد المحاولة بعد قليل."
                            else -> "تعذّر التحقق من وجود تحديثات حالياً. تأكد من اتصالك بالإنترنت."
                        }
                    )
                }
            } ?: return@withContext GitHubUpdateCheckResult.Error("لا يوجد إصدار أحدث متاح في الوقت الحالي.")

            if (releaseJson.optBoolean("draft", false)) {
                return@withContext GitHubUpdateCheckResult.UpToDate(repo, "")
            }

            val tagName = releaseJson.optString("tag_name").trim()
            val releaseTitle = releaseJson.optString("name").trim()
            val releaseBody = releaseJson.optString("body").trim()
            val publishedAt = releaseJson.optString("published_at").trim()
            val assets = releaseJson.optJSONArray("assets")

            var apkUrl = ""
            var apkSizeBytes = 0L
            var manifestUrl = ""

            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name").lowercase(Locale.US)
                    val downloadUrl = asset.optString("browser_download_url").trim()
                    if (apkUrl.isBlank() && name.endsWith(".apk") && downloadUrl.startsWith("https://")) {
                        apkUrl = downloadUrl
                        apkSizeBytes = asset.optLong("size", 0L)
                    } else if (manifestUrl.isBlank() && name == "update-manifest.json" && downloadUrl.startsWith("https://")) {
                        manifestUrl = downloadUrl
                    }
                }
            }

            if (apkUrl.isBlank()) {
                return@withContext GitHubUpdateCheckResult.UpToDate(repo, tagName)
            }

            var remoteVersionCode = BODY_VERSION_CODE_REGEX.find(releaseBody)
                ?.groupValues?.getOrNull(1)?.toLongOrNull()
            var remoteCommitSha = BODY_COMMIT_SHA_REGEX.find(releaseBody)
                ?.groupValues?.getOrNull(1)?.lowercase(Locale.US).orEmpty()
            var remoteVersionName = tagName.removePrefix("v").removePrefix("V").ifBlank { releaseTitle }

            if (manifestUrl.isNotBlank()) {
                fetchManifest(manifestUrl)?.let { manifest ->
                    val vCode = manifest.optLong("versionCode", -1L)
                    if (vCode > 0L) remoteVersionCode = vCode
                    val vName = manifest.optString("versionName").trim()
                    if (vName.isNotBlank()) remoteVersionName = vName
                    val sha = manifest.optString("commitSha").trim().lowercase(Locale.US)
                    if (sha.isNotBlank()) remoteCommitSha = sha
                }
            }

            val remoteCode = remoteVersionCode
            val semverComparison = compareVersionStrings(remoteVersionName, installedVersionName)

            val candidateConfig = AppUpdateConfig(
                id = "github_latest",
                latestVersionCode = remoteCode ?: installedVersionCode.toLong(),
                minRequiredVersionCode = remoteCode ?: installedVersionCode.toLong(),
                latestVersionName = remoteVersionName.ifBlank { "تحديث جديد" },
                title = releaseTitle.ifBlank { "تحديث جديد لنور القرآن" },
                releaseNotes = "",
                apkUrl = apkUrl,
                githubRepo = repo,
                autoCheckGitHub = true,
                mandatory = true
            )
            val releaseKey = UpdateInstallTracker.buildReleaseKey(candidateConfig, tagName, apkSizeBytes)

            // Guard against infinite update loop: if user ALREADY installed this exact release key, report UpToDate.
            if (context != null && UpdateInstallTracker.isReleaseAlreadyInstalled(context, releaseKey)) {
                return@withContext GitHubUpdateCheckResult.UpToDate(repo, tagName)
            }

            // Strictly compare versionCode when available (never trigger loop on commit SHA mismatch when versionCode matches!).
            val isNewerByVersionCode = remoteCode != null && remoteCode > installedVersionCode.toLong()
            val isNewerBySemver = remoteCode == null && semverComparison > 0
            // Commit-only fallback ONLY if neither versionCode nor semver could decide AND release wasn't installed yet
            val isNewerByCommit = remoteCode == null &&
                semverComparison == 0 &&
                remoteCommitSha.isNotBlank() &&
                installedCommitSha.isNotBlank() &&
                !installedCommitSha.lowercase(Locale.US).startsWith(remoteCommitSha.take(7)) &&
                !remoteCommitSha.startsWith(installedCommitSha.lowercase(Locale.US).take(7))

            val shouldUpdate = isNewerByVersionCode || isNewerBySemver || isNewerByCommit
            if (!shouldUpdate) {
                return@withContext GitHubUpdateCheckResult.UpToDate(repo, tagName)
            }

            val cleanedNotes = HTML_COMMENT_REGEX.replace(releaseBody, "")
                .trim()
                .ifBlank { "تحديث جديد جاهز للتثبيت فوق النسخة الحالية مباشرة بدون فقدان بياناتك." }

            val effectiveCode = remoteCode ?: (installedVersionCode.toLong() + 1L)

            val updateConfig = AppUpdateConfig(
                id = releaseKey,
                latestVersionCode = effectiveCode,
                minRequiredVersionCode = effectiveCode,
                latestVersionName = remoteVersionName.ifBlank { "تحديث جديد" },
                title = releaseTitle.ifBlank { "تحديث جديد لنور القرآن" },
                releaseNotes = cleanedNotes,
                apkUrl = apkUrl,
                fileSizeLabel = if (apkSizeBytes > 0L) InAppDownloadManager.formatBytes(apkSizeBytes) else "",
                githubRepo = repo,
                autoCheckGitHub = true,
                mandatory = true
            )

            GitHubUpdateCheckResult.UpdateAvailable(
                repo = repo,
                config = updateConfig,
                tagName = tagName,
                publishedAt = publishedAt
            )
        } catch (_: Exception) {
            GitHubUpdateCheckResult.Error(
                "تعذّر الاتصال بخادم التحديثات. تحقق من اتصالك بالإنترنت وأعد المحاولة."
            )
        }
    }

    private fun fetchReleaseJson(url: String, installedVersionName: String): Pair<JSONObject?, Int> {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("Cache-Control", "no-cache")
            .header("Pragma", "no-cache")
            .header("User-Agent", "NoorAlQuran-Android/$installedVersionName")
            .build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return null to resp.code
            val body = resp.body?.string().orEmpty()
            return if (body.isBlank()) null to 204 else JSONObject(body) to resp.code
        }
    }

    private fun fetchFirstReleaseFromList(repo: String, installedVersionName: String): JSONObject? {
        val request = Request.Builder()
            .url("https://api.github.com/repos/$repo/releases?per_page=5")
            .header("Accept", "application/vnd.github+json")
            .header("Cache-Control", "no-cache")
            .header("Pragma", "no-cache")
            .header("User-Agent", "NoorAlQuran-Android/$installedVersionName")
            .build()
        return runCatching {
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val arr = JSONArray(resp.body?.string().orEmpty())
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    if (!obj.optBoolean("draft", false)) return obj
                }
                null
            }
        }.getOrNull()
    }

    private fun fetchManifest(url: String): JSONObject? = runCatching {
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "NoorAlQuran-Android")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val body = resp.body?.string().orEmpty()
            if (body.isBlank()) null else JSONObject(body)
        }
    }.getOrNull()

    internal fun compareVersionStrings(remote: String, local: String): Int {
        val rParts = TAG_NUMBER_REGEX.findAll(remote).map { it.value.toIntOrNull() ?: 0 }.toList()
        val lParts = TAG_NUMBER_REGEX.findAll(local).map { it.value.toIntOrNull() ?: 0 }.toList()
        if (rParts.isEmpty() || lParts.isEmpty()) return 0
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }
}
