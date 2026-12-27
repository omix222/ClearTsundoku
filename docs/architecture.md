# アーキテクチャ

ClearTsundoku は Java で書かれ、TeaVM で WebAssembly GC にコンパイルされた静的シングルページアプリです（`java/` 配下がソース、`wasm/` にビルド成果物をコミット）。ブラウザだけで動作し、サーバー側の処理はありません。

## 全体構成

```mermaid
flowchart LR
  User[ユーザー] --> UI[index.html / style.css]
  UI --> App[Java→wasm<br/>Main.java / Logic.java]
  App <--> LS[(localStorage)]
  App -- fetch --> Wiki[ja.wikiquote.org<br/>MediaWiki API]
  App -. 失敗時 .-> Local[内蔵メッセージ]
```

| ファイル | 役割 |
| --- | --- |
| `index.html` | 3つのカード（積読冊数 / 一言 / 今日の完了回数）の DOM 定義 |
| `style.css` | 見た目の定義 |
| `java/.../Main.java` | 状態管理、イベント処理、XHRでのAPI取得、localStorage（TeaVM JSO） |
| `java/.../Logic.java` | 名言抽出・乱数選択・冊数の丸めなどの純粋ロジック（JUnitテスト付き） |
| `wasm/*` | ビルド済みwasmとTeaVMランタイム/ローダー |

## 状態管理と永続化

状態は DOM（入力欄・表示要素）と localStorage で保持します。

| キー | 値 | 備考 |
| --- | --- | --- |
| `cleartsundoku.stock` | 積読冊数（文字列） | 0〜9999 に丸める |
| `cleartsundoku.done` | `YYYY-MM-DD:n` | 保存日が今日でなければ 0 として扱う（日付変更で自動リセット） |

localStorage が使えない環境でも例外を握りつぶして動作を継続します（`load` / `save`）。

## 主な処理フロー

### 名言の取得（`cheer`）
1. 「名言を取得中…」を表示し、リクエストIDをインクリメント。
2. ウィキクォート日本語版の MediaWiki API（`generator=random`、5ページ、`origin=*` で CORS 対応）を `XMLHttpRequest` で取得。
3. 各ページのウィキテキストから `* 名言 -- 人物` 形式の行を正規表現で抽出（`extractQuotes`）。マークアップ除去は `stripWiki`。長さ・文字種・記号によるフィルタで品質を担保。
4. 候補からランダムに1件を `「名言」 — 人物` として表示。
5. 失敗・候補なし・は `localCheer` で内蔵メッセージにフォールバック（積読10冊以上なら専用メッセージも候補に追加。直前と同じ文言は避ける）。

古いレスポンスの上書きを防ぐため、`requestId` を比較して最新のリクエストのみ反映します。「読み終えた」押下時もインクリメントして取得中の結果を破棄します。

### 読了（`finish`）
完了回数 +1 → 積読 -1（下限0）→ お祝いメッセージ表示。

## 外部サービスとライセンス
- ja.wikiquote.org（MediaWiki API、キー不要）。コンテンツは CC BY-SA 4.0。
- 外部CDNは使用しません（ランタイムはリポジトリ同梱）。

## デプロイ
リポジトリ直下の静的ファイルを GitHub Pages で配信します。`.nojekyll` により Jekyll 処理を無効化しています。
