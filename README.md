# PRODFinal

Мобильная карточная игра на Android в стиле Triple Triad — карты с российскими tech-брендами. Два режима: PvP через сервер и бот-матч. Построена на Kotlin + Jetpack Compose.

## Требования

- **Android Studio** Ladybug или новее (AGP 9.0.1)
- **JDK 17** (`sourceCompatibility = JavaVersion.VERSION_17`)
- **minSdk 26** (Android 8.0), targetSdk 36
- **SDK компоненты**: Android SDK Platform 36, Build Tools последней версии

## Запуск локально

```bash
git clone <repo-url>
cd PRODFinal

# Сборка debug APK
./gradlew assembleDebug

# Установка на подключённое устройство/эмулятор
adb install app/build/outputs/apk/debug/app-debug.apk
```

На Windows: `gradlew.bat` вместо `./gradlew`.

### local.properties

Файл генерируется Android Studio автоматически (`sdk.dir=...`). Ручных ключей API не требуется — все эндпоинты зашиты в `ApiConstants.kt`, токены управляются через `AuthSessionDataStore`.

`INTERNAL_TOKEN` для admin-эндпоинтов задаётся через `BuildConfig` в `app/build.gradle.kts`:

```kotlin
buildConfigField("String", "INTERNAL_TOKEN", "\"<value>\"")
```

## Архитектура

Clean Architecture + MVVM. Зависимости направлены строго внутрь:

```
feature/ (Screen + ViewModel)
    ↓
domain/ (UseCase → Repository interface → Model)
    ↓
data/ (RepositoryImpl → API / Mock / Room)
```

- **feature/** — Compose-экраны и HiltViewModel. Состояние через `StateFlow<UiState<T>>`.
- **domain/** — чистый Kotlin, без Android-зависимостей. Интерфейсы репозиториев и use cases.
- **data/** — реализации репозиториев, Retrofit API, Room DAO, mock-источники.
- **core/** — сеть (Retrofit, OkHttp, интерцепторы), preferences, общие компоненты UI.
- **debug/** — DebugLogger, MockInterceptor, AdminPanel (только в debug-сборке).

### Бекенд

Три микросервиса на одном хосте (`example.com`):

| Порт | Назначение |
|------|-----------|
| 8080 | PvP матчмейкинг, ходы, профиль |
| 8082 | Авторизация, колоды, карты игрока |
| 8083 | Каталог карт (read-only для клиента) |

### PvP-матч — схема работы

```
findMatch → (poll getActiveMatches if queued) → poll getMatch until FINISHED
                                                         ↓
                                            5 ошибок подряд → bot fallback
```

## Тесты

```bash
# Unit-тесты (JVM, без устройства)
./gradlew test

# Один класс
./gradlew test --tests "com.prod.prodfinal.data.repository.ProfileRepositoryTest"

# Instrumented-тесты (требуется эмулятор или устройство)
./gradlew connectedAndroidTest

# Один класс (instrumented)
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.prod.prodfinal.feature.profile.ProfileScreenTest
```

Unit-тесты: JUnit 4 + MockK + Turbine. Instrumented: Compose UI Test + Espresso.

## Конфигурация окружения

| Build type | R8/minify | HTTP body logging | `INTERNAL_TOKEN` |
|------------|-----------|-------------------|-----------------|
| `debug`    | нет       | да                | задаётся в build.gradle |
| `release`  | да        | нет               | задаётся в build.gradle |

Cleartext HTTP разрешён только для хоста `example.com` (`network_security_config.xml`).

Архитектурные решения зафиксированы в [`docs/decisions/`](docs/decisions/).
