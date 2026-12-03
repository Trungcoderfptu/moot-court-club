package com.mootcourtclub.web.dto.admin;

import lombok.Builder;
import lombok.Getter;

/**
 * Một dòng của cây menu trong trang quản trị (đã xếp theo thứ tự duyệt cây).
 */
@Getter
@Builder
public class MenuItemAdminResponse {

    private final Integer id;
    private final String title;
    private final String linkType;
    private final String url;
    private final int level;
    private final Integer displayOrder;
    private final boolean active;
    private final boolean openInNewTab;
    private final int childCount;
    private final boolean canMoveUp;
    private final boolean canMoveDown;
    /** Mục trỏ tới danh mục, bài viết hoặc đường dẫn không còn dùng được. */
    private final boolean broken;
}
