# PickIn

**PickIn** is an Android application for downloading photos and videos from Instagram posts and Reels.

The app extracts direct media links from public Instagram publications and allows you to download photos and videos either automatically or individually after previewing them.

Two versions are available: **Lite** and **Pro**. Both are free and provide the same core functionality. Pro additionally supports Instagram authentication and direct media sharing without downloading.

## Screenshots

<table>
  <tr><img width="200" alt="PickInScreenshots1" src="https://github.com/user-attachments/assets/0b3832eb-2a11-4e5c-9ee4-dbc5e3d545a3" />

    <td><img src="https://github.com/user-attachments/assets/07efcb90-dc9f-47b3-a225-bd7b82d57c4f" width="200" alt="холст_1"></td>
    <td><img src="https://github.com/user-attachments/assets/4684f2b5-1219-48d9-8d37-57689923f34f" width="200" alt="холст_2"></td>
    <td><img src="https://github.com/user-attachments/assets/3d708eeb-947d-42b1-8105-4e71209fc62f" width="200" alt="холст_3"></td>
    <td><img src="https://github.com/user-attachments/assets/0119ad50-a6ab-4abd-a57c-22bae81a0f72" width="200" alt="холст_4"></td>
  </tr>
</table>

## Features

- **Instagram link handling**

  - Receive shared links directly from Instagram using Android's Share menu.
  - Paste links from the clipboard.
  - Enter publication URLs manually.

- **Media extraction**

  - Extract photos and videos from Instagram posts.
  - Extract photos and videos from Reels.
  - Retrieve individual media URLs, including items from carousel publications.

- **Automatic downloading**

  - Download all available media automatically.
  - Choose the content type:
    - All — photos and videos.
    - Photos — images only.
    - Videos — videos only.

- **Manual downloading**

  - Preview extracted media before downloading.
  - Select individual photos and videos.
  - Long-press an image to open it in full-screen preview.

- **Download organization**

  - Downloaded files are saved to the device's Downloads directory.
  - Separate folders are created for each Instagram author.

## Lite vs Pro

Both versions are free and have identical core functionality.

| Feature                                    | Lite | Pro |
| ------------------------------------------ | :--: | :-: |
| Public posts                               |   ✓  |  ✓  |
| Reels                                      |   ✓  |  ✓  |
| Photo downloading                          |   ✓  |  ✓  |
| Video downloading                          |   ✓  |  ✓  |
| Automatic downloading                      |   ✓  |  ✓  |
| Manual preview and selection               |   ✓  |  ✓  |
| Full-screen image preview                  |   ✓  |  ✓  |
| Instagram authentication                   |   —  |  ✓  |
| Access to private posts                    |   —  |  ✓  |
| Share individual media without downloading |   —  |  ✓  |

### Pro additional features

**Instagram authentication**

Pro supports logging into an Instagram account. After successful authentication, session cookies are used in subsequent requests, allowing access to publications available to the authenticated account, including posts from private profiles when the account has permission to view them.

Authentication can be refreshed or removed at any time in the application settings.

**Direct media sharing**

Instagram normally shares a link to a publication. PickIn Pro can share the actual extracted photo or video directly with other applications, such as messengers, without first saving the media to the device.

## How to use

1. Open Instagram and find a post or Reel.
2. Tap **Share** and select PickIn, or copy the link and paste it into PickIn.
3. Alternatively, enter the publication URL manually.
4. Choose how to process the publication:
   - **Automatic download** — downloads media immediately according to the selected content filter.
   - **Preview** — loads media thumbnails and lets you choose individual files.
5. In preview mode:
   - Short tap — select a media file for downloading.
   - Long press — open an image in full-screen preview.
   - In Pro, media can also be shared directly with other applications.

### Download location

Downloaded files are stored in:

`Download/PickInSave/`

Each author has a separate subfolder named using their Instagram username and profile name.

Example:

`Download/PickInSave/ivanov (Ivan Ivanov)/`

## Settings

PickIn provides several options to customize the downloading process:

- **Download mode:** Automatic download or Preview.
- **Media filter:** All, Photos, or Videos.
- **Preview processing:** Automatic thumbnail loading can be disabled. In this case, thumbnails are loaded only after pressing the Process Publication button.

## Limitations

- Only Instagram posts and Reels are supported.
- Instagram Stories are not supported.
- Lite works with public publications only.
- Access to private publications requires Pro and a valid authenticated Instagram session.
- PickIn is not a VPN and does not bypass regional restrictions. If Instagram is unavailable in your region, an external VPN service may be required.

## Tech Stack

PickIn is built using modern Android development technologies.

| Category                 | Technologies                  |
| ------------------------ | ----------------------------- |
| Language                 | Kotlin                        |
| UI                       | Jetpack Compose, Material 3   |
| Networking               | Ktor Client, OkHttp           |
| Dependency Injection     | Koin                          |
| Image Loading            | Coil 3                        |
| Background Processing    | WorkManager                   |
| Data Storage             | DataStore Preferences         |
| Web Integration          | Android WebKit                |
| Asynchronous Programming | Kotlin Coroutines             |
| Serialization            | Kotlinx Serialization         |
| Collections              | Kotlinx Immutable Collections |
| Architecture             | MVVM                          |

### Main dependencies

- Kotlin 2.2.10
- Android Gradle Plugin 9.4.1
- Jetpack Compose BOM 2026.02.01
- Ktor 3.6.0
- Koin 4.2.2
- Coil 3.4.0
- AndroidX WorkManager 2.12.0
- AndroidX WebKit 1.18.0
- AndroidX DataStore 1.3.0

## Privacy

PickIn Lite does not require Instagram authentication.

PickIn Pro uses Instagram session cookies to make authenticated requests. These cookies are used to access content available to the authenticated account.

The application does not need Google Play Services to perform its core functionality.

## Disclaimer

PickIn is an independent third-party application and is not affiliated with, endorsed by, or officially associated with Instagram or Meta.

Instagram is a trademark of Meta Platforms, Inc.

Users are responsible for complying with Instagram's terms of service, applicable copyright laws, and the rights of content owners when downloading or sharing media.

## License

© 2026 GorInIh. All rights reserved.

The source code is available on [GitHub](https://github.com/Igor-Abdulganeev/PickIn).
