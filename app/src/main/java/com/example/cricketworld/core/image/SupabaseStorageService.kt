package com.example.cricketworld.core.image

import com.example.cricketworld.data.utils.GoogleDriveImageHelper

object SupabaseStorageService {

    const val BUCKET_PLAYER_IMAGES = "player-images"
    const val BUCKET_TEAM_LOGOS = "team-logos"
    const val BUCKET_TOURNAMENT_IMAGES = "tournament-images"

    const val DEFAULT_URL = "https://ogfzoghulnaogigqmtlr.supabase.co"
    const val DEFAULT_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9nZnpvZ2h1bG5hb2dpZ3FtdGxyIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTc3MjkzODksImV4cCI6MjExMzMwNTM4OX0.FJrIDhYU1LE-WJNKPRnJnA5Am88asJBKYJmp0nE4zBI"

    private var baseUrl: String = DEFAULT_URL
    private var apiKey: String = DEFAULT_ANON_KEY

    fun configure(supabaseUrl: String, key: String) {
        baseUrl = supabaseUrl.ifBlank { DEFAULT_URL }.trimEnd('/')
        apiKey = key.ifBlank { DEFAULT_ANON_KEY }
    }

    /**
     * Generates a public URL for an asset stored in Supabase storage bucket.
     */
    fun getPublicUrl(bucketName: String, filePath: String): String {
        if (baseUrl.isEmpty()) return ""
        val sanitizedPath = filePath.trimStart('/')
        return "$baseUrl/storage/v1/object/public/$bucketName/$sanitizedPath"
    }

    /**
     * Transforms and resolves image URLs (handling direct WebP, Google Drive, and Supabase Storage URLs).
     */
    fun resolveImageUrl(url: String, fallbackBucket: String = BUCKET_PLAYER_IMAGES): String {
        if (url.isBlank()) return ""

        // If it's a Google Drive link, use the helper
        if (url.contains("drive.google.com") || url.contains("docs.google.com")) {
            return GoogleDriveImageHelper.getDirectDriveImageUrl(url)
        }

        // If it's already a full HTTP/HTTPS URL, return as is
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url
        }

        // Otherwise treat as relative path within fallback Supabase bucket
        return getPublicUrl(fallbackBucket, url)
    }

    /**
     * Builds image request parameters for optimal Coil caching.
     */
    fun getCoilCacheKey(url: String, imageType: ImageType): String {
        val resolved = resolveImageUrl(url)
        return "$resolved?w=${imageType.maxWidth}&h=${imageType.maxHeight}&fmt=webp"
    }
}
