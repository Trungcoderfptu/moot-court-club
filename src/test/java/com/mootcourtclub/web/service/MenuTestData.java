package com.mootcourtclub.web.service;

import com.mootcourtclub.web.entity.MenuItem;
import com.mootcourtclub.web.entity.MenuLinkType;

/**
 * Dựng mục menu cho test.
 */
public final class MenuTestData {

    private MenuTestData() {
    }

    public static MenuItem item(int id, MenuItem parent, String title, MenuLinkType type, String url, int order) {
        return MenuItem.builder()
                .id(id)
                .parent(parent)
                .title(title)
                .linkType(type)
                .targetUrl(url)
                .displayOrder(order)
                .isActive(true)
                .openInNewTab(false)
                .build();
    }

    public static MenuItem page(int id, MenuItem parent, String title, String url, int order) {
        return item(id, parent, title, MenuLinkType.INTERNAL_PAGE, url, order);
    }

    public static MenuItem group(int id, MenuItem parent, String title, int order) {
        return item(id, parent, title, MenuLinkType.GROUP_ONLY, null, order);
    }
}
