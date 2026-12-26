# ROOM NOTIFY

Android向けの通知表示スマートディスプレイです。

## 現在の機能
- 大きなデジタル時計
- 他のアプリから届いた通知の取得（Androidの通知アクセス許可が必要）
- 新着通知を約10秒間カード表示
- 10秒経過後、タイムラインへ移動
- 通知履歴は端末内のアプリ専用領域に保存（最大100件）

## APKの作り方（無料）
GitHubの「Actions」から「Android APK」を選び、「Run workflow」を実行します。完了後、実行結果の「Artifacts」から `ROOM-NOTIFY-debug` をダウンロードできます。

## 初回設定
1. APKをAndroid端末にインストールします。
2. ROOM NOTIFYを開き、「通知アクセス設定」を押します。
3. Androidの設定画面で「ROOM NOTIFY 通知読み取り」を許可します。
4. アプリに戻ると、他のアプリの通知が表示されます。

通知の読み取り許可はAndroidの設定からいつでも解除できます。通知内容は外部サーバーへ送信せず、端末内に保存します。

## 開発メモ
- Android minSdk: 28（Android 9）
- Kotlin / Jetpack Compose
- APKビルド: GitHub Actions
- サーバー契約・有料APIは不要

※ 天気表示は次の実装段階です。現時点では表示枠のみです。
