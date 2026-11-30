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
public class ExecutiveMemberSaveRequest {

    private Integer id;

    @NotBlank(message = "Vui lòng nhập họ và tên thành viên.")
    @Size(max = 100, message = "Họ và tên tối đa 100 ký tự.")
    private String fullName;

    @NotBlank(message = "Vui lòng nhập chức danh hoặc vai trò.")
    @Size(max = 100, message = "Chức danh hoặc vai trò tối đa 100 ký tự.")
    private String roleTitle;

    @NotBlank(message = "Vui lòng nhập nhiệm kỳ hoạt động.")
    @Size(max = 50, message = "Nhiệm kỳ hoạt động tối đa 50 ký tự.")
    private String term;

    @Size(max = 500, message = "Đường dẫn ảnh đại diện tối đa 500 ký tự.")
    private String avatarUrl;

    private String bio;

    @NotNull(message = "Vui lòng nhập thứ tự hiển thị.")
    @Min(value = 0, message = "Thứ tự hiển thị phải lớn hơn hoặc bằng 0.")
    @Builder.Default
    private Integer displayOrder = 0;

    @Builder.Default
    private Boolean isActive = Boolean.TRUE;
}
