(function () {
  'use strict';

  var KEY_STOCK = 'cleartsundoku.stock';
  var KEY_DONE = 'cleartsundoku.done'; // {date: 'YYYY-MM-DD', count: n}

  var MESSAGES = [
    '積読は「未来の自分へのプレゼント」。1ページだけ開いてみましょう！',
    '買った時のワクワクを思い出して。今日はその続きを読む日です。',
    '1日10分で、1年に数十冊。小さな一歩が本棚を軽くします。',
    '積読があるのは、好奇心が元気な証拠。胸を張っていきましょう！',
    '全部読まなくてOK。まずは一番気になる1冊から。',
    '1章だけ読んで寝る。それだけで今日は大勝利です。',
    'あの本は、あなたが開く日をずっと待っています。',
    '読み終えた自分を想像してみて。きっと少し誇らしいはず。',
    '通勤・休憩のすき間時間が、読書タイムに早変わり！',
    '積み上げた本は、積み上げた可能性。ひとつずつ解放しましょう。'
  ];
  var MANY_MESSAGES = [
    'たくさんの積読、頼もしい！1冊読むたびに確実に減っていきます。',
    '山は一歩ずつ登るもの。薄い本から崩していきましょう！'
  ];

  var stockEl = document.getElementById('stock');
  var msgEl = document.getElementById('message');
  var doneEl = document.getElementById('done');
  var lastIndex = -1;

  function load(key) {
    try { return window.localStorage.getItem(key); } catch (e) { return null; }
  }
  function save(key, value) {
    try { window.localStorage.setItem(key, value); } catch (e) { /* 保存不可でも動作継続 */ }
  }

  function today() {
    var d = new Date();
    var m = ('0' + (d.getMonth() + 1)).slice(-2);
    var day = ('0' + d.getDate()).slice(-2);
    return d.getFullYear() + '-' + m + '-' + day;
  }

  function getDone() {
    var raw = load(KEY_DONE);
    try {
      var obj = JSON.parse(raw);
      if (obj && obj.date === today() && typeof obj.count === 'number') return obj.count;
    } catch (e) { /* 無視 */ }
    return 0;
  }
  function setDone(n) {
    save(KEY_DONE, JSON.stringify({ date: today(), count: n }));
    doneEl.textContent = n;
  }

  function getStock() {
    var n = parseInt(stockEl.value, 10);
    return isNaN(n) || n < 0 ? 0 : Math.min(n, 9999);
  }
  function setStock(n) {
    n = Math.max(0, Math.min(9999, n));
    stockEl.value = n;
    save(KEY_STOCK, String(n));
  }

  // 日本語版ウィキクォート（MediaWiki API、キー不要、CORS対応、CC BY-SA 4.0）
  var QUOTE_API = 'https://ja.wikiquote.org/w/api.php?action=query&generator=random&grnnamespace=0&grnlimit=5' +
    '&prop=revisions&rvprop=content&rvslots=main&format=json&formatversion=2&origin=*';
  var requestId = 0;

  function localCheer() {
    var pool = getStock() >= 10 ? MESSAGES.concat(MANY_MESSAGES) : MESSAGES;
    var i;
    do { i = Math.floor(Math.random() * pool.length); }
    while (pool.length > 1 && i === lastIndex);
    lastIndex = i;
    msgEl.textContent = pool[i];
  }

  function stripWiki(t) {
    return t
      .replace(/\[\[(?:[^\]|]*\|)?([^\]]*)\]\]/g, '$1')
      .replace(/'{2,}/g, '')
      .replace(/<[^>]*>/g, '')
      .replace(/\{\{[^}]*\}\}/g, '')
      .replace(/\s+/g, ' ')
      .trim();
  }

  // ウィキテキストの「* 名言 --[[人物]]」形式の行から名言を抽出
  function extractQuotes(wikitext) {
    var out = [];
    wikitext.split('\n').forEach(function (line) {
      var m = /^\*(?![*:])\s*(.+?)\s*[-－―]{1,2}\s*(.+)$/.exec(line);
      if (!m) return;
      var quote = stripWiki(m[1]);
      var author = stripWiki(m[2].split(/[『（(]/)[0]);
      if (quote.length < 8 || quote.length > 100) return;
      if (author.length < 1 || author.length > 20) return;
      if (!/[぀-ヿ一-鿿]/.test(quote)) return;
      if (/[\[\]{}|<>=]|https?:/.test(quote + author)) return;
      out.push({ quote: quote, author: author });
    });
    return out;
  }

  // 偉人の名言を無料API（日本語版ウィキクォート）から取得。失敗時はローカルの一言にフォールバック。
  function cheer() {
    var id = ++requestId;
    msgEl.textContent = '名言を取得中…';
    if (typeof fetch !== 'function') { localCheer(); return; }
    fetch(QUOTE_API)
      .then(function (res) {
        if (!res.ok) throw new Error('HTTP ' + res.status);
        return res.json();
      })
      .then(function (data) {
        if (id !== requestId) return;
        var pages = (data && data.query && data.query.pages) || [];
        var all = [];
        pages.forEach(function (p) {
          var rev = p.revisions && p.revisions[0];
          var text = rev && rev.slots && rev.slots.main && rev.slots.main.content;
          if (text) all = all.concat(extractQuotes(text));
        });
        if (!all.length) throw new Error('no quotes');
        var q = all[Math.floor(Math.random() * all.length)];
        msgEl.textContent = '「' + q.quote + '」 — ' + q.author;
      })
      .catch(function () {
        if (id !== requestId) return;
        localCheer();
      });
  }

  document.getElementById('plus').addEventListener('click', function () { setStock(getStock() + 1); });
  document.getElementById('minus').addEventListener('click', function () { setStock(getStock() - 1); });
  stockEl.addEventListener('change', function () { setStock(getStock()); });
  document.getElementById('cheer').addEventListener('click', cheer);
  document.getElementById('finish').addEventListener('click', function () {
    setDone(getDone() + 1);
    setStock(getStock() - 1);
    requestId++;
    msgEl.textContent = '読了おめでとう！積読がまた1冊減りました 🎉';
  });
  document.getElementById('reset').addEventListener('click', function () { setDone(0); });

  var saved = parseInt(load(KEY_STOCK), 10);
  setStock(isNaN(saved) ? 0 : saved);
  setDone(getDone());
})();
