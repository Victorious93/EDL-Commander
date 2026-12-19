package ai.edlcommander.companion

import ai.edlcommander.companion.CallerPolicy
import ai.edlcommander.companion.HubPins
import ai.edlcommander.companion.usb.QdLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CallerPolicyTest {
    private val debugCert = HubPins.DROIDCOMMAND_DEBUG_CERT_SHA256
    private val debugHex = "880051a6d95d38dd8d81e1931e1705480387d593c30943539968e6ef11a0c84d"
    private val otherHex = "ab".repeat(32)
    private val hub = HubPins.HUB_PACKAGE

    @Test
    fun releaseBuildPinsNoHubUntilReleaseCertExists() {
        val pins = HubPins.forBuild(debugBuild = false)
        assertEquals(setOf(hub), pins.keys)
        assertEquals(HubPins.DROIDCOMMAND_RELEASE_CERT_SHA256, pins.getValue(hub))
        assertFalse("public debug cert is never accepted by a release build", CallerPolicy.decide(listOf(hub), listOf(debugHex), pins))
    }

    @Test
    fun debugBuildAcceptsDroidcommandDebugCert() {
        val pins = HubPins.forBuild(debugBuild = true)
        assertTrue(CallerPolicy.decide(listOf(hub), listOf(debugHex), pins))
        assertTrue("colons and case are ignored", CallerPolicy.decide(listOf(hub), listOf(debugCert.lowercase()), pins))
    }

    @Test
    fun wrongCertIsRejected() {
        val pins = HubPins.forBuild(debugBuild = true)
        assertFalse(CallerPolicy.decide(listOf(hub), listOf(otherHex), pins))
        assertFalse(CallerPolicy.decide(listOf(hub), emptyList(), pins))
    }

    @Test
    fun onlyThePinnedPackageIsAccepted() {
        val pins = HubPins.forBuild(debugBuild = true)
        assertFalse(CallerPolicy.decide(listOf("com.example.fleet.app"), listOf(debugHex), pins))
        assertFalse(CallerPolicy.decide(listOf("ai.droidcommand.app.evil"), listOf(debugHex), pins))
        assertFalse("no package", CallerPolicy.decide(emptyList(), listOf(debugHex), pins))
    }

    @Test
    fun sharedUidIsRefused() {
        val pins = HubPins.forBuild(debugBuild = true)
        assertFalse(CallerPolicy.decide(listOf(hub, "com.example.other"), listOf(debugHex), pins))
    }

    @Test
    fun emptyPinsFailClosed() {
        assertFalse(CallerPolicy.decide(listOf(hub), listOf(debugHex), emptyMap()))
        assertFalse(CallerPolicy.decide(listOf(hub), listOf(debugHex), mapOf(hub to emptySet())))
        assertFalse("blank pin is not a wildcard", CallerPolicy.decide(listOf(hub), listOf(""), mapOf(hub to setOf(" : "))))
    }

    @Test
    fun normalizeCertStripsColonsAndCase() {
        assertEquals(debugHex, CallerPolicy.normalizeCert(debugCert))
        assertEquals(64, debugHex.length)
    }
}

class QdLoaderTest {
    @Test
    fun matchesRustCoreConstants() {
        assertTrue(QdLoader.isQdLoader9008(0x05C6, 0x9008))
        assertFalse(QdLoader.isQdLoader9008(0x05C6, 0x901D))
        assertFalse(QdLoader.isQdLoader9008(0x18D1, 0x9008))
    }
}
