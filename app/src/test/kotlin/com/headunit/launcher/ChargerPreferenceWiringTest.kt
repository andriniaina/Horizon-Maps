package com.headunit.launcher

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The app entry points wire the settings to the rules exercised by PlugsTest. */
class ChargerPreferenceWiringTest {
    private fun source(name: String) = File("src/main/kotlin/com/headunit/launcher/$name").readText()
    private fun engine() = source("NavEngine.kt")
    private fun settings() = source("ui/SettingsScreen.kt")

    @Test fun bothAutomaticStopsUseConnectorAwarePickers() {
        val engine = engine()
        val oneTap = engine.substringAfter("fun loadNearby(").substringBefore("private suspend fun mapboxAlong(")
        val suggested = engine.substringAfter("private fun suggestFuel(")
            .substringBefore("// outside the UK")
        for (path in listOf(oneTap, suggested)) {
            assertTrue(path.contains("Plugs.bestStop(usable, picked)"))
            assertTrue(path.contains("Plugs.latestStop(usable, picked,"))
            assertTrue(path.contains("val picked = Plugs.picked(prefs)"))
        }
        assertFalse("a shortest-detour fallback can pick the wrong plug", suggested.contains("usable.minByOrNull"))
    }

    @Test fun lateChargingCanBeTurnedOffAndOldLookupsCannotReplaceTheStop() {
        val engine = engine()
        assertTrue(engine.contains("prefs.b(PreferenceKeys.EV_LATE_CHARGE, false)"))
        assertTrue(engine.contains("else Plugs.latestStop(usable, picked, range.pct"))
        assertTrue(engine.contains("if (late) Plugs.latestStop("))
        assertTrue(engine.contains("picked == Plugs.picked(prefs) && late == lateCharge()"))
        val row = settings().substringAfter("PreferenceKeys.EV_LATE_CHARGE").take(700)
        assertTrue(row.contains("15–25%") && row.contains("engine.refreshEvPlan()"))
    }

    @Test fun aNonEmptyPackWithoutMatchingPlugsDoesNotSkipOpenStreetMap() {
        val nearby = engine().substringAfter("fun loadNearby(").substringBefore("private suspend fun mapboxAlong(")
        assertTrue(nearby.contains("val eligible = filterChargers(list)") && nearby.contains("Plugs.resultQuality(eligible, pickedPlugs) == 2"))
        assertTrue(nearby.contains("confirmedChargers(chargerCandidates)) return@async chargerCandidates"))
        assertTrue(nearby.contains("pickedPlugs.isEmpty()") && nearby.contains("Overpass.nearbyAlong("))
        assertTrue(nearby.contains("OfflineChargers.mergeWithOnline(fallback, chargerCandidates)"))
        assertFalse(nearby.contains("if (saved.isNotEmpty()) return@async saved"))
    }

    @Test fun changingTheConnectorsRefreshesTheSuggestionAndOpenList() {
        val refresh = engine().substringAfter("fun refreshEvPlan()").substringBefore("private fun suggestFuel")
        assertTrue(refresh.contains("fuelSuggestionJob?.cancel()"))
        assertTrue(refresh.contains("route?.let(::suggestFuel)"))
        val row = settings().substringAfter("Plugs.set(prefs, picked)").take(500)
        assertTrue(row.contains("engine.refreshEvPlan()") && row.contains("engine.loadNearby(\"charging\", false)"))
    }

    @Test fun efficiencyAndBatterySizeRefreshTheSuggestion() {
        val settings = settings()
        for (key in listOf("EVMPK", "EV_BATTERY_KWH")) {
            assertTrue(settings.substringAfter("PreferenceKeys.$key", "").take(700).contains("engine.refreshEvPlan()"))
        }
    }

    @Test fun tomTomPassesConnectorTypesToTheFilterNotJustTheLabel() {
        val result = source("Geo.kt").substringAfter("private fun poiResult(").substringBefore("fun chargingFree(")
        assertTrue(result.contains("Plugs.of(cn.optString(\"connectorType\"))"))
        assertTrue(result.contains("plugs = plugs.toList()"))
    }

    @Test fun theRouteChargerListFiltersOnConnectorsToo() {
        val engine = engine()
        assertTrue("the route list carries no connectors to filter on", engine.contains("val plugs: List<String> = emptyList()"))
        assertTrue("the route list drops the pack's connectors", engine.contains("plugs = charger?.plugs.orEmpty()"))
        val filter = engine.substringAfter("val spots1 = if (chargers)").substringBefore("} else spots0")
        assertTrue("a charger with the wrong connector is still listed", filter.contains("Plugs.matchQuality(s.plugs, picked) > 0"))
        assertTrue("the connectors picked in Settings aren't read there",
            engine.substringBefore("val spots1 = if (chargers)").endsWith("val picked = Plugs.picked(prefs)\n            "))
    }

    @Test fun resultsAreFilteredByTheKindSearchedForAfterSorting() {
        val engine = engine()
        assertTrue(engine.contains("nearby = sortedNearby(kind, list).take(15)"))
        assertTrue(engine.contains("sortNearby(list).let { if (kind == \"charging\") filterChargers(it) else it }"))
        assertTrue(engine.contains("Plugs.matchQuality(n.plugs, picked) > 0"))
    }

