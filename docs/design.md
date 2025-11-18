# 地球 online 设计说明

## 目标
构建一个以“记录个人成就”为核心的 Kotlin Multiplatform（Compose Multiplatform）应用，统一 UI DSL，实现 Android 与 Desktop 共用一套界面与业务逻辑。

## 核心页面
1. **所有成就**  
   - 顶部左侧滑动 Tab：`想完成 / 已完成`，实时筛选。  
   - 主体：两列瀑布流卡片（图片 80% + 名称 20%），点击进入详情。  
   - 右下角悬浮 `+`：跳转编辑页创建成就。
2. **成就详情**  
   - 顶图沿用卡片图片。  
   - 展示完成时间、地点与 Markdown 富文本介绍。  
   - 右上角三点菜单：编辑 / 删除 / 状态切换。
3. **成就编辑**  
   - 编辑标题、描述、地点、完成时间、富文本 Markdown。  
   - 头图：预置 SVG（以渐变主题模拟）或粘贴 Base64 图案。  
   - 状态控件 + “使用当前时间”快捷键。
4. **随机**  
   - 从仓库随机抽卡，支持 “想完成 / 已完成 / 换一张”。  
   - “已完成”会先写入完成时间（默认当前），再进入编辑页补充细节。
5. **我的**  
   - JSON 文本框导入/导出成就列表（头图字段 Base64）。  
   - 展示版本号、作者信息与导入导出结果提示。

## 架构
```
composeApp
 ├── data/AchievementRepository.kt   // 内存仓库 + JSON 序列化
 ├── model/Achievement.kt            // 数据模型 / 预置封面
 ├── app/EarthOnlineViewModel.kt     // 导航 + 状态管理
 ├── app/EarthOnlineApp.kt           // 入口 + 底部导航
 └── ui/                             // Screen + Component + Theme
```

- `AchievementRepository` 使用 `MutableStateFlow` 暴露列表，支持 JSON 导入导出、随机抽卡、状态切换。
- `EarthOnlineViewModel` 负责屏幕状态、草稿、随机候选、JSON Buffer；共用 Compose `remember` 提供的实例。
- `AchievementRepository` 监听 StateFlow 改变并委托 `AchievementPersistence`，利用 Okio 将 JSON 写入平台目录，实现“编辑即持久化”。
- UI 采用 Material3 + Compose Multiplatform。列表使用 `LazyVerticalGrid` 模拟瀑布流；富文本通过轻量 Markdown 解析。

## 数据协议
```kotlin
@Serializable
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val narrative: String,        // Markdown
    val status: AchievementStatus,
    val cover: AchievementCover,  // Preset/Custom(Base64)
    val createdAt: Instant,
    val completedAt: Instant?,
    val location: String?
)
```

序列化使用 `kotlinx.serialization`，`My` 页面直接展示 JSON，可粘贴导入或复制导出。

## 导航状态
```kotlin
sealed interface Screen {
    data class AllAchievements(val tab: AchievementStatus) : Screen
    data class Detail(val id: String) : Screen
    data class Edit(val id: String?) : Screen
    data class Random(val anchorId: String? = null) : Screen
    object Profile : Screen
}
```

## UI 特性
- **封面选择**：`PresetCover` 定义 6 种主题渐变；自定义 Base64 时出现提示条；Android 侧通过 `AndroidCoverImporter` 调起系统图库（ContentProvider）并转为 Base64。
- **富文本展示**：支持 `##/###` 标题、`-` 列表、`>` 引用、普通段落。
- **随机抽卡**：`AchievementRepository.pickRandomCandidate()` 使用 `Random` 洗牌，不重复约束交给用户操作。
- **导入导出**：导入时若 JSON 为空或结构错误会返回错误信息并提示到 UI。

