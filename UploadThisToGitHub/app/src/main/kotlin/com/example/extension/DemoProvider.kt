package com.example.extension

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
import org.jsoup.Jsoup
import org.jsoup.nodes.Element

class DemoProvider : MainAPI() {
    // Basic Metadata
    override var mainUrl = "https://archive.org" // Using Archive.org as a safe, legal demo
    override var name = "Archive.org Demo"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Movie)

    // Main Page - Featured content
    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse? {
        // Mocking a response for stability in this demo. 
        // In a real scraper, you would use app.get(url).document and parse elements.
        val items = listOf(
            MovieSearchResponse(
                "Big Buck Bunny",
                "$mainUrl/details/BigBuckBunny_328",
                this.name,
                TvType.Movie,
                "https://archive.org/download/BigBuckBunny_328/BigBuckBunny_328.gif",
                null
            ),
             MovieSearchResponse(
                "Popeye the Sailor: Aladin and His Wonderful Lamp",
                "$mainUrl/details/Popeye_the_Sailor_Aladdin_and_His_Wonderful_Lamp",
                this.name,
                TvType.Movie,
                "https://archive.org/download/Popeye_the_Sailor_Aladdin_and_His_Wonderful_Lamp/Popeye_the_Sailor_Aladdin_and_His_Wonderful_Lamp.gif",
                null
            )
        )
        return HomePageResponse(listOf(HomePageList("Featured (Demo)", items)))
    }

    // Search - Parsing search results
    override suspend fun search(query: String): List<SearchResponse> {
        val url = "$mainUrl/search.php?query=$query&sin=TXT"
        // Validating network request - this is actual scraping
        val doc = app.get(url).document
        
        // This selector is specific to archive.org's search layout
        return doc.select("div.item-ia").mapNotNull { element ->
             toSearchResponse(element)
        }
    }

    private fun toSearchResponse(element: Element): SearchResponse? {
        val linkElement = element.selectFirst("a.title") ?: return null
        val title = linkElement.text() ?: return null
        val href = fixUrl(linkElement.attr("href"))
        val img = element.selectFirst("img")?.attr("source")?.let { fixUrl(it) }

        return MovieSearchResponse(
            title,
            href,
            this.name,
            TvType.Movie,
            img,
            null
        )
    }

    // Details/Load - Get video details
    override suspend fun load(url: String): LoadResponse? {
        val doc = app.get(url).document
        val title = doc.selectFirst("h1.item-view-title")?.text() ?: "Unknown Title"
        val description = doc.selectFirst("div#description")?.text()
        val poster = doc.selectFirst("div.row.splash-row img")?.attr("src")?.let { fixUrl(it) }

        return newMovieLoadResponse(title, url, TvType.Movie, url) {
            this.posterUrl = poster
            this.plot = description
        }
    }

    // Video Loading - Extracting actual file links
    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        val doc = app.get(data).document
        
        // Archive.org specific parsing for video files
        doc.select("a.format-summary.download-pill").forEach { link ->
            val href = link.attr("href")
            if (href.endsWith(".mp4") || href.endsWith(".mkv")) {
                val name = link.text()
                val fullUrl = fixUrl(href)
                
                 callback.invoke(
                    ExtractorLink(
                        this.name,
                        name,
                        fullUrl,
                        "",
                        getQualityFromName(name),
                        false
                    )
                )
            }
        }
        return true
    }
}
