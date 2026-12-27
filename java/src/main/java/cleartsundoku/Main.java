package cleartsundoku;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;
import org.teavm.jso.ajax.XMLHttpRequest;
import org.teavm.jso.browser.Storage;
import org.teavm.jso.browser.Window;
import org.teavm.jso.core.JSArray;
import org.teavm.jso.core.JSString;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;
import org.teavm.jso.json.JSON;

/** ブラウザ（WebAssembly）上で動く積読解消アプリのエントリポイント。 */
public final class Main {
    private static final String KEY_STOCK = "cleartsundoku.stock";
    private static final String KEY_DONE = "cleartsundoku.done"; // "YYYY-MM-DD:count"
    private static final String QUOTE_API = "https://ja.wikiquote.org/w/api.php?action=query&generator=random"
        + "&grnnamespace=0&grnlimit=5&prop=revisions&rvprop=content&rvslots=main"
        + "&format=json&formatversion=2&origin=*";

    private static HTMLDocument doc;
    private static HTMLInputElement stockEl;
    private static HTMLElement msgEl;
    private static HTMLElement doneEl;
    private static int lastIndex = -1;
    private static int requestId = 0;

    interface Page extends JSObject {
        @JSProperty JSArray<Revision> getRevisions();
    }
    interface Revision extends JSObject {
        @JSProperty Slots getSlots();
    }
    interface Slots extends JSObject {
        @JSProperty Slot getMain();
    }
    interface Slot extends JSObject {
        @JSProperty JSString getContent();
    }
    interface Query extends JSObject {
        @JSProperty JSArray<Page> getPages();
    }
    interface Response extends JSObject {
        @JSProperty Query getQuery();
    }

    @JSBody(params = {}, script = "return Math.random();")
    private static native double random();

    @JSBody(params = {}, script = "var d=new Date();"
        + "return d.getFullYear()+'-'+('0'+(d.getMonth()+1)).slice(-2)+'-'+('0'+d.getDate()).slice(-2);")
    private static native String today();

    @JSBody(params = {"key"}, script = "try{return window.localStorage.getItem(key);}catch(e){return null;}")
    private static native String load(String key);

    @JSBody(params = {"key", "value"}, script = "try{window.localStorage.setItem(key,value);}catch(e){}")
    private static native void save(String key, String value);

    public static void main(String[] args) {
        doc = Window.current().getDocument();
        stockEl = (HTMLInputElement) doc.getElementById("stock");
        msgEl = doc.getElementById("message");
        doneEl = doc.getElementById("done");

        doc.getElementById("plus").addEventListener("click", e -> setStock(getStock() + 1));
        doc.getElementById("minus").addEventListener("click", e -> setStock(getStock() - 1));
        stockEl.addEventListener("change", e -> setStock(getStock()));
        doc.getElementById("cheer").addEventListener("click", e -> cheer());
        doc.getElementById("finish").addEventListener("click", e -> {
            setDone(getDone() + 1);
            setStock(getStock() - 1);
            requestId++;
            msgEl.setTextContent("読了おめでとう！積読がまた1冊減りました 🎉");
        });
        doc.getElementById("reset").addEventListener("click", e -> setDone(0));

        setStock(Logic.parseStock(load(KEY_STOCK)));
        setDone(getDone());
    }

    private static int getStock() {
        return Logic.parseStock(stockEl.getValue());
    }

    private static void setStock(int n) {
        n = Logic.clampStock(n);
        stockEl.setValue(String.valueOf(n));
        save(KEY_STOCK, String.valueOf(n));
    }

    private static int getDone() {
        String raw = load(KEY_DONE);
        if (raw == null) return 0;
        int i = raw.indexOf(':');
        if (i < 0 || !raw.substring(0, i).equals(today())) return 0;
        try {
            return Math.max(0, Integer.parseInt(raw.substring(i + 1)));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static void setDone(int n) {
        save(KEY_DONE, today() + ":" + n);
        doneEl.setTextContent(String.valueOf(n));
    }

    private static void localCheer() {
        String[] pool = Logic.pool(getStock());
        lastIndex = Logic.pickIndex(pool.length, lastIndex, random());
        msgEl.setTextContent(pool[lastIndex]);
    }

    private static void cheer() {
        final int id = ++requestId;
        msgEl.setTextContent("名言を取得中…");
        XMLHttpRequest xhr = XMLHttpRequest.create();
        xhr.open("GET", QUOTE_API);
        xhr.setOnReadyStateChange(() -> {
            if (xhr.getReadyState() != XMLHttpRequest.DONE || id != requestId) return;
            try {
                if (xhr.getStatus() != 200) throw new IllegalStateException("HTTP " + xhr.getStatus());
                Response data = (Response) JSON.parse(xhr.getResponseText());
                JSArray<Page> pages = data.getQuery().getPages();
                List<Logic.Quote> all = new ArrayList<>();
                for (int i = 0; i < pages.getLength(); i++) {
                    JSArray<Revision> revs = pages.get(i).getRevisions();
                    if (revs == null || revs.getLength() == 0) continue;
                    JSString content = revs.get(0).getSlots().getMain().getContent();
                    if (content != null) all.addAll(Logic.extractQuotes(content.stringValue()));
                }
                if (all.isEmpty()) throw new IllegalStateException("no quotes");
                Logic.Quote q = all.get((int) (random() * all.size()));
                msgEl.setTextContent("「" + q.quote() + "」 — " + q.author());
            } catch (RuntimeException e) {
                localCheer();
            }
        });
        xhr.send();
    }
}
