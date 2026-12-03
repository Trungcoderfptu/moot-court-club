package com.mootcourtclub.web.service;

import com.mootcourtclub.web.entity.MenuItem;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.mootcourtclub.web.service.MenuTestData.group;
import static com.mootcourtclub.web.service.MenuTestData.page;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTreeSupportTest {

    @Test
    void buildsThreeLevelTreeWithLevelsHeightsAndPreOrder() {
        MenuItem about = group(1, null, "Giới thiệu", 1);
        MenuItem board = page(2, about, "Cơ cấu", "/ban-chu-nhiem", 1);
        MenuItem list = page(3, board, "Danh sách", "/ban-chu-nhiem", 1);
        MenuItem contact = page(4, null, "Liên hệ", "/lien-he", 2);

        MenuTreeSupport tree = MenuTreeSupport.of(List.of(about, board, list, contact));

        assertEquals(List.of(about, contact), tree.roots());
        assertEquals(1, tree.levelOf(1));
        assertEquals(3, tree.levelOf(3));
        assertEquals(3, tree.heightOf(1));
        assertEquals(1, tree.heightOf(4));
        assertEquals(List.of(board, list), tree.descendantsOf(1));
        assertEquals(List.of(about, board, list, contact), tree.preOrder());
    }

    @Test
    void corruptedCycleDoesNotLoopForever() {
        MenuItem first = group(1, null, "A", 1);
        MenuItem second = group(2, first, "B", 1);
        first.setParent(second);

        MenuTreeSupport tree = MenuTreeSupport.of(List.of(first, second));

        assertTrue(tree.roots().isEmpty());
        assertEquals(CommonConstants.MENU_MAX_DEPTH + 1, tree.levelOf(1));
        assertEquals(2, tree.heightOf(1));
        assertEquals(List.of(second), tree.descendantsOf(1));
        assertTrue(tree.preOrder().isEmpty());
    }
}
