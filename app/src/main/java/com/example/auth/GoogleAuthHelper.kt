package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val SIGN_IN_TIMEOUT_MS = 45_000L

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun safeGetFirebaseAuth(context: Context): FirebaseAuth? = try {
    if (FirebaseApp.getApps(context).isEmpty()) {
        FirebaseApp.initializeApp(context)
    }
    if (FirebaseApp.getApps(context).isEmpty()) null else Firebase.auth
} catch (e: Exception) {
    Log.e("Auth", "FirebaseAuth initialization failed", e)
    null
}

fun safeCreateCredentialManager(context: Context): CredentialManager? = try {
    CredentialManager.create(context)
} catch (e: Exception) {
    Log.e("Auth", "CredentialManager initialization failed", e)
    null
}

private fun readGoogleWebClientId(context: Context): String? {
    val raw = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Exception) {
        return null
    }
    if (raw.isBlank() || raw.contains("placeholder", ignoreCase = true) || !raw.endsWith(".apps.googleusercontent.com")) {
        return null
    }
    return raw
}

private fun mapCredentialErrorToArabic(e: GetCredentialException): String {
    val type = e.type.lowercase()
    val msg = e.errorMessage?.toString().orEmpty()
    val lowerMsg = msg.lowercase()

    return when {
        e is GetCredentialProviderConfigurationException ->
            "خدمات Google Play غير مهيأة أو تحتاج إلى تحديث."
        e is GetCredentialUnsupportedException ->
            "الجهاز أو المحاكي لا يدعم Credential Manager."
        e is NoCredentialException ->
            "لا يوجد حساب Google مسجّل على الجهاز حالياً. أضف حساباً ثم حاول مجدداً."
        lowerMsg.contains("10:") || lowerMsg.contains("developer_error") || lowerMsg.contains("reauth") ->
            "خطأ مطابقة بصمة التطبيق (SHA-1) مع Firebase. رمز: 10"
        lowerMsg.contains("16:") || lowerMsg.contains("cannot find a matching credential") ->
            "لم يتم العثور على حساب Google مطابق على الجهاز."
        lowerMsg.contains("28444") || lowerMsg.contains("developer console") ->
            "إعدادات OAuth غير مكتملة. رمز: 28444"
        lowerMsg.contains("network") || lowerMsg.contains("timeout") || lowerMsg.contains("connection") ->
            "تحقق من اتصال الإنترنت ثم أعد المحاولة."
        e is GetCredentialCustomException ->
            "تعذّر إكمال الدخول (${e.type.substringAfterLast('.')})."
        type.contains("interrupted") ->
            "تمت مقاطعة عملية الدخول. حاول مرة أخرى."
        else -> {
            val detail = msg.takeIf { it.isNotBlank() } ?: e.localizedMessage.orEmpty()
            if (detail.isNotBlank()) "تعذّر الدخول: $detail"
            else "تعذّر تسجيل الدخول عبر Google."
        }
    }
}

private fun mapFirebaseAuthErrorToArabic(e: FirebaseAuthException): String = when (e.errorCode) {
    "ERROR_OPERATION_NOT_ALLOWED" ->
        "تسجيل الدخول عبر Google غير مفعّل في مشروع Firebase."
    "ERROR_INVALID_CREDENTIAL", "ERROR_INVALID_ID_TOKEN" ->
        "رمز التحقق غير صالح أو منتهي الصلاحية. حاول مرة أخرى."
    "ERROR_NETWORK_REQUEST_FAILED" ->
        "تعذّر الاتصال بخوادم المصادقة. تحقق من الإنترنت."
    "ERROR_USER_DISABLED" ->
        "تم تعطيل هذا الحساب."
    "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
        "هذا البريد مسجّل بطريقة دخول مختلفة."
    else ->
        "فشل التحقق (${e.errorCode})."
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val auth = safeGetFirebaseAuth(context) ?: run {
        onAuthError("تعذّر تهيئة Firebase. تأكد من ملف google-services.json.")
        return
    }
    val manager = credentialManager ?: safeCreateCredentialManager(context) ?: run {
        onAuthError("خدمات Google Play غير متاحة على هذا الجهاز.")
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError("تعذّر فتح نافذة تسجيل الدخول.")
        return
    }
    val clientId = readGoogleWebClientId(context) ?: run {
        onAuthError("إعدادات Google Sign-In غير مكتملة.")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val response = withTimeoutOrNull(SIGN_IN_TIMEOUT_MS) {
                manager.getCredential(activity, request)
            }
            if (response == null) {
                onAuthError("انتهت مهلة انتظار نافذة Google. تأكد من الإنترنت وتحديث خدمات Google Play ثم أعد المحاولة.")
                return@launch
            }
            val cred = response.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("نوع بيانات الاعتماد غير مدعوم.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}")
            onAuthCancelled()
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Credential Manager error type=${e.type}: ${e.errorMessage}", e)
            onAuthError(mapCredentialErrorToArabic(e))
        } catch (e: FirebaseAuthException) {
            Log.e("Auth", "FirebaseAuth error code=${e.errorCode}: ${e.message}", e)
            onAuthError(mapFirebaseAuthErrorToArabic(e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage?.takeIf { it.isNotBlank() } ?: "تعذّر تسجيل الدخول. حاول مرة أخرى.")
        }
    }
}

fun signOutUser(
    context: Context,
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                withTimeoutOrNull(3_000L) {
                    credentialManager?.clearCredentialState(ClearCredentialStateRequest())
                }
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                safeGetFirebaseAuth(context)?.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier,
    credentialManager: CredentialManager? = null,
    onBeforeSignIn: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val resolvedManager = remember(context, credentialManager) {
        credentialManager ?: safeCreateCredentialManager(context)
    }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            if (isLoading) return@Button
            onBeforeSignIn()
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = resolvedManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { message ->
                    isLoading = false
                    onAuthError(message)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false }
            )
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF0A1628),
            disabledContainerColor = Color.White.copy(alpha = 0.85f),
            disabledContentColor = Color(0xFF0A1628).copy(alpha = 0.7f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .testTag("google_sign_in_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color(0xFF283D66),
                strokeWidth = 2.5.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "جاري التحقق من الحساب...",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "G",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1D4E89)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "المتابعة بحساب Google",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
