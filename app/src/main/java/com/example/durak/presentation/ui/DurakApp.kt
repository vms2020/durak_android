package com.example.durak.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.durak.presentation.DurakViewModel
import com.example.durak.presentation.Screen

@Composable
fun DurakApp(viewModel: DurakViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
        ) {
            when (state.screen) {
                Screen.ENTRY -> EntryScreen(
                    state = state,
                    onServerUrlChange = viewModel::onServerUrlChange,
                    onNameChange = viewModel::onNameChange,
                    onCapacityChange = viewModel::onCapacityChange,
                    onRoomCodeChange = viewModel::onRoomCodeChange,
                    onCreate = viewModel::createRoom,
                    onJoin = viewModel::joinRoom,
                    onReconnect = viewModel::reconnect
                )

                Screen.LOBBY -> LobbyScreen(
                    state = state,
                    onStart = viewModel::startGame,
                    onLeave = viewModel::leaveRoom,
                    onSendChat = viewModel::sendChat
                )

                Screen.GAME -> GameScreen(
                    state = state,
                    onLeave = viewModel::leaveRoom,
                    onSendChat = viewModel::sendChat,
                    onSelectCard = viewModel::selectCard,
                    onAttack = viewModel::attackSelected,
                    onDefend = viewModel::defendSelected,
                    onThrow = viewModel::throwSelected,
                    onTake = viewModel::takeCards,
                    onDone = viewModel::done
                )
            }
        }
    }
}
