package com.mootcourtclub.web.dto.portal;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Set;

/**
 * Menu của một lượt hiển thị: cây mục, mục đang mở, các mục tổ tiên và breadcrumb theo cây.
 */
@Getter
@Builder
public class MenuViewResponse {

    @Builder.Default
    private final List<MenuNodeResponse> items = List.of();

    private final Integer currentId;

    /** Tổ tiên của mục đang mở, hoặc cả đường dẫn khi trang hiện tại là trang con của một mục. */
    @Builder.Default
    private final Set<Integer> trailIds = Set.of();

    private final boolean home;

    @Builder.Default
    private final List<BreadcrumbItem> breadcrumbs = List.of();

    public static MenuViewResponse empty() {
        return MenuViewResponse.builder().build();
    }

    /**
     * Giá trị aria-current của một mục: "page" cho đúng trang, "true" cho nhánh chứa trang, null nếu không.
     */
    public String ariaCurrent(Integer id) {
        if (id != null && id.equals(currentId)) {
            return "page";
        }
        return trailIds.contains(id) ? "true" : null;
    }

    public boolean inCurrentBranch(Integer id) {
        return ariaCurrent(id) != null;
    }
}
