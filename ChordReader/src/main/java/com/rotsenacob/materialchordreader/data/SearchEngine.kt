package com.rotsenacob.materialchordreader.data

import com.rotsenacob.materialchordreader.R

enum class SearchEngine(
	val labelRes: Int,
	val iconRes: Int,
	private val urlTemplate: String,
	private val host: String,
) {
	Google(R.string.search_engine_google, R.drawable.engine_google, "https://www.google.com/search?q=%s", "google.com"),
	DuckDuckGo(R.string.search_engine_duckduckgo, R.drawable.engine_duckduckgo, "https://duckduckgo.com/?q=%s", "duckduckgo.com"),
	Bing(R.string.search_engine_bing, R.drawable.engine_bing, "https://www.bing.com/search?q=%s", "bing.com"),
	Brave(R.string.search_engine_brave, R.drawable.engine_brave, "https://search.brave.com/search?q=%s", "brave.com"),
	;

	fun buildUrl(encodedQuery: String): String = urlTemplate.replace("%s", encodedQuery)

	companion object {

		@JvmStatic
		fun fromName(name: String?): SearchEngine =
			entries.firstOrNull { it.name == name } ?: Google

		@JvmStatic
		fun isSearchResultsUrl(url: String?): Boolean =
			url != null && entries.any { url.contains(it.host, ignoreCase = true) }
	}
}
