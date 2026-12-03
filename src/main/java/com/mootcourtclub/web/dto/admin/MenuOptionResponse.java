package com.mootcourtclub.web.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Một lựa chọn trong ô chọn của form menu (mục cha, danh mục, bài viết).
 */
@Getter
@AllArgsConstructor
public class MenuOptionResponse {

    private final Integer id;
    private final String label;
    /** Cấp của mục cha, dùng để thụt đầu dòng; lựa chọn khác để 1. */
    private final int level;
}
