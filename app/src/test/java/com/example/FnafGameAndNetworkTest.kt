package com.example

import com.example.game.FacilityCameras
import com.example.game.FacilityNights
import com.example.game.GameSessionState
import com.example.game.tasksForRole
import com.example.network.LobbyLanguage
import com.example.network.NetworkEnvelope
import com.example.network.PlatformType
import com.example.network.PlayerNetworkState
import com.example.network.RoleType
import com.example.network.RoomLobbySnapshot
import com.example.network.UserSettings
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FnafGameAndNetworkTest {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Test
    fun `usageLevelBars scales accurately with active systems`() {
        val base = GameSessionState()
        assertEquals(1, base.usageLevelBars)

        val heavyLoad = base.copy(
            leftDoorClosed = true,
            rightDoorClosed = true,
            leftLightOn = true,
            cameraTabletOpen = true,
        )
        assertEquals(5, heavyLoad.usageLevelBars)
    }

    @Test
    fun `formattedClock displays 12 AM at hour 0 and 6 AM at hour 6`() {
        assertEquals("12 AM", GameSessionState(hour = 0).formattedClock)
        assertEquals("3 AM", GameSessionState(hour = 3).formattedClock)
        assertEquals("6 AM", GameSessionState(hour = 6).formattedClock)
    }

    @Test
    fun `seven nights escalate aggression and drain monotonically from Night 1 to Night 7`() {
        assertEquals(7, FacilityNights.all.size)
        for (i in 0 until FacilityNights.all.lastIndex) {
            val current = FacilityNights.all[i]
            val next = FacilityNights.all[i + 1]
            assertTrue(
                "Expected Night ${next.nightNumber} aggression > Night ${current.nightNumber}",
                next.aggressionFactor > current.aggressionFactor,
            )
            assertTrue(
                "Expected Night ${next.nightNumber} drain > Night ${current.nightNumber}",
                next.powerDrainMultiplier > current.powerDrainMultiplier,
            )
        }
        assertTrue(FacilityNights.specFor(6).isOvertimeNight)
        assertTrue(FacilityNights.specFor(7).isOvertimeNight)
    }

    @Test
    fun `userSettings tracks 7-night completion stars and unlock overrides`() {
        val fresh = UserSettings(highestUnlockedNight = 2, completedNightsBitmask = 1)
        assertTrue(fresh.isNightCompleted(1))
        assertFalse(fresh.isNightCompleted(2))
        assertTrue(fresh.isNightSelectable(2))
        assertFalse(fresh.isNightSelectable(7))

        val sandbox = fresh.copy(unlockAllNights = true)
        assertTrue(sandbox.isNightSelectable(7))
    }

    @Test
    fun `all six multiplayer roles expose three distinct tasks and 11 cameras exist`() {
        assertEquals(11, FacilityCameras.all.size)
        assertEquals(6, RoleType.entries.size)
        RoleType.entries.forEach { role ->
            val tasks = tasksForRole(role)
            assertEquals("Expected 3 tasks for $role", 3, tasks.size)
        }
    }

    @Test
    fun `moshi roundtrips cross-play RoomLobbySnapshot and NetworkEnvelope`() {
        val snapshot = RoomLobbySnapshot(
            roomCode = "FAZ87",
            nightNumber = 6,
            hour = 2,
            powerPercent = 74.5f,
            leftDoorClosed = true,
            isPublicLobby = false,
            lobbyLanguage = LobbyLanguage.SPA.code,
            shuffleRoles = true,
            purpleGuyStrength = 6,
            musicBoxPercent = 82f,
            partsTempCelsius = 68f,
            endoProximity = 0.45f,
            janitorOxygen = 91f,
            players = listOf(
                PlayerNetworkState(
                    playerId = "p1",
                    callsign = "PC_Host",
                    platform = PlatformType.PC_WINDOWS.name,
                    role = RoleType.SECURITY_GUARD.name,
                    isHost = true,
                    isReady = true,
                ),
                PlayerNetworkState(
                    playerId = "p2",
                    callsign = "Android_01",
                    platform = PlatformType.ANDROID.name,
                    role = RoleType.BACKSTAGE.name,
                    isReady = true,
                ),
            ),
        )

        val snapshotAdapter = moshi.adapter(RoomLobbySnapshot::class.java)
        val envelopeAdapter = moshi.adapter(NetworkEnvelope::class.java)

        val envelope = NetworkEnvelope(
            type = "ROOM_SNAPSHOT",
            roomCode = "FAZ87",
            playerId = "p1",
            payloadJson = snapshotAdapter.toJson(snapshot),
        )

        val wireJson = envelopeAdapter.toJson(envelope)
        val decodedEnvelope = envelopeAdapter.fromJson(wireJson)!!
        val decodedSnapshot = snapshotAdapter.fromJson(decodedEnvelope.payloadJson)!!

        assertEquals("ROOM_SNAPSHOT", decodedEnvelope.type)
        assertEquals("FAZ87", decodedSnapshot.roomCode)
        assertEquals(6, decodedSnapshot.nightNumber)
        assertEquals("SPA", decodedSnapshot.lobbyLanguage)
        assertFalse(decodedSnapshot.isPublicLobby)
        assertEquals(2, decodedSnapshot.players.size)
        assertTrue(decodedSnapshot.leftDoorClosed)
    }
}
