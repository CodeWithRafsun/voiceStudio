package com.example.core.audio

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs

/**
 * Provider 2: Clean interface for an optional user-configured free-tier Cloud TTS provider.
 * Strictly zero hardcoded API keys and zero automatic uploads.
 */
class CloudFreeTierTtsProvider : TtsProvider {
    override val type: TtsProviderType = TtsProviderType.CLOUD_FREE_TIER

    override fun isConfigured(): Boolean = false

    override suspend fun synthesize(request: SynthesisRequest): SynthesisResult {
        return SynthesisResult.Failure(
            "No Cloud TTS provider is configured. Android Native TTS stays free and offline."
        )
    }
}

/**
 * Provider 3: Abstraction for future downloadable on-device neural TTS & voice cloning runtimes.
 * Performs real device RAM and storage inspection without downloading anything automatically.
 */
class LocalNeuralVoiceCloningProvider(private val context: Context) : VoiceCloningProvider {
    override val providerId: String = "local_neural_cloner"
    override val providerName: String = "On-Device Neural Cloning Runtime"

    fun inspectDeviceCapabilities(): DeviceCapabilities {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val totalRamMb = memInfo.totalMem / (1024L * 1024L)
        val availRamMb = memInfo.availMem / (1024L * 1024L)

        val stat = StatFs(context.filesDir.absolutePath.ifBlank { Environment.getDataDirectory().absolutePath })
        val freeStorageMb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024L * 1024L)

        return DeviceCapabilities(
            totalRamMb = totalRamMb,
            availableRamMb = availRamMb,
            freeStorageMb = freeStorageMb,
            supportsLocalNeuralCloning = totalRamMb >= 3500L && freeStorageMb >= 800L
        )
    }

    override suspend fun checkAvailability(device: DeviceCapabilities): CloningEngineStatus {
        return CloningEngineStatus(
            providerName = providerName,
            isModelInstalled = false,
            requiresManualDownload = true,
            estimatedModelSizeMb = 420L,
            minimumRamMb = 3500L,
            statusDetail = if (device.supportsLocalNeuralCloning) {
                "Device meets hardware requirements (${device.totalRamMb / 1024} GB RAM, ${device.freeStorageMb} MB free). Model pack is optional and not installed."
            } else {
                "Limited RAM or storage detected (${device.totalRamMb / 1024} GB RAM, ${device.freeStorageMb} MB free). Reference profile recording works smoothly on all devices."
            }
        )
    }
}
