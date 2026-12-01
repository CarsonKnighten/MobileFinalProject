package com.example.mobilefinalproject.weightloss

import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobilefinalproject.MainActivity
import com.example.mobilefinalproject.R
import com.example.mobilefinalproject.data.AppDatabase
import com.example.mobilefinalproject.data.WeightLogEntity
import com.example.mobilefinalproject.shell.AppSession
import com.example.mobilefinalproject.shell.LocalAccount
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class WeightLossTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun account() = LocalAccount(UUID.randomUUID().toString(), "test@example.com")

    @Test
    fun accountsHaveSeparateLogsAndDeleteUsesInsertionOrder() = runBlocking<Unit> {
        val first = account()
        AppSession.signIn(first)
        val dao = AppDatabase.getDatabase(context).weightLogDao()
        dao.insertLog(WeightLogEntity(date = "11/30/2026", weight = 160f, calories = null))
        dao.insertLog(WeightLogEntity(date = "11/20/2026", weight = null, calories = 2000))
        AppSession.signIn(account())
        val other = AppDatabase.getDatabase(context).weightLogDao()
        assertTrue(other.getAllLogs().first().isEmpty())
        assertEquals(0, other.deleteLastLog())
        AppSession.signIn(first)
        assertEquals(2, AppDatabase.getDatabase(context).weightLogDao().getAllLogs().first().size)
        assertEquals(1, dao.deleteLastLog())
        assertEquals(160f, dao.getAllLogs().first().single().weight)
        dao.deleteLastLog()
        assertEquals(0, dao.deleteLastLog())
        AppSession.signOut()
    }

    @Test
    fun savesChartsAndDeletesAfterRecreation() {
        AppSession.signIn(account())
        val dao = AppDatabase.getDatabase(context).weightLogDao()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.open_calorie_tracking)).perform(click())
            onView(withId(R.id.edit_current_weight)).perform(scrollTo(), replaceText("160"), closeSoftKeyboard())
            onView(withId(R.id.edit_calorie_intake)).perform(scrollTo(), replaceText("2000"), closeSoftKeyboard())
            onView(withId(R.id.button_save_weight_log)).perform(scrollTo(), click())
            awaitCount(1)
            assertEquals(2000, runBlocking { dao.getAllLogs().first().single().calories })
            scenario.recreate()
            onView(withId(R.id.chart_weight_progress)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withId(R.id.button_delete_last_log)).perform(scrollTo(), click())
            awaitCount(0)
        }
    }

    private fun awaitCount(expected: Int) {
        val dao = AppDatabase.getDatabase(context).weightLogDao()
        val deadline = SystemClock.elapsedRealtime() + 5000
        while (runBlocking { dao.getAllLogs().first().size } != expected && SystemClock.elapsedRealtime() < deadline) {
            SystemClock.sleep(50)
        }
        assertEquals(expected, runBlocking { dao.getAllLogs().first().size })
    }
}
