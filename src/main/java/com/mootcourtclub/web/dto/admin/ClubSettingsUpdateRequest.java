package com.mootcourtclub.web.dto.admin;

import jakarta.validation.constraints.Email;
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
public class ClubSettingsUpdateRequest {

    @NotBlank(message = "Vui lòng nhập tên câu lạc bộ.")
    @Size(max = 200, message = "Tên câu lạc bộ tối đa 200 ký tự.")
    private String clubName;

    @Size(max = 200, message = "{admin.settings.schoolname.size}")
    private String schoolName;

    @Size(max = 200, message = "{admin.settings.slogan.size}")
    private String slogan;

    @Size(max = 1000, message = "Giới thiệu ngắn tối đa 1000 ký tự.")
    private String clubShortIntro;

    private String aboutUsHtml;

    @Size(max = 100, message = "Email liên hệ tối đa 100 ký tự.")
    @Email(message = "Email liên hệ không đúng định dạng.")
    private String contactEmail;

    @Size(max = 500, message = "Đường dẫn Facebook tối đa 500 ký tự.")
    private String contactFacebook;

    @Size(max = 500, message = "Địa chỉ liên hệ tối đa 500 ký tự.")
    private String contactAddress;
}
