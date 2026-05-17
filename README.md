# DeepSeek Chat Android App

这是一个使用 DeepSeek API 的 Android 聊天应用，支持自定义系统提示词。

## ✨ 重要改进
- 首次启动自动显示设置界面
- API Key 和系统提示词自动保存
- 完整的中文界面
- 无需先进入应用即可配置

## 🎯 功能特点

- 🤖 与 DeepSeek AI 对话
- ⚙️ 自定义系统提示词
- 💬 对话历史记录
- 📱 简洁美观的用户界面
- 🌙 支持 Material Design
- 💾 设置自动保存到本地

## 🛠️ 技术栈

- **语言**: Kotlin
- **架构**: MVVM
- **网络请求**: Retrofit 2 + OkHttp 3
- **UI组件**: Material Components
- **视图绑定**: View Binding
- **本地存储**: SharedPreferences

## 📦 如何构建 APK

### 方法一：使用 Android Studio（推荐）

1. **下载并安装 Android Studio**
   - 访问 https://developer.android.com/studio 下载
   - 安装并启动 Android Studio

2. **打开项目**
   - 启动 Android Studio
   - 选择 "Open an Existing Project"
   - 选择 `/workspace` 文件夹
   - 等待 Gradle 同步完成（首次可能需要 5-10 分钟）

3. **构建 APK**
   - 菜单栏选择：`Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`
   - 等待构建完成
   - 构建完成后会弹出通知，点击 "locate" 即可找到 APK 文件
   - APK 文件位置：`app/build/outputs/apk/debug/app-debug.apk`

4. **安装到手机**
   - 将 APK 文件复制到 Android 手机
   - 在手机上打开 APK 文件
   - 允许安装未知来源应用
   - 完成安装！

### 方法二：使用命令行（需要 Android SDK）

如果你已安装 Android SDK 和命令行工具：

```bash
cd /workspace
./gradlew assembleDebug
```

APK 将生成在 `app/build/outputs/apk/debug/app-debug.apk`

## 📱 如何使用

### 1. 获取 DeepSeek API Key

1. 访问 [DeepSeek 官网](https://platform.deepseek.com/)
2. 注册/登录账号
3. 在控制台获取 API Key

### 2. 首次使用

1. 安装并打开应用
2. 应用会自动弹出设置界面（必须设置 API Key 才能使用）
3. 输入你的 DeepSeek API Key
4. （可选）自定义系统提示词
5. 点击「保存」
6. 开始聊天！

### 3. 后续使用

- 设置会自动保存，下次打开无需重新输入
- 点击右上角设置图标可以随时修改配置

## 💡 自定义提示词示例

系统提示词可以让 AI 扮演特定角色：

- "你是一个专业的代码审查员，请详细分析代码问题并提供改进建议。"
- "你是一个耐心的老师，用简单易懂的方式解释概念，适合初学者理解。"
- "你是一个中文写作专家，帮我润色文章，让它更流畅、优美。"
- "你是一个专业的翻译，将英文翻译成地道的中文，保持原意和风格。"
- "你是一个程序员助手，帮我解决编程问题，提供示例代码。"

## 📂 项目结构

```
/workspace/
├── app/
│   ├── src/main/
│   │   ├── java/com/deepseek/chat/
│   │   │   ├── api/
│   │   │   │   ├── ApiClient.kt              # API 客户端
│   │   │   │   ├── ApiService.kt             # API 接口定义
│   │   │   │   └── model/
│   │   │   │       ├── ChatRequest.kt        # 请求模型
│   │   │   │       └── ChatResponse.kt       # 响应模型
│   │   │   ├── ChatAdapter.kt                # 消息列表适配器
│   │   │   ├── ChatMessage.kt                # 消息数据类
│   │   │   └── MainActivity.kt               # 主界面和 ViewModel
│   │   ├── res/
│   │   │   ├── layout/                       # 布局文件
│   │   │   ├── drawable/                     # 可绘制资源
│   │   │   ├── values/                       # 字符串、颜色等
│   │   │   └── menu/                         # 菜单
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/wrapper/
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
└── gradlew.bat
```

## ⚠️ 注意事项

- 请妥善保管你的 API Key，不要将其提交到公共仓库
- 注意 API 调用费用，查看 DeepSeek 的定价页面
- 确保设备有网络连接
- 首次打开应用必须输入 API Key
- 最低支持 Android 7.0 (API 24)

## 🔧 故障排除

### Gradle 同步失败
- 检查网络连接
- 在 Android Studio 中：`File` → `Invalidate Caches / Restart`
- 删除 `.gradle` 文件夹后重新同步

### 构建失败
- 确保已安装 Android SDK
- 检查 `local.properties` 文件中的 SDK 路径是否正确
- 更新 Android Studio 和 Gradle 插件

### 无法安装 APK
- 允许安装未知来源应用
- 检查 Android 版本是否符合要求（7.0+）
- 卸载旧版本后重新安装

## 📄 许可证

MIT License
