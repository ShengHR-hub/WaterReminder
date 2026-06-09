# 💧 饮水提醒助手 (Water Reminder)

基于 Kotlin + Jetpack Compose 开发的 Android 饮水提醒应用。

## 功能

- 💧 **饮水追踪** — 可视化进度环，快速记录 150/250/350/500ml 饮水量
- 🌤️ **天气感知** — 接入高德天气 API，根据温度/湿度智能调整饮水目标
- 🤖 **AI 推荐** — 接入 MiMo 大模型，根据天气推荐饮品
- 📋 **历史记录** — 按日/周查看饮水记录，支持详情回顾
- 🔔 **定时提醒** — 可自定义间隔和时段的喝水提醒
- 👤 **个人中心** — 头像/昵称自定义，10 套主题颜色自由切换
- 🌍 **城市搜索** — 支持搜索全国城市，查看实时天气

## 技术栈

- **语言**: Kotlin + Java
- **UI**: Jetpack Compose + Material 3
- **架构**: MVVM + Repository 模式
- **存储**: DataStore (Preferences) + Room
- **网络**: Retrofit + OkHttp + Gson
- **API**: 高德地图天气 API / MiMo 大模型 API

## 构建

```bash
./gradlew assembleDebug
```

APK 输出路径: `app/build/outputs/apk/debug/app-debug.apk`
