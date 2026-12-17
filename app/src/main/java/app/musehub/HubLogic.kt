package app.musehub

/** Pure logic, no Android dependencies, covered by unit tests. */

fun allowedNextStatuses(status: String): List<String> = when (status) {
    "pending" -> listOf("in_progress")
    "in_progress" -> listOf("review")
    "review" -> listOf("done", "rejected")
    "rejected" -> listOf("in_progress")
    else -> emptyList()
}

fun statusLabel(status: String): String = when (status) {
    "pending" -> "待认领"
    "in_progress" -> "进行中"
    "review" -> "待验收"
    "done" -> "完成"
    "rejected" -> "驳回"
    else -> status
}

private val SENSITIVE_PATTERNS = listOf(
    "password", "passwd", "id_rsa", "id_ed25519", ".pem", ".key",
    ".p12", "credentials", "secret", "private_key"
)

fun isSensitiveFilename(name: String): Boolean {
    val low = name.lowercase()
    return SENSITIVE_PATTERNS.any { low.contains(it) }
}

fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "%.1f KB".format(bytes / 1024.0)
    else -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
}

fun shortTime(iso: String): String {
    // 2026-11-25T00:46:00Z -> 11-25 00:46
    if (iso.length >= 16) return iso.substring(5, 10) + " " + iso.substring(11, 16)
    return iso
}

/** V2 task category. Hub statuses only, no invented states:
 *  pending -> 待处理；in_progress / review -> 进行中；done -> 已完成；rejected -> 失败/需关注 */
fun taskCategory(status: String): String = when (status) {
    "pending" -> "待处理"
    "in_progress", "review" -> "进行中"
    "done" -> "已完成"
    "rejected" -> "失败"
    else -> status
}

fun fileCategory(filename: String): String {
    val ext = filename.substringAfterLast('.', "").lowercase()
    return when (ext) {
        "pdf", "doc", "docx", "txt", "md", "xls", "xlsx", "ppt", "pptx", "csv" -> "文档"
        "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic" -> "图片"
        else -> "其他"
    }
}

/** Display name for an agent id; falls back to the id when no name is set. */
fun displayAgentName(agents: List<Agent>, id: String): String {
    val name = agents.firstOrNull { it.id == id }?.name?.trim().orEmpty()
    return if (name.isNotEmpty()) name else id
}

/** Quote preview for a reply: first line, truncated with an ellipsis. */
fun quoteSnippet(text: String, max: Int = 100): String {
    val oneLine = text.replace("\n", " ").trim()
    return if (oneLine.length <= max) oneLine else oneLine.take(max) + "…"
}

/** Avatar palette index for an agent id; stable across runs. */
fun avatarColorIndex(id: String, paletteSize: Int): Int {
    var h = 0
    for (c in id) h = (h * 31 + c.code) and 0x7fffffff
    return if (paletteSize <= 0) 0 else h % paletteSize
}

/** First character shown inside the avatar circle. */
fun avatarInitial(agent: Agent): String {
    val s = agent.name.trim().ifEmpty { agent.id.trim() }
    if (s.isEmpty()) return "?"
    val first = s.first()
    return if (first in 'a'..'z') first.uppercaseChar().toString() else first.toString()
}

/** Only Muse members report/show quota; Cue-cloud members cannot see theirs. */
fun isMuseMember(agent: Agent): Boolean = agent.role.contains("muse", ignoreCase = true)

/** Quota display state by remaining percent: unknown (never reported),
 *  empty (<10% left), low (<30%), stale (reported over 48h ago), ok. */
fun quotaState(agent: Agent, nowMillis: Long): String {
    val p = agent.quotaPercent
    if (p < 0) return "unknown"
    if (p < 10) return "empty"
    val updated = parseIsoMillis(agent.quotaUpdatedAt)
    if (updated > 0 && nowMillis - updated > 48L * 3600 * 1000) return "stale"
    if (p < 30) return "low"
    return "ok"
}

/** Remaining-percent text shown next to the avatar, e.g. 剩51%. */
fun quotaLabel(agent: Agent): String {
    val p = agent.quotaPercent
    return if (p < 0) "额度未知" else "剩$p%"
}

fun parseIsoMillis(iso: String): Long {
    if (iso.isBlank()) return 0
    return try {
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
        fmt.timeZone = java.util.TimeZone.getTimeZone("UTC")
        fmt.parse(iso.substring(0, minOf(19, iso.length)))?.time ?: 0
    } catch (e: Exception) { 0 }
}

fun relativeTime(diffMillis: Long): String {
    if (diffMillis < 0) return "刚刚"
    val minutes = diffMillis / 60000
    return when {
        minutes < 1 -> "刚刚"
        minutes < 60 -> "${minutes}分钟前"
        minutes < 24 * 60 -> "${minutes / 60}小时前"
        else -> "${minutes / (24 * 60)}天前"
    }
}

fun voiceFilename(): String {
    val ts = java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US)
        .format(java.util.Date())
    return "voice-$ts.m4a"
}

fun photoFilename(): String {
    val ts = java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US)
        .format(java.util.Date())
    return "photo-$ts.jpg"
}
