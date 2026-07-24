package com.example.data.network

import com.example.data.model.ChannelEntity
import com.example.data.model.EpgProgramEntity
import com.example.data.model.PortalEntity
import com.example.data.model.PortalType

object SampleDataGenerator {

    val DEFAULT_PORTAL = PortalEntity(
        id = 1L,
        name = "Portail Démo Free IPTV & Movies",
        type = PortalType.M3U,
        url = "https://iptv-org.github.io/iptv/index.m3u",
        macAddress = "00:1A:79:B4:C2:88",
        isActive = true
    )

    fun getSampleChannels(portalId: Long = 1L): List<ChannelEntity> {
        return listOf(
            // --- 1. TV DIRECT (LIVE CHANNELS) ---
            ChannelEntity(
                portalId = portalId,
                channelNumber = 1,
                name = "TF1 HD Direct",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/2/23/TF1_logo_2013.svg",
                streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                category = "📺 TV Direct - Généraliste",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 2,
                name = "France 2 4K Ultra HD",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/e/ea/France_2_logo_2018.svg",
                streamUrl = "https://static.france24.com/live/F24_FR_LO_HLS/live_tv.m3u8",
                category = "📺 TV Direct - Généraliste",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 3,
                name = "Canal+ Sport 1080p",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/a/a2/Canal%2B_Sport_logo_2023.svg",
                streamUrl = "https://rbmn-live.akamaized.net/hls/live/591070/GEO_GLOBAL/master.m3u8",
                category = "📺 TV Direct - Sports",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 4,
                name = "beIN SPORTS 1 HD",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/e/eb/BeIN_Sports_1_logo.svg",
                streamUrl = "https://rbmn-live.akamaized.net/hls/live/591070/GEO_GLOBAL/master.m3u8",
                category = "📺 TV Direct - Sports",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 5,
                name = "National Geographic 4K",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/6/6a/National_Geographic_logo.svg",
                streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                category = "📺 TV Direct - Documentaires",
                isFavorite = false
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 6,
                name = "NASA TV Public HD",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/e/e5/NASA_logo.svg",
                streamUrl = "https://ntv1.akamaized.net/hls/live/2014075/NASA-TV-FullHD/master.m3u8",
                category = "📺 TV Direct - Documentaires",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 7,
                name = "France 24 Info Direct",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/a/a2/France24.svg",
                streamUrl = "https://static.france24.com/live/F24_FR_LO_HLS/live_tv.m3u8",
                category = "📺 TV Direct - Info",
                isFavorite = false
            ),

            // --- 2. VOD FILMS (MOVIES & CINEMA) ---
            ChannelEntity(
                portalId = portalId,
                channelNumber = 10,
                name = "Avatar 2 : La Voie de l'Eau (4K)",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/5/54/Avatar_The_Way_of_Water_poster.jpg",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                category = "🎬 Films & VOD - Sci-Fi",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 11,
                name = "Oppenheimer (VOD Multi-Audio 1080p)",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/8/8a/Oppenheimer_%28film%29.jpg",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                category = "🎬 Films & VOD - Drame & Biopic",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 12,
                name = "Dune : Deuxième Partie (4K HDR)",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/5/52/Dune_Part_Two_poster.jpeg",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                category = "🎬 Films & VOD - Sci-Fi",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 13,
                name = "Spider-Man : Across the Spider-Verse",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/b/b4/Spider-Man-_Across_the_Spider-Verse_poster.jpg",
                streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                category = "🎬 Films & VOD - Animation",
                isFavorite = false
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 14,
                name = "Top Gun : Maverick (1080p)",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/1/13/Top_Gun_Maverick_Poster.jpg",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                category = "🎬 Films & VOD - Action",
                isFavorite = false
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 15,
                name = "Big Buck Bunny 4K Cinema",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/c/c5/Big_buck_bunny_poster_big.jpg",
                streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                category = "🎬 Films & VOD - Animation",
                isFavorite = false
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 16,
                name = "Sintel : La Quête du Dragon",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/8/8f/Sintel_poster.jpg",
                streamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
                category = "🎬 Films & VOD - Animation",
                isFavorite = false
            ),

            // --- 3. SÉRIES TV (TV SHOWS & BOXSETS) ---
            ChannelEntity(
                portalId = portalId,
                channelNumber = 20,
                name = "House of the Dragon - Saison 2",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/b/b8/House_of_the_Dragon_poster.jpg",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                category = "🍿 Séries TV - Fantasy & Drama",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 21,
                name = "Stranger Things - Saison 4 Complete",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/7/78/Stranger_Things_season_4.png",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
                category = "🍿 Séries TV - Sci-Fi",
                isFavorite = true
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 22,
                name = "The Last of Us - Saison 1 (4K HDR)",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/8/81/The_Last_of_Us_TV_series.jpg",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetByFairfieldImportantInformation.mp4",
                category = "🍿 Séries TV - Thriller",
                isFavorite = false
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 23,
                name = "Breaking Bad - Intégrale Remastered",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/6/61/Breaking_Bad_title_card.png",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                category = "🍿 Séries TV - Drame",
                isFavorite = false
            ),
            ChannelEntity(
                portalId = portalId,
                channelNumber = 24,
                name = "Le Bureau des Légendes - Intégrale",
                logoUrl = "https://upload.wikimedia.org/wikipedia/en/9/91/The_Bureau_poster.jpg",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                category = "🍿 Séries TV - Espionnage",
                isFavorite = false
            )
        )
    }

    fun getSampleEpgPrograms(channels: List<ChannelEntity>): List<EpgProgramEntity> {
        val now = System.currentTimeMillis()
        val hourMs = 3600_000L
        val programs = mutableListOf<EpgProgramEntity>()

        channels.forEach { channel ->
            val baseStartTime = now - (now % hourMs) - (2 * hourMs)
            
            val programTitles = when (channel.category) {
                "Espace & Science" -> listOf(
                    "Direct ISS : Mission Spatiale",
                    "Explorer Mars en Ultra HD",
                    "Les Secrets du Système Solaire",
                    "Astro-Physique & Trous Noirs",
                    "L'Avenir de l'Exploration Spatiale"
                )
                "Actualités" -> listOf(
                    "Le Journal de 20h Direct",
                    "Analyse Économique & Géopolitique",
                    "Le Grand Débat du Soir",
                    "Reportage International",
                    "Météo & Climat en Direct"
                )
                "Cinéma & Animation" -> listOf(
                    "Big Buck Bunny - Édition Remasterisée",
                    "Sintel : La Quête du Dragon",
                    "Tears of Steel : Cyberpunk Short",
                    "Coulisses des VFX et Animation 3D",
                    "Rétrospective du Cinéma Libre"
                )
                else -> listOf(
                    "Session Extrême : X-Games 2026",
                    "Documentaire Grand Angle",
                    "Soirée Cinéma & Divertissement",
                    "Plein Air & Sports de Glisse",
                    "High Tech & Innovations"
                )
            }

            for (i in 0..6) {
                val pStart = baseStartTime + (i * 2 * hourMs)
                val pEnd = pStart + (2 * hourMs)
                val title = programTitles[i % programTitles.size]
                programs.add(
                    EpgProgramEntity(
                        channelId = channel.id,
                        channelName = channel.name,
                        title = title,
                        description = "Programme de haute qualité en diffusion continue sur ${channel.name}. Découvrez les derniers reportages, directs et analyses exclusifs.",
                        startTime = pStart,
                        endTime = pEnd,
                        category = channel.category
                    )
                )
            }
        }
        return programs
    }
}
