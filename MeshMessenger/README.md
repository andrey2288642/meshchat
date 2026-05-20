# MeshMessenger - Гибридный Mesh-Мессенджер для Android

## 📱 Описание

MeshMessenger — это полноценный Android-мессенджер с гибридной сетевой моделью, обеспечивающий безопасную связь как через интернет, так и в режиме mesh-сети (Wi-Fi Direct / Bluetooth) при отсутствии подключения к серверу.

### Ключевые особенности

- **Гибридная сеть**: Автоматическое переключение между серверным режимом (Firebase) и mesh-сетью
- **Сквозное шифрование**: Signal Protocol с двойным храповиком (Double Ratchet)
- **Обмен файлами**: Передача фото/видео через mesh с прогресс-баром и возобновлением
- **Material Design 3**: Современный UI с тёмной темой и анимациями
- **Clean Architecture**: MVVM, Use Cases, Repository pattern, Hilt DI
- **Офлайн-персистентность**: Room + SQLCipher для локального хранения

---

## 🏗 Архитектура проекта

```
app/                    # Главный модуль приложения
├── MainActivity.kt
└── App.kt             # Application класс с Hilt

core/                   # Базовые компоненты
├── common/            # Утилиты, константы, расширения
├── crypto/            # Шифрование (Signal Protocol wrapper)
└── datastore/         # DataStore для настроек

domain/                 # Бизнес-логика
├── model/             # Domain-модели
├── repository/        # Интерфейсы репозиториев
└── usecase/           # Use Cases

data/                   # Слой данных
├── local/             # Room DAO, DataStore
├── remote/            # Firebase API
├── mesh/              # Wi-Fi Direct / Nearby Connections
├── repository/        # Реализации репозиториев
└── mapper/            # Мапперы между слоями

feature/                # Функциональные модули
├── auth/              # Регистрация, вход, профиль
├── chat/              # Чаты, сообщения, файлы
└── mesh/              # UI управления mesh-сетью
```

---

## 🔧 Технологический стек

### Клиент (Android)

| Компонент | Технология | Обоснование |
|-----------|------------|-------------|
| Язык | Kotlin 1.9+ | Современный, корутины, null-safety |
| Мин. API | 26 (Android 8.0) | Баланс покрытия и современных API |
| DI | Hilt 2.48 | Официальный, меньше бойлерплейта |
| Асинхронность | Coroutines + Flow | Стандарт де-факто для Android |
| Локальная БД | Room 2.6 + SQLCipher | Шифрование на уровне БД |
| Серверная синхронизация | Firebase Firestore | Realtime, офлайн-кэш, масштабируемость |
| Auth | Firebase Authentication | Безопасно, email/password, верификация |
| Mesh-сеть | Google Nearby Connections API 2.0 | Абстракция над Wi-Fi Direct/BT, проще в поддержке |
| Шифрование | libsignal-android | Проверенный Signal Protocol |
| UI | Jetpack Compose + Material 3 | Декларативный UI, современная дизайн-система |
| Навигация | Navigation Compose | Type-safe навигация |
| Уведомления | FCM + WorkManager | Фоновая доставка |

### Почему Nearby Connections вместо чистого Wi-Fi Direct?

**Преимущества:**
- Единый API для Wi-Fi Direct, Bluetooth Classic и BLE
- Автоматический выбор оптимального транспорта
- Встроенное обнаружение устройств без ручной настройки
- Поддержка payload-передачи файлов с прогрессом
- Актуальная поддержка от Google

**Недостатки:**
- Требует Google Play Services (не работает на Huawei без GMS)
- Меньше контроля над низкоуровневыми параметрами

**Решение:** Для production-приложения выбираем Nearby Connections из-за надёжности и поддержки. В документации добавлена инструкция для альтернативной сборки с чистым Wi-Fi Direct.

### Серверная часть

| Компонент | Технология |
|-----------|------------|
| Backend | Node.js 20 + Express |
| WebSocket | Socket.IO |
| БД | PostgreSQL 15 |
| Кэш | Redis 7 |
| Файлы | Firebase Storage |

---

## 📦 Структура зависимостей

### Основные (versions.gradle)

