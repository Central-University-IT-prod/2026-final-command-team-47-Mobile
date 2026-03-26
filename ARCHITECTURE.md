# ARCHITECTURE.md — PRODFinal (Triple Triad: Русские Бренды)

> Исчерпывающий архитектурный документ проекта.
> Покрытие: все .kt файлы из `app/src/main/java/`.
> Сгенерирован на основе реального кода.

---

## 1. ОБЗОР ПРОЕКТА (Executive Summary)

**Название:** PRODFinal (рабочее название; в пакете — `com.prod.prodfinal`)
**Жанр:** Многопользовательская карточная игра — цифровая реализация Triple Triad
**Платформа:** Android (minSdk 26 / Android 8.0+, targetSdk 36)

### Геймплей
Игрок выбирает колоду из 5 карт (каждая карта — российский технологический бренд: Яндекс, Т-Банк, Сбер, Ozon и другие) и выходит на поле 3×3. Карты по очереди выкладываются на клетки; карта захватывает соседние вражеские карты, если её значение на соответствующей стороне **строго больше** значения соседа на противоположной. Побеждает тот, у кого больше контролируемых карт после заполнения поля. Поддерживаются режимы PvP (онлайн-матчмейкинг) и PvE (бот).

### Технологический стек

| Категория | Технология / версия |
|---|---|
| Язык | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material3 BOM 2024.09.00 |
| DI | Hilt 2.59.2 + KSP 2.3.6 |
| БД | Room 2.8.4 |
| Сеть | Retrofit 2.11.0 + OkHttp 4.12.0 + Kotlin Serialization 1.7.3 |
| Изображения | Coil Compose 2.7.0 |
| Хранение токенов | DataStore Preferences |
| Сборка | AGP 9.0.1, Java 17, minSdk 26, targetSdk 36 |
| Тесты | JUnit 4 + MockK + Turbine + kotlinx-coroutines-test |

### Ключевые зависимости Gradle (app/build.gradle.kts)

```
androidx.compose.bom            2024.09.00
hilt-android                    2.59.2
room-runtime                    2.8.4
retrofit                        2.11.0
okhttp                          4.12.0
kotlinx.serialization.json      1.7.3
coil-compose                    2.7.0
datastore-preferences           (последняя стабильная)
navigation-compose              (последняя стабильная)
```

---

## 2. ВЫСОКОУРОВНЕВАЯ АРХИТЕКТУРА

### Паттерн: Clean Architecture + MVVM

Слои строго разделены. Нижние слои не знают о верхних. `domain/` не содержит ни одного Android-импорта.

```
┌───────────────────────────────────────────────────────────────┐
│                    UI Layer (Presentation)                     │
│  Composable Screens  ←→  @HiltViewModel                       │
│  StateFlow<UiState<T>>  ←  collectAsStateWithLifecycle()       │
│  Navigation: NavHost + NavController (Navigation Compose)      │
├───────────────────────────────────────────────────────────────┤
│                      Domain Layer                              │
│  UseCase (бизнес-логика, чистый Kotlin)                       │
│  Repository interfaces (контракты данных)                     │
│  Domain models: Card, Deck, MatchState, GameBoard, Player …   │
├───────────────────────────────────────────────────────────────┤
│                       Data Layer                               │
│  RepositoryImpl  ←→  DataSource (API / Room / Mock)           │
│  Retrofit + OkHttp (HTTP)                                      │
│  Room (локальная БД)                                           │
│  SharedPreferences / DataStore (лёгкое хранилище)             │
└───────────────────────────────────────────────────────────────┘
```

### Правило зависимостей
```
Screen ──► ViewModel ──► UseCase ──► Repository (interface)
                                          │
                         ┌────────────────┤
                         │                │
                    API/Retrofit      Room / SharedPrefs
                    (RealImpl)        (DataSources)
```

---

## 3. СТРУКТУРА МОДУЛЕЙ И ПАКЕТОВ

Единый модуль `app`. Все исходники в `com.prod.prodfinal`.

