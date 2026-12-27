package works.eub.clipflood

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

object ClipFlooder {

    /** Clips injected back to back can be dropped from the Samsung clipboard history. */
    private const val DELAY_MS = 100L

    /**
     * Blocks the calling thread until [count] dummy clips are injected.
     * Returns false if [isStopped] turned true before the end.
     * Synchronized so that a manual and a scheduled flood never interleave.
     */
    @Synchronized
    fun flood(
        ctx: Context,
        count: Int,
        isStopped: () -> Boolean = { false },
        onProgress: (Int) -> Unit = {},
    ): Boolean {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        for (i in 0 until count) {
            if (isStopped()) return false
            cm.setPrimaryClip(ClipData.newPlainText("c", ".$i"))
            onProgress(i + 1)
            Thread.sleep(DELAY_MS)
        }
        cm.setPrimaryClip(ClipData.newPlainText("c", "."))
        return true
    }
}
