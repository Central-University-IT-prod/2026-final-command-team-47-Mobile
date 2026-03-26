# FUNCTIONALITY_AND_API.md — PRODFinal

---

## 1. Описание продукта

**PRODFinal** — мобильная карточная игра Triple Triad на Android, в которой игровые карты представляют российские технологические бренды (Яндекс, Сбер, Ozon, ВК, МТС и другие). Игроки собирают колоды, соревнуются друг с другом в режимах PvP и PvE, зарабатывают рейтинг и открывают новые карты. Игра поддерживает три правила захвата: стандартный, Combo (цепная реакция) и Elemental (бонус за позицию). Вся игровая логика синхронизируется с тремя backend-микросервисами: Match (8080), Player (8082), Cards Catalog (8083).

---

## 2. Реализованный функционал

### 2.1 Аутентификация

| Функция | Статус | Экран | API Endpoint | Примечание |
|---|---|---|---|---|
| Регистрация | ✅ Реализовано | AuthScreen | `POST /api/v1/auth/register` | Никнейм опционален |
| Вход по email/паролю | ✅ Реализовано | AuthScreen | `POST /api/v1/auth/login` | |
| Автообновление токена | ✅ Реализовано | TokenRefreshInterceptor | `POST /api/v1/auth/token/refresh` | ReentrantLock, очередь потоков |
| Выход | ✅ Реализовано | ProfileScreen | — | Очистка DataStore |
| Восстановление сессии | ✅ Реализовано | SplashScreen | — | Проверка DataStore при старте |
| Обработка истёкшей сессии | ✅ Реализовано | GameApp.kt | — | AuthEventBus → навигация на Auth |

---

### 2.2 Игровой процесс

| Функция | Статус | Экран | API Endpoint | Примечание |
|---|---|---|---|---|
| PvE матч (бот) | ✅ Реализовано | MatchScreen | — | MockMatchDataSource (local) |
| PvP матч (matchmaking) | ✅ Реализовано | MatchScreen | `POST /api/v1/matches/find` | Polling 3 с |
| Polling хода соперника | ✅ Реализовано | MatchScreen | `GET /api/v1/matches/{id}` | pvpPollingJob в MatchViewModel |
| Стандартный захват карты | ✅ Реализовано | MatchScreen | — | checkAdjacent() |
| Combo-захват | ✅ Реализовано | MatchScreen | — | BFS: calculateCapturesCombo() |
| Elemental-режим (+1 на клетке) | ✅ Реализовано | MatchScreen | — | Card.withBonus(1) |
| Сделать ход | ✅ Реализовано | MatchScreen | `POST /api/v1/matches/{id}/moves` | HTTP 400 → re-sync |
| Отмена матча | ✅ Реализовано | MatchScreen | `DELETE /api/v1/matches/{id}/cancel` | BackHandler + Dialog |
| Результат матча | ✅ Реализовано | ResultScreen | `POST /api/v1/matches/{id}/result` | Fallback рейтинг при ошибке API |
| Восстановление матча (рестарт) | ✅ Реализовано | SplashScreen → MatchScreen | `GET /api/v1/matches/{id}` | lastMatchId в PlayerPreferences |
| Дружеский матч | ⚠️ Частично | FriendlyMatchScreen | `POST /api/v1/matches/find` (FRIEND) | Backend не готов, Snackbar-заглушка |
| Отображение захватов (flash) | ✅ Реализовано | MatchScreen | — | Жёлтая подсветка 600 мс |
| Drag-and-drop карт | ✅ Реализовано | MatchScreen | — | PlayerHand + overlay |
| Индикатор хода соперника | ✅ Реализовано | MatchScreen | — | «Соперник думает...» + прогресс |

---

### 2.3 Колоды

| Функция | Статус | Экран | API Endpoint | Примечание |
|---|---|---|---|---|
| Список колод | ✅ Реализовано | DeckScreen | `GET /api/v1/decks` | Room-кэш не используется |
| Создать колоду | ✅ Реализовано | DeckScreen | `POST /api/v1/decks` | |
| Обновить колоду | ✅ Реализовано | DeckScreen | `PUT /api/v1/decks/{id}` | AutoSave при каждом изменении |
| Удалить колоду | ✅ Реализовано | DeckScreen | `DELETE /api/v1/decks/{id}` | Fallback на первую оставшуюся |
| Активировать колоду | ✅ Реализовано | DeckScreen | `POST /api/v1/decks/{id}/activate` | PlayerPreferences.saveActiveDeckId |
| Валидация — макс. 5 карт | ✅ Реализовано | DeckScreen | — | DeckViewModel.MAX_DECK_SIZE = 5 |
| Индикатор «Сохранено» | ✅ Реализовано | DeckScreen | — | 1.5 с в TopBar |
| Fallback на первую колоду | ✅ Реализовано | RealDeckRepositoryImpl | — | Исправлен BUG #2 (stale activeDeckId) |