```
com.prod.prodfinal
│
├── GameApplication.kt          @HiltAndroidApp — точка входа Hilt
├── MainActivity.kt             @AndroidEntryPoint, enableEdgeToEdge, setContent { GameApp() }
├── GameApp.kt                  Root Composable: тема, Scaffold, NavController, BottomBar
│
├── navigation/
│   ├── Screen.kt               sealed class Screen(route) — 18 маршрутов
│   └── NavGraph.kt             NavHost + все composable()-дестинации
│
├── core/
│   ├── design/theme/
│   │   ├── Color.kt            Палитра: PrimaryYellow, DarkBackground, EnemyRed, Success…
│   │   ├── Theme.kt            PRODFinalTheme (MaterialTheme)
│   │   ├── Type.kt             Типографика Material3
│   │   ├── Shape.kt            Формы Material3
│   │   └── icons/
│   │       ├── CrossedSwords.kt  Кастомная иконка (матч)
│   │       └── DeckCard.kt       Кастомная иконка (колода)
│   │
│   ├── ui/components/          Переиспользуемые Composable-компоненты
│   │   ├── GameCard.kt         Визуализация карты (top/bottom/left/right, градиент по редкости)
│   │   ├── GameBoard.kt        Игровое поле 3×3
│   │   ├── BoardCell.kt        Клетка поля (пустая / с картой / флаш захвата)
│   │   ├── PlayerHand.kt       Рука игрока (выбор + drag-and-drop карты)
│   │   ├── GameTopBar.kt       TopAppBar (WindowInsets.statusBars)
│   │   ├── GameBottomNavigation.kt  BottomNavigation (5 вкладок)
│   │   ├── GameButton.kt       Стилизованная кнопка
│   │   ├── AchievementCard.kt  160×100dp карточка достижения (общая)
│   │   ├── ShimmerBox.kt       Скелетон-загрузчик (shimmer эффект)
│   │   ├── FadingEdgeBox.kt    Затухание нижнего края при прокрутке
│   │   ├── CollectionGrid.kt   Сетка коллекции карт
│   │   ├── DeckSlot.kt         Слот колоды
│   │   ├── DeckRow.kt          Строка карт в колоде
│   │   ├── DeckTab.kt          Таб выбора колоды
│   │   ├── CardView.kt         Альтернативный вид карты
│   │   ├── ScoreBadge.kt       Счёт матча
│   │   ├── RarityBadge.kt      Значок редкости
│   │   ├── LockedOverlay.kt    Оверлей заблокированной карты
│   │   ├── PlayerAvatar.kt     Аватар игрока (Coil); placeholder при отсутствии avatarUrl; без бейджа места
│   │   ├── ProgressBadge.kt    Значок прогресса
│   │   ├── LoadingIndicator.kt CircularProgressIndicator
│   │   └── ErrorRetryView.kt   Экран ошибки с кнопкой «Повторить»
│   │
│   ├── network/
│   │   ├── ApiConstants.kt     Base URLs, таймауты, MATCH_POLL_INTERVAL_MS = 3000
│   │   ├── ApiResult.kt        sealed class ApiResult<T>: Success / Error / NetworkError
│   │   ├── AuthInterceptor.kt  OkHttp interceptor: добавляет Bearer token
│   │   ├── TokenRefreshInterceptor.kt  Перехват 401, обновление токена, повтор запроса
│   │   ├── RetryInterceptor.kt Общий retry interceptor
│   │   └── di/
│   │       ├── NetworkModule.kt      Hilt: 3 Retrofit + 2 OkHttpClient
│   │       ├── MatchRetrofit.kt      @Qualifier для порта 8080
│   │       ├── CardsRetrofit.kt      @Qualifier для порта 8083
│   │       ├── PlayerRetrofit.kt     @Qualifier для порта 8082
│   │       └── RetryClient.kt        @Qualifier для OkHttp без refresh
│   │
│   ├── cache/
│   │   └── ApiCache.kt       In-memory кэш API-ответов, TTL 10 минут (progress, decks, friends, catalog, player_cards)
│   │
│   ├── preferences/
│   │   ├── PlayerPreferences.kt  SharedPreferences: UUID, active_deck_id, rating, last_match_id, match_mode
│   │   └── GameModePreference.kt SharedPreferences: pve rule mode
│   │
│   └── util/
│       ├── Resource.kt / UiState.kt  sealed class UiState<T>: Loading / Success / Error / Empty
│       └── ErrorMapper.kt            Маппинг сетевых исключений → читаемые строки
│
├── domain/
│   ├── model/                  Доменные модели (чистый Kotlin, без зависимостей)
│   │   ├── Card.kt             Карта (id, name, top/bottom/left/right 1-10, rarity, isLocked)
│   │   ├── CardRarity.kt       enum: COMMON / RARE / EPIC / LEGENDARY
│   │   ├── Deck.kt             Колода (id, name, cards: List<Card>, isActive)
│   │   ├── GameBoard.kt        Иммутабельная доска 3×3 (placeCard, captureCell, withElement)
│   │   ├── BoardCell.kt        Клетка доски (card?, ownerId?, element?)
│   │   ├── MatchState.kt       Полное состояние матча (board, hands, scores, status, resultVerdict, isCurrentPlayerPlayer1)
│   │   ├── MatchResultVerdict.kt  enum: PLAYER1_WIN / PLAYER2_WIN / DRAW (вердикт сервера)
│   │   ├── MatchStatus.kt      enum: SEARCHING / IN_PROGRESS / FINISHED
│   │   ├── MatchMode.kt        enum: NORMAL / COMBO / ELEMENTAL / VS_BOT
│   │   ├── MatchResultData.kt  Итог матча (newRating, ratingChange, coinsEarned)
│   │   ├── MoveResult.kt       Результат хода
│   │   ├── Element.kt          enum: FIRE / ICE / WIND / EARTH / THUNDER / WATER / HOLY / POISON
│   │   ├── Player.kt           Профиль игрока (username, rating, wins, losses, coins…)
│   │   ├── Progress.kt         Прогресс (level, xp, achievements)
│   │   ├── Achievement.kt      Достижение (id, title, desc, isCompleted)
│   │   ├── SeasonTask.kt       Сезонное задание (id, title, rewardCoins, isCompleted)
│   │   ├── EcosystemAction.kt  Действие экосистемы
│   │   ├── Influence.kt        Влияние (экосистема)
│   │   ├── MatchRule.kt        Правило матча
│   │   ├── GameMode.kt         Режим игры
│   │   ├── BoosterPack.kt      Бустер-пак (магазин)
│   │   ├── Friend.kt           Друг (id, username, status, rating)
│   │   ├── AuthUser.kt         Аутентифицированный пользователь
│   │   ├── AuthSession.kt      JWT-сессия
│   │   └── AuthResult.kt       Результат авторизации
│   │
│   ├── repository/             Контракты (interfaces) — реализованы в data/
│   │   ├── MatchRepository.kt
│   │   ├── CardsRepository.kt
│   │   ├── DeckRepository.kt
│   │   ├── ProfileRepository.kt
│   │   ├── AuthRepository.kt
│   │   ├── ProgressRepository.kt
│   │   ├── FriendsRepository.kt
│   │   ├── ShopRepository.kt
│   │   ├── SeasonRepository.kt
│   │   ├── EcosystemRepository.kt
│   │   └── AdminRepository.kt
│   │
│   ├── usecase/                Бизнес-логика — тонкие оболочки над репозиториями
│   │   ├── StartMatchUseCase.kt
│   │   ├── StartBotMatchUseCase.kt
│   │   ├── ObserveMatchStateUseCase.kt
│   │   ├── MakeMoveUseCase.kt
│   │   ├── MakeBotMoveUseCase.kt
│   │   ├── ResumeMatchUseCase.kt
│   │   ├── ResetMatchUseCase.kt
│   │   ├── CancelMatchmakingUseCase.kt
│   │   ├── GetLastMatchIdUseCase.kt
│   │   ├── PersistMatchResultUseCase.kt
│   │   ├── GetCardsUseCase.kt
│   │   ├── GetDecksUseCase.kt
│   │   ├── GetDeckUseCase.kt
│   │   ├── CreateDeckUseCase.kt
│   │   ├── UpdateDeckUseCase.kt
│   │   ├── DeleteDeckUseCase.kt
│   │   ├── SetActiveDeckUseCase.kt
│   │   ├── GetPlayerProfileUseCase.kt
│   │   ├── GetProgressUseCase.kt
│   │   ├── GetFriendsUseCase.kt
│   │   ├── AddFriendUseCase.kt
│   │   ├── RemoveFriendUseCase.kt
│   │   ├── GetBoosterPacksUseCase.kt
│   │   ├── PurchaseBoosterUseCase.kt
│   │   ├── GetSeasonTasksUseCase.kt
│   │   ├── CompleteSeasonTaskUseCase.kt
│   │   ├── GetEcosystemActionsUseCase.kt
│   │   ├── PerformEcosystemActionUseCase.kt
│   │   └── auth/
│   │       ├── LoginUseCase.kt
│   │       ├── RegisterUseCase.kt
│   │       ├── LogoutUseCase.kt
│   │       └── IsLoggedInUseCase.kt
│   │
│   └── di/
│       └── RepositoryModule.kt  @Binds — все репозитории
│
├── data/
│   ├── api/
│   │   ├── MatchApi.kt         Retrofit interface — матч-сервис (8080)
│   │   ├── PlayerApi.kt        Retrofit interface — сервис игрока (8082)
│   │   ├── CardsCatalogApi.kt  Retrofit interface — каталог карт (8083)
│   │   └── dto/                Data Transfer Objects (suffix Dto, not DTO)
│   │       ├── MatchResponseDTO.kt  + toDomain() mapper (приоритет: inline stats → nested card → cardLookup)
│   │       ├── MatchFindRequestDto.kt
│   │       ├── MatchRequestDTO.kt
│   │       ├── MakeMoveRequestDto.kt
│   │       ├── MatchResultDto.kt
│   │       ├── HealthResponseDto.kt
│   │       ├── SeasonDto.kt
│   │       ├── AllServicesHealthDto.kt
│   │       └── player/, catalog/  — DTOs для PlayerApi и CardsCatalogApi (ProgressResponseDto: userId, не id)
│   │
│   ├── mock/                   In-memory источники данных (используются для feature без backend)
│   │   ├── MockMatchDataSource.kt  BotMatchDataSource impl — логика бота, захват, combo
│   │   ├── MockCardsDataSource.kt  20 карт российских брендов (MutableStateFlow)
│   │   ├── MockProfileDataSource.kt
│   │   ├── MockShopDataSource.kt
│   │   ├── MockSeasonDataSource.kt
│   │   ├── MockEcosystemDataSource.kt
│   │   └── MockAdminDataSource.kt  comboCaptureEnabled, elementalModeEnabled
│   │
│   ├── repository/             Реализации репозиториев
│   │   ├── RealMatchRepositoryImpl.kt    PvP + friend match backend, polling, fallback, ApiCache invalidation
│   │   ├── RealProfileRepositoryImpl.kt  PlayerApi.getProgress (8082) + ApiCache
│   │   ├── RealCardsRepositoryImpl.kt    CardsCatalogApi (8083) + PlayerApi (8082) + ApiCache + Room fallback
│   │   ├── RealDeckRepositoryImpl.kt     PlayerApi (8082) декы + ApiCache
│   │   ├── RemoteAuthRepositoryImpl.kt   PlayerApi (8082) auth
│   │   ├── RealFriendsRepositoryImpl.kt  PlayerApi (8082) friends + ApiCache
│   │   ├── RealProgressRepositoryImpl.kt PlayerApi.getProgress (8082) + ApiCache
│   │   ├── RealSeasonRepositoryImpl.kt   MatchApi (8080) season
│   │   ├── ShopRepositoryImpl.kt         Mock магазин
│   │   ├── EcosystemRepositoryImpl.kt   Mock экосистема
│   │   ├── AdminRepositoryImpl.kt        PlayerApi (8082) admin + CardsCatalogApi (8083)
│   │   └── CardsRefreshTrigger.kt        Триггер обновления карт; при emit() инвалидирует ApiCache
│   │
│   ├── local/
│   │   ├── GameDatabase.kt     RoomDatabase v6, 4 таблицы
│   │   ├── entity/             CardEntity, DeckEntity, PlayerEntity, UserEntity
│   │   ├── dao/                CardDao, DeckDao, PlayerDao, UserDao
│   │   ├── converter/          Converters.kt (TypeConverters для Room)
│   │   ├── datasource/
│   │   │   └── AuthSessionDataStore.kt  JWT токены в DataStore
│   │   └── di/
│   │       └── DatabaseModule.kt  @Provides GameDatabase, DAOs
│   │
│   ├── di/
│   │   ├── AuthModule.kt       @Binds AuthRepository → RemoteAuthRepositoryImpl
│   │   └── ApiModule.kt        @Provides API интерфейсы (с нужными @Retrofit квалификаторами)
│   │
│   └── util/
│       └── PasswordHasher.kt   Хэширование паролей (legacy, Room-авторизация не активна)
│
├── feature/                    Presentation layer (по одному экрану на пакет)
│   ├── auth/
│   │   ├── AuthScreen.kt       Экран входа/регистрации
│   │   ├── AuthViewModel.kt    LoginUseCase + RegisterUseCase
│   │   └── splash/
│   │       ├── SplashScreen.kt
│   │       └── SplashViewModel.kt  IsLoggedIn + GetLastMatchId → SplashState
│   ├── match/
│   │   ├── MatchHomeScreen.kt  Главный экран матча (выбор колоды, поиск, режим)
│   │   ├── MatchHomeViewModel.kt  MatchSearchState FSM, findOpponent, startBotMatch
│   │   ├── MatchScreen.kt      Экран активного матча (доска, руки, счёт)
│   │   └── MatchViewModel.kt   placeCard, diffCaptures, capturedCells, isBotThinking
│   ├── deck/
│   │   ├── DeckScreen.kt       Редактор колод (LazyVerticalGrid, auto-save)
│   │   └── DeckViewModel.kt    addCard/removeCard/autoSave, showSaved state
│   ├── collection/
│   │   ├── CollectionScreen.kt Каталог карт (20 карт, без пагинации — tech debt)
│   │   ├── CollectionViewModel.kt
│   │   ├── CardDetailScreen.kt Детальная карточка
│   │   └── CardDetailViewModel.kt
│   ├── profile/
│   │   ├── ProfileScreen.kt    Профиль + ProfileActionsSection (5 пунктов меню)
│   │   └── ProfileViewModel.kt
│   ├── result/
│   │   ├── ResultScreen.kt     Экран результата матча (collectAsStateWithLifecycle)
│   │   └── ResultViewModel.kt  won/playerScore/enemyScore из SavedStateHandle; ratingChange/coinsReward из PersistMatchResultUseCase (StateFlow)
│   ├── progress/
│   │   ├── ProgressScreen.kt
│   │   └── ProgressViewModel.kt
│   ├── friends/
│   │   ├── FriendsScreen.kt    Список друзей (статус-точки, «Сразиться», диалог «Добавить», удаление)
│   │   ├── FriendsViewModel.kt
│   │   ├── FriendlyMatchScreen.kt  Вызов друга на матч (startMatch → navigate to MatchGame)
│   │   └── FriendlyMatchViewModel.kt  StartMatchUseCase(friendId), GetDeckUseCase, navigateToMatch
│   ├── shop/
│   │   ├── ShopScreen.kt       Магазин бустер-паков + PackRevealDialog
│   │   └── ShopViewModel.kt    PurchaseState FSM
│   ├── season/
│   │   ├── SeasonScreen.kt     Сезонные задания + Snackbar
│   │   └── SeasonViewModel.kt
│   ├── ecosystem/
│   │   ├── EcosystemScreen.kt  Экосистема (per-card loading spinner)
│   │   └── EcosystemViewModel.kt
│   └── tutorial/
│       ├── TutorialScreen.kt
│       └── TutorialViewModel.kt  (использует collectAsState() — tech debt)
│
└── debug/
    ├── DebugLogger.kt          @Singleton — StateFlow<List<DebugLogEntry>>, ring-buffer 200
    ├── DebugLogInterceptor.kt  OkHttp — пишет HTTP-запросы в DebugLogger
    ├── UnifiedLogEntry.kt      Модель записи лога
    ├── MockInterceptor.kt      Перехватчик для mock-ответов (dev builds)
    ├── DebugPanelScreen.kt     Дебаг-панель (health check, режимы, логи)
    ├── DebugViewModel.kt       checkHealth(), healthState
    ├── AdminPanelScreen.kt     Редактирование карт в рантайме
    └── AppLogsScreen.kt        Просмотр DebugLogger
```

