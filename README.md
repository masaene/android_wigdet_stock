# 配当メモ

銘柄の配当情報を集約する Android アプリ（Android 8.0 以上）。現在の対象は日清製粉グループ本社（2002）のみ。

- アプリ画面：1株当たり配当金、増配内容のサマリ、今後の見通し
- ウィジェット：配当金のみ

**現在表示されるのはサンプルデータで、実際の配当ではない。** 取得処理は未実装。

## 構成

| 場所 | 役割 |
|---|---|
| `data/DividendSource.kt` | 取得元のインターフェースと仮実装 `StubDividendSource` |
| `data/DividendRepository.kt` | 取得 → 保存 → ウィジェット更新。取得元の差し替えはここ |
| `data/DividendSummary.kt` | 前期比の計算と要約文の組み立て |
| `ui/` | アプリ画面（Compose） |
| `widget/` | ホーム画面ウィジェット |

## 取得処理を実装するときのメモ

日清製粉の決算短信ページ（https://www.nisshin.com/ir/reference/settlement/ ）の HTML には PDF へのリンクがない。
一覧は外部サービス irpocket の JavaScript が `https://xml.irpocket.com/2002/JS/ir-settle-all.js` から読み込んでいる
（設定ファイルから組み立てた URL で、中身は未確認）。
通信を行う際は、マニフェストへの `INTERNET` 権限と `RefreshWorker` へのネットワーク条件の追加が必要。

## ビルド

```
./gradlew assembleDebug testDebugUnitTest
```
