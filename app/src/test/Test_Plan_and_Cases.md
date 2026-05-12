# 淘宝618淘金币自动化助手 - 测试文档

## A. 测试计划 (Test Plan)

### A.1 测试范围

本测试计划覆盖淘宝618淘金币自动化助手项目的所有功能模块，按优先级划分：

#### P0 核心功能（必须测试通过）
- **CoinAccessibilityService** - 无障碍服务监听淘宝界面
- **TaskExecutor** - 任务执行器协调各模块
- **ImageRecognizer** - ML Kit OCR 文字识别
- **AntiDetectionManager** - 反检测机制

#### P1 数据层（重要）
- **TaskDao** / **LogDao** - 数据库操作
- **TaskRepositoryImpl** / **LogRepositoryImpl** - 数据仓库实现

#### P2 UI层（辅助）
- **MainViewModel** - ViewModel 逻辑
- **TaskAdapter** - 列表适配器

### A.2 测试策略

| 测试类型 | 工具/框架 | 覆盖目标 |
|---------|----------|---------|
| 单元测试 | JUnit 4 + Mockito | 所有业务逻辑类 |
| 集成测试 | Room + Hilt | 数据库操作、依赖注入 |
| UI 测试 | Espresso + MockWebServer | UI 交互、网络请求 |
| 手动测试 | 真机测试 | 无障碍服务、反检测效果 |

### A.3 测试环境要求

#### 开发环境
- **Android Studio** Hedgehog | 2023.1.1+
- **JDK** 17+
- **Gradle** 8.2+

#### 测试设备
- **Android 模拟器**: API 26+ (Android 8.0+)
- **真机**: Android 8.0+ 已 Root（用于无障碍服务测试）
- **淘宝 App**: 最新版

#### 依赖库版本
```gradle
// 测试依赖
testImplementation "junit:junit:4.13.2"
androidTestImplementation "androidx.test.ext:junit:1.1.5"
androidTestImplementation "androidx.test.espresso:espresso-core:3.5.1"
testImplementation "org.mockito:mockito-core:5.8.0"
testImplementation "org.mockito:mockito-inline:5.2.0"
androidTestImplementation "com.google.dagger:hilt-android-testing:2.50"
kaptAndroidTest "com.google.dagger:hilt-android-compiler:2.50"
```

---

## B. 测试用例列表 (Test Cases)

### B.1 P0 核心功能测试用例

#### B.1.1 CoinAccessibilityService 测试

| 用例ID | 测试目标 | 前置条件 | 测试步骤 | 预期结果 |
|-------|---------|---------|---------|---------|
| TC-ACC-001 | 服务连接 | 无障碍服务已安装 | 启动服务 | onServiceConnected() 被调用，instance 不为 null |
| TC-ACC-002 | 窗口变化监听 | 服务已连接 | 打开淘宝 App | TYPE_WINDOW_STATE_CHANGED 事件被处理 |
| TC-ACC-003 | 内容变化监听 | 服务已连接 | 在淘宝页面滑动 | TYPE_WINDOW_CONTENT_CHANGED 事件被处理 |
| TC-ACC-004 | 查找节点(文本) | 服务已连接，有界面 | 调用 findNodesByText("领金币") | 返回匹配的节点列表 |
| TC-ACC-005 | 查找节点(ViewId) | 服务已连接，有界面 | 调用 findNodesByViewId("xxx") | 返回匹配的节点列表 |
| TC-ACC-006 | 模拟点击 | 服务已连接，有可点击节点 | 调用 performClick(node) | 返回 true，节点被点击 |
| TC-ACC-007 | 递归父节点点击 | 服务已连接，节点不可点击 | 调用 performClick(不可点击节点) | 找到可点击父节点并点击 |
| TC-ACC-008 | 全局返回 | 服务已连接 | 调用 performBack() | 返回 true，执行返回操作 |
| TC-ACC-009 | 服务销毁 | 服务已连接 | 调用 onDestroy() | instance 被置为 null |

#### B.1.2 TaskExecutor 测试

