package com.kernova.gallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import com.kernova.kui.*

class GalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var dark by rememberSaveable { mutableStateOf(false) }
            var large by rememberSaveable { mutableStateOf(false) }
            var tab by rememberSaveable { mutableIntStateOf(0) }
            var failed by rememberSaveable { mutableStateOf(false) }
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, if (large) 2f else 1f)
            ) {
                KTheme(dark) {
                    KAppScaffold(
                        listOf(
                            KDestination("样式", Glyph.Sliders),
                            KDestination("组件", Glyph.Tools),
                            KDestination("状态", Glyph.Tasks),
                            KDestination("编辑", Glyph.Crop),
                        ),
                        tab,
                        { tab = it },
                        header = {
                            Row(
                                Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KLogo()
                                Text(
                                    "KUI Gallery",
                                    style = type.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = { large = !large }) {
                                    Text(if (large) "100%" else "200%")
                                }
                                Switch(dark, { dark = it })
                            }
                        },
                    ) {
                        Column(
                            Modifier.fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            when (tab) {
                                0 -> {
                                    Text("Kernova 设计系统", style = type.headlineSmall)
                                    Text("语义色", style = type.titleMedium)
                                    KPanel {
                                        listOf(
                                                "主色" to colors.primary,
                                                "成功" to tokens.success,
                                                "警告" to tokens.warning,
                                                "错误" to colors.error,
                                                "正文" to colors.onSurface,
                                            )
                                            .forEach { (label, tone) ->
                                                Row(
                                                    Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Box(
                                                        Modifier.size(36.dp)
                                                            .background(tone, tokens.control)
                                                    )
                                                    Text(
                                                        label,
                                                        Modifier.padding(start = 16.dp),
                                                        color = tone,
                                                    )
                                                }
                                            }
                                    }
                                    Text("图标 · 24 dp", style = type.titleMedium)
                                    KPanel {
                                        FlowRow(Modifier.padding(12.dp)) {
                                            Glyph.entries.forEach {
                                                KIcon(it, it.name, Modifier.padding(12.dp))
                                            }
                                        }
                                    }
                                    Text("页面标题 28", style = type.headlineMedium)
                                    Text("工具标题 21", style = type.titleLarge)
                                    Text("正文 16 / 24", style = type.bodyLarge)
                                    Text("辅助信息 13 / 19", style = type.bodySmall)
                                }
                                1 -> {
                                    InteractionSamples()
                                    Text("工具入口", style = type.titleMedium)
                                    KPanel {
                                        KToolEntry(Glyph.File, "图片转 PDF", "点按查看任务状态") { tab = 2 }
                                    }
                                    Text("主要操作", style = type.titleMedium)
                                    KActionBar("查看结果") { tab = 2 }
                                    KActionBar("不可用", false) {}
                                    Text("可恢复的空状态", style = type.titleMedium)
                                    KPanel {
                                        KStatePanel(Glyph.Folder, "选择文件", "文件将在本机处理。", "浏览组件") {
                                            tab = 0
                                        }
                                    }
                                }
                                3 -> EditingSamples()
                                else -> {
                                    Text("任务与反馈", style = type.titleMedium)
                                    KTaskRow("确定进度", "正在转换", 3, 12, cancel = { failed = true })
                                    KTaskRow("未知进度", "正在校验", 0, 0)
                                    KResultPanel(
                                        if (failed) "部分完成" else "转换完成",
                                        if (failed) "1 项未完成，可重新处理。" else "12 页 · 256 KB",
                                        !failed,
                                    ) {
                                        Button(onClick = { failed = !failed }) {
                                            Text(if (failed) "重试" else "模拟失败")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractionSamples() {
    val reveal = rememberRevealState()
    var expanded by rememberSaveable { mutableStateOf(false) }
    var history by rememberSaveable { mutableStateOf(true) }
    var rows by remember { mutableStateOf(listOf("旅行笔记.pdf", "旅行笔记 • 2026 年冬天的第二版.pdf")) }
    var opened by remember { mutableStateOf("") }
    Column(Modifier.revealHost(reveal), verticalArrangement=Arrangement.spacedBy(10.dp)) {
        rows.forEach { name ->
            key(name) {
                KRevealRow(name, name, reveal, "移除", { opened = name }, { rows = rows - name }) {
                    KBadge(Glyph.File)
                    Text(name, Modifier.weight(1f).padding(start=12.dp), style=type.titleMedium)
                }
            }
        }
        if (rows.size < 2) TextButton(onClick={ rows=listOf("旅行笔记.pdf", "旅行笔记 • 2026 年冬天的第二版.pdf") }) { Text("撤销") }
        if (opened.isNotBlank()) Text("已打开 $opened")
        KPanel {
            KFoldRow(Glyph.Settings, "偏好", expanded, { expanded=it }) {
                KSwitchRow(Glyph.History,"记录历史",history) { history=it }
            }
        }
    }
}