---

### 2.4 Коллекция карт

| Функция | Статус | Экран | API Endpoint | Примечание |
|---|---|---|---|---|
| Список карт (каталог + владение) | ✅ Реализовано | CollectionScreen | `GET /api/v1/cards` (8083 + 8082) | Merge по isLocked |
| Заблокированные карты | ✅ Реализовано | CollectionScreen | — | isLocked = true → затемнение |
| Фильтрация по редкости | ✅ Реализовано | CollectionScreen | — | COMMON/RARE/EPIC/LEGENDARY |
| Детали карты | ✅ Реализовано | CardDetailScreen | — | Значения сторон, редкость |
| Room offline-fallback | ✅ Реализовано | RealCardsRepositoryImpl | — | При NetworkError → Room |
| ApiCache (TTL 10 мин) | ✅ Реализовано | RealCardsRepositoryImpl | — | KEY_CATALOG, KEY_PLAYER_CARDS |
| Пагинация | ❌ Не реализовано | CollectionScreen | — | Hardcoded 20 карт |

---

### 2.5 Профиль и социальные функции

| Функция | Статус | Экран | API Endpoint | Примечание |
|---|---|---|---|---|
| Просмотр профиля | ✅ Реализовано | ProfileScreen | `GET /api/v1/progress` | |
| Рейтинг игрока | ✅ Реализовано | ProfileScreen | — | PlayerPreferences.getRating() |
| Прогресс и достижения | ✅ Реализовано | ProgressScreen | `GET /api/v1/progress` | |
| Таблица лидеров | ✅ Реализовано | ProfileScreen | `GET /api/v1/leaderboard` | Топ-50 |
| Список друзей | ✅ Реализовано | FriendsScreen | `GET /api/v1/players/me/friends` | RealFriendsRepositoryImpl |
| Добавить друга | ✅ Реализовано | FriendsScreen | `POST /api/v1/players/me/friends` | |
| Входящие запросы | ✅ Реализовано | FriendsScreen | `GET /api/v1/players/me/friend-requests/incoming` | |
| Принять запрос | ✅ Реализовано | FriendsScreen | `POST /api/v1/.../friend-requests/{id}/accept` | |
| Отклонить запрос | ⚠️ Частично | FriendsScreen | `POST /api/v1/.../friend-requests/{id}/reject` | Endpoint есть, но не в spec |
| Удалить друга | ✅ Реализовано | FriendsScreen | `DELETE /api/v1/players/me/friends/{id}` | |
| Профиль друга | ✅ Реализовано | FriendProfileScreen | `GET /api/v1/players/me/friends/{id}/profile` | |

---

### 2.6 Магазин

| Функция | Статус | Экран | API Endpoint | Примечание |
|---|---|---|---|---|
| Список бустер-паков | ✅ Реализовано | ShopScreen | — | Mock |
| Покупка пака | ⚠️ Частично | ShopScreen | — | Mock (800 мс анимация + список карт) |
| Реальные транзакции | ❌ Не реализовано | — | — | Backend не готов |

---

### 2.7 Сезон

| Функция | Статус | Экран | API Endpoint | Примечание |
|---|---|---|---|---|
| Просмотр текущего сезона | ✅ Реализовано | SeasonScreen | `GET /api/v1/season/current` | |
| Сезонные задания | ✅ Реализовано | SeasonScreen | `GET /api/v1/season/current` | |
| Выполнение задания | ✅ Реализовано | SeasonScreen | `POST /api/v1/season/tasks/{id}/complete` | Snackbar с результатом |
| Награды за задания | ⚠️ Частично | SeasonScreen | — | In-memory, без начисления |

---

### 2.8 Debug / Admin

| Функция | Статус | Экран | API Endpoint | Примечание |
|---|---|---|---|---|
| Debug Panel | ✅ Реализовано | DebugPanelScreen | `GET /api/v1/health` | Статус Backend |
| Admin Panel | ✅ Реализовано | AdminPanelScreen | — | Редактирование карт, toggle режимов |
| Logs Viewer | ✅ Реализовано | AppLogsScreen | — | Ring-buffer 200 записей |
| DebugLogger | ✅ Реализовано | DebugLogger.kt | — | @Singleton, заглушка в release |

---

## 3. Подключение к API — детали

### 3.1 Конфигурация сервисов

