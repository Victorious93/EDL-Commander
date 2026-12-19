package ai.edlcommander.companion

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import java.security.MessageDigest

/** Decides whether a Binder caller may talk to the companion. */
fun interface CallerVerifier {
    fun isAllowed(callingUid: Int): Boolean
}

/** Derives the bridge `sourceNodeRef` from the Binder calling uid (never from caller data). */
fun interface CallerIdentityResolver {
    /** Null when the caller cannot be identified (reported as not_paired). */
    fun nodeRef(callingUid: Int): String?
}

/**
 * The hub (Droidcommand-AI) identities allowed to drive the companion: package name plus the
 * SHA-256 of its signing certificate. Droidcommand-AI signs releases with its own release key,
 * not a key shared with this app, so the companion pins the hub's certificate instead of
 * requiring the same key.
 */
object HubPins {
    const val HUB_PACKAGE = "ai.droidcommand.app"

    /**
     * Droidcommand-AI DEBUG certificate (`signing/droidcommand-debug.keystore`, docs/SIGNING.md in
     * Victorious93/droidcommand-AI). That keystore and its password are public, so anyone can sign
     * an APK with it: it is accepted by debug builds of this app only.
     */
    const val DROIDCOMMAND_DEBUG_CERT_SHA256 =
        "88:00:51:A6:D9:5D:38:DD:8D:81:E1:93:1E:17:05:48:03:87:D5:93:C3:09:43:53:99:68:E6:EF:11:A0:C8:4D"

    /**
     * Droidcommand-AI RELEASE certificate(s). Empty until the owner creates the release key and
     * publishes its fingerprint; until then release builds of this app accept no hub at all
     * (fail closed). Never invent a value.
     */
    val DROIDCOMMAND_RELEASE_CERT_SHA256: Set<String> = emptySet()

    /** Pins for this build: release certs always, plus the public debug cert in debug builds. */
    fun forBuild(debugBuild: Boolean): Map<String, Set<String>> {
        val certs = DROIDCOMMAND_RELEASE_CERT_SHA256 +
            if (debugBuild) setOf(DROIDCOMMAND_DEBUG_CERT_SHA256) else emptySet()
        return mapOf(HUB_PACKAGE to certs)
    }
}

object CallerPolicy {
    /** Stable node reference for a caller: uid plus its sorted package names. */
    fun nodeRef(callingUid: Int, packages: List<String>, isSelf: Boolean): String? = when {
        isSelf -> "android:self"
        packages.isEmpty() -> null
        else -> "android:uid/$callingUid/" + packages.sorted().joinToString("+")
    }

    /** Hex digest without colons or whitespace, lower case. */
    fun normalizeCert(digest: String): String = digest.replace(":", "").filterNot { it.isWhitespace() }.lowercase()

    /**
     * Pure decision, fail closed. The calling uid must belong to exactly one package (a shared uid
     * is refused), that package must be pinned, and one of [callerCertDigests] (the current signer
     * of that package) must match one of its pinned certificates. An empty pin set denies.
     * (Our own uid is accepted separately by [HubCertCallerVerifier.isAllowed].)
     */
    fun decide(callerPackages: List<String>, callerCertDigests: List<String>, pins: Map<String, Set<String>>): Boolean {
        val pkg = callerPackages.singleOrNull() ?: return false
        val pinned = pins[pkg].orEmpty().map(::normalizeCert).filter { it.isNotEmpty() }.toSet()
        if (pinned.isEmpty()) return false
        return callerCertDigests.any { normalizeCert(it) in pinned }
    }
}

/**
 * Checks every Binder transaction: the calling uid's package and signing certificate must match
 * [HubPins]. This is the only gate on the exported service (there is no bind-time permission).
 */
class HubCertCallerVerifier(
    context: Context,
    private val pins: Map<String, Set<String>> = HubPins.forBuild(BuildConfig.DEBUG),
) : CallerVerifier, CallerIdentityResolver {
    private val pm: PackageManager = context.applicationContext.packageManager

    override fun isAllowed(callingUid: Int): Boolean {
        if (callingUid == Process.myUid()) return true
        val packages = pm.getPackagesForUid(callingUid)?.toList().orEmpty()
        val pkg = packages.singleOrNull() ?: return false
        return CallerPolicy.decide(packages, currentSignerDigests(pkg), pins)
    }

    override fun nodeRef(callingUid: Int): String? = CallerPolicy.nodeRef(
        callingUid,
        pm.getPackagesForUid(callingUid)?.toList().orEmpty(),
        callingUid == Process.myUid(),
    )

    /**
     * SHA-256 of the package's current signing certificate only. A package with more than one
     * signer is refused (empty list), and older certificates from a rotation history are ignored.
     */
    @Suppress("DEPRECATION")
    private fun currentSignerDigests(pkg: String): List<String> = try {
        val certs = if (Build.VERSION.SDK_INT >= 28) {
            val si = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo
            when {
                si == null || si.hasMultipleSigners() -> emptyList()
                // Ordered by rotation: the current certificate is the last element.
                else -> listOfNotNull(si.signingCertificateHistory?.lastOrNull())
            }
        } else {
            pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures?.toList().orEmpty()
                .takeIf { it.size == 1 }.orEmpty()
        }
        certs.map { cert ->
            MessageDigest.getInstance("SHA-256").digest(cert.toByteArray()).joinToString("") { "%02x".format(it) }
        }
    } catch (e: PackageManager.NameNotFoundException) {
        emptyList()
    }
}
