# KUI

Kernova 的 Jetpack Compose 组件库。这里只维护控件和本地开发示例。没有面向用户的安装包、应用更新源或产品版本号。

| 模块 | 职责 |
|---|---|
| [core](core/src/main/java/com/kernova/kui) | 主题、图标、面板、弹性导航、裁剪、笔迹、时间轴和编辑检查器 |
| [gallery](gallery/src/main/java/com/kernova/gallery) | 开发者本地交互示例，包名 com.kernova.gallery.sample，避免覆盖原有安装 |

JDK 21、Android SDK 36。运行 `./gradlew :core:assembleDebug :gallery:assembleDebug`。产品按提交固定 core，不能依赖 gallery。产品文件访问、更新地址和业务逻辑由调用方提供。

新增交互先做可打断、可撤销和无障碍操作示例。核对深色、200% 字体与关闭动画。跨产品共享行为须有两个真实使用场景。变更需注明兼容性，在产品仓库单独提交依赖升级。

[项目治理](https://github.com/HeisenbergSuiYueMengHen/kernova) · [Android 规范](https://github.com/HeisenbergSuiYueMengHen/kernova-android-standards) · [UI 审查室](https://github.com/HeisenbergSuiYueMengHen/kernova-ui-review)

## 直接操作

- `rememberRevealState` 与 `Modifier.revealHost` 在整个列表中共用一次。每个 `KRevealRow` 提供持久 ID，主行负责打开，左右滑和长按只显示操作。单项删除通过实际按钮或无障碍自定义动作提交，保留期与撤销由宿主管理。
- `KFoldRow` 提供原位展开和状态语义。`KSwitchRow` 的整行只维护一个开关语义。`kPress` 提供不改变热区的按压反馈。
- `KSpringDock` 只绘制一层跟随内容高度的选中底。编辑器在标签无法容纳时使用带语义名称的图标。`KInspector` 切换时退出区域不接收输入。
- 开发示例在 Gallery 的组件页，使用模拟文件覆盖滑动、长按、打断、撤销及折叠。既有 KToolEntry 的 detail 参数只为源码兼容保留，不再显示副文。