| Сервис | Base URL | Qualifier | Назначение |
|---|---|---|---|
| Match Service | `http://example.com:8080/` | `@MatchRetrofit` | Матчи, матчмейкинг, сезон, лидерборд |
| Player Service | `http://example.com:8082/` | `@PlayerRetrofit` | Авторизация, профиль, колоды, карты игрока, друзья |
| Cards Catalog | `http://example.com:8083/` | `@CardsRetrofit` | Каталог карт (полные характеристики) |
| Legacy (placeholder) | `https://api.example.com/v1/` | default | ProgressApi, LeaderboardApi (не активен) |

---

### 3.2 Авторизация

Схема Bearer JWT + Refresh Token:

1. При входе/регистрации `POST /api/v1/auth/login` (или `/register`) возвращает `TokenResponseDto` с `accessToken` и `refreshToken`.
2. `AuthSessionDataStore` сохраняет оба токена в Android DataStore (зашифрованное хранилище).
3. `AuthInterceptor` добавляет заголовок `Authorization: Bearer <accessToken>` ко всем запросам.
4. При 401-ответе `TokenRefreshInterceptor` вызывает `POST /api/v1/auth/token/refresh`, обновляет токены и повторяет оригинальный запрос. Параллельные потоки ставятся в очередь через `ReentrantLock + Condition`.
5. Если refresh тоже возвращает 401 — `AuthEventBus` эмитирует `SessionExpired`, приложение перенаправляет на AuthScreen.

---

### 3.3 Полный список API-вызовов

#### Match Service (8080)

| Метод | URL | Параметры | Ответ | Используется в |
|---|---|---|---|---|
| POST | `/api/v1/matches/find` | `MatchFindRequestDto` (gameMode, friendId, startWithBot) | `MatchmakingResponseDto` | `RealMatchRepositoryImpl.startMatch` |
| DELETE | `/api/v1/matches/matchmaking` | — | `CancelMatchmakingResponseDto` | `cancelMatchmaking()` |
| GET | `/api/v1/matches/{matchId}` | path: matchId | `MatchResponseDto` | `startMatch` polling, `resumeMatch`, `pvpPollingJob` |
| GET | `/api/v1/matches/active` | — | `List<MatchResponseDto>` | Queue polling в `startMatch` |
| POST | `/api/v1/matches/{matchId}/moves` | path: matchId; body: `MakeMoveRequestDto` (moveId, cardId, position) | `MatchResponseDto` | `makeMove()` |
| DELETE | `/api/v1/matches/{matchId}/cancel` | path: matchId; query: playerId | `MatchResponseDto` | `resetMatch()` |
| POST | `/api/v1/matches/{matchId}/result` | path: matchId; body: `PersistMatchResultRequestDto` | `MatchResultDto` | `persistMatchResult()` |
| GET | `/api/v1/health` | — | `HealthResponseDto` | DebugPanel |
| GET | `/api/v1/season/current` | — | `SeasonResponseDto` | SeasonScreen |
| GET | `/api/v1/leaderboard` | query: limit=50 | `List<LeaderboardEntryDto>` | ProfileScreen |
| POST | `/api/v1/season/tasks/{taskId}/complete` | path: taskId | `CompleteTaskResponseDto` | SeasonScreen |

#### Player Service (8082)

| Метод | URL | Параметры | Ответ | Используется в |
|---|---|---|---|---|
| POST | `/api/v1/auth/register` | `RegisterRequestDto` (email, displayName, password) | `TokenResponseDto` | `RemoteAuthRepositoryImpl.register` |
| POST | `/api/v1/auth/login` | `LoginRequestDto` (email, password) | `TokenResponseDto` | `RemoteAuthRepositoryImpl.login` |
| POST | `/api/v1/auth/token/refresh` | `RefreshTokenRequestDto` (refreshToken) | `TokenResponseDto` | `TokenRefreshInterceptor` |
| GET | `/api/v1/progress` | — | `ProgressResponseDto` | `RealProfileRepositoryImpl` |
| GET | `/api/v1/cards` | — | `List<CardResponseDto>` | `RealCardsRepositoryImpl` (owned cards) |
| GET | `/api/v1/decks` | — | `List<DeckResponseDto>` | `RealDeckRepositoryImpl` |
| POST | `/api/v1/decks` | `UpsertDeckRequestDto` | `DeckResponseDto` | `createDeck()` |
| PUT | `/api/v1/decks/{deckId}` | `UpsertDeckRequestDto` | `DeckResponseDto` | `saveDeck()` |
| DELETE | `/api/v1/decks/{deckId}` | — | — | `deleteDeck()` |
| POST | `/api/v1/decks/{deckId}/activate` | — | `DeckResponseDto` | `setActiveDeckId()` |
| GET | `/api/v1/players/me/friends` | — | `List<FriendDto>` | FriendsScreen |
| POST | `/api/v1/players/me/friends` | `AddFriendRequestDto` (username) | `FriendRequestDto` | `addFriend()` |
| DELETE | `/api/v1/players/me/friends/{friendId}` | — | — | `removeFriend()` |
| GET | `/api/v1/players/me/friend-requests/incoming` | — | `List<FriendRequestDto>` | FriendsScreen |
| POST | `/api/v1/players/me/friend-requests/{id}/accept` | — | `FriendDto` | `acceptFriendRequest()` |
| GET | `/api/v1/players/me/friends/{id}/profile` | — | `FriendProfileResponseDto` | FriendProfileScreen |

