package app.musehub

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HubLogicTest {
    @Test fun taskFlow() {
        assertEquals(listOf("in_progress"), allowedNextStatuses("pending"))
        assertEquals(listOf("review"), allowedNextStatuses("in_progress"))
        assertEquals(listOf("done", "rejected"), allowedNextStatuses("review"))
        assertEquals(listOf("in_progress"), allowedNextStatuses("rejected"))
        assertEquals(emptyList<String>(), allowedNextStatuses("done"))
        assertEquals("待认领", statusLabel("pending"))
        assertEquals("驳回", statusLabel("rejected"))
    }

    @Test fun sensitiveFilenames() {
        assertTrue(isSensitiveFilename("my-password.txt"))
        assertTrue(isSensitiveFilename("id_ed25519"))
        assertTrue(isSensitiveFilename("cert.pem"))
        assertTrue(isSensitiveFilename("a.key"))
        assertFalse(isSensitiveFilename("batch-84-prompt.md"))
        assertFalse(isSensitiveFilename("photo.jpg"))
    }

    @Test fun taskCategoryMapping() {
        assertEquals("待处理", taskCategory("pending"))
        assertEquals("进行中", taskCategory("in_progress"))
        assertEquals("进行中", taskCategory("review"))
        assertEquals("已完成", taskCategory("done"))
        assertEquals("失败", taskCategory("rejected"))
    }

    @Test fun fileCategory() {
        assertEquals("文档", fileCategory("a.pdf"))
        assertEquals("图片", fileCategory("b.jpg"))
        assertEquals("其他", fileCategory("c.zip"))
    }

    @Test fun displayAgentName() {
        val agents = listOf(Agent("muse-2", "二号", "第二个 Muse，执行"), Agent("muse-3", "", "第三个 Muse，执行"))
        assertEquals("二号", displayAgentName(agents, "muse-2"))
        assertEquals("muse-3", displayAgentName(agents, "muse-3"))
        assertEquals("muse-9", displayAgentName(agents, "muse-9"))
    }

    @Test fun quoteSnippet() {
        assertEquals("hello", quoteSnippet("hello"))
        assertEquals("a…", quoteSnippet("abcdef", 1))
        assertEquals("one two", quoteSnippet("one\ntwo"))
        assertEquals("", quoteSnippet(""))
    }

    @Test fun formatSize() {
        assertEquals("512 B", formatSize(512))
        assertEquals("12.0 KB", formatSize(12288))
        assertEquals("8.4 MB", formatSize(8808038))
    }

    @Test fun quotaStateAndLabel() {
        val now = parseIsoMillis("2026-12-17T03:00:00Z")
        assertEquals("unknown", quotaState(Agent("a", "甲", "主 Muse，调度"), now))
        assertEquals("额度未知", quotaLabel(Agent("a", "甲", "主 Muse，调度")))
        val ok = Agent("a", "甲", "主 Muse，调度", "", "2026-12-17T00:00:00Z", 51)
        assertEquals("ok", quotaState(ok, now))
        assertEquals("剩51%", quotaLabel(ok))
        assertEquals("empty", quotaState(Agent("a", "甲", "", "", "2026-12-17T02:00:00Z", 0), now))
        assertEquals("empty", quotaState(Agent("a", "甲", "", "", "2026-12-17T02:00:00Z", 9), now))
        assertEquals("low", quotaState(Agent("a", "甲", "", "", "2026-12-17T02:00:00Z", 20), now))
        assertEquals("ok", quotaState(Agent("a", "甲", "", "", "2026-12-17T02:00:00Z", 100), now))
        val stale = Agent("a", "甲", "", "", "2026-12-14T03:00:00Z", 55)
        assertEquals("stale", quotaState(stale, now))
        assertEquals("剩55%", quotaLabel(stale))
    }

    @Test fun museMemberDetection() {
        assertTrue(isMuseMember(Agent("muse-main", "师父", "主 Muse，调度")))
        assertTrue(isMuseMember(Agent("muse-4", "沙僧", "第四个muse，执行")))
        assertEquals(false, isMuseMember(Agent("cue", "白龙马", "Cue 云电脑")))
        assertEquals(false, isMuseMember(Agent("二郎神", "二郎神", "执行")))
        assertEquals(false, isMuseMember(Agent("wabi", "wabi", "执行")))
    }

    @Test fun avatarInitialAndColor() {
        assertEquals("悟", avatarInitial(Agent("muse-2", "悟空", "")))
        assertEquals("W", avatarInitial(Agent("wabi", "wabi", "")))
        assertEquals("二", avatarInitial(Agent("二郎神", "二郎神", "")))
        assertEquals(avatarColorIndex("muse-2", 8), avatarColorIndex("muse-2", 8))
        assertTrue(avatarColorIndex("wabi", 8) in 0..7)
    }

    @Test fun photoFilenameShape() {
        val name = photoFilename()
        assertTrue(name.startsWith("photo-"))
        assertTrue(name.endsWith(".jpg"))
    }
}