---

## 4. КЛЮЧЕВЫЕ КОМПОНЕНТЫ

| Компонент | Тип | Назначение | Взаимодействует с |
|---|---|---|---|
| `GameApplication` | Application | Точка входа Hilt | `@HiltAndroidApp` |
| `MainActivity` | ComponentActivity | EdgeToEdge, `setContent { GameApp() }` | `GameApp` |
| `GameApp` | Composable | Тема, Scaffold, BottomBar, NavController | `NavGraph`, `GameBottomNavigation` |
| `NavGraph` | Composable | 18 дестинаций NavHost, анимации переходов | Все Screen composables |
| `Screen` | sealed class | 18 маршрутов навигации с параметрами | `NavGraph`, `GameApp` |
| `RealMatchRepositoryImpl` | @Singleton | PvP + friend match: поиск → очередь → polling → ход → результат | `MatchApi`, `CardsRepository`, `DeckRepository`, `PlayerPreferences`, `AuthSessionDataStore`, `ApiCache` |
| `MockMatchDataSource` | @Singleton | Логика бота: захват, combo, elemental | `MockAdminDataSource`, `BotMatchDataSource` |
| `MatchViewModel` | @HiltViewModel | Состояние доски, ход игрока, анимация захвата | `ObserveMatchStateUseCase`, `MakeMoveUseCase`, `ResumeMatchUseCase`, `ResetMatchUseCase` |
| `MatchHomeViewModel` | @HiltViewModel | Матчмейкинг FSM (Idle→Searching→MatchFound) | `StartMatchUseCase`, `CancelMatchmakingUseCase`, `GetDecksUseCase`, `PlayerPreferences` |
| `SplashViewModel` | @HiltViewModel | Auth check + resume матча | `IsLoggedInUseCase`, `GetLastMatchIdUseCase` |
| `AuthInterceptor` | OkHttp Interceptor | `Authorization: Bearer <token>` | `AuthSessionDataStore` |
| `TokenRefreshInterceptor` | OkHttp Interceptor | 401 → refresh → retry (ReentrantLock) | `AuthSessionDataStore`, `@RetryClient OkHttpClient` |
| `DebugLogger` | @Singleton | Ring-buffer лог (200 записей) `StateFlow` | Все репозитории, ViewModels |
| `GameBoard` | data class | Иммутабельная доска; `placeCard()` / `captureCell()` / `withElement()` возвращают новый экземпляр | `MatchState`, `MatchViewModel` |
| `MockCardsDataSource` | @Singleton | 20 карт российских брендов (MutableStateFlow) | `RealCardsRepositoryImpl`, `MockAdminDataSource` |
| `AuthSessionDataStore` | @Singleton | JWT access + refresh токены в DataStore | `AuthInterceptor`, `TokenRefreshInterceptor`, `RemoteAuthRepositoryImpl` |
| `PlayerPreferences` | @Singleton | UUID, activeDeckId, rating, lastMatchId, matchMode (SharedPreferences) | `RealMatchRepositoryImpl`, `MatchHomeViewModel` |
| `ApiCache` | @Singleton | In-memory кэш API (TTL 10 мин), ConcurrentHashMap | `RealProfileRepositoryImpl`, `RealProgressRepositoryImpl`, `RealFriendsRepositoryImpl`, `RealDeckRepositoryImpl`, `RealCardsRepositoryImpl`, `RealMatchRepositoryImpl`, `CardsRefreshTrigger` |
| `GameDatabase` | RoomDatabase v6 | 4 таблицы: cards, decks, player, users | `CardDao`, `DeckDao`, `PlayerDao`, `UserDao` |
| `DeckViewModel` | @HiltViewModel | Редактирование колоды + auto-save (1.5 сек индикатор) | `GetDecksUseCase`, `UpdateDeckUseCase`, `GetCardsUseCase` |
| `ResultViewModel` | @HiltViewModel | Результат из SavedStateHandle; ratingChange/coinsReward из PersistMatchResultUseCase (StateFlow) | `PersistMatchResultUseCase` |
| `RepositoryModule` | @Module | DI-привязки: 10 репозиториев | Все `*RepositoryImpl` |

