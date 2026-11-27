package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun githubReleaseTagParsing_extractsNumericBuildNumber() {
    assertEquals(2, extractReleaseVersionCode("v2"))
    assertEquals(14, extractReleaseVersionCode("v14"))
    assertEquals(42, extractReleaseVersionCode("release-42"))
    assertNull(extractReleaseVersionCode("latest"))
  }

  @Test
  fun githubReleaseComparison_checksAgainstVersionCode() {
    assertTrue(isNewerGitHubRelease("v2", currentVersionCode = 1))
    assertFalse(isNewerGitHubRelease("v2", currentVersionCode = 2))
    assertFalse(isNewerGitHubRelease("v1", currentVersionCode = 3))
  }
}
