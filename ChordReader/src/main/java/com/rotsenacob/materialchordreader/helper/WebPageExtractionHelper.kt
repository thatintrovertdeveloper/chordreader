package com.rotsenacob.materialchordreader.helper

import android.text.Html
import com.rotsenacob.materialchordreader.ChordWebpage
import com.rotsenacob.materialchordreader.chords.NoteNaming
import com.rotsenacob.materialchordreader.chords.regex.ChordParser
import com.rotsenacob.materialchordreader.util.StringUtil
import com.rotsenacob.materialchordreader.util.UtilLogger
import java.util.regex.Pattern

object WebPageExtractionHelper {

	private val log = UtilLogger(WebPageExtractionHelper::class.java)

	// html tag or html escaped character
	private val htmlObjectPattern: Pattern = Pattern.compile(
		"(" +
			"<\\s*style.*?>.*?<\\s*/style\\s*>" + // style span
			"|" + // OR
			"<\\s*script.*?>.*?<\\s*/script\\s*>" + // script span
			"|" + // OR
			"<\\s*head.*?>.*?<\\s*/head\\s*>" + // head span
			"|" + // OR
			"<[^>]++>" + // html tag, such as '<br/>' or '<a href="www.google.com">'
			"|" + // OR
			"&[^; \n\t]++;" + // escaped html character, such as '&amp;' or '&#0233;'
			")",
		Pattern.CASE_INSENSITIVE or Pattern.DOTALL
	)

	// HTML newline tag, such as '<p>' or '<br/>'
	private val htmlNewlinePattern: Pattern = Pattern.compile(
		"<(?:p|br)\\s*+(?:/\\s*+)?>", Pattern.CASE_INSENSITIVE
	)

	private val prePattern: Pattern = Pattern.compile(
		"<pre[^>]*>(.*?)</pre>",
		Pattern.DOTALL or Pattern.CASE_INSENSITIVE
	)

	private val chordiePattern: Pattern = Pattern.compile(
		"<!-- END HEADER -->(.*?)<!-- BOTTOM GRIDS - START -->",
		Pattern.DOTALL
	)

	private val multipleNewlinePattern: Pattern = Pattern.compile("([ \t\r]*\n[\t\r ]*){2,}")

	fun extractChordChart(webpage: ChordWebpage, html: String, noteNaming: NoteNaming): String? {
		val pattern = when (webpage) {
			ChordWebpage.Chordie -> chordiePattern
		}
		val matcher = pattern.matcher(html)

		if (matcher.find()) {
			val chordHtml = matcher.group(1)
			val chordTxt = convertHtmlToText(chordHtml)
			if (ChordParser.containsLineWithChords(chordTxt, noteNaming)) {
				return cleanUpText(chordTxt)
			}
		}
		return null
	}

	/**
	 * Try to find a likely chord chart from the "pre" section of a page.
	 * Returns null if it doesn't find anything likely to be a chord chart.
	 */
	fun extractLikelyChordChart(html: String, noteNaming: NoteNaming): String? {
		val matcher = prePattern.matcher(html)

		while (matcher.find()) {
			val preHtml = matcher.group(1)
			val preTxt = convertHtmlToText(preHtml)
			if (ChordParser.containsLineWithChords(preTxt, noteNaming)) {
				return cleanUpText(preTxt)
			}
		}
		return null
	}

	fun convertHtmlToText(htmlText: String): String {
		val plainText = StringBuilder()

		// replace HTML tags with spaces and unescape HTML characters
		val matcher = htmlObjectPattern.matcher(htmlText)
		var searchIndex = 0
		while (matcher.find(searchIndex)) {
			val start = matcher.start()
			val end = matcher.end()
			val htmlObject = matcher.group()

			var replacementString: String
			if (htmlText[start] == '&') { // html escaped character
				replacementString = if (htmlObject.equals("&nbsp;", ignoreCase = true)) {
					" " // apache replaces nbsp with unicode \xc2\xa0, but we prefer just " "
				} else {
					Html.fromHtml(htmlObject).toString()
				}

				if (replacementString.isEmpty()) { // ensure non-empty - otherwise offsets would be screwed up
					log.i("Warning: couldn't escape html string: '$htmlObject'")
					replacementString = " "
				}
			} else if (htmlNewlinePattern.matcher(htmlObject).matches()) { // newline tag
				replacementString = if (htmlObject.lowercase().contains("p")) { // paragraph break
					"\n\n"
				} else { // 'br' (carriage return)
					"\n"
				}
			} else { // html tag or <style>/<script> span
				replacementString = ""
			}

			plainText.append(htmlText, searchIndex, start)
			plainText.append(replacementString)
			searchIndex = end
		}

		plainText.append(htmlText, searchIndex, htmlText.length)

		return plainText.toString()
	}

	private fun cleanUpText(text: String?): String? {
		if (text == null) {
			return null
		}

		var result = text.trim()

		// get rid of \r
		result = StringUtil.replace(result, "\r", "")

		// replace multiple newlines with just two newlines
		result = multipleNewlinePattern.matcher(result).replaceAll("\n\n")

		return result
	}
}