```kotlin
// Core
kotlin = "1.9.20"
coroutines = "1.7.3"

// AndroidX
core-ktx = "1.12.0"
lifecycle = "2.6.2"
room = "2.6.1"
navigation = "2.7.5"
work = "2.9.0"

// Compose
compose-bom = "2023.10.01"
material3 = "1.1.2"

// DI
hilt = "2.48.1"
hilt-navigation = "1.1.0"

// Firebase
firebase-bom = "32.7.0"

// Crypto
sqlcipher = "4.5.4"
libsignal = "0.46.0"

// Mesh
nearby = "1.1.0"

// Testing
junit = "4.13.2"
mockk = "1.13.8"
turbine = "1.0.0"
```

---

## 🚀 Быстрый старт

### Предварительные требования

1. Android Studio Hedgehog (2023.1.1) или новее
2. JDK 17
3. Firebase-проект с включёнными:
   - Authentication (Email/Password)
   - Firestore Database
   - Cloud Messaging
   - Storage
4. Node.js 20+ (для локального сервера)

### Настройка Firebase

1. Создайте проект в [Firebase Console](https://console.firebase.google.com/)
2. Добавьте Android-приложение с package name `com.meshmessenger`
3. Скачайте `google-services.json` в `app/`
4. Включите Authentication → Email/Password
5. Создайте Firestore базу в production mode
6. Скачайте `GoogleService-Info.plist` для iOS (если нужно)

### Сборка проекта

```bash
# Клонирование
git clone https://github.com/yourusername/mesh-messenger.git
cd mesh-messenger

# Сборка debug-версии
./gradlew assembleDebug

# Запуск тестов
./gradlew test
./gradlew connectedAndroidTest

# Сборка release
./gradlew assembleRelease
```

### Настройка локального сервера (опционально)

```bash
cd server
npm install
cp .env.example .env
# Отредактируйте .env с вашими ключами
npm run dev
```

---

## 🔐 Шифрование

### Signal Protocol реализация

Все сообщения шифруются по протоколу Signal с Double Ratchet:

1. **Генерация ключей**: При регистрации генерируется identity key pair, signed pre-key, one-time pre-keys
2. **Обмен ключами**: Через сервер передаются только публичные ключи
3. **Сессионные ключи**: Выводятся из X3DH handshake, обновляются по Double Ratchet
4. **Файлы**: Шифруются AES-256-GCM, ключ шифрования передаётся через Signal session

### Хранение ключей

- Закрытые ключи хранятся в EncryptedSharedPreferences (Android Keystore)
- Сессионные данные в Room с SQLCipher
- Мастер-пароль не хранится, используется BiometricPrompt для разблокировки

---

## 📡 Mesh-сеть

### Протокол маршрутизации

Используется упрощённый протокол flooding с TTL:

1. **Обнаружение**: Nearby Connections advertising/discovery
2. **Handshake**: Обмен public keys через зашифрованный канал
3. **Маршрутизация**: 
   - Прямая доставка если адресат в радиусе
   - Многопрыжковая через промежуточные узлы (TTL=3)
4. **Синхронизация**: При появлении интернета mesh-сообщения отправляются на сервер

### Ограничения

| Тип | Макс. размер | Примечание |
|-----|--------------|------------|
| Текст | 1 MB | Достаточно для сообщений |
| Фото | 10 MB | Сжимается до 2MP перед отправкой |
| Видео | Не поддерживается напрямую | Отправляется ссылка при наличии интернета |

---

## 🧪 Тестирование

### Покрытие тестами

- **Unit-тесты**: Use Cases, ViewModel, мапперы, криптография (>80%)
- **Instrumented-тесты**: Room DAO, DataStore, mesh-соединения
- **UI-тесты**: Критические user flows (Compose Testing)

### Запуск тестов

```bash
# Unit tests
./gradlew testDebugUnitTest

# Instrumented tests (требуется эмулятор/девайс)
./gradlew connectedDebugAndroidTest

# Coverage report
./gradlew koverHtmlReport
```

---

## 📄 Лицензия

MIT License — см. [LICENSE](LICENSE)

---

## 👥 Команда

Ведущий разработчик: Your Name
Контакты: your.email@example.com

---

## 🙏 Благодарности

- Signal Protocol от Open Whisper Systems
- Google Nearby Connections
- Firebase команда
- Android Jetpack команда
