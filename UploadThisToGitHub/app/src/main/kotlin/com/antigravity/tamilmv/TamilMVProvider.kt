package com.antigravity.tamilmv

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
import org.jsoup.nodes.Element

class TamilMVProvider : MainAPI() {
    // 1. Redirect Handling: Use the final URL directly to avoid 301/308 issues
    override var mainUrl = "https://www.1tamilmv.lc"
    override var name = "TamilMV"
    override val hasMainPage = true
    override var lang = "ta" // Tamil primarily, but often multi-lingual
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)

    // 2. CSS Fallbacks for Home Page
    // Supports various forum themes (IPS default, custom themes)
    private val contentSelector = ".ipsDataItem, .cTopicListItem, li[data-rowid], article"
    
    // 3. Homepage Logic with Filtering
    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse? {
        val document = app.get(mainUrl).document
        
        // Find all topic lists
        val items = document.select(contentSelector).mapNotNull { element ->
             toSearchResult(element)
        }.filter { 
            // Filtering logic: Remove pinned topics and announcements
            !it.name.contains("Announcement", ignoreCase = true) &&
            !it.name.contains("Happy New Year", ignoreCase = true) // Example cleanup
        }

        return HomePageResponse(listOf(HomePageList("Latest Releases", items)))
    }

    // 4. Robust Search Logic
    override suspend fun search(query: String): List<SearchResponse> {
        // Enforce forum topic search for relevancy
        val url = "$mainUrl/index.php?/search/&q=$query&type=forums_topic&nodes=&search_and_or=and&sortby=relevancy"
        val document = app.get(url).document
        
        return document.select(".ipsStreamItem, .cStreamItem").mapNotNull {
            toSearchResult(it)
        }
    }

    private fun toSearchResult(element: Element): SearchResponse? {
        // Fallback selectors for Title within the item
        val titleElement = element.selectFirst(".ipsDataItem_title a, .ipsStreamItem_title a, .cTopicTitle a, h4 a") ?: return null
        val title = titleElement.text().trim()
        val href = fixUrl(titleElement.attr("href"))
        
        // Defensive Image Extraction:
        // Forum listings often only show User Avatars. We check for a "topic image" if exists, 
        // otherwise rely on a default or try to find a posted image.
        // For TamilMV, usually no valid poster in list view.
        val img = element.selectFirst("img.ipsUserPhoto")?.attr("src") 
                 ?: element.selectFirst("img")?.attr("src")

        return newMovieSearchResponse(title, href, TvType.Movie) {
            this.posterUrl = img
        }
    }

    // 5. Details Page Parsing
    override suspend fun load(url: String): LoadResponse? {
        val document = app.get(url).document
        
        // IPS Page Title
        val title = document.selectFirst(".ipsType_pageTitle, h1")?.text()?.trim() ?: "Unknown Title"
        
        // The main post content
        val content = document.selectFirst("[data-role='commentContent'], .cPost_content")
        
        val poster = content?.selectFirst("img")?.attr("src")
        val description = content?.text()?.take(500) // Summarize

        // 6. Defensive Magnet Handling
        // We do not load links here, but passing data for the next step is good practice.
        // Cloudstream recommends loading links in loadLinks, but we can double check here or pass metadata.

        return newMovieLoadResponse(title, url, TvType.Movie, url) {
            this.posterUrl = poster
            this.plot = description
        }
    }

    // 7. Defensive Magnet & Torrent Extraction
    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        val document = app.get(data).document
        val content = document.selectFirst("[data-role='commentContent'], .cPost_content") ?: return false
        
        val collectedLinks = mutableSetOf<String>()

        // A. Standard HREF extraction
        content.select("a[href^='magnet:'], a[href*='.torrent']").forEach { link ->
            collectedLinks.add(link.attr("href"))
        }

        // B. Regex Fallback for non-clickable / plain text magnets
        val magnetRegex = Regex("magnet:\\?xt=urn:btih:[a-zA-Z0-9]+")
        magnetRegex.findAll(content.html()).forEach { match ->
            collectedLinks.add(match.value)
        }

        // C. Process Links
        collectedLinks.distinct().forEach { link ->
            val isMagnet = link.startsWith("magnet:")
            val name = if (isMagnet) "Magnet Link" else "Torrent File"
            
            callback.invoke(
                ExtractorLink(
                    this.name,
                    name,
                    link,
                    "",
                    Qualities.Unknown.value,
                    isMagnetLink = isMagnet 
                )
            )
        }

        return true
    }
}
