package com.monetcarlos.monetsu.manager.dhizuku

/** Include the installed package's current signing identity, not just its reusable UID. */
internal data class DhizukuClient(
    val uid: Int,
    val packageName: String,
    val installed: Long,
    val signers: String,
)

internal object DhizukuGrantPolicy {
    fun isAuthorized(
        requested: DhizukuClient?,
        client: DhizukuClient,
        session: Set<DhizukuClient>,
        persistent: Set<String>,
    ): Boolean = requested == client && (client in session || encode(client) in persistent)

    fun encode(client: DhizukuClient): String =
        "${client.packageName}|${client.uid}|${client.installed}|${client.signers}"

    fun decode(record: String): DhizukuClient? {
        val parts = record.split('|')
        if (parts.size != 4 || parts[0].isBlank()) return null
        val uid = parts[1].toIntOrNull()?.takeIf { it >= 10_000 } ?: return null
        val installed = parts[2].toLongOrNull()?.takeIf { it > 0L } ?: return null
        if (!parts[3].matches(Regex("[0-9a-f]{64}(,[0-9a-f]{64})*"))) return null
        return DhizukuClient(uid, parts[0], installed, parts[3])
    }

    fun remember(persistent: Set<String>, client: DhizukuClient): Set<String> =
        revoke(persistent, client.packageName) + encode(client)

    fun revoke(persistent: Set<String>, packageName: String): Set<String> =
        persistent.filterTo(mutableSetOf()) { decode(it)?.packageName?.let { it != packageName } == true }
}
