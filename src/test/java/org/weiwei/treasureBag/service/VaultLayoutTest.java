package org.weiwei.treasureBag.service;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 副本素材倉庫的位置：預設排法、存過的位置、找空格、搬
 */
class VaultLayoutTest {

    /** 兩排預設：第一排 a、b，第二排 c；空格從第三排（18）開始找 */
    private static final Map<String, Integer> DEFAULTS = VaultLayout.defaults(List.of(List.of("a", "b"), List.of("c")));
    private static final int START = 18;

    private static VaultLayout.Result arrange(List<String> keys, Map<String, Integer> saved) {
        return VaultLayout.arrange(keys, saved, DEFAULTS, START, VaultLayout.SIZE);
    }

    @Test
    void 兩頁九十格() {
        assertEquals(90, VaultLayout.SIZE);
    }

    @Test
    void 預設排法一行一排() {
        Map<String, Integer> defaults = VaultLayout.defaults(List.of(List.of("a", "b"), List.of(), List.of("c")));
        assertEquals(0, defaults.get("a"));
        assertEquals(1, defaults.get("b"));
        assertEquals(18, defaults.get("c"));
    }

    @Test
    void 預設排法一排最多九種_重複的只算第一次() {
        List<String> row = List.of("1", "2", "3", "4", "5", "6", "7", "8", "9", "10");
        Map<String, Integer> defaults = VaultLayout.defaults(List.of(row, List.of("1", "x")));
        assertEquals(8, defaults.get("9"));
        assertNull(defaults.get("10"));
        assertEquals(0, defaults.get("1"));
        assertEquals(10, defaults.get("x"));
    }

    @Test
    void 沒存過的放預設格_都要存() {
        VaultLayout.Result layout = arrange(List.of("a", "c"), Map.of());
        assertEquals("a", layout.keyAt(0));
        assertEquals("c", layout.keyAt(9));
        assertNull(layout.keyAt(1));
        assertEquals(Map.of("a", 0, "c", 9), layout.assigned());
    }

    @Test
    void 沒有預設格的從預設排法下面開始找空格() {
        VaultLayout.Result layout = arrange(List.of("a", "x", "y"), Map.of());
        assertEquals("x", layout.keyAt(18));
        assertEquals("y", layout.keyAt(19));
        // 預設排法裡的空位（第一排 2～8）不會被拿走
        assertNull(layout.keyAt(2));
    }

    @Test
    void 存過的位置優先_不用再存() {
        VaultLayout.Result layout = arrange(List.of("a", "b"), Map.of("a", 50, "b", 1));
        assertEquals("a", layout.keyAt(50));
        assertEquals("b", layout.keyAt(1));
        assertNull(layout.keyAt(0));
        assertTrue(layout.assigned().isEmpty());
    }

    @Test
    void 預設格被搬來的佔掉就找空格() {
        // x 被玩家搬到 a 的預設格
        VaultLayout.Result layout = arrange(List.of("a", "x"), Map.of("x", 0));
        assertEquals("x", layout.keyAt(0));
        assertEquals("a", layout.keyAt(18));
        assertEquals(Map.of("a", 18), layout.assigned());
    }

    @Test
    void 存的位置重複_排前面的留著() {
        VaultLayout.Result layout = arrange(List.of("x", "y"), Map.of("x", 30, "y", 30));
        assertEquals("x", layout.keyAt(30));
        assertEquals("y", layout.keyAt(18));
        assertEquals(Map.of("y", 18), layout.assigned());
    }

    @Test
    void 存的位置超出範圍就重算() {
        VaultLayout.Result layout = arrange(List.of("a", "x"), Map.of("a", 90, "x", -1));
        assertEquals("a", layout.keyAt(0));
        assertEquals("x", layout.keyAt(18));
        assertEquals(Map.of("a", 0, "x", 18), layout.assigned());
    }

    @Test
    void 後面滿了回頭找前面的空格() {
        List<String> keys = new ArrayList<>();
        Map<String, Integer> saved = new HashMap<>();
        for (int slot = START; slot < VaultLayout.SIZE; slot++) {
            keys.add("k" + slot);
            saved.put("k" + slot, slot);
        }
        keys.add("a");
        keys.add("x");
        VaultLayout.Result layout = arrange(keys, saved);
        assertEquals("a", layout.keyAt(0));
        assertEquals("x", layout.keyAt(1));
    }

    @Test
    void 九十格都滿了放不下的不顯示() {
        List<String> keys = new ArrayList<>();
        for (int i = 0; i < 91; i++) keys.add("k" + i);
        VaultLayout.Result layout = VaultLayout.arrange(keys, Map.of(), Map.of(), 0, VaultLayout.SIZE);
        assertEquals(90, layout.bySlot().size());
        assertFalse(layout.slotOf().containsKey("k90"));
        assertFalse(layout.assigned().containsKey("k90"));
    }

    @Test
    void 搬到空格() {
        VaultLayout.Result layout = arrange(List.of("a", "b"), Map.of("a", 0, "b", 1));
        assertEquals(Map.of("a", 5), VaultLayout.move(layout, "a", 5));
    }

    @Test
    void 搬到有東西的格子就互換() {
        VaultLayout.Result layout = arrange(List.of("a", "b"), Map.of("a", 0, "b", 1));
        assertEquals(Map.of("a", 1, "b", 0), VaultLayout.move(layout, "a", 1));
    }

    @Test
    void 跨頁搬() {
        VaultLayout.Result layout = arrange(List.of("a", "x"), Map.of("a", 0, "x", 60));
        // 第二頁第 1 格＝45
        assertEquals(Map.of("a", 45), VaultLayout.move(layout, "a", 45));
        assertEquals(Map.of("a", 60, "x", 0), VaultLayout.move(layout, "a", 60));
    }

    @Test
    void 搬回原位或搬到範圍外不動() {
        VaultLayout.Result layout = arrange(List.of("a"), Map.of("a", 0));
        assertTrue(VaultLayout.move(layout, "a", 0).isEmpty());
        assertTrue(VaultLayout.move(layout, "a", 90).isEmpty());
        assertTrue(VaultLayout.move(layout, "a", -1).isEmpty());
        // 清單裡已經沒有的（拿著時被移除了）
        assertTrue(VaultLayout.move(layout, "z", 3).isEmpty());
    }
}