---

## 5. ИГРОВОЙ ЦИКЛ И МЕХАНИКИ

### Конечный автомат матча (State Machine)

```
              ┌──────────────────────────────────────────────────┐
              │                  SplashState                      │
              │  Loading ──isLoggedIn?──► Authenticated           │
              │                    └──► NotAuthenticated          │
              │                    └──► HasActiveMatch            │
              └──────────────────────────────────────────────────┘
                        │                │              │
                        ▼                ▼              ▼
                   [Match]          [Auth]         [MatchGame]
                   (home)          screen          (resume)


                     MatchSearchState (MatchHomeViewModel)
                     ┌────────────────────────────────────┐
                     │                                    │
                  [Idle]                                  │
                     │  findOpponent() / startBotMatch()  │
                     ▼                                    │
               [Searching] ──cancel──────────────────► [Idle]
                     │                                    │
                     │  match found (Flow<MatchState>)    │
                     ▼                                    │
              [MatchFound] ──► navigate to MatchScreen    │
                     │                                    │
                     │  exception / 5 consecutive errors  │
                     ▼                                    │
               [Error(msg)] ──retry──────────────────► [Idle]


                     MatchStatus (MatchState на доске)
                     ┌────────────────────────────────────┐
                  SEARCHING ──matchId received──► IN_PROGRESS
                                                      │
                              ┌───────────────────────┤
                              │ all 9 cells filled OR  │
                              │ playerHand.isEmpty()   │
                              ▼                        │
                          FINISHED                     │
                              │  bot/opponent move     │
                              │  continues IN_PROGRESS │
                              └───────────────────────►┘
```

### Игровой цикл (MatchScreen / MatchViewModel)

