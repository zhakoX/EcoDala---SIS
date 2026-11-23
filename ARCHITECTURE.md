# Карта проекта EcoDala

Откройте app/src/main/java/com/ecodala. В проекте один модуль app.

| Папка | Что здесь искать |
| --- | --- |
| MainActivity.kt | Запуск приложения, тема, инициализация локального состояния |
| data/local | Сохранение профиля и истории на устройстве |
| data/remote | Запрос Overpass и резервные точки Алматы |
| data/dummy | Исходные демонстрационные данные |
| data/repository | Реализации репозиториев, получение и преобразование данных |
| domain/model | Модели и правила расчётов без Android и Compose |
| domain/repository | Контракты доступа к данным |
| domain/usecase | Операции бизнес-логики |
| presentation/<раздел> | Screen, Route, ViewModel и состояние конкретного раздела |
| core/navigation | Маршруты, граф переходов, пункты нижней навигации |
| core/ui | Общие компоненты, тема, адаптивные размеры и визуальные настройки |
| core/localization | Переводы |
| core/settings | Настройки приложения |
| core/logging | Логирование |

## Как найти нужный экран

presentation/home — главная; map — карта и карточка пункта; submit — сдача отходов;
leaderboard — рейтинг; profile — профиль, история, настройки и поддержка;
achievements — достижения; challenges — задания; tree — дерево;
waste_photo — съёмка фото в форме сдачи; splash — стартовый экран.

Внутри раздела:
- XxxScreen.kt: Route связывает ViewModel с экраном, Screen отображает состояние и вызывает callbacks.
- XxxViewModel.kt: состояние экрана, обработка действий и загрузка данных.

Не создавайте дополнительную папку presentation внутри каждого раздела.
Общий компонент размещайте в core/ui/components, а компонент одного экрана оставляйте рядом с экраном.

## Зависимости

presentation → domain ← data

domain не импортирует data, Android или Compose.
Иконки и цвета WasteType находятся в core/ui/model/WasteTypeVisuals.kt.
Число завершённых заданий приходит в use case через PointsEconomyRepository.
EcoDalaApplication запускает Koin. В di/NetworkModule.kt находятся OkHttpClient, Retrofit и OverpassApi. В di/AppModule.kt зарегистрированы репозитории, сценарии и ViewModel.

Экран карты получает MapViewModel через koinViewModel(). MapViewModel принимает RecyclingPointsRepository, а Koin передаёт ему OverpassRecyclingPointsRepository с OverpassApi. Карта и детали используют один экземпляр этого репозитория. LocalEcoRepository отдельно хранит прогресс и избранное.

Пример для защиты: экран карты передаёт нажатия в `MapViewModel` и читает её `StateFlow`. При открытии карты ViewModel запрашивает точки Алматы. Retrofit получает JSON от Overpass, репозиторий превращает его в список точек. Если сеть недоступна, карта показывает сохранённые точки и кнопку «Повторить».

Фото отображается в форме сдачи и хранится в памяти ViewModel. История заявок и избранное хранятся в DataStore. Форма поддержки демонстрационная, сообщения остаются в приложении.

## Тесты и проверка

app/src/test/java/com/ecodala повторяет структуру production-кода.
Общие средства тестирования находятся в core/testing.

Команда: gradlew.bat :app:assembleDebug :app:testDebugUnitTest

При добавлении функции: модель/контракт в domain → реализация в data → экран и ViewModel в presentation → маршрут в core/navigation.
