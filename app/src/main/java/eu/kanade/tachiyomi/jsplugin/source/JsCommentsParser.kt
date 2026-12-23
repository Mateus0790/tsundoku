package eu.kanade.tachiyomi.jsplugin.source

import eu.kanade.tachiyomi.data.comments.parseIsoDate
import eu.kanade.tachiyomi.source.model.CommentsPage
import eu.kanade.tachiyomi.source.model.SComment
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull

/**
 * Reads what a plugin's `parseComments(chapterPath, page)` returns: an object with the fields of
 * [CommentsPage], or just the list of comments.
 */
internal object JsCommentsParser {

    // Smaller numbers are timestamps in seconds
    private const val MIN_MILLIS = 100_000_000_000L

    fun parse(result: JsonElement, page: Int): CommentsPage {
        val root = result as? JsonObject
        val comments = root?.get("comments") ?: result
        return CommentsPage(
            comments = parseComments(comments, "p$page"),
            hasNextPage = root.boolean("hasNextPage"),
            canPost = root.boolean("canPost"),
            loginUrl = root.string("loginUrl"),
        )
    }

    private fun parseComments(element: JsonElement?, idPrefix: String): List<SComment> =
        (element as? JsonArray).orEmpty().mapIndexedNotNull { index, item ->
            val comment = item as? JsonObject ?: return@mapIndexedNotNull null
            val id = comment.string("id") ?: "$idPrefix-$index"
            val date = comment.string("date")
            val millis = date?.let(::parseDate)
            SComment(
                id = id,
                author = comment.string("author").orEmpty(),
                content = comment.string("content") ?: return@mapIndexedNotNull null,
                avatarUrl = comment.string("avatarUrl"),
                date = millis ?: 0L,
                dateText = comment.string("dateText") ?: date.takeIf { millis == null },
                likes = (comment["likes"] as? JsonPrimitive)?.doubleOrNull?.toInt(),
                isSpoiler = comment.boolean("isSpoiler"),
                replies = parseComments(comment["replies"], id),
            )
        }

    private fun parseDate(value: String): Long? {
        val number = value.toDoubleOrNull()?.toLong() ?: return parseIsoDate(value)
        return if (number < MIN_MILLIS) number * 1000 else number
    }

    private fun JsonObject?.string(key: String): String? =
        (this?.get(key) as? JsonPrimitive)?.contentOrNull?.ifBlank { null }

    private fun JsonObject?.boolean(key: String): Boolean =
        (this?.get(key) as? JsonPrimitive)?.booleanOrNull == true
}
