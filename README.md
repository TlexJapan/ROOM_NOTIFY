# ROOM NOTIFY

Android向けの通知表示スマートディスプレイです。

## 現在の機能
- 大きなデジタル時計
- 他のアプリから届いた通知の取得（Androidの通知アクセス許可が必要）
- 新着通知を約10秒間カード表示
- 10秒経過後、タイムラインへ移動
- 通知履歴は端末内のアプリ専用領域に保存（最大100件）
- 端末の概算位置情報を使った現在地の天気・気温表示

## APKの作り方（無料）
GitHubの「Actions」から「Android APK」を選び、「Run workflow」を実行します。完了後、実行結果の「Artifacts」から `ROOM-NOTIFY-debug` をダウンロードできます。

## 初回設定
1. APKをAndroid端末にインストールします。
2. ROOM NOTIFYを開き、「通知アクセス設定」を押します。
3. Androidの設定画面で「ROOM NOTIFY 通知読み取り」を許可します。
4. 天気欄の「更新」を押し、位置情報の許可を求められたら許可します。
5. 端末の位置情報とインターネット接続をONにすると、現在地の天気が表示されます。

通知内容は外部サーバーへ送信せず、端末内に保存します。天気取得では現在地の緯度・経度をOpen-Meteoへ送信して天気データを取得します。位置情報の許可はAndroidの設定からいつでも解除できます。

## 開発メモ
- Android minSdk: 28（Android 9）
- Kotlin / Jetpack Compose
- 天気API: Open-Meteo（非商用の個人利用は無料・APIキー不要）
- APKビルド: GitHub Actions
- サーバー契約不要

天気データ提供：Open-Meteo（CC BY 4.0）
https://open-meteo.com/
