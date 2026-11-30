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
public class BannerSaveRequest {

    private Integer id;

    @NotBlank(message = "Vui lòng nhập tiêu đề banner.")
    @Size(max = 200, message = "Tiêu đề banner tối đa 200 ký tự.")
    private String title;

    @Size(max = 500, message = "Tiêu đề phụ tối đa 500 ký tự.")
    private String subtitle;

    @NotBlank(message = "Vui lòng nhập đường dẫn hình ảnh banner.")
    @Size(max = 500, message = "Đường dẫn hình ảnh tối đa 500 ký tự.")
    private String imageUrl;

    @Size(max = 500, message = "Liên kết đích tối đa 500 ký tự.")
    private String targetUrl;

    @NotNull(message = "Vui lòng nhập thứ tự hiển thị.")
    @Min(value = 0, message = "Thứ tự hiển thị phải lớn hơn hoặc bằng 0.")
    @Builder.Default
    private Integer displayOrder = 0;

    @Builder.Default
    private Boolean isActive = Boolean.TRUE;
}
