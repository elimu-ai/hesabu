package ai.elimu.hesabu.ui

import ai.elimu.hesabu.R
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CountingScreen(viewModel: CountingViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onStart() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onStop() }

    val context = LocalContext.current
    val permissionRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) viewModel.onMicTapped() else viewModel.onMicUnavailable()
    }

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.space_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TaskSelector(state, onTaskSelected = viewModel::onTaskSelected)
            CountingPath(
                target = state.task.target,
                counted = state.counted,
                isRobotTalking = state.isRobotTalking,
                isCelebrating = state.phase == Phase.CELEBRATING,
                onRobotTapped = viewModel::onRobotTapped,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            MicButton(
                phase = state.phase,
                isLoading = !state.isRecognizerReady && !state.isMicUnavailable,
                isUnavailable = state.isMicUnavailable,
                onClick = {
                    val permission = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    if (permission == PackageManager.PERMISSION_GRANTED) {
                        viewModel.onMicTapped()
                    } else {
                        permissionRequest.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
            )
        }
        StarJar(
            stars = state.masteries[state.taskIndex].streak,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .safeDrawingPadding()
                .padding(16.dp),
        )
        if (state.phase == Phase.CELEBRATING) {
            Confetti()
        }
    }
}