```
Игрок выбирает карту (selectCard)
         │
         ▼
Игрок нажимает на клетку (placeCard / placeCardById)
         │
         ├── guard: isPlayerTurn == false → игнорируется
         ├── guard: клетка занята → игнорируется
         │
         ▼
makeMoveUseCase(cardId, row, col, playerHand)
         │
         ├──[Bot match]── MockMatchDataSource.makeMove()
         │     └── calculateCaptures() → board.placeCard() → board.captureCell() × N
         │
         └──[PvP match]── MatchApi.makeMove() → toDomain() → обновление _matchState
                    │
                    └── HTTP 400 → re-fetch getMatch() (синхронизация с сервером)
         │
         ▼
diffCaptures(oldBoard, newBoard) → _capturedCells (flash 600ms)
         │
         ▼
Проверка MatchStatus.FINISHED
         ├── FINISHED → won = resultVerdict (PLAYER1_WIN/PLAYER2_WIN) или playerScore > enemyScore
         │              → ResultScreen(won, playerScore, enemyScore)
         └── IN_PROGRESS → ждём следующего хода
                    │
                    └──[Bot]── makeBotMove():
                          enemyIdx = 5 - (emptyCells + 1) / 2
                          firstEmptyCell → board.placeCard(enemyCard, opponentId)
                          calculateCaptures(enemyCard) → captureCell × N
```

### Механика захвата карт (`calculateCaptures`)

**Стандартный режим:** при выкладывании карты проверяются 4 соседа:
- Сверху: `card.top > neighbor.bottom` → захват
- Снизу: `card.bottom > neighbor.top` → захват
- Слева: `card.left > neighbor.right` → захват
- Справа: `card.right > neighbor.left` → захват

**Combo режим:** захваченные карты становятся атакующими и проверяют своих соседей рекурсивно (BFS-очередь).

**Elemental режим:** при выкладывании на клетку с элементом все 4 значения карты получают +1 (не более 10). Элементы: FIRE / ICE / WIND / EARTH / THUNDER / WATER / HOLY / POISON (на доске разбросаны 5 случайных из 9 клеток).

### Карты (российские технологические бренды)

| Карта | T | B | L | R | Редкость | Статус |
|---|---|---|---|---|---|---|
| Чебурашка | 10 | 10 | 10 | 10 | LEGENDARY | Разблокирована |
| Яндекс | 8 | 8 | 8 | 8 | EPIC | Разблокирована |
| Сбер | 9 | 9 | 4 | 4 | EPIC | Разблокирована |
| Т-Банк | 9 | 2 | 4 | 9 | EPIC | Разблокирована |
| ВКонтакте | 5 | 2 | 9 | 4 | EPIC | Разблокирована |
| Telegram | 2 | 3 | 9 | 9 | EPIC | Разблокирована |
| Касперский | 6 | 9 | 6 | 9 | EPIC | Разблокирована |
| Ozon | 7 | 5 | 8 | 3 | EPIC | Разблокирована |
| МТС | 8 | 4 | 3 | 6 | EPIC | Разблокирована |
| Кинопоиск | 7 | 3 | 7 | 3 | EPIC | Разблокирована |
| Додо Пицца | 1 | 9 | 5 | 5 | EPIC | Разблокирована |
| Авито | 6 | 6 | 6 | 6 | RARE | Разблокирована |
| Wildberries | 3 | 8 | 2 | 8 | EPIC | Разблокирована |
| ВкусВилл | 4 | 8 | 5 | 2 | EPIC | **Заблокирована** |
| 2ГИС | 3 | 4 | 7 | 7 | EPIC | **Заблокирована** |
| Золотое Яблоко | 6 | 2 | 8 | 5 | EPIC | **Заблокирована** |
| S7 Airlines | 9 | 1 | 5 | 1 | EPIC | **Заблокирована** |
| Пятерочка | 2 | 8 | 3 | 3 | EPIC | **Заблокирована** |
| Lada | 5 | 4 | 5 | 4 | RARE | **Заблокирована** |
| Госуслуги | 1 | 1 | 1 | 1 | COMMON | **Заблокирована** |

### Система счёта
- `playerScore` = количество клеток с `ownerId == playerId` (из board.cells; fallback — count moves)
- `enemyScore` = количество клеток с `ownerId != null && ownerId != playerId`
- **Определение победителя**: при `resultVerdict != null` — серверный вердикт (PLAYER1_WIN/PLAYER2_WIN/DRAW); иначе `playerScore > enemyScore`
- После матча: `persistMatchResult` → `MatchResultData`; ResultViewModel использует реальные ratingChange/coinsEarned из API
- Если backend недоступен: fallback win +25 rating / +100 coins; loss -15 rating / +20 coins

---

## 6. ПОТОК ДАННЫХ

### Общая схема

```
User Action (tap/drag)
       │
       ▼
ViewModel.method()           [Coroutine in viewModelScope]
       │
       ▼
UseCase.invoke()             [Pure Kotlin, no Android deps]
       │
       ▼
Repository.method()          [Interface]
       │
       ├──► RealImpl ──► Retrofit API ──► Backend HTTP
       │                       │
       │                       └─ ApiResult<T> (Success / Error / NetworkError)
       │
       └──► MockImpl ──► In-memory MutableStateFlow<T>
       │
       ▼
Flow<T> / suspend T
       │
       ▼
ViewModel._state.value = UiState.Success(data)
                              │
                              ▼ (collectAsStateWithLifecycle)
                         Screen recompose
```

### Поток PvP матча

```
MatchHomeScreen
[Найти матч] tap
       │
       ▼
MatchHomeViewModel.findOpponent()
       │
       ▼
StartMatchUseCase → RealMatchRepositoryImpl.startMatch()
       │
       ├─1─ cardsRepository.getCards().first()   [pre-warm catalog 8083]
       │
       ├─2─ matchApi.findMatch(MatchFindRequestDto)  [POST /api/v1/matches/find]
       │         │
       │    matchId != null ──► сразу к шагу 4
       │    matchId == null ──► в очередь → шаг 3
       │
       ├─3─ POLL: matchApi.getActiveMatches() каждые 3с  [GET /api/v1/matches/active]
       │         экспоненциальный backoff при ошибках (×2, cap 30с)
       │         5 ошибок → throw (бот fallback в MatchHomeViewModel)
       │
       ├─4─ playerPreferences.saveLastMatchId(matchId)
       │
       └─5─ POLL: matchApi.getMatch(matchId) каждые 3с  [GET /api/v1/matches/{matchId}]
                  toDomain() → emit(MatchState)
                  status == FINISHED → break
                       │
                       ▼
               MatchSearchState.MatchFound
                       │
                       ▼
               navigate to MatchScreen
```

### Кэширование

