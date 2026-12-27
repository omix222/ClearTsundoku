package cleartsundoku;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class LogicTest {
    @Test
    void parseStockClampsAndHandlesInvalid() {
        assertEquals(0, Logic.parseStock("abc"));
        assertEquals(0, Logic.parseStock(null));
        assertEquals(0, Logic.parseStock("-5"));
        assertEquals(9999, Logic.parseStock("123456"));
        assertEquals(42, Logic.parseStock(" 42 "));
    }

    @Test
    void poolIncludesManyMessagesAtTen() {
        assertEquals(Logic.MESSAGES.length, Logic.pool(9).length);
        assertEquals(Logic.MESSAGES.length + Logic.MANY_MESSAGES.length, Logic.pool(10).length);
    }

    @Test
    void pickIndexAvoidsLast() {
        assertNotEquals(3, Logic.pickIndex(10, 3, 0.35));
        assertEquals(0, Logic.pickIndex(1, 0, 0.5));
    }

    @Test
    void extractsQuotes() {
        String wiki = "* 努力は裏切らない、と信じて進め。 -- [[山田太郎]]\n"
            + "** 入れ子は無視 -- [[誰か]]\n"
            + "* short -- x\n"
            + "* 本を読まない日は、心が少し痩せていく。 － ''[[鈴木]]''（『題名』）";
        List<Logic.Quote> q = Logic.extractQuotes(wiki);
        assertEquals(2, q.size());
        assertEquals("山田太郎", q.get(0).author());
        assertEquals("鈴木", q.get(1).author());
    }
}
