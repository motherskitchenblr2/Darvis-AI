package com.jarvis.ai.auditor

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.jarvis.ai.ollama_hf.HuggingFaceModelCard

enum class AuditSuitability {
    OPTIMAL_FIT,      // Smooth 20-30 tokens/sec, low memory pressure
    COMPATIBLE,       // Fits within safety envelope (45-65% free RAM)
    HIGH_RISK_OOM,    // May trigger Android LowMemoryKiller under heavy load
    INCOMPATIBLE      // Exceeds device physical limits
}

data class HardwareAuditReport(
    val totalRamGb: Float,
    val availRamGb: Float,
    val cpuCores: Int,
    val primaryAbi: String,
    val freeStorageGb: Float,
    val performanceTier: String,
    val recommendations: List<ModelAuditVerdict>
)

data class ModelAuditVerdict(
    val model: HuggingFaceModelCard,
    val suitability: AuditSuitability,
    val estimatedTokensPerSec: Int,
    val memoryFootprintPercent: Float,
    val rationale: String
)

/**
 * Suggestions Auditor System.
 * Profiles device hardware and audits offline GGUF/ONNX models
 * to ensure crash-free execution on mobile without API quotas.
 */
class DeviceAuditorSystem(private val context: Context) {

    fun performAudit(candidateModels: List<HuggingFaceModelCard>): HardwareAuditReport {
        // 1. RAM Probe
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)

        val totalRamGb = memInfo.totalMem / (1024f * 1024f * 1024f)
        val availRamGb = memInfo.availMem / (1024f * 1024f * 1024f)

        // 2. CPU Probe
        val cpuCores = Runtime.getRuntime().availableProcessors()
        val primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"

        // 3. Storage Probe
        val statFs = StatFs(Environment.getDataDirectory().path)
        val freeStorageGb = (statFs.availableBlocksLong * statFs.blockSizeLong) / (1024f * 1024f * 1024f)

        // 4. Determine Hardware Performance Tier
        val tier = when {
            totalRamGb >= 11.5f && cpuCores >= 8 -> "Tier 1: Flagship (High-End NPU/CPU)"
            totalRamGb >= 7.5f && cpuCores >= 8 -> "Tier 2: Mid-Range Performance"
            totalRamGb >= 5.5f -> "Tier 3: Standard Mobile"
            else -> "Tier 4: Entry-Level (Ultra-Compact Models Only)"
        }

        // 5. Audit Each Candidate Model
        val verdicts = candidateModels.map { model ->
            auditModel(model, totalRamGb, availRamGb, freeStorageGb, cpuCores)
        }

        return HardwareAuditReport(
            totalRamGb = totalRamGb,
            availRamGb = availRamGb,
            cpuCores = cpuCores,
            primaryAbi = primaryAbi,
            freeStorageGb = freeStorageGb,
            performanceTier = tier,
            recommendations = verdicts
        )
    }

    private fun auditModel(
        model: HuggingFaceModelCard,
        totalRamGb: Float,
        availRamGb: Float,
        freeStorageGb: Float,
        cpuCores: Int
    ): ModelAuditVerdict {
        val modelGb = model.sizeGb
        val storageNeededGb = modelGb * 2.2f // safety buffer for temp decompression

        // Check storage feasibility first
        if (freeStorageGb < storageNeededGb) {
            return ModelAuditVerdict(
                model = model,
                suitability = AuditSuitability.INCOMPATIBLE,
                estimatedTokensPerSec = 0,
                memoryFootprintPercent = 0f,
                rationale = "Insufficient storage. Requires ${String.format("%.1f", storageNeededGb)} GB free space."
            )
        }

        // Check RAM feasibility
        val footprintPercent = (model.minRamGbRequired / totalRamGb) * 100f

        val (suitability, rationale, tokensPerSec) = when {
            model.minRamGbRequired > totalRamGb -> {
                Triple(
                    AuditSuitability.INCOMPATIBLE,
                    "Model requires ${model.minRamGbRequired} GB RAM, which exceeds total device RAM (${String.format("%.1f", totalRamGb)} GB).",
                    0
                )
            }
            model.minRamGbRequired > availRamGb * 0.85f -> {
                Triple(
                    AuditSuitability.HIGH_RISK_OOM,
                    "High memory usage. May cause background app restarts under heavy multitasking.",
                    if (cpuCores >= 8) 12 else 6
                )
            }
            footprintPercent <= 45f -> {
                Triple(
                    AuditSuitability.OPTIMAL_FIT,
                    "Optimal fit. Lightweight memory footprint with maximum thermal stability.",
                    if (cpuCores >= 8) 28 else 18
                )
            }
            else -> {
                Triple(
                    AuditSuitability.COMPATIBLE,
                    "Fully compatible. Safe for sustained continuous conversation.",
                    if (cpuCores >= 8) 22 else 14
                )
            }
        }

        return ModelAuditVerdict(
            model = model,
            suitability = suitability,
            estimatedTokensPerSec = tokensPerSec,
            memoryFootprintPercent = footprintPercent.coerceIn(0f, 100f),
            rationale = rationale
        )
    }
}
