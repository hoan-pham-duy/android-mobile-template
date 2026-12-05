package com.example.template.core.monitoring.jank

import android.app.Activity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.metrics.performance.JankStats
import androidx.metrics.performance.PerformanceMetricsState
import timber.log.Timber

/**
 * Tracks janky frames for an activity with JankStats and logs them. Attach it from
 * `onCreate` with `lifecycle.addObserver(JankTracker(this))`.
 *
 * Screens can add context to jank reports via [PerformanceMetricsState], e.g. the
 * current route, which is recorded with each janky frame.
 */
class JankTracker(private val activity: Activity) : DefaultLifecycleObserver {

    private var jankStats: JankStats? = null

    override fun onCreate(owner: LifecycleOwner) {
        jankStats = JankStats.createAndTrack(activity.window) { frameData ->
            if (frameData.isJank) {
                Timber.tag(TAG).v(
                    "Janky frame: %dms states=%s",
                    frameData.frameDurationUiNanos / NANOS_PER_MILLI,
                    frameData.states,
                )
            }
        }
    }

    override fun onResume(owner: LifecycleOwner) {
        jankStats?.isTrackingEnabled = true
    }

    override fun onPause(owner: LifecycleOwner) {
        jankStats?.isTrackingEnabled = false
    }

    private companion object {
        const val TAG = "Jank"
        const val NANOS_PER_MILLI = 1_000_000L
    }
}
