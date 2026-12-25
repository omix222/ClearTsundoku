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

  function cheer() {
    var pool = getStock() >= 10 ? MESSAGES.concat(MANY_MESSAGES) : MESSAGES;
    var i;
    do { i = Math.floor(Math.random() * pool.length); }
    while (pool.length > 1 && pool[i] === msgEl.textContent && i === lastIndex);
    lastIndex = i;
    msgEl.textContent = pool[i];
  }

  document.getElementById('plus').addEventListener('click', function () { setStock(getStock() + 1); });
  document.getElementById('minus').addEventListener('click', function () { setStock(getStock() - 1); });
  stockEl.addEventListener('change', function () { setStock(getStock()); });
  document.getElementById('cheer').addEventListener('click', cheer);
  document.getElementById('finish').addEventListener('click', function () {
    setDone(getDone() + 1);
    setStock(getStock() - 1);
    msgEl.textContent = '読了おめでとう！積読がまた1冊減りました 🎉';
  });
  document.getElementById('reset').addEventListener('click', function () { setDone(0); });

  var saved = parseInt(load(KEY_STOCK), 10);
  setStock(isNaN(saved) ? 0 : saved);
  setDone(getDone());
})();
