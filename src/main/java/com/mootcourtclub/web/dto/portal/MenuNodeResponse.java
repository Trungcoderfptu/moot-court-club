package com.mootcourtclub.web.dto.portal;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * Một mục menu public đã lọc và dựng link. url null nghĩa là mục chỉ mở nhánh con.
 */
@Getter
@Builder
public class MenuNodeResponse {

    private final Integer id;
    private final String title;
    private final String url;
    private final boolean openInNewTab;
    private final int level;

    @Builder.Default
    private final List<MenuNodeResponse> children = List.of();

    public boolean hasChildren() {
        return !children.isEmpty();
    }
}
