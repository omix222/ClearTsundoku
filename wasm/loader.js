// TeaVM でビルドした Java(WebAssembly GC) アプリを起動するローダー
TeaVM.wasmGC.load('./wasm/cleartsundoku.wasm')
  .then(function (teavm) { return teavm.exports.main([]); })
  .catch(function (e) {
    var el = document.getElementById('message');
    if (el) el.textContent = 'このブラウザは WebAssembly GC に対応していません。最新の Chrome / Edge / Firefox / Safari をお使いください。';
    console.error(e);
  });
