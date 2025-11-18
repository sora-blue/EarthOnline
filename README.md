# 地球 online · Kotlin Multiplatform

一个使用 Compose Multiplatform 构建的个人成就记录应用原型，包含以下页面：

- **所有成就**：想完成 / 已完成 双标签，瀑布流展示卡片，右下角悬浮按钮创建成就。
- **成就详情**：大幅头图、完成信息、富文本介绍，支持编辑 / 删除 / 状态切换。
- **成就编辑**：编辑标题、地点、时间、富文本说明，可选择预置 SVG 主题、粘贴 Base64 图案或在 Android 上通过系统图库（ContentProvider）导入图片。
- **随机抽卡**：从预置成就池抽取一项，可选择想完成、标记完成（默认当前时间）或跳过。
- **我的**：导入 / 导出 JSON 数据（头图以 Base64 保存），展示版本号与作者信息。

## 运行

```bash
./gradlew :composeApp:run
./gradlew :composeApp:androidDebug
./gradlew :composeApp:packageReleaseUberJarForCurrentOS
```

Android 需要本地 SDK 支持，Desktop 无需额外配置。

## 技术要点

- Kotlin Multiplatform + Compose Multiplatform（Android / Desktop）
- `EarthOnlineViewModel` 管理导航状态与成就仓库
- `AchievementRepository` 通过 Okio 将编辑后的成就持久化到本地文件，同时支持 JSON 导入导出
- 轻量 Markdown 渲染、随机抽卡、Base64 头图占位

