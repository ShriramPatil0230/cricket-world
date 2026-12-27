package com.example.cricketworld.data.utils

object GoogleDriveImageHelper {
    
    /**
     * Converts a Google Drive share link into a direct image URL loadable by Coil.
     * Handles:
     * - https://drive.google.com/file/d/FILE_ID/view...
     * - https://drive.google.com/open?id=FILE_ID
     * - https://drive.google.com/uc?id=FILE_ID
     * Output: https://lh3.googleusercontent.com/d/FILE_ID
     */
    fun getDirectDriveImageUrl(driveUrl: String): String {
        if (driveUrl.isBlank()) return ""
        
        // Match /file/d/FILE_ID
        val fileDRegex = Regex("""/file/d/([a-zA-Z0-9_-]+)""")
        val fileDMatch = fileDRegex.find(driveUrl)
        if (fileDMatch != null) {
            val fileId = fileDMatch.groupValues[1]
            return "https://lh3.googleusercontent.com/d/$fileId"
        }
        
        // Match id=FILE_ID
        val idRegex = Regex("""[?&]id=([a-zA-Z0-9_-]+)""")
        val idMatch = idRegex.find(driveUrl)
        if (idMatch != null) {
            val fileId = idMatch.groupValues[1]
            return "https://lh3.googleusercontent.com/d/$fileId"
        }
        
        return driveUrl
    }
}
