# ClearTsundoku（積読解消アプリ）

積読が溜まってきたときに、気分があがる一言をくれるアプリです。
公開URL: https://omix222.github.io/ClearTsundoku/

## 機能
- 積読の冊数管理（＋／－ ボタンまたは直接入力。0〜9999、localStorage に保存）
- 名言の取得（日本語版ウィキクォートから取得。失敗時は内蔵の一言にフォールバック）
- 「1冊読み終えた！」で今日の完了回数を +1、積読を -1
- 今日の完了回数の保存（日付が変わると 0 に戻る）と手動リセット

## 使い方
1. 公開URL、または `index.html` をローカルHTTPサーバー経由で開きます（wasm 読み込みのため `file://` は不可。例: `python3 -m http.server`）。
2. 「いまの積読の冊数」を ＋／－ または直接入力で設定します。
3. 「気分があがる一言をもらう」を押すと、日本語の名言が表示されます（無料の公開API [ウィキクォート日本語版](https://ja.wikiquote.org/)（MediaWiki API、キー不要、[CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/deed.ja)）から取得）。取得に失敗した場合は、読書を促す内蔵の一言（10冊以上だと専用の一言も）が表示されます。
4. 1冊読み終えたら「1冊読み終えた！」を押すと、今日の完了回数が +1 され、積読が1冊減ります。
5. 「今日の完了回数」は端末のブラウザ（localStorage）に保存され、再読み込みしても残ります。日付が変わると 0 に戻ります。「今日の回数をリセット」で手動リセットもできます。

## ファイル構成
| パス | 説明 |
| --- | --- |
| `index.html` | 画面の構造 |
| `style.css` | スタイル |
| `java/` | Javaソース（Maven + TeaVM）。`Logic.java`=純粋ロジック、`Main.java`=UI・API・localStorage |
| `wasm/cleartsundoku.wasm` | Javaをビルドした WebAssembly GC バイナリ（コミット済み） |
| `wasm/wasm-gc-runtime.min.js`, `wasm/loader.js` | TeaVM ランタイムと起動ローダー |
| `.nojekyll` | GitHub Pages で Jekyll 処理を無効化 |
| `docs/architecture.md` | アーキテクチャ解説 |
| `.github/workflows/claude.yml` | Claude Code 連携ワークフロー |

外部ライブラリ・CDNは不使用です。外部通信は名言取得（ja.wikiquote.org、キー不要）のみです。

## 公開
ビルド済みの `wasm/cleartsundoku.wasm` をコミットしているため、GitHub Pages でそのまま公開できます。

## ビルド（Java 21+ / Maven）
```sh
cd java && mvn package        # テスト実行 + wasm 生成（java/target/wasm/）
cp target/wasm/cleartsundoku.wasm ../wasm/
```
Java を [TeaVM](https://teavm.org/) で WebAssembly GC にコンパイルしています。WasmGC 対応ブラウザ（最新の Chrome / Edge / Firefox / Safari）が必要です。

## ドキュメント
- [アーキテクチャ](docs/architecture.md)
