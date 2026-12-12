# Проверка

Версия: 0.1.1. Дата: 11.12.2026.
Среда: Windows, JDK 21.0.7, Gradle 8.13, AGP 8.13.2, Kotlin 2.2.21, SDK 36. Эмулятор: Android 15/API 35 x86_64, 1080×2400, 440 dpi.

Сборка выполнена в отдельной чистой папке с исходниками:

```powershell
.\gradlew.bat --no-daemon --console=plain testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug
```

UI-тесты запущены на отдельном эмуляторе после установки APK приложения и `app-debug-androidTest.apk`:

```sh
adb -s emulator-5564 shell am instrument -w -e class com.ryadom.app.MeetingFlowTest com.ryadom.app.test/androidx.test.runner.AndroidJUnitRunner
```

| Проверка | Результат |
|---|---|
| Сборка из чистой копии | BUILD SUCCESSFUL |
| CountdownTest | 12 тестов, 0 ошибок |
| MazeTest | 5 тестов, 0 ошибок |
| MeetingFlowTest | 2 теста, 0 ошибок |
| lintDebug | 0 ошибок, 7 предупреждений |

Предупреждения: доступны новые версии инструментов и библиотек; рекомендация legacy fullBackupContent; два предложения использовать KTX для SharedPreferences.edit.

Дополнительно проверены запуск APK, восстановление встречи после полной остановки процесса и ошибка пустого имени. Ошибочный ввод не изменил сохранённую встречу.

Скриншоты: [основной экран](screenshots/main.png), [ошибка ввода](screenshots/error.png). Имена вымышленные. Проверки на физическом телефоне и остальных версиях Android не выполнялись.
