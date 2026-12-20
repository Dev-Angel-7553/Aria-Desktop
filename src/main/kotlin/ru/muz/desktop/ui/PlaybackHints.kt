package ru.muz.desktop.ui

import ru.muz.lyrics.Lyrics
import ru.muz.yandex.YandexClient

internal fun matchingQueueIndices(queue: List<YandexClient.Track>, query: String): List<Int> {
    if (query.isBlank()) return queue.indices.toList()
    val words = query.trim().split(Regex("\\s+"))
    return queue.indices.filter { i ->
        val track = queue[i]
        words.all { word ->
            track.title.contains(word, ignoreCase = true) || track.artist.contains(word, ignoreCase = true)
        }
    }
}

internal fun previewLine(lyrics: Lyrics?, timeMs: Long, offsetMs: Int): String? {
    if (lyrics == null || !lyrics.synced) return null
    val position = timeMs + offsetMs
    val line = lyrics.lines.getOrNull(lyrics.activeIndexAt(position)) ?: return null
    return line.text.takeIf { position < line.endMs && it.isNotBlank() }
}
