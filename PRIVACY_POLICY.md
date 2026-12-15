# Политика конфиденциальности / Privacy Policy

**Дата вступления в силу / Effective Date:** 7 декабря 2026 г. (December 7, 2026)

---

## 🇷🇺 Русская версия

Настоящая Политика конфиденциальности описывает, как мобильные приложения **PickIn Lite** и **PickIn
Pro** (далее — «Приложение»), разработанные **GorInIh**, обрабатывают и защищают информацию
пользователей.

### 1. Сбор и передача данных

Приложение не имеет собственных серверов (бэкенда), не использует рекламные сети и сторонние сервисы
аналитики. Разработчик **не собирает, не хранит на удалённых серверах и не передаёт третьим лицам**
ваши персональные данные, историю загрузок или статистику использования.

### 2. Данные авторизации и сессии (только для PickIn Pro)

* В версии **PickIn Lite** авторизация отсутствует.
* В версии **PickIn Pro** вход в аккаунт социальной сети является полностью добровольным и
  используется исключительно для получения доступа к закрытым публикациям, на которые подписан
  пользователь.
* Ввод логина и пароля происходит напрямую на официальной веб-странице социальной сети через
  встроенный системный компонент **WebView**. Приложение не перехватывает и не сохраняет ваш пароль.
* Для поддержания активной сессии технический токен авторизации (cookie) сохраняется **исключительно
  локально в памяти вашего устройства в зашифрованном виде** (с использованием стандартных средств
  криптографической защиты Android).
* Данные сессии хранятся локально на устройстве и используются исключительно для выполнения запросов
  приложения от имени пользователя. Они не передаются разработчику и не используются для аналитики или рекламы
  и **полностью удаляются** при нажатии кнопки выхода из аккаунта в настройках приложения, очистке данных
  приложения или его удалении с устройства.

### 3. Взаимодействие со сторонними сервисами

При вставке ссылки или использовании функции скачивания Приложение выполняет прямые сетевые запросы
с вашего устройства к серверам соответствующей социальной сети для получения медиафайлов. Эти
запросы регулируются политикой конфиденциальности самой социальной сети.

### 4. Разрешения устройства

Приложение запрашивает только минимально необходимые разрешения:

* **Доступ к интернету и состоянию сети (`INTERNET`, `ACCESS_NETWORK_STATE`)** — для загрузки
  медиафайлов по указанным ссылкам.

Скачанные фото и видео сохраняются в стандартную директорию загрузок (`Download/PickInSave/`) с
использованием системного API Android (MediaStore), что не требует предоставления приложению доступа
ко всему хранилищу устройства.

### 5. Контакты

Исходный код Приложения открыт и распространяется под лицензией **GNU GPL v3.0**. По всем вопросам,
связанным с конфиденциальностью, вы можете связаться с разработчиком через раздел **Issues** в
официальном репозитории проекта на GitHub.

---

## 🇺🇸 English Version

This Privacy Policy explains how the **PickIn Lite** and **PickIn Pro** mobile applications
(hereinafter referred to as the "App"), developed by **GorInIh**, handle and protect user
information.

### 1. Data Collection and Sharing

The App does not operate its own backend servers, nor does it integrate third-party advertising
networks or analytics SDKs. The developer **does not collect, store on remote servers, or share with
third parties** any personal data, download history, or usage analytics.

### 2. Authentication and Session Data (PickIn Pro Only)

* **PickIn Lite** does not include any login or authentication features.
* In **PickIn Pro**, signing in to a social media account is strictly optional and is used solely to
  access private posts that the user is authorized to view.
* Credentials are entered directly on the official login webpage of the social media service via the
  system **WebView** component. The App neither intercepts nor stores your password.
* To maintain an active session, technical session tokens (cookies) are stored **exclusively locally
  on your device in encrypted form** using standard Android cryptographic mechanisms.
* Session data is stored locally on the device and used exclusively to perform app requests on behalf of the user.
  It is not transmitted to the developer or used for analytics or advertising and is **permanently
  deleted** when you log out within the App, clear the App's data, or uninstall the App.

### 3. Third-Party Services

When you paste a link or initiate a download, the App sends direct network requests from your device
to the respective social media servers to fetch the media files. Such interactions are governed by
the privacy policy of that third-party service.

### 4. App Permissions

The App requests only essential permissions:

* **Internet & Network State Access (`INTERNET`, `ACCESS_NETWORK_STATE`)** — required to fetch and
  download media files.

Downloaded photos and videos are saved to the standard downloads directory (`Download/PickInSave/`)
using the native Android MediaStore API, which does not require broad storage access permissions.

### 5. Contact Information

The App's source code is open-source under the **GNU GPL v3.0** license. If you have any questions
regarding this Privacy Policy, please contact the developer via the **Issues** section of the
official GitHub repository.