| Данные | Кэш | TTL / Обновление |
|---|---|---|
| JWT токены | DataStore (in-memory + persist) | При login/refresh |
| Rating | SharedPreferences | После каждого матча |
| Last match ID | SharedPreferences | Начало PvP / сброс |
| Active deck ID | SharedPreferences | При смене колоды |
| Match mode | SharedPreferences | При выборе режима |
| **Progress** (profile) | ApiCache (KEY_PROGRESS) | 10 мин; инвалидация после persistMatchResult |
| **Decks** | ApiCache (KEY_DECKS) | 10 мин; инвалидация при mutate/refresh |
| **Friends** | ApiCache (KEY_FRIENDS) | 10 мин; инвалидация при add/remove/accept |
| **Friend requests** | ApiCache (KEY_FRIEND_REQUESTS) | 10 мин; инвалидация при accept/reject |
| **Friend profile** | ApiCache (keyFriendProfile) | 10 мин; инвалидация при removeFriend |
| **Catalog** | ApiCache (KEY_CATALOG) | 10 мин; инвалидация через CardsRefreshTrigger |
| **Player cards** | ApiCache (KEY_PLAYER_CARDS) | 10 мин; инвалидация через CardsRefreshTrigger |
| Карты (merged) | Room (CardDao) | Fallback при ошибке API |
| Доски / матч | In-memory (MutableStateFlow) | Polling / каждый ход |

---

## 7. СЕТЕВОЕ ВЗАИМОДЕЙСТВИЕ

### Сервисы

| Сервис | URL | Qualifier |
|---|---|---|
| Match Service | `http://example.com:8080/` | `@MatchRetrofit` |
| Cards Catalog | `http://example.com:8083/` | `@CardsRetrofit` |
| Player Service | `http://example.com:8082/` | `@PlayerRetrofit` |

Таймауты: connect 20с / read 25с / write 25с.

### MatchApi (8080)

| Метод | Endpoint | Назначение |
|---|---|---|
| POST | `/api/v1/matches/find` | Поиск / создание матча (MATCHMAKING / BOT / FRIEND; friendId для дружеских) |
| DELETE | `/api/v1/matches/matchmaking` | Отмена очереди поиска |
| GET | `/api/v1/matches/{matchId}` | Получить состояние матча |
| GET | `/api/v1/matches/active` | Список активных матчей для polling очереди |
| POST | `/api/v1/matches/{matchId}/moves` | Сделать ход |
| DELETE | `/api/v1/matches/{matchId}/cancel` | Отменить матч |
| POST | `/api/v1/matches/{matchId}/result` | Зафиксировать результат |
| GET | `/api/v1/health` | Проверка здоровья сервиса |
| GET | `/api/v1/season/current` | Текущий сезон |
| GET | `/api/v1/leaderboard?limit=50` | Таблица лидеров |
| POST | `/api/v1/season/tasks/{taskId}/complete` | Выполнить сезонное задание |

> ❌ **УСТАРЕВШИЙ** endpoint: `/api/v1/matches/{matchId}/join` — НЕ ИСПОЛЬЗОВАТЬ.

### PlayerApi (8082)

| Метод | Endpoint | Назначение |
|---|---|---|
| POST | `/api/v1/auth/register` | Регистрация |
| POST | `/api/v1/auth/login` | Вход |
| POST | `/api/v1/auth/token/refresh` | Обновление JWT |
| GET | `/api/v1/cards` | Карты игрока (разблокированные) |
| POST | `/api/v1/cards` | Разблокировать карту |
| GET | `/api/v1/decks` | Список колод |
| POST | `/api/v1/decks` | Создать колоду |
| PUT | `/api/v1/decks/{deckId}` | Обновить колоду |
| DELETE | `/api/v1/decks/{deckId}` | Удалить колоду |
| POST | `/api/v1/decks/{deckId}/activate` | Выбрать активную колоду |
| GET | `/api/v1/players/me/friends` | Список друзей |
| POST | `/api/v1/players/me/friends` | Добавить друга |
| GET | `/api/v1/progress` | Прогресс (rating, wins, coins, level…) |
| GET | `/api/v1/players/me/friend-requests/incoming` | Входящие заявки в друзья |
| POST | `/api/v1/players/me/friend-requests/{requesterId}/accept` | Принять заявку |
| POST | `/api/v1/players/me/friend-requests/{requesterId}/reject` | Отклонить заявку |
| GET | `/api/v1/players/me/friends/{friendId}/profile` | Профиль друга |
| DELETE | `/api/v1/players/me/friends/{friendId}` | Удалить друга (friendId = userId string) |

### CardsCatalogApi (8083)

| Метод | Endpoint | Назначение |
|---|---|---|
| GET | `/api/v1/cards?rarity=&query=&limit=100&offset=0` | Каталог карт |
| GET | `/api/v1/cards/{cardId}` | Карта по ID |
| POST | `/api/v1/admin/cards` | Создать карту (INTERNAL_TOKEN) |
| PATCH | `/api/v1/admin/cards/{cardId}` | Обновить карту (INTERNAL_TOKEN) |

### OkHttp клиенты и цепочка интерцепторов

```
Default OkHttpClient (все Retrofit-инстансы)
  MockInterceptor
      ↓
  AuthInterceptor         — добавляет "Authorization: Bearer <token>"
      ↓
  TokenRefreshInterceptor — перехватывает 401, обновляет токен через @RetryClient
      ↓
  RetryInterceptor        — общий retry
      ↓
  DebugLogInterceptor     — логирует запрос/ответ в DebugLogger
      ↓
  HttpLoggingInterceptor  — BODY уровень (только DEBUG builds)

@RetryClient OkHttpClient (внутренний, для refresh запроса)
  MockInterceptor → AuthInterceptor → RetryInterceptor → DebugLogInterceptor → HttpLogging
  (НЕТ TokenRefreshInterceptor — исключает рекурсию обновления)
```

### Схема авторизации и обновления токена

```
Request ──► AuthInterceptor: добавляет Bearer token
                │
                ▼
           Server response
                │
         HTTP 200 ──► OK
                │
         HTTP 401 ──► TokenRefreshInterceptor:
                          ReentrantLock (очередь конкурентных потоков)
                          POST /api/v1/auth/token/refresh
                          ├── success: обновить DataStore, повторить запрос
                          └── fail: AuthEventBus.emit(SessionExpired) → logout UI
```

### Обработка ошибок

```kotlin
sealed class ApiResult<T> {
    data class Success<T>(val data: T)
    data class Error<T>(val code: Int, val message: String)
    data class NetworkError<T>(val throwable: Throwable)
}
```

- HTTP 400 на makeMove: re-fetch `getMatch()` для синхронизации с сервером
- 5 последовательных ошибок polling: throw → MatchHomeViewModel → ErrorState
- Нет сети: `ApiResult.NetworkError` → `ErrorMapper.mapNetworkError()`

---

## 8. UI-АРХИТЕКТУРА

### Граф навигации

