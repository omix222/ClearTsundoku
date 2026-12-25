# ClearTsundoku（積読解消アプリ）

積読が溜まってきたときに、気分があがる一言をくれるアプリです。
公開URL: https://omix222.github.io/ClearTsundoku/

## 使い方
1. `index.html` をブラウザで開きます（ビルド不要）。
2. 「いまの積読の冊数」を ＋／－ または直接入力で設定します。
3. 「気分があがる一言をもらう」を押すと、日本語の名言が表示されます（無料の公開API [ウィキクォート日本語版](https://ja.wikiquote.org/)（MediaWiki API、キー不要、[CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/deed.ja)）から取得）。取得に失敗した場合は、読書を促す内蔵の一言（10冊以上だと専用の一言も）が表示されます。
4. 1冊読み終えたら「1冊読み終えた！」を押すと、今日の完了回数が +1 され、積読が1冊減ります。
5. 「今日の完了回数」は端末のブラウザ（localStorage）に保存され、再読み込みしても残ります。日付が変わると 0 に戻ります。「今日の回数をリセット」で手動リセットもできます。

## 構成
`index.html` / `style.css` / `app.js` のみ。外部ライブラリ・CDNは不使用です。名言の取得にのみ外部API（ja.wikiquote.org、キー不要）を使用します。
