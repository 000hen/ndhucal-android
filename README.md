# 東華日曆

東華日曆是一款 Android 應用程式，讓你快速掌握國立東華大學行事曆上正在進行與即將到來的行程，
例如選課、考試、繳費與放假。

- **現在**：顯示目前是學期第幾週、最迫近的行程，以及其他進行中與接下來的行程，並倒數剩餘天數。
- **月曆**：以月或週檢視行程，點選日期可查看當天的安排，也可依分類篩選。
- **收藏**：集中查看你標記的行程，由近到遠排列。

行事曆會快取在裝置上，離線時仍可查看上次載入的內容。介面與行程名稱支援中文與英文，版面也會
配合手機、平板與摺疊裝置調整。

<a href="https://play.google.com/store/apps/details?id=one.muisnowdevs.apps.ndhucalendar"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/zh-tw_badge_web_generic.png" alt="Google Play 立即下載" height="80"></a>

> 資料來自[國立東華大學行事曆](https://sys.ndhu.edu.tw/AA/calendar/)。本應用程式並非學校官方軟體，與東華大學無關。

## 安裝

也可以從[最新版本](https://github.com/000hen/ndhucal-android/releases/latest)下載適合裝置的 APK，開啟檔案後，依 Android 提示允許
瀏覽器或檔案管理員安裝應用程式。裝置需執行 Android 8.0 或更新版本。

- `ndhucalendar-arm64-v8a.apk` — 多數現行 Android 手機與平板
- `ndhucalendar-armeabi-v7a.apk` — 較舊的 32 位元 ARM 裝置
- `ndhucalendar-x86_64.apk` 或 `ndhucalendar-x86.apk` — Intel 裝置與模擬器

每個版本也會附上 `SHA256SUMS.txt`。請在下載檔案所在的目錄執行以下指令以驗證檔案：

```sh
sha256sum --check SHA256SUMS.txt
```

## 建置

你需要 Android SDK、Android NDK、JDK 21、Rust 與 `cargo-ndk`。請先初始化 Rust submodule，
再安裝四種 Android Rust targets：

```sh
git submodule update --init --recursive
cargo install cargo-ndk --locked
rustup target add aarch64-linux-android armv7-linux-androideabi i686-linux-android x86_64-linux-android
```

在專案根目錄建立 `local.properties`，指定 Android SDK 的位置：

```properties
sdk.dir=/path/to/android/sdk
```

建置時會自動以 `cargo ndk` 編譯 `rust/ndhucal-rs` 中的解析程式庫。你可以在 Android Studio
中開啟並執行專案，也可以使用命令列建置。在 POSIX shell 中使用 `./gradlew`，在 PowerShell
中則使用 `gradlew.bat`：

```sh
./gradlew assembleDebug   # 建置偵錯版 APK
./gradlew installDebug    # 建置並安裝至已連線的裝置
```

## 發布

發布 GitHub Release 時，GitHub Actions 會自動建置並簽署各架構的 APK 與供上傳 Google Play 的 AAB，
並附加至該版本。每個版本都必須使用相同的簽署憑證，否則使用者無法直接更新。

## 授權條款

本專案採用 [MIT License](LICENSE) 授權。
