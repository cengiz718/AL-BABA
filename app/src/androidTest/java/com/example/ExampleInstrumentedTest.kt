package com.example

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(BuildConfig.APPLICATION_ID, appContext.packageName)
    }

    @Test
    fun launcherActivityStartsAndCreatesWindow() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val appContext = instrumentation.targetContext
        val launchIntent = appContext.packageManager
            .getLaunchIntentForPackage(appContext.packageName)

        assertNotNull("Launcher intent must exist", launchIntent)
        launchIntent!!.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

        val activity = instrumentation.startActivitySync(launchIntent)
        instrumentation.waitForIdleSync()

        try {
            assertEquals(MainActivity::class.java, activity::class.java)
            assertFalse("Main activity must remain alive after launch", activity.isFinishing)
            assertNotNull("Compose window root must be created", activity.window.decorView.rootView)
        } finally {
            activity.finish()
        }
    }
}