```
SplashScreen
    │
    ├──[isLoggedIn=false]────────────────► AuthScreen
    │                                          │
    │                                     [onAuthSuccess]
    │                                          │
    ├──[isLoggedIn=true]─────────────────────►─┤
    │                                          │
    └──[hasActiveMatch]──────────────────► MatchScreen (resume)
                                               │
                                          [FINISHED]
                                               │
                                         ResultScreen
                                               │
                                  ┌────────────┴────────────┐
                              [Profile]              [Play Again]
                                  │
                            MatchHomeScreen ◄──────────────────┐
                                  │                            │
                   ┌──────────────┼──────────────┐            │
              BottomNav:          │          BottomNav:        │
           DeckScreen      MatchHomeScreen    CollectionScreen  │
                              │                                │
                         [start match]                    DebugScreen
                              │                         (+ AdminPanel)
                         MatchScreen                     (+ AppLogs)
                              │
                  ┌───────────┴──────────────┐
             FINISHED               [cancel/noMatch]
                  │                          │
             ResultScreen              MatchHomeScreen

ProfileScreen
    ├──► ProgressScreen
    ├──► FriendsScreen ──► FriendlyMatchScreen
    ├──► ShopScreen
    ├──► SeasonScreen
    └──► EcosystemScreen
```

### Нижняя навигация (GameBottomNavigation)

Отображается только на маршрутах: `debug`, `deck`, `match`, `collection`, `profile`.

```
[⚔️ Match] [🃏 Deck] [📦 Collection] [👤 Profile] [🔧 Debug]
```

### Кастомные UI-компоненты

| Компонент | Назначение |
|---|---|
| `GameCard` | Карта с 4 значениями по сторонам, градиент по редкости, анимация выбора |
| `GameBoard` | 3×3 сетка, передаёт `capturedCells` для flash-анимации |
| `BoardCell` | Клетка: пустая / с картой / жёлтый flash при захвате |
| `PlayerHand` | Горизонтальный список карт игрока, drag-and-drop, ring выделения |
| `ShimmerBox` | Shimmer-скелетон для состояния загрузки |
| `FadingEdgeBox` | Затухание контента у нижнего края скролла |
| `AchievementCard` | 160×100dp, граница по цвету (выполнено/нет), иконка замка/галки |
| `GlowButton` | Кнопка с пульсирующим свечением (MatchHomeScreen) |
| `MatchmakingPulse` | Canvas: 3 концентрических расширяющихся круга (анимация поиска) |
| `FloatingCardsBackground` | 5 полупрозрачных декоративных карт с float-анимацией (фон MatchHome) |

### Темы и стили

Тема: `PRODFinalTheme` (Material3 Dark).

```
PrimaryYellow  #FFDD2D  — основной цвет (T-Bank)
DarkBackground #0B132B  — фон приложения
BoardBackground #111C35 — фон игрового поля
NavyLight      #16213E  — поверхности карточек
Success        #2ECC71  — победа, зелёный
EnemyRed       #FF5C5C  — вражеские карты
Warning        #F39C12  — предупреждения
InactiveIcon   #8C96B0  — неактивные иконки навбара
```

---

## 9. СХЕМА БАЗЫ ДАННЫХ

Room `GameDatabase` (version 6, `app/schemas/`).

### Таблицы

```
┌─────────────────────────────────────────────────────────┐
│                    TABLE: cards                          │
├──────────────┬──────────┬────────────────────────────── ┤
│ id (PK)      │ TEXT     │ UUID карты                     │
│ name         │ TEXT     │ Название бренда                │
│ rarity       │ TEXT     │ COMMON / RARE / EPIC / LEGENDARY│
│ top          │ INTEGER  │ Значение верхней стороны (1-10)│
│ bottom       │ INTEGER  │ Значение нижней стороны (1-10) │
│ left         │ INTEGER  │ Значение левой стороны (1-10)  │
│ right        │ INTEGER  │ Значение правой стороны (1-10) │
│ isLocked     │ INTEGER  │ 0=разблокирована, 1=заблокирована│
└──────────────┴──────────┴────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                    TABLE: decks                          │
├──────────────┬──────────┬────────────────────────────── ┤
│ id (PK)      │ INTEGER  │ ID колоды (Long)               │
│ name         │ TEXT     │ Название колоды                │
│ cardIds      │ TEXT     │ ID карт (строка, через запятую)│
└──────────────┴──────────┴────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                    TABLE: player                         │
├──────────────┬──────────┬────────────────────────────── ┤
│ id (PK)      │ INTEGER  │ ID игрока (Long)               │
│ username     │ TEXT     │                                │
│ avatarUrl    │ TEXT     │                                │
│ rank         │ INTEGER  │ Ранг (число)                   │
│ rankTitle    │ TEXT     │ Название ранга                 │
│ rating       │ INTEGER  │ MMR                            │
│ wins         │ INTEGER  │                                │
│ losses       │ INTEGER  │                                │
│ totalCards   │ INTEGER  │                                │
│ coins        │ INTEGER  │                                │
│ matchesPlayed│ INTEGER  │                                │
└──────────────┴──────────┴────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                    TABLE: users                          │
├──────────────┬──────────┬────────────────────────────── ┤
│ id (PK, auto)│ INTEGER  │ Локальный пользователь         │
│ username     │ TEXT     │                                │
│ password_hash│ TEXT     │ Хэш пароля (legacy)            │
│ created_at   │ INTEGER  │ Unix timestamp                 │
└──────────────┴──────────┴────────────────────────────────┘
```

### DAO операции

| DAO | Методы | Примечание |
|---|---|---|
| `CardDao` | `getAllCards(): Flow`, `getCardById()`, `insertCards()`, `upsertAll()`, `deleteAllCards()` | Flow для реактивных обновлений |
| `DeckDao` | `getDeck(): Flow`, `getDeckById()`, `insertDeck()`, `upsertDeck()`, `deleteDeck()`, `deleteAllDecks()` | |
| `PlayerDao` | `getPlayer(): Flow`, `getPlayer(id)`, `insertPlayer()`, `upsertPlayer()`, `deletePlayer()` | |
| `UserDao` | (legacy, для локальной auth — не активен) | |

> **Важно:** Room-база существует, но ни один активный репозиторий (Profile, Cards, Deck, Match) не читает из Room напрямую — все используют API + in-memory StateFlow. Room — задел на оффлайн-кэш.

---

## 10. ПРОИЗВОДИТЕЛЬНОСТЬ И ОПТИМИЗАЦИИ

### Многопоточность

- **Coroutines**: все network и IO операции в `Dispatchers.IO` (`.flowOn(Dispatchers.IO)`)
- **ViewModelScope**: ViewModel-coroutines отменяются при очистке ViewModel
- **StateFlow**: горячий поток, replay = 1; UI-слой подписывается через `collectAsStateWithLifecycle()` (автоматически отписывается при onStop)
- **ReentrantLock** в `TokenRefreshInterceptor`: блокирует конкурентные потоки OkHttp во время обновления токена (Mutex неприменим — OkHttp не coroutine-aware)
- **Thread.sleep(800)** в `MockMatchDataSource.makeBotMove()`: запущен на `Dispatchers.Default` — безопасно, но должен стать `delay()` при переносе в suspend-контекст (tech debt)

### Память

