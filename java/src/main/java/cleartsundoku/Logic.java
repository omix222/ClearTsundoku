package cleartsundoku;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** ブラウザAPIに依存しない純粋ロジック（JUnitでテスト可能）。 */
public final class Logic {
    public static final int MAX_STOCK = 9999;

    public static final String[] MESSAGES = {
        "積読は「未来の自分へのプレゼント」。1ページだけ開いてみましょう！",
        "買った時のワクワクを思い出して。今日はその続きを読む日です。",
        "1日10分で、1年に数十冊。小さな一歩が本棚を軽くします。",
        "積読があるのは、好奇心が元気な証拠。胸を張っていきましょう！",
        "全部読まなくてOK。まずは一番気になる1冊から。",
        "1章だけ読んで寝る。それだけで今日は大勝利です。",
        "あの本は、あなたが開く日をずっと待っています。",
        "読み終えた自分を想像してみて。きっと少し誇らしいはず。",
        "通勤・休憩のすき間時間が、読書タイムに早変わり！",
        "積み上げた本は、積み上げた可能性。ひとつずつ解放しましょう。"
    };
    public static final String[] MANY_MESSAGES = {
        "たくさんの積読、頼もしい！1冊読むたびに確実に減っていきます。",
        "山は一歩ずつ登るもの。薄い本から崩していきましょう！"
    };

    public record Quote(String quote, String author) { }

    private Logic() { }

    public static int clampStock(int n) {
        return Math.max(0, Math.min(MAX_STOCK, n));
    }

    /** 入力文字列を 0〜9999 の整数に変換（不正値は0）。 */
    public static int parseStock(String s) {
        if (s == null) return 0;
        try {
            return clampStock(Integer.parseInt(s.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static String[] pool(int stock) {
        if (stock < 10) return MESSAGES;
        String[] out = new String[MESSAGES.length + MANY_MESSAGES.length];
        System.arraycopy(MESSAGES, 0, out, 0, MESSAGES.length);
        System.arraycopy(MANY_MESSAGES, 0, out, MESSAGES.length, MANY_MESSAGES.length);
        return out;
    }

    /** 直前(last)と異なるインデックスを選ぶ。rand は [0,1) の乱数。 */
    public static int pickIndex(int poolSize, int last, double rand) {
        int i = (int) (rand * poolSize);
        if (poolSize > 1 && i == last) i = (i + 1) % poolSize;
        return i;
    }

    public static String stripWiki(String t) {
        return t
            .replaceAll("\\[\\[(?:[^\\]|]*\\|)?([^\\]]*)\\]\\]", "$1")
            .replaceAll("'{2,}", "")
            .replaceAll("<[^>]*>", "")
            .replaceAll("\\{\\{[^}]*\\}\\}", "")
            .replaceAll("\\s+", " ")
            .trim();
    }

    private static final Pattern LINE = Pattern.compile("^\\*(?![*:])\\s*(.+?)\\s*[-－―]{1,2}\\s*(.+)$");
    private static final Pattern JAPANESE = Pattern.compile("[\\u3040-\\u30ff\\u4e00-\\u9fff]");
    private static final Pattern BAD = Pattern.compile("[\\[\\]{}|<>=]|https?:");
    private static final Pattern AUTHOR_CUT = Pattern.compile("[『（(]");

    /** ウィキテキストの「* 名言 --[[人物]]」形式の行から名言を抽出。 */
    public static List<Quote> extractQuotes(String wikitext) {
        List<Quote> out = new ArrayList<>();
        for (String line : wikitext.split("\n")) {
            Matcher m = LINE.matcher(line);
            if (!m.find()) continue;
            String quote = stripWiki(m.group(1));
            String author = stripWiki(AUTHOR_CUT.split(m.group(2))[0]);
            if (quote.length() < 8 || quote.length() > 100) continue;
            if (author.length() < 1 || author.length() > 20) continue;
            if (!JAPANESE.matcher(quote).find()) continue;
            if (BAD.matcher(quote + author).find()) continue;
            out.add(new Quote(quote, author));
        }
        return out;
    }
}
