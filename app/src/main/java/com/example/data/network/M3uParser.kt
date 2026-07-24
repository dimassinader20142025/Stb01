package com.example.data.network

import com.example.data.model.ChannelEntity
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

object M3uParser {

    fun parse(content: String, portalId: Long): List<ChannelEntity> {
        val channels = mutableListOf<ChannelEntity>()
        val lines = content.lines()
        
        var currentNumber = 1
        var currentName = ""
        var currentLogo: String? = null
        var currentCategory = "General"
        var currentEpgId: String? = null

        val tvgIdRegex = Regex("""tvg-id="([^"]*)"""")
        val tvgNameRegex = Regex("""tvg-name="([^"]*)"""")
        val tvgLogoRegex = Regex("""tvg-logo="([^"]*)"""")
        val groupTitleRegex = Regex("""group-title="([^"]*)"""")

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("#EXTINF:")) {
                // Parse metadata
                tvgIdRegex.find(trimmed)?.let { currentEpgId = it.groupValues[1] }
                tvgLogoRegex.find(trimmed)?.let { currentLogo = it.groupValues[1] }
                groupTitleRegex.find(trimmed)?.let {
                    val grp = it.groupValues[1].ifEmpty { "General" }
                    val upper = grp.uppercase()
                    currentCategory = when {
                        upper.contains("VOD") || upper.contains("FILM") || upper.contains("MOVIE") || upper.contains("CINEMA") -> "🎬 Films & VOD - $grp"
                        upper.contains("SERIE") || upper.contains("SERIES") || upper.contains("SAISON") -> "🍿 Séries TV - $grp"
                        else -> "📺 TV Direct - $grp"
                    }
                }
                
                val commaIndex = trimmed.lastIndexOf(',')
                currentName = if (commaIndex != -1 && commaIndex < trimmed.length - 1) {
                    trimmed.substring(commaIndex + 1).trim()
                } else {
                    tvgNameRegex.find(trimmed)?.groupValues?.get(1) ?: "Channel $currentNumber"
                }
            } else if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                // Stream URL line
                if (currentName.isEmpty()) {
                    currentName = "Channel $currentNumber"
                }
                
                // Secondary check on stream URL extension (.mp4, .mkv -> VOD)
                val urlUpper = trimmed.uppercase()
                if (currentCategory == "General" || currentCategory.startsWith("📺 TV Direct - General")) {
                    currentCategory = when {
                        urlUpper.contains(".MP4") || urlUpper.contains(".MKV") || urlUpper.contains("/MOVIE/") || urlUpper.contains("/VOD/") -> "🎬 Films & VOD - Cinéma"
                        urlUpper.contains("/SERIES/") -> "🍿 Séries TV - Épisodes"
                        else -> "📺 TV Direct - Général"
                    }
                }

                channels.add(
                    ChannelEntity(
                        portalId = portalId,
                        channelNumber = currentNumber,
                        name = currentName,
                        logoUrl = currentLogo,
                        streamUrl = trimmed,
                        category = currentCategory,
                        epgId = currentEpgId
                    )
                )
                currentNumber++
                // Reset metadata for next entry
                currentName = ""
                currentLogo = null
                currentCategory = "General"
                currentEpgId = null
            }
        }
        return channels
    }
}