| 用例ID | 测试目标 | 前置条件 | 测试步骤 | 预期结果 |
|-------|---------|---------|---------|---------|
| TC-TE-001 | 执行浏览任务 | 服务已连接 | 调用 executeTask("browse", params) | 返回 true，执行滑动操作 |
| TC-TE-002 | 执行点击任务(文本) | 服务已连接 | 调用 executeTask("click", {text:"领金币"}) | 返回点击结果 |
| TC-TE-003 | 执行点击任务(ViewId) | 服务已连接 | 调用 executeTask("click", {viewId:"xxx"}) | 返回点击结果 |
| TC-TE-004 | 执行搜索任务 | 服务已连接 | 调用 executeTask("search", {keyword:"xxx"}) | 返回 false（未实现） |
| TC-TE-005 | 未知任务类型 | 服务已连接 | 调用 executeTask("unknown", params) | 返回 false，记录警告日志 |
| TC-TE-006 | 任务执行异常 | 服务已连接 | 模拟异常 | 捕获异常，返回 false |
| TC-TE-007 | 检查任务完成 | 服务已连接 | 调用 checkTaskCompletion(["领金币"]) | 根据识别结果返回 true/false |

#### B.1.3 ImageRecognizer 测试

| 用例ID | 测试目标 | 前置条件 | 测试步骤 | 预期结果 |
|-------|---------|---------|---------|---------|
| TC-IR-001 | 识别图片文字 | Context + Bitmap | 调用 recognizeText(context, bitmap) | 返回识别到的文字列表 |
| TC-IR-002 | 从URI识别 | Context + Uri | 调用 recognizeTextFromUri(context, uri) | 返回识别到的文字列表 |
| TC-IR-003 | 无效图片 | Context + 无效Uri | 调用 recognizeTextFromUri | 返回空列表或抛异常 |
| TC-IR-004 | 查找任务关键词 | 有识别结果 | 调用 findTaskKeywords(texts) | 返回匹配的关键词列表 |
| TC-IR-005 | 检测任务入口 | 有识别结果 | 调用 hasTaskEntry(texts) | 有关键词返回 true |
| TC-IR-006 | 释放资源 | 识别器已初始化 | 调用 release() | 识别器资源被释放 |

#### B.1.4 AntiDetectionManager 测试

| 用例ID | 测试目标 | 前置条件 | 测试步骤 | 预期结果 |
|-------|---------|---------|---------|---------|
| TC-AD-001 | 生成随机延迟 | 无 | 调用 randomDelay(500, 2000) | 返回 500-2000 之间的随机值 |
| TC-AD-002 | 线程休眠随机时间 | 无 | 调用 sleepRandom(1000, 3000) | 线程休眠 1000-3000ms |
| TC-AD-003 | 随机化点击位置 | 有 Rect | 调用 randomizeClickPosition(rect) | 返回矩形内的随机坐标 |
| TC-AD-004 | 生成手势轨迹 | 有起终点 | 调用 generateHumanGesture(...) | 返回贝塞尔曲线轨迹点 |
| TC-AD-005 | 随机滑动持续时间 | 无 | 调用 randomGestureDuration() | 返回 300-800ms 之间的值 |
| TC-AD-006 | 模拟阅读 | 无 | 调用 simulateReading() | 线程休眠 1000-5000ms |
| TC-AD-007 | 模拟误操作 | 无 | 调用 simulateMisoperation() | 10% 概率返回 true |
| TC-AD-008 | 添加坐标抖动 | 有坐标 | 调用 addJitter(coordinate, 5) | 返回 ±5 范围内的随机值 |

### B.2 P1 数据层测试用例

#### B.2.1 TaskDao 测试

| 用例ID | 测试目标 | 前置条件 | 测试步骤 | 预期结果 |
|-------|---------|---------|---------|---------|
| TC-TD-001 | 插入任务 | 数据库已创建 | 调用 insert(task) | 返回插入的 taskId |
| TC-TD-002 | 插入多个任务 | 数据库已创建 | 调用 insertAll(tasks) | 返回插入的 taskId 列表 |
| TC-TD-003 | 更新任务 | 任务已存在 | 调用 update(task) | 数据库记录被更新 |
| TC-TD-004 | 删除任务 | 任务已存在 | 调用 delete(task) | 数据库记录被删除 |
| TC-TD-005 | 根据ID删除 | 任务已存在 | 调用 deleteById(taskId) | 指定记录被删除 |
| TC-TD-006 | 获取所有任务 | 有任务数据 | 调用 getAllTasks() | 返回所有任务 Flow |
| TC-TD-007 | 根据ID获取 | 任务已存在 | 调用 getTaskById(taskId) | 返回指定任务 |
| TC-TD-008 | 获取启用任务 | 有启用任务 | 调用 getEnabledTasks() | 返回 isEnabled=1 的任务 |
| TC-TD-009 | 更新任务状态 | 任务已存在 | 调用 updateStatus(id, status, time) | 状态被更新 |
| TC-TD-010 | 增加执行次数 | 任务已存在 | 调用 incrementExecuteCount(id) | executeCount + 1 |

