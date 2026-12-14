package org.weiwei.treasureBag.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 副本素材倉庫的位置（純計算，不碰 Bukkit）：畫面固定兩頁共 90 格，位置＝頁 × 45 ＋ 格
 * <p>
 * 每種素材放哪一格：存過位置的照存的；沒有的放預設排法的格子；再沒有（預設格被別種佔掉、沒有預設格）
 * 就從 {@code start}（預設排法下面那一排）往後找第一個空格，後面都滿了才回頭找前面的。
 * 新算出來的位置放在 {@link Result#assigned}，呼叫端存起來，之後就不會因為別的素材進來而跳動。
 */
final class VaultLayout {

    static final int PAGES = 2;
    static final int SIZE = PAGES * VaultMenu.PAGE_SIZE;
    static final int ROW = 9;

    private VaultLayout() {
    }

    /**
     * @param bySlot   位置 → 代號（照位置排）
     * @param slotOf   代號 → 位置（放不下的不在裡面）
     * @param assigned 這次新算出來、跟存的不一樣的位置（代號 → 位置）
     */
    record Result(Map<Integer, String> bySlot, Map<String, Integer> slotOf, Map<String, Integer> assigned) {

        String keyAt(int slot) {
            return bySlot.get(slot);
        }
    }

    /**
     * @param keys     清單裡的種類，搶同一格時排前面的優先
     * @param saved    已存的位置（沒有的不放）
     * @param defaults 預設排法：代號 → 位置
     * @param start    沒有預設格的種類從哪一格開始找空格
     * @param size     總格數
     */
    static Result arrange(List<String> keys, Map<String, Integer> saved, Map<String, Integer> defaults, int start, int size) {
        Map<Integer, String> bySlot = new TreeMap<>();
        Map<String, Integer> slotOf = new LinkedHashMap<>();

        for (String key : keys) {
            Integer slot = saved.get(key);
            if (slot != null && slot >= 0 && slot < size && !bySlot.containsKey(slot)) place(bySlot, slotOf, key, slot);
        }
        for (String key : keys) {
            if (slotOf.containsKey(key)) continue;
            Integer slot = defaults.get(key);
            if (slot != null && slot >= 0 && slot < size && !bySlot.containsKey(slot)) place(bySlot, slotOf, key, slot);
        }
        for (String key : keys) {
            if (slotOf.containsKey(key)) continue;
            int slot = firstEmpty(bySlot, start, size);
            if (slot < 0) continue;
            place(bySlot, slotOf, key, slot);
        }

        Map<String, Integer> assigned = new LinkedHashMap<>();
        slotOf.forEach((key, slot) -> {
            if (!slot.equals(saved.get(key))) assigned.put(key, slot);
        });
        return new Result(Collections.unmodifiableMap(bySlot), Collections.unmodifiableMap(slotOf),
                Collections.unmodifiableMap(assigned));
    }

    /**
     * 把 key 搬到 target：那格空的就移過去，有別種就互換；回傳要存的位置（代號 → 位置），沒動到回傳空的
     */
    static Map<String, Integer> move(Result layout, String key, int target) {
        Integer from = layout.slotOf().get(key);
        if (from == null || from == target || target < 0 || target >= SIZE) return Map.of();
        Map<String, Integer> changes = new HashMap<>();
        changes.put(key, target);
        String other = layout.keyAt(target);
        if (other != null) changes.put(other, from);
        return changes;
    }

    /**
     * 預設排法：一行是一排，第 r 行第 c 個在 r × 9 ＋ c
     */
    static Map<String, Integer> defaults(List<List<String>> rows) {
        Map<String, Integer> slots = new LinkedHashMap<>();
        for (int row = 0; row < rows.size(); row++) {
            List<String> keys = rows.get(row);
            for (int column = 0; column < keys.size() && column < ROW; column++) {
                slots.putIfAbsent(keys.get(column), row * ROW + column);
            }
        }
        return slots;
    }

    private static void place(Map<Integer, String> bySlot, Map<String, Integer> slotOf, String key, int slot) {
        bySlot.put(slot, key);
        slotOf.put(key, slot);
    }

    private static int firstEmpty(Map<Integer, String> bySlot, int start, int size) {
        int from = Math.max(0, Math.min(start, size));
        for (int slot = from; slot < size; slot++) {
            if (!bySlot.containsKey(slot)) return slot;
        }
        for (int slot = 0; slot < from; slot++) {
            if (!bySlot.containsKey(slot)) return slot;
        }
        return -1;
    }
}
