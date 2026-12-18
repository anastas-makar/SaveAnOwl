# Спаси Сову (SaveAnOwl)

Android-приложение, в котором выполнение повседневных задач приносит бриллианты. Их можно потратить на развитие игрового мира: открывать мешочки с предметами, обустраивать дома, выращивать растения и заселять животных. Планировщиком можно пользоваться и без игры.

## Из чего состоит приложение

* **Flow** — компоненты календаря и навигации по датам, которые использует Todos.
* **Todos** — заметки, задачи с расписанием и наградами, календарь и учёт бриллиантов.
* **DiamondTimer** — таймер для сосредоточенной работы с наградой.
* **FallingDiamonds** — экран сундука с падающими бриллиантами.
* **OwlGame** — игровой мир: строительство, сад и пруд, животные, торговцы, квесты, экспедиции и крафт.
* **AuthVk** — вход через VK ID, работа с сессией и удаление аккаунта.

Это отдельные библиотеки. Приложение объединяет их в одном интерфейсе.

## Архитектура

Модуль `app` выступает как **Composition Root**: `SaveAnOwlApplication` создаёт общие зависимости, задаёт адреса сервисов и передаёт реализации в компоненты библиотек. Dagger 2 собирает компоненты, а `AppNavigation` связывает экраны через Jetpack Navigation. Интерфейсы контрактов позволяют модулям работать с общими данными без зависимости от конкретного экрана или реализации хранилища.

Например, `TodosComponent` предоставляет `AccumulateInterface` и `ExchangeInterface`. Таймер и сундук получают первый интерфейс для начисления и отображения бриллиантов; игровой модуль получает второй для обмена и списания. Реализация учёта находится в Todos.

Общие зависимости передаются явно: `Auth` из AuthVk реализует `AuthInterface`, `AndroidPersonalCrypto` реализует `PersonalCrypto`, а `TracerDiagnostics` — `Diagnostics`. При удалении аккаунта callback в `AuthVkConfig` позволяет приложению очистить локальные данные Todos и OwlGame и сбросить идентификатор устройства.

## Библиотеки и контракты

|Библиотека|Роль и основные связи|
|-|-|
|[Flow](https://github.com/anastas-makar/Flow)|Компоненты календаря на Jetpack Compose; используются в Todos.|
|[Todos](https://github.com/anastas-makar/Todos)|Планировщик и учёт бриллиантов. Предоставляет `AccumulateInterface` и `ExchangeInterface`; получает `AuthInterface`, `PersonalCrypto` и `Diagnostics`.|
|[FallingDiamonds](https://github.com/anastas-makar/FallingDiamonds)|Отображает сундук; получает `AccumulateInterface`.|
|[DiamondTimer](https://github.com/anastas-makar/DiamondTimer)|Таймер; получает `AccumulateInterface`.|
|[OwlGame](https://github.com/anastas-makar/OwlGame)|Игровой модуль; получает `ExchangeInterface`, `AuthInterface`, `PersonalCrypto` и `Diagnostics`.|
|[AuthVk](https://github.com/anastas-makar/AuthVk)|Реализует `AuthInterface` через `Auth`; предоставляет клиент API авторизации и использует `PersonalCrypto` и `Diagnostics`.|

Контракты и общие реализации вынесены в отдельные библиотеки:

|Библиотека|Назначение|
|-|-|
|[DiamondApi](https://github.com/anastas-makar/DiamondApi)|`AddDiamondsInterface`, `SpendDiamondsInterface`, `GetDiamondsCountInterface` и объединяющие их интерфейсы `AccumulateInterface`, `PurchaseInterface`, `ExchangeInterface`.|
|[AuthApi](https://github.com/anastas-makar/AuthApi)|`AuthInterface`: состояние авторизации, сессия и подпись запросов; также интерсепторы для HTTP.|
|[PersonalCrypto](https://github.com/anastas-makar/PersonalCrypto)|`PersonalCrypto`: шифрование и расшифровка данных на устройстве. Android-реализация подключается в приложении.|
|[Diagnostics](https://github.com/anastas-makar/Diagnostics)|`Diagnostics`: диагностические отметки и сообщения об обработанных неожиданных ошибках.|

## Диагностика и фоновые задачи

Приложение настраивает Tracer и передаёт адаптер `TracerDiagnostics` через контракт `Diagnostics`. Библиотеки не привязаны к Tracer напрямую. Адаптер передаёт диагностические отметки и отчёты об ошибках; при отправке отчёта он сохраняет стек вызовов, но удаляет исходное сообщение исключения и его причины, которые могут содержать пользовательские данные. В события нельзя включать токены, ключи и содержимое заметок.

Корутины и Flow используются для асинхронной работы и наблюдения за состоянием.

Для фоновой работы используется WorkManager. В `app` находятся:

* `AuthorizedTodoSynWorker` — синхронизация заметок;
* `AuthorizedGameSyncWorker` — синхронизация игрового мира;
* `AuthorizedAnimalArrivalWorker` — периодическая проверка появления животных.

Перед выполнением воркеры проверяют авторизацию и вызывают функции соответствующих библиотек. При возвращении приложения на передний план синхронизация также запускается из `MainActivity`. При выходе на фон приложение ставит задачи синхронизации в очередь.

## Локальная сборка

Нужны Android Studio с Android SDK 36 и JDK 17. Используйте Gradle Wrapper из репозитория.

### Доступ к пакетам

Зависимости проекта опубликованы в GitHub Packages. Укажите в пользовательском файле `\~/.gradle/gradle.properties` (в Windows: `%USERPROFILE%\\.gradle\\gradle.properties`):

```properties
gpr.user=YOUR\_GITHUB\_USERNAME
gpr.token=YOUR\_GITHUB\_TOKEN
```

Можно использовать переменные окружения `GITHUB\_USERNAME` и `GITHUB\_TOKEN`. Токену нужны `read:packages` и доступ к репозиториям пакетов. Репозитории и фильтры зависимостей настроены в `settings.gradle.kts`. После смены переменных окружения перезапустите Android Studio.

### Настройки приложения

В `local.properties` задайте адреса сервисов. Пример маршрутов:

```properties
KEY\_SERVICE\_BASE\_URL=https://keys.progr.pro/saveanowl/
AUTH\_API\_BASE\_URL=https://api.progr.pro/saveanowl/
OWL\_GAME\_API\_BASE\_URL=https://api.progr.pro/saveanowl/owlgame/
TODOS\_API\_BASE\_URL=https://api.progr.pro/saveanowl/todos/
```

Адреса должны использовать HTTPS и заканчиваться на `/`. AuthVk добавляет к `AUTH\_API\_BASE\_URL` путь `auth/logout`; поэтому базовый адрес здесь заканчивается на `/saveanowl/`. Для VK ID задайте `APP\_ID` и `CLIENT\_SECRET`; для интеграции Tracer — `TRACER\_PLUGIN\_TOKEN` и `TRACER\_APP\_TOKEN`. Для релизной подписи используются `RELEASE\_STORE\_FILE`, `RELEASE\_STORE\_PASSWORD`, `RELEASE\_KEY\_ALIAS` и `RELEASE\_KEY\_PASSWORD`. Не публикуйте токены, пароли и файл ключа подписи в репозитории.

После настройки выполните:

```bash
./gradlew :app:assembleDebug
```

В Windows: `gradlew.bat :app:assembleDebug`.

Подробнее о диагностике и ручной проверке — в [DIAGNOSTICS.md](DIAGNOSTICS.md).