- `DebugLogger`: ring-buffer 200 записей — защищает от утечки при длительной отладке
- `GameBoard`: иммутабельный data class — каждый ход создаёт новый экземпляр (безопасно для snapshot-сравнения в `diffCaptures`)
- Composable-компоненты используют `remember` и `key` для предотвращения лишних рекомпозиций
- Shimmer-анимация через `rememberInfiniteTransition` — не создаёт новые объекты на каждый кадр

### Exponential Backoff (polling)

```
retryDelay = MATCH_POLL_INTERVAL_MS * 2^(consecutiveErrors) [cap 30_000ms]
Errors ≥ 5 → throw IllegalStateException
```

### Очистка ресурсов

- `searchJob?.cancel()` в `MatchHomeViewModel.cancelSearch()` — отмена polling
- `resetMatch()` вызывает `MatchApi.cancelMatch()` для уведомления сервера
- `SharingStarted.WhileSubscribed(5_000)` — StateFlow автоматически останавливает upstream после 5 секунд без подписчиков

---

## 11. ТОЧКИ РАСШИРЕНИЯ И СЛАБЫЕ МЕСТА

### Что легко добавить / масштабировать

- **Новые карты**: добавить в `MockCardsDataSource.mockCards` или через `CardsCatalogApi` admin endpoint
- **Новые режимы матча**: добавить значение в `MatchMode` enum + обработку в `startMatch()`
- **Новый экран**: добавить `data object` в `Screen.kt`, composable в `NavGraph.kt`, Screen/ViewModel файлы
- **Оффлайн-кэш**: Room уже настроен — достаточно направить репозитории читать из DAO и писать туда при получении от API
- **WebSocket**: заменить polling в `RealMatchRepositoryImpl` на WebSocket Flow — интерфейс `MatchRepository` не изменится
- **Push-уведомления**: добавить Firebase Messaging, запустить `resumeMatchUseCase` по интенту

### Технический долг

| Проблема | Местонахождение | Приоритет |
|---|---|---|
| `Thread.sleep(800)` вместо `delay()` | `MockMatchDataSource.makeBotMove()` | Средний |
| `collectAsState()` вместо `collectAsStateWithLifecycle()` | `TutorialViewModel` | Низкий |
| Нет пагинации в коллекции (hardcoded 20 карт) | `CollectionScreen` | Средний |
| Room не используется активными репозиториями | `GameDatabase`, все DAO | Средний |
| PvP polling останавливается после первого `IN_PROGRESS` | `RealMatchRepositoryImpl.startMatch()` | **Высокий** |
| Дружеские матчи реализованы (FRIEND gameMode, friendId в findMatch) | `FriendlyMatchScreen`, `RealMatchRepositoryImpl` | — |
| `UserEntity` / `UserDao` — legacy local auth, не привязан к Hilt | `data/local/` | Низкий |
| Combo capture не полностью реализован | `MockMatchDataSource.calculateCapturesCombo` | Средний |
| Нет WebSocket для получения ходов соперника в PvP | `MatchViewModel`, `RealMatchRepositoryImpl` | **Высокий** |
| `network_security_config.xml` cleartext ограничен только `example.com` | res/xml/ | Низкий |

### Потенциальные баги

1. **PvP: ходы соперника не отображаются** — polling прекращается при первом `IN_PROGRESS` (startMatch). `MatchViewModel` не возобновляет polling. Требует WebSocket или отдельного polling-цикла в MatchViewModel.
2. **`PlayerHand` z-index** при drag — частично исправлено через `isSelected = card.id == selectedCardId && card.id != draggingCardId`.
3. **Stale activeDeckId** — если колода "1" удалена, `PlayerPreferences.getActiveDeckId()` вернёт "1", и `DeckRepository.getActiveDeck()` использует fallback `firstOrNull()`.
4. **toDomain() приоритет**: если API вернёт неизвестный cardId и нет inline-статов, карта получит 1/1/1/1 стабами (только при отсутствии pre-warmed catalog).

---

## 12. ГЛОССАРИЙ ПРОЕКТА

| Термин | Определение |
|---|---|
| **Triple Triad** | Карточная мини-игра из Final Fantasy VIII; именно её механику реализует PRODFinal |
| **GameBoard** | Иммутабельная 3×3 сетка из `BoardCell`. Каждый ход создаёт новый экземпляр |
| **BoardCell** | Клетка доски: `card?` + `ownerId?` + `element?` |
| **Card** | Доменная модель карты: 4 числовых значения сторон (1–10), редкость, isLocked |
| **MatchState** | Снапшот всего состояния матча (доска, руки, счёт, статус, turn, resultVerdict, isCurrentPlayerPlayer1) |
| **MatchStatus** | SEARCHING / IN_PROGRESS / FINISHED — жизненный цикл матча |
| **MatchMode** | NORMAL / COMBO / ELEMENTAL / VS_BOT — правила матча |
| **UiState<T>** | Loading / Success / Error / Empty — универсальная обёртка для ViewModels |
| **MatchSearchState** | Idle / Searching / MatchFound / StartBotMatch / Error — FSM поиска матча |
| **SplashState** | Loading / Authenticated / NotAuthenticated / HasActiveMatch |
| **BotPlayer** | `opponentName == "BotPlayer"` — маркер бот-матча; управляет поведением MatchViewModel |
| **cardLookup** | Функция `(String) -> Card?` предзагруженного каталога карт (8083) для `toDomain()` |
| **matchIdRaw** | UUID строка ID матча от сервера (не кастуется в Long); используется во всех API-вызовах |
| **resultVerdict** | Серверный вердикт матча (PLAYER1_WIN/PLAYER2_WIN/DRAW); используется для корректного определения победителя |
| **lastMatchId** | SharedPrefs ключ для resume матча после перезапуска приложения |
| **@MatchRetrofit** | Hilt qualifier — Retrofit, смотрящий на порт 8080 |
| **@CardsRetrofit** | Hilt qualifier — Retrofit, смотрящий на порт 8083 |
| **@PlayerRetrofit** | Hilt qualifier — Retrofit, смотрящий на порт 8082 |
| **@RetryClient** | Hilt qualifier — OkHttpClient без TokenRefreshInterceptor (для внутреннего refresh) |
| **pre-warm** | Загрузка каталога карт (8083) в начале `startMatch()` для корректного маппинга |
| **capturedCells** | `StateFlow<Set<Pair<Int,Int>>>` — координаты захваченных клеток, сбрасываются через 600ms для flash-анимации |
| **diffCaptures** | Метод `MatchViewModel`: сравнивает `ownerId` старой и новой доски, возвращает изменившиеся клетки |
| **INTERNAL_TOKEN** | BuildConfig-константа для авторизации admin-запросов к CardsCatalogApi |

---

*Документ создан на основе анализа всех 120+ Kotlin-файлов проекта.*
