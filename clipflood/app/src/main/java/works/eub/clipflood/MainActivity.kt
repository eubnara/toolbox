package works.eub.clipflood

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.text.format.DateUtils
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.TimePicker
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var floodBtn: Button
    private lateinit var countInput: EditText

    private lateinit var scheduleCheck: CheckBox
    private lateinit var scheduleTime: TimePicker
    private lateinit var scheduleStatus: TextView
    private lateinit var batteryGroup: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        applyInsets()

        statusText = findViewById(R.id.status_text)
        progressBar = findViewById(R.id.progress_bar)
        floodBtn = findViewById(R.id.btn_flood)
        countInput = findViewById(R.id.count_input)
        countInput.setText(Scheduler.count(this).toString())
        findViewById<TextView>(R.id.count_label).text =
            getString(R.string.flood_count, Scheduler.MIN_COUNT, Scheduler.MAX_COUNT)
        scheduleCheck = findViewById(R.id.schedule_check)
        scheduleTime = findViewById(R.id.schedule_time)
        scheduleStatus = findViewById(R.id.schedule_status)
        batteryGroup = findViewById(R.id.battery_group)
        // The direct exemption dialog needs REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        // which Google Play restricts, so this only opens the app's settings.
        findViewById<Button>(R.id.btn_battery).setOnClickListener {
            openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        }

        if (!Build.MANUFACTURER.equals("samsung", ignoreCase = true)) {
            findViewById<View>(R.id.not_samsung_text).visibility = View.VISIBLE
        }

        floodBtn.setOnClickListener { runFlood(saveCount()) }

        scheduleTime.hour = Scheduler.hour(this)
        scheduleTime.minute = Scheduler.minute(this)
        scheduleCheck.isChecked = Scheduler.enabled(this)
        scheduleCheck.setOnCheckedChangeListener { _, _ -> updateSchedule() }
        scheduleTime.setOnTimeChangedListener { _, _, _ -> updateSchedule() }
        // Registers the job for users who enabled the schedule in a version based on AlarmManager.
        Scheduler.ensureScheduled(this)

        findViewById<TextView>(R.id.version_text).text =
            "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Per-app language settings exist since Android 13.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        menu.add(R.string.language)
            .setIcon(R.drawable.ic_language)
            .setOnMenuItemClickListener {
                openSettings(Settings.ACTION_APP_LOCALE_SETTINGS)
                true
            }
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        return true
    }

    override fun onResume() {
        super.onResume()
        updateScheduleStatus()
    }

    override fun onPause() {
        saveCount()
        super.onPause()
    }

    /**
     * Android 15+ draws the app behind the system bars. Pads the whole window content and
     * consumes the insets, because AppCompat moves only the action bar down and lets it
     * cover the top of the page.
     */
    private fun applyInsets() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
        val frame = (window.decorView as ViewGroup).getChildAt(0)
        ViewCompat.setOnApplyWindowInsetsListener(frame) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    /** Stores the entered count, corrected to the allowed range, and returns it. */
    private fun saveCount(): Int {
        val text = countInput.text.toString()
        val count = Scheduler.clampCount(text.toIntOrNull() ?: Scheduler.DEFAULT_COUNT)
        Scheduler.setCount(this, count)
        if (text != count.toString()) countInput.setText(count.toString())
        return count
    }

    private fun runFlood(count: Int) {
        floodBtn.isEnabled = false
        statusText.text = getString(R.string.status_running, count)
        progressBar.max = count
        progressBar.progress = 0

        Thread {
            val result = try {
                ClipFlooder.flood(applicationContext, count, onProgress = { done ->
                    runOnUiThread { progressBar.progress = done }
                })
                getString(R.string.status_done, count)
            } catch (e: Exception) {
                getString(R.string.status_error, e.message)
            }
            runOnUiThread {
                statusText.text = result
                floodBtn.isEnabled = true
            }
        }.start()
    }

    private fun updateSchedule() {
        Scheduler.set(this, scheduleCheck.isChecked, scheduleTime.hour, scheduleTime.minute)
        updateScheduleStatus()
    }

    private fun updateScheduleStatus() {
        val lines = mutableListOf<String>()
        Scheduler.nextRun(this)?.let {
            lines += getString(R.string.next_run, formatTime(it.timeInMillis))
        }
        val last = Scheduler.lastRun(this)
        if (last > 0) {
            val label = if (Scheduler.lastRunOk(this)) R.string.last_run else R.string.last_run_failed
            lines += getString(label, formatTime(last))
        }
        scheduleStatus.text = lines.joinToString("\n")

        val unrestricted = getSystemService(PowerManager::class.java)
            .isIgnoringBatteryOptimizations(packageName)
        batteryGroup.visibility =
            if (scheduleCheck.isChecked && !unrestricted) View.VISIBLE else View.GONE
    }

    /** Opens a system settings screen for this app. */
    private fun openSettings(action: String) {
        startActivity(Intent(action, Uri.fromParts("package", packageName, null)))
    }

    private fun formatTime(millis: Long): String = DateUtils.formatDateTime(
        this, millis, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME
    )
}
