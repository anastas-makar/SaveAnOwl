# Настройка входа Google

## Google Cloud

1. Создайте проект в Google Cloud Console и настройте Google Auth Platform
   (Branding, Audience, Data Access). Для режима Testing добавьте тестовые аккаунты.
2. Создайте OAuth client типа Android для package name pro.progr.saveanowl и
   SHA-1 сертификата подписи. Для debug и release с разными ключами нужны
   отдельные Android clients. SHA-1 можно узнать командой gradlew signingReport.
   Для Google Play также зарегистрируйте SHA-1 сертификата Play App Signing,
   если он отличается от ключа локальной сборки.
3. Создайте OAuth client типа Web application. Его Client ID используйте
   как GOOGLE_WEB_CLIENT_ID в local.properties приложения и как
   google_web_client_id в конфигурации ключницы. Client secret в APK не нужен.

## Публикация

1. Опубликуйте AuthGoogle в репозиторий AuthGoogle как
   pro.progr:auth-google:0.1.0-alpha. Для сборки нужны пакеты AuthKit,
   AuthApi, Diagnostics, PersonalCrypto. Если репозитории приватные, настройте
   доступ к их GitHub Packages; workflow поддерживает секрет PACKAGES_TOKEN.
2. Примените патч ключницы из KeyService-Google и установите Composer-зависимость
   по инструкции в его README. Настройте маршруты Google так же, как VK.
3. В local.properties приложения добавьте:
   GOOGLE_WEB_CLIENT_ID=123456789-example.apps.googleusercontent.com
   Это Web Client ID, не Android Client ID. Остальные настройки приложения
   остаются в вашем local.properties.
4. Соберите приложение и проверьте вход, выход, удаление аккаунта и повторный
   вход. Проверьте запрет входа под другим аккаунтом на том же deviceId.

VK и Google создают отдельные аккаунты. Один и тот же email их не объединяет.
