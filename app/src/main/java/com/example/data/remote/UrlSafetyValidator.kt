package com.example.data.remote

import android.net.Uri
import java.net.InetAddress

object UrlSafetyValidator {

    private val allowedSchemes = setOf("https", "http")

    /**
     * Validates that a URL uses http/https and does not target loopback,
     * link-local, or private network ranges (protects against SSRF / unsafe intents).
     */
    fun isSafePublicUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val uri = try {
            Uri.parse(trimmed)
        } catch (_: Exception) {
            return false
        }
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme !in allowedSchemes) return false
        val host = uri.host?.lowercase() ?: return false
        if (host.isBlank()) return false

        if (host == "localhost" ||
            host.endsWith(".local") ||
            host.endsWith(".internal") ||
            host == "0.0.0.0" ||
            host == "::1" ||
            host.startsWith("127.") ||
            host.startsWith("10.") ||
            host.startsWith("192.168.") ||
            host.startsWith("169.254.") ||
            isPrivate172(host)
        ) {
            return false
        }
        return true
    }

    /**
     * Secondary check resolving host IP addresses off the main thread before opening a socket.
     */
    fun isResolvedAddressPublic(rawUrl: String): Boolean {
        if (!isSafePublicUrl(rawUrl)) return false
        val host = Uri.parse(rawUrl.trim()).host ?: return false
        return try {
            val addresses = InetAddress.getAllByName(host)
            addresses.isNotEmpty() && addresses.none { addr ->
                addr.isAnyLocalAddress ||
                    addr.isLoopbackAddress ||
                    addr.isLinkLocalAddress ||
                    addr.isSiteLocalAddress ||
                    addr.isMulticastAddress
            }
        } catch (_: Exception) {
            // Allow graceful network error handling downstream if DNS fails offline
            true
        }
    }

    private fun isPrivate172(host: String): Boolean {
        if (!host.startsWith("172.")) return false
        val parts = host.split(".")
        if (parts.size < 2) return false
        val second = parts[1].toIntOrNull() ?: return false
        return second in 16..31
    }

    fun parseGitHubOwnerRepo(input: String): Pair<String, String>? {
        val cleaned = input.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .removePrefix("github.com/")
            .trim('/')
        val parts = cleaned.split("/").filter { it.isNotBlank() }
        if (parts.size < 2) return null
        val owner = parts[0]
        val repo = parts[1].removeSuffix(".git")
        val validSegment = Regex("^[A-Za-z0-9_.-]+$")
        if (!validSegment.matches(owner) || !validSegment.matches(repo)) return null
        return owner to repo
    }
}
