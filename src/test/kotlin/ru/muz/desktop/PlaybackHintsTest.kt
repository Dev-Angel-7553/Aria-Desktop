package ru.muz.desktop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.muz.desktop.ui.matchingQueueIndices
import ru.muz.desktop.ui.previewLine
import ru.muz.lyrics.LyricLine
import ru.muz.lyrics.Lyrics
import ru.muz.yandex.YandexClient

class PlaybackHintsTest {
    private val track = YandexClient.Track("1", "", "Первый снег", "Луна", "", 5000, null, false, true)
    private val queue = listOf(track, track.copy(id = "2", artist = "Солнце"), track)
    private val lyrics = Lyrics(listOf(LyricLine(1000, 2000, "Раз"), LyricLine(2500, 3000, "Два")), true)

    @Test fun queueKeepsOriginalIndicesAndDuplicates() {
        assertEquals(listOf(0, 2), matchingQueueIndices(queue, "  ЛУНА   снег "))
        assertEquals(listOf(1), matchingQueueIndices(queue, "перв солн"))
        assertEquals(listOf(0, 1, 2), matchingQueueIndices(queue, " "))
        assertEquals(emptyList<Int>(), matchingQueueIndices(queue, "звезда"))
    }

    @Test fun previewUsesOffsetAndHonorsGaps() {
        assertNull(previewLine(lyrics, 999, 0))
        assertEquals("Раз", previewLine(lyrics, 800, 200))
        assertNull(previewLine(lyrics, 2000, 0))
        assertEquals("Два", previewLine(lyrics, 2700, -200))
        assertNull(previewLine(lyrics, 3000, 0))
    }

    @Test fun noPreviewForMissingOrPlainLyrics() {
        assertNull(previewLine(null, 1200, 0))
        assertNull(previewLine(lyrics.copy(synced = false), 1200, 0))
        assertNull(previewLine(Lyrics(emptyList(), true), 1200, 0))
    }
}
