package com.mootcourtclub.web.util;

import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageIndexUtilTest {

    @Test
    void toQueryIndex_shouldClampNegativeAndHugeValues() {
        assertEquals(0, PageIndexUtil.toQueryIndex(-1, 10));
        assertEquals(0, PageIndexUtil.toQueryIndex(Long.MIN_VALUE, 10));
        assertEquals(7, PageIndexUtil.toQueryIndex(7, 10));
        assertEquals(Integer.MAX_VALUE / 10, PageIndexUtil.toQueryIndex(Long.MAX_VALUE, 10));
        assertEquals(Integer.MAX_VALUE, PageIndexUtil.toQueryIndex(Long.MAX_VALUE, 0));
    }

    @Test
    void redirectIndex_shouldOnlyRedirectOutOfRangeValues() {
        assertEquals(OptionalInt.of(0), PageIndexUtil.redirectIndex(-1, 3));
        assertEquals(OptionalInt.of(0), PageIndexUtil.redirectIndex(-1, 0));
        assertEquals(OptionalInt.empty(), PageIndexUtil.redirectIndex(0, 3));
        assertEquals(OptionalInt.empty(), PageIndexUtil.redirectIndex(2, 3));
        assertEquals(OptionalInt.of(2), PageIndexUtil.redirectIndex(3, 3));
        assertEquals(OptionalInt.empty(), PageIndexUtil.redirectIndex(98, 0));
    }
}
