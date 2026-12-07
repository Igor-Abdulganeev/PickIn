<h1>
  <img src="https://github.com/user-attachments/assets/f989c527-c9da-4e67-85c9-b6c7e4f36b9a" alt="ic_launcher_1024_rounded" width="48" height="48" align="absmiddle" />
  PickIn
</h1>

**PickIn** is an Android application for downloading photos and videos from Instagram posts and Reels.

The app extracts direct media links from public Instagram publications and allows you to download photos and videos either automatically or individually after previewing them.

Two versions are available: **Lite** and **Pro**. Both are free and provide the same core functionality. Pro additionally supports Instagram authentication and direct media sharing without downloading.

## Screenshots

<table>
<tr>
  <td><img width="300" alt="PickInScreenshots1" src="https://github.com/user-attachments/assets/cc968138-90ad-43b6-abdb-b0096c4e10f1" /></td>
  <td><img width="300" alt="PickInScreenshots2" src="https://github.com/user-attachments/assets/98740924-03a6-45ab-bf50-34598e9ed837" /></td>
  <td><img width="300" alt="PickInScreenshots3" src="https://github.com/user-attachments/assets/1d43ae16-c733-4bc9-a4fe-166efa3f5148" /></td>
  <td><img width="300" alt="PickInScreenshots4" src="https://github.com/user-attachments/assets/6ccc16a7-023a-4ccb-82d0-26937535200f" /></td>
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

Copyright © 2026 GorInIh.

See our [Privacy Policy](PRIVACY_POLICY.md).

This project is licensed under the **GNU General Public License v3.0** — see the [LICENSE](LICENSE) file for details.
