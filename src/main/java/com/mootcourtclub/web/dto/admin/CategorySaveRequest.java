package com.mootcourtclub.web.dto.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorySaveRequest {

    private Integer id;

    @NotBlank(message = "Vui lòng nhập tên danh mục.")
    @Size(max = 100, message = "Tên danh mục tối đa 100 ký tự.")
    private String name;

    @Size(max = 120, message = "Đường dẫn (slug) tối đa 120 ký tự.")
    private String slug;

    @Size(max = 500, message = "Mô tả danh mục tối đa 500 ký tự.")
    private String description;

    @NotNull(message = "Vui lòng nhập thứ tự hiển thị.")
    @Min(value = 0, message = "Thứ tự hiển thị phải lớn hơn hoặc bằng 0.")
    @Builder.Default
    private Integer displayOrder = 0;
}
