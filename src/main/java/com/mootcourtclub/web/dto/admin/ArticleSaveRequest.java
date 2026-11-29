package com.mootcourtclub.web.dto.admin;

import com.mootcourtclub.web.entity.ArticleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleSaveRequest {

    private Integer id;

    @NotBlank(message = "Vui lòng nhập tiêu đề bài viết.")
    @Size(max = 255, message = "Tiêu đề bài viết tối đa 255 ký tự.")
    private String title;

    @Size(max = 255, message = "Đường dẫn (slug) tối đa 255 ký tự.")
    private String slug;

    @Size(max = 500, message = "Mô tả ngắn tối đa 500 ký tự.")
    private String summary;

    @NotBlank(message = "Vui lòng nhập nội dung bài viết.")
    private String content;

    @Size(max = 500, message = "Đường dẫn ảnh đại diện tối đa 500 ký tự.")
    private String thumbnailUrl;

    @NotNull(message = "Vui lòng chọn danh mục bài viết.")
    private Integer categoryId;

    @Builder.Default
    private List<Integer> tagIds = new ArrayList<>();

    @NotBlank(message = "Vui lòng chọn trạng thái bài viết.")
    @Builder.Default
    private String status = ArticleStatus.DRAFT.name();

    @Builder.Default
    private Boolean isFeatured = Boolean.FALSE;

    @Size(max = 300, message = "Mô tả SEO tối đa 300 ký tự.")
    private String metaDescription;
}
