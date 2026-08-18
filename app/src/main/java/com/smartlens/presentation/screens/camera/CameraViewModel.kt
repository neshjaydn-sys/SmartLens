package com.smartlens.presentation.screens.camera

import android.net.Uri
import androidx.camera.core.ImageCaptureException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlens.data.camera.CameraManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val cameraManager: CameraManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun onPermissionResult(isGranted: Boolean) {
        _uiState.update { it.copy(hasCameraPermission = isGranted) }
    }

    fun capturePhoto(onSuccess: (Uri) -> Unit) {
        _uiState.update { it.copy(isCapturing = true) }
        cameraManager.takePhoto(
            onImageCaptured = { uri ->
                _uiState.update { it.copy(isCapturing = false) }
                onSuccess(uri)
            },
            onError = { error ->
                _uiState.update { it.copy(isCapturing = false, error = error.message) }
            }
        )
    }

    fun onGalleryImageSelected(uri: Uri, onSuccess: (Uri) -> Unit) {
        onSuccess(uri)
    }

    override fun onCleared() {
        super.onCleared()
        cameraManager.shutdown()
    }
}

data class CameraUiState(
    val hasCameraPermission: Boolean = false,
    val isCapturing: Boolean = false,
    val error: String? = null
)
