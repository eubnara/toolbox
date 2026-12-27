package works.eub.clipflood

import android.app.job.JobParameters
import android.app.job.JobService
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean

/** Runs the daily flood, then schedules the next one. */
class FloodJobService : JobService() {

    /** Stop flag of the current run. Each run gets its own, so a stopped run stays stopped. */
    private var currentStopped = AtomicBoolean()

    override fun onStartJob(params: JobParameters): Boolean {
        val stopped = AtomicBoolean()
        currentStopped = stopped
        Thread {
            val completed = try {
                ClipFlooder.flood(this, Scheduler.count(this), isStopped = stopped::get)
            } catch (e: Exception) {
                Log.e(TAG, "Scheduled flood failed", e)
                false
            }
            // When stopped, the system (onStopJob) or the user's new setting owns the next run.
            if (!stopped.get()) {
                Scheduler.setLastRun(this, System.currentTimeMillis(), completed)
                Scheduler.reschedule(this)
                jobFinished(params, false)
            }
        }.start()
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        currentStopped.set(true)
        return true
    }

    private companion object {
        const val TAG = "ClipFlood"
    }
}
