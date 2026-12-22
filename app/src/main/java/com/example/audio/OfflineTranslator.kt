package com.example.audio

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class TranslatorModelState {
    CHECKING,
    DOWNLOADING,
    READY,
    NEEDS_DOWNLOAD
}

/**
 * 100% free, zero-API-key, on-device Marathi -> English translator using Google ML Kit.
 * Downloads the ~30 MB offline Marathi/English model once, then translates ANY Marathi
 * sentence directly on the student's phone with zero internet required!
 */
class OfflineTranslator {

    private val options = TranslatorOptions.Builder()
        .setSourceLanguage(TranslateLanguage.MARATHI)
        .setTargetLanguage(TranslateLanguage.ENGLISH)
        .build()

    private val translator: Translator = Translation.getClient(options)
    private val modelManager = RemoteModelManager.getInstance()

    private val _modelState = MutableStateFlow(TranslatorModelState.CHECKING)
    val modelState: StateFlow<TranslatorModelState> = _modelState.asStateFlow()

    init {
        checkAndPrepareModel(autoDownload = true)
    }

    fun checkAndPrepareModel(autoDownload: Boolean = true) {
        _modelState.value = TranslatorModelState.CHECKING
        modelManager.getDownloadedModels(TranslateRemoteModel::class.java)
            .addOnSuccessListener { models ->
                val languages = models.map { it.language }.toSet()
                if (TranslateLanguage.MARATHI in languages && TranslateLanguage.ENGLISH in languages) {
                    _modelState.value = TranslatorModelState.READY
                } else if (autoDownload) {
                    downloadModel()
                } else {
                    _modelState.value = TranslatorModelState.NEEDS_DOWNLOAD
                }
            }
            .addOnFailureListener {
                if (autoDownload) {
                    downloadModel()
                } else {
                    _modelState.value = TranslatorModelState.NEEDS_DOWNLOAD
                }
            }
    }

    fun downloadModel() {
        _modelState.value = TranslatorModelState.DOWNLOADING
        // Do NOT require Wi-Fi — most Zilla Parishad teachers/students use mobile data (4G/5G)
        val conditions = DownloadConditions.Builder().build()
        translator.downloadModelIfNeeded(conditions)
            .addOnSuccessListener {
                _modelState.value = TranslatorModelState.READY
            }
            .addOnFailureListener {
                _modelState.value = TranslatorModelState.NEEDS_DOWNLOAD
            }
    }

    suspend fun translateToEnglish(marathiText: String): Result<String> = runCatching {
        val cleaned = marathiText.trim()
        require(cleaned.isNotEmpty()) { "Empty Marathi input" }

        // Ensure offline model is available first
        if (_modelState.value != TranslatorModelState.READY) {
            _modelState.value = TranslatorModelState.DOWNLOADING
            try {
                awaitDownload()
                _modelState.value = TranslatorModelState.READY
            } catch (t: Throwable) {
                _modelState.value = TranslatorModelState.NEEDS_DOWNLOAD
                throw t
            }
        }

        val translated = awaitTranslate(cleaned)
        require(translated.isNotBlank()) { "Blank translation returned" }
        translated
    }

    private suspend fun awaitDownload(): Unit = suspendCancellableCoroutine { cont ->
        val conditions = DownloadConditions.Builder().build()
        translator.downloadModelIfNeeded(conditions)
            .addOnSuccessListener {
                if (cont.isActive) cont.resume(Unit)
            }
            .addOnFailureListener { err ->
                if (cont.isActive) cont.resumeWithException(err)
            }
    }

    private suspend fun awaitTranslate(text: String): String = suspendCancellableCoroutine { cont ->
        translator.translate(text)
            .addOnSuccessListener { translated ->
                if (cont.isActive) cont.resume(translated.trim())
            }
            .addOnFailureListener { err ->
                if (cont.isActive) cont.resumeWithException(err)
            }
    }

    fun close() {
        runCatching { translator.close() }
    }
}
