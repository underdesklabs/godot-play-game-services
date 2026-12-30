package com.jacobibanez.plugin.android.godotplaygameservices.signin

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import com.google.android.gms.games.PlayGamesSdk
import java.lang.ref.WeakReference

/**
 * Studio patch (ud4). Starts the Play Games SDK while [activity] is already on screen. The SDK opens the sign-in sheet
 * from the activity it saw start or resume after its own start; an activity resumed before that is unknown to it, and
 * signIn() then answers false at once with no sheet. So the SDK registers its lifecycle callbacks through an
 * [Application] that also reports the resume it missed. Does nothing when the SDK already runs.
 */
internal fun startSdkOnScreen(activity: Activity) {
    val application = LateApplication(activity)
    PlayGamesSdk.initialize(object : ContextWrapper(activity.application) {
        override fun getApplicationContext(): Context = application
    })
}

/** The real application for everything except the missed resume. */
private class LateApplication(activity: Activity) : Application() {
    private val real: Application = activity.application
    private val onScreen = WeakReference(activity)

    init {
        attachBaseContext(real)
    }

    override fun registerActivityLifecycleCallbacks(callback: ActivityLifecycleCallbacks) {
        real.registerActivityLifecycleCallbacks(callback)
        onScreen.get()?.let(callback::onActivityResumed)
    }

    override fun unregisterActivityLifecycleCallbacks(callback: ActivityLifecycleCallbacks) =
        real.unregisterActivityLifecycleCallbacks(callback)
}