#### B.2.2 LogDao 测试

| 用例ID | 测试目标 | 前置条件 | 测试步骤 | 预期结果 |
|-------|---------|---------|---------|---------|
| TC-LD-001 | 插入日志 | 数据库已创建 | 调用 insert(log) | 返回插入的 logId |
| TC-LD-002 | 插入多条日志 | 数据库已创建 | 调用 insertAll(logs) | 返回插入的 logId 列表 |
| TC-LD-003 | 删除日志 | 日志已存在 | 调用 delete(log) | 数据库记录被删除 |
| TC-LD-004 | 根据ID删除 | 日志已存在 | 调用 deleteById(logId) | 指定记录被删除 |
| TC-LD-005 | 清除所有日志 | 有日志数据 | 调用 clearAll() | 所有记录被删除 |
| TC-LD-006 | 获取所有日志 | 有日志数据 | 调用 getAllLogs() | 返回所有日志 Flow |
| TC-LD-007 | 获取最近日志 | 有日志数据 | 调用 getRecentLogs(100) | 返回最近 100 条日志 |

### B.3 P2 UI层测试用例

#### B.3.1 MainViewModel 测试

| 用例ID | 测试目标 | 前置条件 | 测试步骤 | 预期结果 |
|-------|---------|---------|---------|---------|
| TC-MV-001 | 加载任务列表 | Repository 有数据 | 调用 loadTasks() | _tasks 被更新 |
| TC-MV-002 | 执行任务 | 任务存在且可执行 | 调用 executeTask(taskId) | 状态变为 RUNNING -> COMPLETED |
| TC-MV-003 | 执行失败任务 | 任务执行异常 | 调用 executeTask(taskId) | 状态变为 FAILED |
| TC-MV-004 | 启动所有任务 | 有启用任务 | 调用 startAllTasks() | 所有任务被执行 |
| TC-MV-005 | 切换任务状态 | 任务存在 | 调用 toggleTask(id, true) | 任务 isEnabled 被更新 |

#### B.3.2 TaskAdapter 测试

| 用例ID | 测试目标 | 前置条件 | 测试步骤 | 预期结果 |
|-------|---------|---------|---------|---------|
| TC-TA-001 | 绑定任务数据 | 有 Task 对象 | 调用 bind(task) | UI 显示正确 |
| TC-TA-002 | 点击任务项 | 有 Task 对象 | 点击 item | onTaskClick 被调用 |
| TC-TA-003 | 切换启用状态 | 有 Task 对象 | 切换 switch | onTaskToggle 被调用 |
| TC-TA-004 | DiffUtil 正确工作 | 有新旧任务列表 | 提交新列表 | 只有变化的 item 被更新 |

---

## 代码质量问题报告

### 发现的 Bug/问题

#### 问题1: TaskRepositoryImpl 中 Flow 收集方式错误
**位置**: `TaskRepositoryImpl.kt:21-23, 42-44, 54-56`
**问题**: 在 `getAllTasks()`, `getEnabledTasks()`, `getTasksByStatus()` 中，`collect` 内部的 `return@collect` 不会从函数返回，而是只从 lambda 返回。
**建议修复**:
```kotlin
override suspend fun getAllTasks(): List<Task> {
    return try {
        taskDao.getAllTasks().first().map { it.toDomainModel() }
    } catch (e: Exception) {
        Timber.e(e, "获取所有任务失败")
        emptyList()
    }
}
```

#### 问题2: TaskExecutor 中屏幕尺寸硬编码
**位置**: `TaskExecutor.kt:64-65`
**问题**: `screenHeight` 和 `screenWidth` 使用固定值，在不同设备上会出错。
**建议修复**: 从 `WindowManager` 动态获取屏幕尺寸。

#### 问题3: MainViewModel 中递归调用可能导致栈溢出
**位置**: `MainViewModel.kt:81`
**问题**: `startAllTasks()` 中调用 `executeTask(task.id)`，而 `executeTask()` 会启动新的协程，不会等待完成，可能导致并发问题。
**建议修复**: 使用 `launch` 顺序执行或等待完成。

---

## C. 自动化测试代码框架

见后续文件: 
- `AntiDetectionManagerTest.kt`
- `TaskExecutorTest.kt`
- `ImageRecognizerTest.kt`
- `TaskDaoTest.kt`

## D. 手动测试清单

见后续文件: `Manual_Test_Checklist.md`
