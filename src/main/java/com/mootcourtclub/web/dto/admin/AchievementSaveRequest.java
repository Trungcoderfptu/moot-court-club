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
public class AchievementSaveRequest {

    private Integer id;

    @NotBlank(message = "Vui lòng nhập tên giải thưởng hoặc thành tựu.")
    @Size(max = 255, message = "Tên giải thưởng hoặc thành tựu tối đa 255 ký tự.")
    private String title;

    @NotBlank(message = "Vui lòng nhập năm hoặc mốc thời gian đạt được.")
    @Size(max = 50, message = "Năm hoặc mốc thời gian tối đa 50 ký tự.")
    private String achievedYear;

    private String description;

    @Size(max = 500, message = "Đường dẫn hình ảnh tối đa 500 ký tự.")
    private String imageUrl;

    @NotNull(message = "Vui lòng nhập thứ tự hiển thị.")
    @Min(value = 0, message = "Thứ tự hiển thị phải lớn hơn hoặc bằng 0.")
    @Builder.Default
    private Integer displayOrder = 0;
}
