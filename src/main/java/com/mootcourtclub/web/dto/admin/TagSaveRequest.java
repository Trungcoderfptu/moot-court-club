package com.mootcourtclub.web.dto.admin;

import jakarta.validation.constraints.NotBlank;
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
public class TagSaveRequest {

    private Integer id;

    @NotBlank(message = "Vui lòng nhập tên thẻ.")
    @Size(max = 100, message = "Tên thẻ tối đa 100 ký tự.")
    private String name;

    @Size(max = 120, message = "Đường dẫn (slug) tối đa 120 ký tự.")
    private String slug;
}
