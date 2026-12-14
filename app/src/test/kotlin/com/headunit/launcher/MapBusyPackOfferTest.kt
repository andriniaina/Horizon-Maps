package com.headunit.launcher

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MapBusyPackOfferTest {
    private fun source(name: String) = File("src/main/kotlin/com/headunit/launcher/$name").readText()

    @Test fun busyFailuresAreRecognized() {
        for (error in listOf("HTTP 429", "HTTP 502", "HTTP 503", "HTTP 504", "Server busy", "Timeout", "Read timed out"))
            assertEquals(error, MapSearchFailure.BUSY, MapSearchFailure.from(error))
    }

    @Test fun connectionErrorsKeepTheirOwnMessage() {
        assertEquals(MapSearchFailure.NO_SIGNAL, MapSearchFailure.from("Failed to connect: timeout"))
        assertEquals(MapSearchFailure.SECURE_CONNECTION, MapSearchFailure.from("SSL handshake timed out"))
        assertEquals(MapSearchFailure.OTHER, MapSearchFailure.from("HTTP 400"))
        assertEquals(MapSearchFailure.OTHER, MapSearchFailure.from(null))
    }

    @Test fun nearbySearchOffersOnlyAMissingPack() {
        val engine = source("NavEngine.kt")
        assertTrue(engine.contains("if (search == nearbySearch) showSearchFailure(e, search)"))
        val offer = engine.substringAfter("private suspend fun showSearchFailure").substringBefore("private fun priceExtra")
        val missing = offer.indexOf("pack.id !in installedPacks()")
        val action = offer.indexOf("toastAction(")
        assertTrue(offer.contains("if (failure == MapSearchFailure.BUSY)"))
        assertTrue(missing >= 0 && action > missing && offer.contains("if (missing)"))
        assertTrue(offer.contains("SettingsRequest.openOfflineMapDownload(pack.name)"))
        assertTrue("the offer must not download automatically", !offer.contains("downloadRegion("))
    }

    @Test fun androidAutoUsesItsOwnOfferAndRequiresParkingToDownload() {
        val engine = source("NavEngine.kt")
        val car = source("car/CarNav.kt")
        assertTrue(engine.contains("carOfflineSearchOffer = pack"))
        assertTrue(car.contains("consumeCarOfflineSearchOffer(pack)"))
        val nearby = car.substringAfter("class NearbyScreen(").substringBefore("private class CarOfflineMapsScreen(")
        assertTrue(nearby.contains("e?.carOfflineSearchOffer") && nearby.contains("CarOfflineMapsScreen(carContext, holder, pack)"))
        val offline = car.substringAfter("private class CarOfflineMapsScreen(").substringBefore("class CarSettingsScreen(")
        val parked = offline.indexOf("ParkedOnlyOnClickListener.create")
        assertTrue(parked >= 0 && offline.indexOf("e.downloadRegion(pack)") > parked)
        assertEquals(1, "downloadRegion(pack)".toRegex(RegexOption.LITERAL).findAll(offline).count())
    }

    @Test fun downloadActionOpensTheOfflineMapsRow() {
        val request = source("ui/PipOverlay.kt")
        assertTrue(request.contains("open(OFFLINE_MAPS_SECTION, L.t(\"Download {0}\", packName))"))
        assertTrue(source("ui/App.kt").contains("if (wantSettings != null) settings = true"))
        val settings = source("ui/SettingsScreen.kt")
        assertTrue(settings.contains("SettingsRequest.OFFLINE_MAPS_SECTION -> { OfflineMapsContent"))
        assertTrue(settings.contains("highlight = SettingsRequest.highlight"))
        assertTrue(settings.contains("SettingsRequest.section = null; SettingsRequest.highlight = null"))
        assertTrue(source("ui/OfflineMapsPage.kt").contains("else L.t(\"Download {0}\", region.name)"))
    }
}
