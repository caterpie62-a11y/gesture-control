# Gesture Control

Android-приложение для управления устройством через плавающую кнопку, круговое меню и кастомизируемые жесты.

## Особенности

- 🟥 Плавающая кнопка с drag & drop и магнитным прилипанием к краям
- 🎯 Круговое меню из 6 кнопок с spring-анимацией
- 👆 Настраиваемые жесты (свайпы)
- 📱 Автоматическое переключение профилей (YouTube, Lampa, Система)
- 🔧 MediaSession, Accessibility Service, UI Click
- 📝 Макросы с настраиваемыми задержками
- 🌐 Двуязычный интерфейс (RU/EN)
- 🔒 Датчик приближения — блокировка жестов в кармане
- 📋 Черный список приложений

## Требования

- Android API 26+ (Android 8.0 Oreo)
- Root-права **не требуются**

## Стек

- Kotlin 100%
- Jetpack Compose + Material 3
- Hilt (DI)
- Coroutines + Flow
- Room (БД)
- DataStore (настройки)
- Foreground Service (overlay)
- Accessibility Service

## Архитектура

```
Presentation (Compose)  →  Domain (UseCases)  →  Data (Room, DataStore)  →  Platform (Services)
```

## Этапы разработки

1. Каркас и настройки (Gradle, Hilt, Room, DataStore, CI/CD)
2. Плавающая кнопка (OverlayService, WindowManager)
3. Круговое меню (RadialMenu)
4. Система действий (ActionRegistry, ActionPicker, MacroExecutor)
5. Жесты (GestureDetector, слепые жесты)
6. Профили (Room, UsageStatsMonitor, автоматическое переключение)
7. Системные интеграции (ProximitySensor, Blacklist, Haptic)
8. UI приложения (главный экран, настройки)
9. Тестирование и полировка

## CI/CD

GitHub Actions:
- `build.yml` — линтинг, тесты, сборка Debug и Release APK

## Лицензия

PRO — все функции доступны сразу.
