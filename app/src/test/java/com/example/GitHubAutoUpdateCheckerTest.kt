package com.example

import com.example.data.GitHubAutoUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubAutoUpdateCheckerTest {

    @Test
    fun `normalizeRepoSlug handles plain slugs and full github urls`() {
        assertEquals("owner/manar-app", GitHubAutoUpdateChecker.normalizeRepoSlug("owner/manar-app"))
        assertEquals("owner/manar-app", GitHubAutoUpdateChecker.normalizeRepoSlug("https://github.com/owner/manar-app"))
        assertEquals("owner/manar-app", GitHubAutoUpdateChecker.normalizeRepoSlug("https://github.com/owner/manar-app.git/"))
        assertNull(GitHubAutoUpdateChecker.normalizeRepoSlug("not-a-repo"))
        assertNull(GitHubAutoUpdateChecker.normalizeRepoSlug(""))
    }

    @Test
    fun `compareVersionStrings orders semantic tags accurately`() {
        assertTrue(GitHubAutoUpdateChecker.compareVersionStrings("v1.0.2", "1.0.1") > 0)
        assertTrue(GitHubAutoUpdateChecker.compareVersionStrings("2.0.0", "1.9.9") > 0)
        assertEquals(0, GitHubAutoUpdateChecker.compareVersionStrings("v1.0.0", "1.0.0"))
        assertTrue(GitHubAutoUpdateChecker.compareVersionStrings("1.0.1", "1.0.2") < 0)
    }
}
