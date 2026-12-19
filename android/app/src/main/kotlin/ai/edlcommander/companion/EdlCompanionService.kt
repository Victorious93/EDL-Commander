package ai.edlcommander.companion

import android.app.Service
import android.content.Intent
import android.os.IBinder

/**
 * Bound service that Droidcommand-AI binds to via action [ACTION_BIND]. Every call is checked by
 * [HubCertCallerVerifier] against the hub's pinned package and signing certificate ([HubPins]).
 */
class EdlCompanionService : Service() {
    private val binder by lazy {
        val verifier = HubCertCallerVerifier(this)
        CompanionBinder(verifier, CompanionRuntime.get(this).remote, verifier)
    }

    override fun onBind(intent: Intent?): IBinder = binder

    companion object {
        const val ACTION_BIND = "ai.edlcommander.companion.BIND"
    }
}
