package com.example.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit
import kotlin.math.min

sealed interface ServerEvent {
    data class RoomSnapshotReceived(val snapshot: RoomLobbySnapshot) : ServerEvent
    data class PlayerUpdated(val player: PlayerNetworkState) : ServerEvent
    data class ActionBroadcast(val senderId: String, val payload: RoomActionPayload) : ServerEvent
    data class VoiceReceived(val payload: VoiceFramePayload) : ServerEvent
    data class SystemNotice(val message: String) : ServerEvent
}

class CrossPlaySocketClient(
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(15, TimeUnit.SECONDS)
        .build(),
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val envelopeAdapter = moshi.adapter(NetworkEnvelope::class.java)
    private val joinAdapter = moshi.adapter(JoinRoomPayload::class.java)
    private val playerAdapter = moshi.adapter(PlayerNetworkState::class.java)
    private val snapshotAdapter = moshi.adapter(RoomLobbySnapshot::class.java)
    private val actionAdapter = moshi.adapter(RoomActionPayload::class.java)
    private val voiceAdapter = moshi.adapter(VoiceFramePayload::class.java)

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private val _latencyMs = MutableStateFlow(0)
    val latencyMs: StateFlow<Int> = _latencyMs.asStateFlow()

    private val _events = MutableSharedFlow<ServerEvent>(extraBufferCapacity = 64)
    val events: SharedFlow<ServerEvent> = _events.asSharedFlow()

    private var webSocket: WebSocket? = null
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null
    private var manualDisconnect = false
    private var reconnectAttempts = 0

    private var activeEndpoint: String = ""
    private var activeRoomCode: String = ""
    private var activePlayerId: String = ""
    private var activeJoinPayload: JoinRoomPayload? = null
    private var lastPingSentAtMs: Long = 0L

    fun connect(
        endpointUrl: String,
        roomCode: String,
        playerId: String,
        callsign: String,
        createIfMissing: Boolean,
        preferredMode: GameMode,
        isPublicLobby: Boolean = true,
        lobbyPassword: String = "",
        language: LobbyLanguage = LobbyLanguage.ENG,
    ) {
        val cleanUrl = endpointUrl.trim()
        if (!cleanUrl.startsWith("ws://") && !cleanUrl.startsWith("wss://")) {
            _connectionStatus.value = ConnectionStatus.ERROR
            _lastError.value = "Server URL must begin with ws:// or wss://"
            return
        }

        manualDisconnect = false
        reconnectAttempts = 0
        reconnectJob?.cancel()
        activeEndpoint = cleanUrl
        activeRoomCode = roomCode.trim().uppercase()
        activePlayerId = playerId
        activeJoinPayload = JoinRoomPayload(
            callsign = callsign,
            platform = PlatformType.ANDROID.name,
            roomCode = activeRoomCode,
            createIfMissing = createIfMissing,
            preferredMode = preferredMode.name,
            isPublicLobby = isPublicLobby,
            lobbyPassword = lobbyPassword,
            language = language.code,
        )

        openSocket()
    }

    private fun openSocket() {
        webSocket?.close(1000, "Reconnecting")
        heartbeatJob?.cancel()
        _lastError.value = null
        _connectionStatus.value = if (reconnectAttempts > 0) {
            ConnectionStatus.RECONNECTING
        } else {
            ConnectionStatus.CONNECTING
        }

        val request = try {
            Request.Builder().url(activeEndpoint).build()
        } catch (e: IllegalArgumentException) {
            _connectionStatus.value = ConnectionStatus.ERROR
            _lastError.value = "Invalid endpoint URL: ${e.localizedMessage ?: "malformed URI"}"
            return
        }

        webSocket = okHttpClient.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    reconnectAttempts = 0
                    _connectionStatus.value = ConnectionStatus.CONNECTED
                    _lastError.value = null
                    activeJoinPayload?.let { payload ->
                        sendEnvelope(
                            type = if (payload.createIfMissing) "CREATE_OR_JOIN" else "JOIN_ROOM",
                            payloadJson = joinAdapter.toJson(payload),
                        )
                    }
                    startHeartbeatLoop()
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    handleIncomingMessage(text)
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(1000, null)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    heartbeatJob?.cancel()
                    if (!manualDisconnect) {
                        scheduleReconnect("Server closed connection ($code)")
                    } else {
                        _connectionStatus.value = ConnectionStatus.DISCONNECTED
                    }
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    heartbeatJob?.cancel()
                    if (!manualDisconnect) {
                        scheduleReconnect(t.localizedMessage ?: "Unable to reach cross-play server")
                    }
                }
            },
        )
    }

    private fun handleIncomingMessage(rawText: String) {
        val envelope = runCatching { envelopeAdapter.fromJson(rawText) }.getOrNull() ?: return
        when (envelope.type) {
            "PONG" -> {
                if (lastPingSentAtMs > 0L) {
                    _latencyMs.value = (System.currentTimeMillis() - lastPingSentAtMs).toInt().coerceAtLeast(1)
                }
            }
            "ROOM_SNAPSHOT" -> {
                runCatching { snapshotAdapter.fromJson(envelope.payloadJson) }.getOrNull()?.let { snapshot ->
                    _events.tryEmit(ServerEvent.RoomSnapshotReceived(snapshot))
                }
            }
            "PLAYER_STATE" -> {
                runCatching { playerAdapter.fromJson(envelope.payloadJson) }.getOrNull()?.let { player ->
                    _events.tryEmit(ServerEvent.PlayerUpdated(player))
                }
            }
            "ROOM_ACTION" -> {
                runCatching { actionAdapter.fromJson(envelope.payloadJson) }.getOrNull()?.let { action ->
                    _events.tryEmit(ServerEvent.ActionBroadcast(envelope.playerId, action))
                }
            }
            "VOICE_FRAME" -> {
                runCatching { voiceAdapter.fromJson(envelope.payloadJson) }.getOrNull()?.let { voice ->
                    _events.tryEmit(ServerEvent.VoiceReceived(voice))
                }
            }
            "SYSTEM_NOTICE" -> {
                _events.tryEmit(ServerEvent.SystemNotice(envelope.payloadJson))
            }
        }
    }

    private fun startHeartbeatLoop() {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (true) {
                delay(4_000L)
                lastPingSentAtMs = System.currentTimeMillis()
                sendEnvelope(type = "PING", payloadJson = "{}")
            }
        }
    }

    private fun scheduleReconnect(reason: String) {
        _lastError.value = reason
        if (reconnectAttempts >= 5) {
            _connectionStatus.value = ConnectionStatus.ERROR
            return
        }
        _connectionStatus.value = ConnectionStatus.RECONNECTING
        reconnectAttempts += 1
        val backoffMs = min(12_000L, 1_500L * reconnectAttempts)
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(backoffMs)
            if (!manualDisconnect) {
                openSocket()
            }
        }
    }

    fun sendPlayerState(state: PlayerNetworkState) {
        sendEnvelope("PLAYER_STATE", playerAdapter.toJson(state))
    }

    fun sendRoomAction(action: RoomActionPayload) {
        sendEnvelope("ROOM_ACTION", actionAdapter.toJson(action))
    }

    fun sendVoiceFrame(frame: VoiceFramePayload) {
        sendEnvelope("VOICE_FRAME", voiceAdapter.toJson(frame))
    }

    private fun sendEnvelope(type: String, payloadJson: String): Boolean {
        val socket = webSocket ?: return false
        val envelope = NetworkEnvelope(
            type = type,
            roomCode = activeRoomCode,
            playerId = activePlayerId,
            payloadJson = payloadJson,
        )
        return socket.send(envelopeAdapter.toJson(envelope))
    }

    fun disconnect() {
        manualDisconnect = true
        reconnectJob?.cancel()
        heartbeatJob?.cancel()
        webSocket?.close(1000, "User disconnected")
        webSocket = null
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
        _lastError.value = null
        _latencyMs.value = 0
    }
}