    @Test fun theDrivingShortcutOpensChargersForAnEv() {
        val tripSheet = source("ui/ImmersiveNav.kt").substringAfter("private fun TripSheet(")
            .substringBefore("// what the trip has cost so far")
        assertTrue(tripSheet.contains("if (engine.isEv) LookAction(Icons.Rounded.EvStation, L.t(\"Charger\")"))
        assertTrue(tripSheet.contains("engine.showChargers()"))
        assertTrue(tripSheet.contains("engine.loadNearby(\"fuel\", false)"))

        val carStops = source("ui/CarStops.kt")
        assertTrue(carStops.contains("if (engine.hideFuel) null else Triple(\"fuel\""))
        assertTrue(carStops.contains("Triple(\"charging\", L.t(if (engine.isEv) \"Charger\" else \"Charging\")"))
    }

    @Test fun switchingChargerOrderBackAndForthKeepsTheBatteryPlanAndTheList() {
        val engine = engine()
        // a rebuilt Route must still give a progress figure: with none, reach fell to 0 and Latest showed the empty list
        // without running a search at all (the "no chargers with 15% left" message on every mode switch)
        val progress = engine.substringAfter("private fun chargerProgress(")
            .substringBefore("private fun latestPlanFor(")
        assertFalse("a stale route identity must not drop the battery plan", progress.contains("chargerProgressRoute === r"))
        assertTrue(progress.contains("else -> curProgress.coerceIn(0.0, r.len)"))

        // coming back into Latest re-searches, but the chargers already found stay on screen until the new ones land
        val nearby = engine.substringAfter("fun loadNearby(").substringBefore("private suspend fun mapboxAlong(")
        assertTrue(nearby.contains("val keepLatest = late && !pickBest && latestNearbySearch != null"))
        assertTrue(nearby.contains("if (!keepLatest) nearby = emptyList()"))
        assertTrue(nearby.contains("if (!keepLatest) latestNearbySearch = null"))
    }

    @Test fun aChargerWithNoMappedConnectorsSaysSoInsteadOfTheArrivalEstimate() {
        // (in the lists, the connector line stands where the arrival estimate would be, so the two are never shown together)
        val navPage = source("ui/NavPage.kt").substringAfter("itemsIndexed(engine.nearby)")
        assertTrue(navPage.indexOf("n.plugs.isEmpty()) Text(L.t(\"Unknown connector\")") in 0 until
            navPage.indexOf("n.estimatedArrivalPct?.let"))

        val chain = source("ui/ChainPanel.kt").substringAfter("val body: @Composable () -> Unit = {")
        assertTrue(chain.indexOf("s.plugs.isEmpty()) Text(L.t(\"Unknown connector\")") in 0 until
            chain.indexOf("latest) engine.latestChainArrivalPct(s)"))

        val car = source("car/CarNav.kt").substringAfter("for (n in items.take(limit.coerceIn(1, 12)))")
        assertTrue(car.indexOf("n.plugs.isEmpty()) bits += L.t(\"Unknown connector\")") in 0 until
            car.indexOf("n.estimatedArrivalPct?.let"))
    }

    @Test fun chargingVoiceRequestsCanSelectLatest() {
        val voice = engine().substringAfter("// finding things").substringBefore("// route preferences")
        assertTrue(voice.contains("val wantsLateCharger = kind == \"charging\" && has(\"latest\", \"charge late\", \"as late\")"))
        assertTrue(voice.contains("wantsLateCharger -> \"late\""))
        assertTrue(voice.indexOf("wantsLateCharger -> \"late\"") in 0 until voice.indexOf("loadNearby(kind,"))
    }

    @Test fun latestFiltersBothListsUsingTheSameCurrentBatteryPlan() {
        val engine = engine()
        assertTrue(engine.contains("Plugs.currentChargePct(CarData.soc, evStartPct(), travelled, cons, capacity)"))
        assertTrue(engine.contains("chainArrival(c, it, latestPlan)"))
        assertTrue(engine.contains("nearbyArrival(search, it, plan)"))
        assertTrue(engine.contains("searchPlan?.battery?.metresToReserve()"))
    }

    @Test fun openingAChargerIsTheOnlyTriggerForChainLiveAvailability() {
        val engine = engine()
        val search = engine.substringAfter("fun openStopSearch(").substringBefore("fun sortChainBy(")
        assertFalse(search.contains("TomTomRest.chargingFree("))
        val select = engine.substringAfter("fun selectChain(").substringBefore("private fun askChainAvailability(")
        assertTrue(select.contains("askChainAvailability(view, s)"))
        val lookup = engine.substringAfter("private fun askChainAvailability(").substringBefore("fun chainTapped(")
        assertTrue(lookup.contains("s.chargerId.ifBlank"))
        assertTrue(lookup.contains("if (chain !== view || chainSel !== s"))
        assertTrue(lookup.contains("TomTomRest.chargingFree(key, id)"))
        assertTrue(source("ui/ChainPanel.kt").contains("if (sel) ChargerLiveInfo(s.chargerLive)"))
    }
}
