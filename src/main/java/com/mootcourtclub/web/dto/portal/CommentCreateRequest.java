package com.mootcourtclub.web.dto.portal;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for guest comment submission.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentCreateRequest {

    @NotBlank(message = "Vui lòng nhập họ và tên.")
    @Size(min = 2, max = 80, message = "Họ và tên phải từ 2 đến 80 ký tự.")
    private String authorName;

    @Size(max = 100, message = "Email tối đa 100 ký tự.")
    @Email(message = "Địa chỉ email không đúng định dạng.")
    private String authorEmail;

    @NotBlank(message = "Vui lòng nhập nội dung bình luận.")
    @Size(min = 5, max = 1000, message = "Nội dung bình luận phải từ 5 đến 1000 ký tự.")
    private String content;

    private String honeypot;

    public void setAuthorName(String authorName) {
        this.authorName = (authorName != null) ? authorName.trim() : null;
    }

    public void setAuthorEmail(String authorEmail) {
        this.authorEmail = (authorEmail != null && !authorEmail.isBlank()) ? authorEmail.trim() : null;
    }

    public void setContent(String content) {
        this.content = (content != null) ? content.trim() : null;
    }

    public void setHoneypot(String honeypot) {
        this.honeypot = (honeypot != null && !honeypot.isBlank()) ? honeypot.trim() : null;
    }
}
