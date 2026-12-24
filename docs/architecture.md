# Как устроен NotRuStore

Приложение собрано в одном модуле `app`. Исходники находятся в [пакете `notrustore`](../app/src/main/java/notrustore).

| Пакет                                                        | За что отвечает                                                                                                                                |
|--------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------|
| [presentation](../app/src/main/java/notrustore/presentation) | Навигация, экраны Compose, обработка действий пользователя и состояние интерфейса.                                                             |
| [domain](../app/src/main/java/notrustore/domain)             | Модель AppInfo, сценарии работы с приложениями и контракт [AppRepository](../app/src/main/java/notrustore/domain/repository/AppRepository.kt). |
| [data](../app/src/main/java/notrustore/data)                 | Запросы к серверу через Retrofit, хранение в Room, преобразование DTO и записей базы в доменные модели, реализация репозитория.                |
| [di](../app/src/main/java/notrustore/di)                     | Модули Hilt, которые связывают интерфейсы с реализациями и создают зависимости для сети и базы данных.                                         |

## Откуда карточка получает данные

[AppDetailsViewModel](../app/src/main/java/notrustore/presentation/screens/appdetails/AppDetailsViewModel.kt) читает идентификатор приложения из `SavedStateHandle` по ключу `Routes.APP_ID_ARG`. В блоке `init` она запускает две корутины через методы `observeAppDetails()` и `getAppDetails()`.

1. **Подписка на базу.** [ObserveAppDetailsUseCase](../app/src/main/java/notrustore/domain/usecase/ObserveAppDetailsUseCase.kt) вызывает `repository.observeAppDetails(id)`. [AppDetailsDao](../app/src/main/java/notrustore/data/db/AppDetailsDao.kt) возвращает поток записей Room для этого ID. Репозиторий пропускает пустые значения и преобразует записи в `AppInfo`. Поэтому карточка может показать сохраненные данные еще до ответа сервера.
2. **Обновление с сервера.** [GetAppUseCase](../app/src/main/java/notrustore/domain/usecase/GetAppUseCase.kt) вызывает `repository.getApp(id)`. [AppRepositoryImpl](../app/src/main/java/notrustore/data/repository/AppRepositoryImpl.kt) получает DTO через [CatalogApi](../app/src/main/java/notrustore/data/network/CatalogApi.kt) по адресу `GET catalog/{id}` и преобразует его в `AppInfo`. ViewModel передает результат в [SaveAppDetailsUseCase](../app/src/main/java/notrustore/domain/usecase/SaveAppDetailsUseCase.kt). При записи в Room репозиторий сохраняет локальный признак избранного.
3. **Обновление экрана.** Когда Room присылает запись, ViewModel в `collect` создает или обновляет [`AppDetailsState.Content`](../app/src/main/java/notrustore/presentation/screens/appdetails/AppDetailsState.kt) в `MutableStateFlow`. Наружу она отдает `state` через `asStateFlow()`. [AppDetailsScreen](../app/src/main/java/notrustore/presentation/screens/appdetails/AppDetailsScreen.kt) вызывает `collectAsState()`. Изменение значения запускает рекомпозицию тех частей интерфейса, которые его читают. Экран выбирает загрузку, ошибку или содержимое.
4. **Снимки.** [AppDetailsContent](../app/src/main/java/notrustore/presentation/screens/appdetails/AppDetailsContent.kt) передает `appDetails.screenshotUrlList` в [ScreenshotsList](../app/src/main/java/notrustore/presentation/screens/appdetails/ScreenshotsList.kt). Адреса уже есть в карточке. Изображения по ним загружает Coil.

Запрос списка приложений через `getAppsUseCase()` нужен для похожих приложений и витрины. При его ошибке эти списки остаются пустыми. Ошибка загрузки или сохранения самой карточки переводит экран в `AppDetailsState.Error`.

## Как Hilt создает ViewModel

В `AppDetailsScreen` строка `val viewModel: AppDetailsViewModel = hiltViewModel()` запрашивает ViewModel для текущего экрана. Класс помечен `@HiltViewModel`, а его конструктор — `@Inject`. Hilt передает в него `SavedStateHandle` и объекты сценариев.

Например, для параметра `getAppUseCase` Hilt находит конструктор `GetAppUseCase` с аннотацией `@Inject`. Ему нужен `AppRepository`. Метод `bindAppRepository` в [RepositoryModule](../app/src/main/java/notrustore/di/RepositoryModule.kt) связывает интерфейс с `AppRepositoryImpl` через `@Binds`. Для конструктора реализации [NetworkModule](../app/src/main/java/notrustore/di/NetworkModule.kt) предоставляет `CatalogApi`, а [DatabaseModule](../app/src/main/java/notrustore/di/DatabaseModule.kt) предоставляет `AppDetailsDao` из базы Room.
