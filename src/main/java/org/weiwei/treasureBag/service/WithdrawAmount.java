package org.weiwei.treasureBag.service;

/**
 * 倉庫取出的數量計算（不碰 Bukkit，JUnit 測）：一般取出一件換一件，取出成方塊 9 件換 1 個
 */
final class WithdrawAmount {

    /** 取出成方塊：幾件換 1 個方塊 */
    static final int BLOCK_RATIO = 9;

    private WithdrawAmount() {
    }

    /**
     * 這次要交出幾份（一份扣 ratio 件）：存量換得到的、身上放得下的、這次的上限，取最小；不夠一份回傳 0
     *
     * @param stored 倉庫存量（件）
     * @param ratio  一份扣幾件（一般取出 1、方塊 9）
     * @param room   身上放得下幾份
     * @param limit  這次最多幾份（左鍵、F 是一組，Shift＋左鍵不限）
     */
    static long units(long stored, int ratio, int room, int limit) {
        if (stored <= 0 || ratio <= 0) return 0;
        return Math.max(0, Math.min(stored / ratio, Math.min(room, limit)));
    }
}
