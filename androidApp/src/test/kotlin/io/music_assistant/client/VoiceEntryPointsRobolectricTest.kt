package io.music_assistant.client

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.music_assistant.client.services.AndroidAutoPlaybackService
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val MEDIA_PLAY_FROM_SEARCH = "android.media.action.MEDIA_PLAY_FROM_SEARCH"
private const val MEDIA_BROWSER_SERVICE = "android.media.browse.MediaBrowserService"

/**
 * Pins the manifest entry points that voice assistants use to reach the single play handler
 * (`AndroidAutoPlaybackService.onPlayFromSearch`). Gemini in Android Auto binds the browser
 * service; the classic Assistant on the phone sends `MEDIA_PLAY_FROM_SEARCH` through the App
 * Actions capability. A refactor that drops one of them breaks voice without a build error.
 * See docs/ANDROID-AUTO.md, sections 3 and 4.
 */
@RunWith(AndroidJUnit4::class)
class VoiceEntryPointsRobolectricTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `play from search resolves to the exported dispatch activity`() {
        val intent = Intent(MEDIA_PLAY_FROM_SEARCH).setPackage(context.packageName)
        val activities = context.packageManager.queryIntentActivities(intent, 0)
            .map { it.activityInfo }

        val dispatch = activities.singleOrNull { it.name == VoicePlayDispatchActivity::class.java.name }
        assertNotNull(dispatch, "MEDIA_PLAY_FROM_SEARCH must resolve to VoicePlayDispatchActivity")
        assertTrue(dispatch.exported, "VoicePlayDispatchActivity must be exported for assistants")
    }

    @Test
    fun `media browser service is exported for voice and car hosts`() {
        val intent = Intent(MEDIA_BROWSER_SERVICE).setPackage(context.packageName)
        val services = context.packageManager.queryIntentServices(intent, 0).map { it.serviceInfo }

        val browser = services.singleOrNull { it.name == AndroidAutoPlaybackService::class.java.name }
        assertNotNull(browser, "MediaBrowserService must resolve to AndroidAutoPlaybackService")
        assertTrue(browser.exported, "AndroidAutoPlaybackService must be exported so hosts can bind it")
    }

    @Test
    fun `launcher activity carries the App Actions capability map`() {
        val info = context.packageManager.getActivityInfo(
            ComponentName(context, MainActivity::class.java),
            PackageManager.GET_META_DATA,
        )
        assertEquals(
            R.xml.shortcuts,
            info.metaData?.getInt("android.app.shortcuts"),
            "MainActivity must point android.app.shortcuts at the PLAY_MEDIA capability map",
        )
    }

    @Test
    fun `dispatch activity finishes at once for a foreign action`() {
        val activity = Robolectric.buildActivity(
            VoicePlayDispatchActivity::class.java,
            Intent(Intent.ACTION_VIEW),
        ).create().get()

        assertTrue(activity.isFinishing, "A NoDisplay activity must finish in onCreate")
    }

    @Test
    fun `dispatch activity finishes at once for a voice request`() {
        val activity = Robolectric.buildActivity(
            VoicePlayDispatchActivity::class.java,
            Intent(MEDIA_PLAY_FROM_SEARCH).putExtra("query", "Radiohead"),
        ).create().get()

        assertTrue(activity.isFinishing, "A NoDisplay activity must finish in onCreate")
    }
}
