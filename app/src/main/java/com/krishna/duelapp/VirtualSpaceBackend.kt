package com.krishna.duelapp

/**
 * Boundary between the KRISHNA Dual Space UI and a future, independently validated
 * Android virtualization runtime.
 *
 * Android's public SDK does not provide arbitrary APK-in-app virtualization. Keep the
 * host UI honest until a real backend is integrated and passes device tests.
 */
interface VirtualSpaceBackend {
    val id: String
    val displayName: String

    /** Runtime support on this device/OS. This is not a claim that cloning works. */
    fun inspectEnvironment(): BackendEnvironment

    /** Installs an APK into an isolated virtual instance. */
    suspend fun install(apkPath: String, instanceId: String): BackendResult

    /** Starts an installed package inside the named virtual instance. */
    suspend fun launch(packageName: String, instanceId: String): BackendResult

    suspend fun pause(instanceId: String): BackendResult
    suspend fun resume(instanceId: String): BackendResult
    suspend fun remove(packageName: String, instanceId: String): BackendResult
}

data class BackendEnvironment(
    val available: Boolean,
    val supportedAndroidApi: IntRange?,
    val reason: String,
    val engineVersion: String? = null
)

sealed interface BackendResult {
    data object Success : BackendResult
    data class Unsupported(val reason: String) : BackendResult
    data class Failure(val reason: String, val cause: Throwable? = null) : BackendResult
}

/**
 * Safe placeholder used until an actual virtualization runtime is selected,
 * licensed/reviewed, integrated, and tested. It intentionally does not fake cloning.
 */
class NotConfiguredVirtualSpaceBackend : VirtualSpaceBackend {
    override val id: String = "not-configured"
    override val displayName: String = "Virtual Space engine (not integrated)"

    override fun inspectEnvironment() = BackendEnvironment(
        available = false,
        supportedAndroidApi = null,
        reason = "No virtualization runtime has been integrated or validated yet."
    )

    override suspend fun install(apkPath: String, instanceId: String) =
        BackendResult.Unsupported("Virtualization engine is not configured.")

    override suspend fun launch(packageName: String, instanceId: String) =
        BackendResult.Unsupported("Virtualization engine is not configured.")

    override suspend fun pause(instanceId: String) =
        BackendResult.Unsupported("Virtualization engine is not configured.")

    override suspend fun resume(instanceId: String) =
        BackendResult.Unsupported("Virtualization engine is not configured.")

    override suspend fun remove(packageName: String, instanceId: String) =
        BackendResult.Unsupported("Virtualization engine is not configured.")
}
