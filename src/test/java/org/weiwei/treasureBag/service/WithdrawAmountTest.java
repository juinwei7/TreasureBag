package org.weiwei.treasureBag.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WithdrawAmountTest {

    @Test
    void normalWithdraw() {
        assertEquals(64, WithdrawAmount.units(1000, 1, 300, 64));                  // 左鍵一組
        assertEquals(300, WithdrawAmount.units(1000, 1, 300, Integer.MAX_VALUE));  // Shift＋左鍵放滿
        assertEquals(20, WithdrawAmount.units(20, 1, 300, 64));                    // 存量不到一組
    }

    @Test
    void blocks() {
        assertEquals(0, WithdrawAmount.units(8, 9, 64, 64));       // 不到 9 件
        assertEquals(11, WithdrawAmount.units(100, 9, 64, 64));    // 100 件換 11 個，剩 1 件留著
        assertEquals(64, WithdrawAmount.units(10_000, 9, 640, 64)); // 一次最多一組
        assertEquals(3, WithdrawAmount.units(10_000, 9, 3, 64));    // 身上只放得下 3 個
    }

    @Test
    void nothing() {
        assertEquals(0, WithdrawAmount.units(0, 9, 64, 64));
        assertEquals(0, WithdrawAmount.units(100, 9, 0, 64));
    }
}
