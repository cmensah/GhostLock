package com.example.logic

import com.example.data.model.ReleaseUpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Privacy-first, read-only GitHub Releases update checker.
 * Sends zero tracking headers or user telemetry — only reads public GitHub release metadata.
 */
object GitHubUpdateChecker {
  private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

  fun isValidRepoSlug(slug: String): Boolean {
    val trimmed = slug.trim()
    return REPO_SLUG_REGEX.matches(trimmed)
  }

  fun isSafeGitHubReleaseUrl(url: String): Boolean {
    val trimmed = url.trim()
    return trimmed.startsWith("https://github.com/") && !trimmed.contains(" ")
  }

  /**
   * Compares numeric version tokens between installed version (e.g. "1.1.0") and remote tag
   * (e.g. "v1.2.0", "v1.1.20261215-5", "1.1.1").
   */
  fun isRemoteVersionNewer(currentVersion: String, remoteTag: String): Boolean {
    val currentParts = extractNumericParts(currentVersion)
    val remoteParts = extractNumericParts(remoteTag)
    if (remoteParts.isEmpty()) return false
    if (currentParts.isEmpty()) return true

    val maxLen = maxOf(currentParts.size, remoteParts.size)
    for (i in 0 until maxLen) {
      val cur = currentParts.getOrElse(i) { 0L }
      val rem = remoteParts.getOrElse(i) { 0L }
      if (rem > cur) return true
      if (rem < cur) return false
    }
    return false
  }

  private fun extractNumericParts(raw: String): List<Long> {
    val cleaned = raw.trim().removePrefix("v").removePrefix("V")
    return Regex("\\d+").findAll(cleaned)
      .mapNotNull { it.value.toLongOrNull() }
      .toList()
  }

  suspend fun fetchLatestRelease(repoSlug: String): Result<ReleaseUpdateInfo> = withContext(Dispatchers.IO) {
    val trimmed = repoSlug.trim()
    if (!isValidRepoSlug(trimmed)) {
      return@withContext Result.failure(IllegalArgumentException("Invalid GitHub repository format"))
    }

    runCatching {
      val endpoint = URL("https://api.github.com/repos/$trimmed/releases/latest")
      val connection = (endpoint.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 6_000
        readTimeout = 6_000
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("User-Agent", "GhostLock-Android")
      }

      try {
        val code = connection.responseCode
        if (code !in 200..299) {
          throw IllegalStateException("GitHub API returned HTTP $code")
        }
        val body = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
        val json = JSONObject(body)
        val tagName = json.optString("tag_name", "").trim()
        val releaseName = json.optString("name", tagName).ifBlank { tagName }
        val htmlUrl = json.optString("html_url", "").trim()
        val publishedAt = json.optString("published_at", "").trim()

        if (tagName.isEmpty() || !isSafeGitHubReleaseUrl(htmlUrl)) {
          throw IllegalStateException("Invalid release payload from GitHub")
        }

        ReleaseUpdateInfo(
          latestTag = tagName,
          releaseName = releaseName,
          releaseUrl = htmlUrl,
          publishedAt = publishedAt
        )
      } finally {
        connection.disconnect()
      }
    }
  }
}
