package com.mootcourtclub.web.dto.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dữ liệu form thêm/sửa mục menu. Đích liên kết nằm ở ô tương ứng với linkType.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItemSaveRequest {

    private Integer id;

    private Integer parentId;

    @NotBlank(message = "{admin.menu.title.required}")
    @Size(max = 100, message = "{admin.menu.title.size}")
    private String title;

    @NotBlank(message = "{admin.menu.linktype.required}")
    private String linkType;

    private String internalPage;

    private Integer categoryId;

    private Integer articleId;

    @Size(max = 500, message = "{admin.menu.url.size}")
    private String customUrl;

    @Builder.Default
    private Boolean openInNewTab = Boolean.FALSE;

    /** Bỏ trống thì mục mới được xếp cuối nhóm cùng cấp. */
    @Min(value = 0, message = "{admin.menu.order.min}")
    private Integer displayOrder;

    @Builder.Default
    private Boolean isActive = Boolean.TRUE;
}
