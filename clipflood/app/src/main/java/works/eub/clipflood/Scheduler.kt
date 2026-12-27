package works.eub.clipflood

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import java.util.Calendar

object Scheduler {

    private const val PREFS = "schedule"
    private const val KEY_ON = "enabled"
    private const val KEY_H = "hour"
    private const val KEY_M = "min"
    private const val KEY_COUNT = "count"
    private const val KEY_LAST_RUN = "last_run"
    private const val KEY_LAST_RUN_OK = "last_run_ok"
    private const val JOB_ID = 1

    const val DEFAULT_COUNT = 70
    const val MIN_COUNT = 1
    const val MAX_COUNT = 500

    fun enabled(ctx: Context) = prefs(ctx).getBoolean(KEY_ON, false)
    fun hour(ctx: Context) = prefs(ctx).getInt(KEY_H, 2)
    fun minute(ctx: Context) = prefs(ctx).getInt(KEY_M, 0)
    fun count(ctx: Context) = clampCount(prefs(ctx).getInt(KEY_COUNT, DEFAULT_COUNT))
    fun lastRun(ctx: Context) = prefs(ctx).getLong(KEY_LAST_RUN, 0L)
    fun lastRunOk(ctx: Context) = prefs(ctx).getBoolean(KEY_LAST_RUN_OK, true)

    fun setCount(ctx: Context, count: Int) {
        prefs(ctx).edit().putInt(KEY_COUNT, clampCount(count)).apply()
    }

    fun setLastRun(ctx: Context, millis: Long, ok: Boolean) {
        prefs(ctx).edit().putLong(KEY_LAST_RUN, millis).putBoolean(KEY_LAST_RUN_OK, ok).apply()
    }

    fun set(ctx: Context, on: Boolean, h: Int, m: Int) {
        prefs(ctx).edit().apply {
            putBoolean(KEY_ON, on)
            putInt(KEY_H, h)
            putInt(KEY_M, m)
            apply()
        }
        if (on) scheduleNext(ctx) else jobs(ctx).cancel(JOB_ID)
    }

    fun reschedule(ctx: Context) {
        if (enabled(ctx)) scheduleNext(ctx)
    }

    /**
     * Schedules only if no job exists. Unlike [reschedule], it keeps a job that is
     * overdue or running, which would otherwise be replaced by tomorrow's.
     */
    fun ensureScheduled(ctx: Context) {
        if (jobs(ctx).getPendingJob(JOB_ID) == null) reschedule(ctx)
    }

    fun nextRun(ctx: Context): Calendar? =
        if (enabled(ctx)) nextRunAfter(Calendar.getInstance(), hour(ctx), minute(ctx)) else null

    fun clampCount(count: Int) = count.coerceIn(MIN_COUNT, MAX_COUNT)

    /** First h:m strictly after [now]. */
    fun nextRunAfter(now: Calendar, h: Int, m: Int): Calendar =
        (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_MONTH, 1)
        }

    /**
     * One-shot job, re-registered after every run: a periodic job would drift away from h:m.
     * It never runs early, but the system may delay it (Doze, battery optimization).
     */
    private fun scheduleNext(ctx: Context) {
        val now = Calendar.getInstance()
        val next = nextRunAfter(now, hour(ctx), minute(ctx))
        val job = JobInfo.Builder(JOB_ID, ComponentName(ctx, FloodJobService::class.java))
            .setMinimumLatency(next.timeInMillis - now.timeInMillis)
            .setPersisted(true)
            .build()
        jobs(ctx).schedule(job)
    }

    private fun jobs(ctx: Context) = ctx.getSystemService(JobScheduler::class.java)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