#### Cards Catalog (8083)

| Метод | URL | Параметры | Ответ | Используется в |
|---|---|---|---|---|
| GET | `/api/v1/cards` | — | `List<CardResponseDto>` | `RealCardsRepositoryImpl` (catalog) |

---

### 3.4 Обработка ошибок

**ApiResult** — sealed class с тремя состояниями:
- `ApiResult.Success<T>` — успешный ответ (2xx).
- `ApiResult.Error(code, message)` — HTTP-ошибка (4xx/5xx); `message` из `ErrorResponseDto.error` или HTTP-статус.
- `ApiResult.NetworkError(throwable)` — IOException, таймаут, отсутствие сети.

**Стратегия retry** (реализована в `RealMatchRepositoryImpl`):
- После каждой ошибки polling задержка удваивается: `interval * 2^errorCount`, cap = 30 с.
- После 5 ошибок подряд — `throw IllegalStateException` (показывается UiState.Error).
- HTTP 400 при `makeMove` — синхронизация с сервером (`GET /matches/{id}`) без ошибки для пользователя.

**RetryInterceptor** — перехватчик на уровне OkHttp, выполняет до 3 попыток при 502/503/504.

**ErrorMapper** — утилита для перевода `Throwable` в русскоязычные сообщения.

---

## 4. Нереализованный функционал (roadmap)

| Функция | Причина | Приоритет |
|---|---|---|
| WebSocket вместо polling | Backend не поддерживает WS | High |
| Push-уведомления (ход соперника) | Нет Firebase, нет backend endpoint | High |
| Дружеский матч через приглашение | Backend endpoint `/matches/find (FRIEND)` не готов | Medium |
| Пагинация коллекции карт | Hardcoded 20 карт, нет cursor/page API | Medium |
| Реальные транзакции магазина | Backend не готов | Low |
| Награды за сезонные задания | In-memory, не начисляются реально | Low |
| Адаптивный макет для планшетов | WindowSizeClass не используется | Low |
| Офлайн-режим для матча | Требует локального состояния + WS | Low |

---

## 5. Архитектурные решения

### Clean Architecture
Три строго изолированных слоя:
- **`domain/`** — бизнес-логика и модели. Нулевые Android-зависимости. Репозиторные интерфейсы + UseCase'ы.
- **`data/`** — реализации репозиториев: `Real*` (Retrofit + Room), `Mock*` (in-memory). DTO + mapper в `toDomain()`.
- **`feature/`** — Composable-экраны + ViewModel. Только UI-логика.

### Почему Hilt
Compile-time валидация графа зависимостей. Безопасная инъекция в ViewModel через `@HiltViewModel`. Модульные `@InstallIn`-компоненты позволяют легко переключать Mock/Real реализации через `RepositoryModule`.

### Почему StateFlow
`StateFlow` обеспечивает реактивность без подписок на lifecycle — ViewModel хранит последнее состояние, UI получает его при подписке. `collectAsStateWithLifecycle()` автоматически приостанавливает polling при переходе в background, предотвращая утечки ресурсов.

### Почему ApiCache
`ApiCache` с TTL 10 минут предотвращает дублирующиеся сетевые запросы при повторных навигациях (например, DeckScreen → MatchHomeScreen → DeckScreen). При мутации (createDeck, saveDeck) кэш инвалидируется и данные перезапрашиваются. Это экономит трафик без сложности Room-кэша для данных, меняющихся редко.

### Polling vs WebSocket
Backend не поддерживает WebSocket. Polling каждые 3 секунды — компромисс между актуальностью и нагрузкой на сервер. `pvpPollingJob` в MatchViewModel обеспечивает непрерывное получение ходов соперника, даже если MatchHomeViewModel закрыт. Exponential backoff защищает сервер при деградации.
