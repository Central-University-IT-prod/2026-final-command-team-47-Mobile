# ADR-003: Retrofit + OkHttp как сетевой стек

## Статус
Принято

## Контекст

Нужен HTTP-клиент для трёх REST-сервисов. Требования: перехватчики для auth и логирования, удобная сериализация JSON, поддержка нескольких base URL.

## Решение

Retrofit 2.11.0 поверх OkHttp 4.12.0 с Kotlin Serialization (kotlinx.serialization 1.7.3) в качестве конвертера.

## Причины

- **Retrofit** — де-факто стандарт Android REST; декларативные интерфейсы (`@GET`, `@POST`, `@Header`) читаются как документация
- **OkHttp Interceptor** — цепочка интерцепторов (`AuthInterceptor` → `TokenRefreshInterceptor` → `DebugLogInterceptor` → `MockInterceptor`) позволяет добавлять поведение без изменения кода API-интерфейсов
- **Kotlin Serialization** — нативная поддержка Kotlin data class, `@SerialName`, nullable fields; компилируется в KSP без reflection
- **Несколько Retrofit-инстансов** через Hilt-квалификаторы (`@MatchRetrofit`, `@CardsRetrofit`, `@PlayerRetrofit`) — три сервиса используют разные base URL без конфигурационных конфликтов

## Компромиссы

- Retrofit не поддерживает WebSocket из коробки — для получения ходов соперника в PvP требуется либо polling (текущее решение), либо OkHttp WebSocket напрямую
- `TokenRefreshInterceptor` вынужден использовать `ReentrantLock` (а не `Mutex`) потому что OkHttp вызывает `intercept()` из blocking threads, а не из coroutine context

## Альтернативы, которые отклонили

- **Ktor Client** — более идиоматичен для корутин, но менее распространён в Android-проектах; экосистема плагинов меньше; команда знакома с Retrofit
- **Volley** — устаревший, нет нативной поддержки Kotlin Serialization и корутин
