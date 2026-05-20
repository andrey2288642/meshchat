# MeshMessenger - Quick Start Guide

## ⚡ Быстрый старт для запуска в эмуляторе

### Проблема, которую вы обнаружили
Проект требует **Firebase конфигурацию** для сборки. Без файла `google-services.json` проект не скомпилируется.

### Решение 1: Создать Firebase проект (рекомендуется)

1. Перейдите на https://console.firebase.google.com/
2. Создайте новый проект
3. Добавьте Android-приложение с package name: `com.meshmessenger`
4. Скачайте `google-services.json`
5. Поместите файл в: `MeshMessenger/app/google-services.json`

### Решение 2: Запуск без Firebase (для тестирования UI)

Для быстрого тестирования без Firebase создайте минимальный файл конфигурации:

```bash
cd MeshMessenger/app
cat > google-services.json << 'EOF'
{
  "project_info": {
    "project_number": "123456789",
    "project_id": "meshmessenger-test",
    "storage_bucket": "meshmessenger-test.appspot.com"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:123456789:android:abc123",
        "android_client_info": {
          "package_name": "com.meshmessenger"
        }
      },
      "oauth_client": [],
      "api_key": [{"current_key": "fake_api_key"}],
      "services": {
        "appinvite_service": {"other_platform_oauth_client": []}
      }
    },
    {
      "client_info": {
        "mobilesdk_app_id": "1:123456789:android:def456",
        "android_client_info": {
          "package_name": "com.meshmessenger.debug"
        }
      },
      "oauth_client": [],
      "api_key": [{"current_key": "fake_api_key"}],
      "services": {
        "appinvite_service": {"other_platform_oauth_client": []}
      }
    }
  ],
  "configuration_version": "1"
}
EOF
```

### Сборка проекта

```bash
cd MeshMessenger

# Для Linux/Mac
./gradlew assembleDebug

# Для Windows
gradlew.bat assembleDebug
```

### Установка на эмулятор

1. Запустите Android Emulator (API 26+)
2. Установите APK:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

Или просто откройте проект в Android Studio и нажмите Run (Shift+F10).

---

## 🔧 Необходимые конфигурации

### 1. Gradle Wrapper
Файл: `gradle/wrapper/gradle-wrapper.properties`
```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.4-bin.zip
```

### 2. Java Version
Требуется JDK 17. Проверьте:
```bash
java -version
```

### 3. Android SDK
- Compile SDK: 34
- Min SDK: 26 (Android 8.0)
- Target SDK: 34

### 4. Переменные окружения
Убедитесь, что установлены:
```bash
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools
```

---

## 📱 Тестирование mesh-сети

Для тестирования P2P связи нужны **два физических устройства** или **два эмулятора**:

### Настройка эмуляторов для тестирования Nearby Connections:

1. Создайте два эмулятора с образом Google Play
2. Включите Wi-Fi в настройках эмулятора
3. Запустите приложение на обоих устройствах
4. Зарегистрируйте разные аккаунты
5. Попробуйте найти устройства друг друга

⚠️ **Важно**: Nearby Connections лучше работает на физических устройствах с реальным Wi-Fi/Bluetooth.

---

## 🐛 Возможные проблемы и решения

### Ошибка: "Google services not found"
**Решение**: Создайте файл `app/google-services.json` (см. выше)

### Ошибка: "SDK location not found"
**Решение**: Создайте `local.properties`:
```properties
sdk.dir=/path/to/your/Android/sdk
```

### Ошибка: "Java version mismatch"
**Решение**: Установите JDK 17 и настройте `JAVA_HOME`

### Ошибка компиляции libsignal
**Решение**: Библиотека Signal Protocol требует native компоненты. Если возникают проблемы, временно закомментируйте зависимость в `core/crypto/build.gradle`.

---

## 📚 Полная документация

См. файл `README.md` для подробной информации об архитектуре, шифровании и развёртывании.
