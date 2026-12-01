package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.portal.CommentCreateRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.exception.GlobalViewExceptionHandler;
import com.mootcourtclub.web.service.portal.CommentPublicService;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.PortalConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PublicCommentController.class)
@Import({SecurityConfig.class, MessageConfig.class, GlobalViewExceptionHandler.class})
class PublicCommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommentPublicService commentPublicService;

    @Test
    void submitComment_validRequest_shouldRedirectToComments_withSuccessFlash() throws Exception {
        when(commentPublicService.submitComment(eq("huong-dan-moot"), any(CommentCreateRequest.class), anyString()))
                .thenReturn(1);

        mockMvc.perform(post("/tin-tuc/huong-dan-moot/binh-luan")
                        .with(csrf())
                        .param("authorName", "Nguyễn Văn A")
                        .param("authorEmail", "a@example.com")
                        .param("content", "Bình luận chia sẻ kinh nghiệm rất hữu ích!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tin-tuc/huong-dan-moot#comments"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE))
                .andExpect(flash().attribute(CommonConstants.FLASH_SUCCESS_MESSAGE,
                        containsString("Cảm ơn bạn đã gửi bình luận")));

        verify(commentPublicService).submitComment(eq("huong-dan-moot"), any(CommentCreateRequest.class), anyString());
    }

    @Test
    void submitComment_validationError_shouldRedirectToForm_withErrorFlashAndPreservedForm() throws Exception {
        mockMvc.perform(post("/tin-tuc/huong-dan-moot/binh-luan")
                        .with(csrf())
                        .param("authorName", "")
                        .param("authorEmail", "invalid-email")
                        .param("content", "ngắn"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tin-tuc/huong-dan-moot#comment-form"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE))
                .andExpect(flash().attributeExists("commentFieldErrors"))
                .andExpect(flash().attribute("commentFieldErrors",
                        org.hamcrest.Matchers.allOf(
                                org.hamcrest.Matchers.hasKey("authorName"),
                                org.hamcrest.Matchers.hasKey("authorEmail"),
                                org.hamcrest.Matchers.hasKey("content")
                        )))
                .andExpect(flash().attribute(CommonConstants.FLASH_ERROR_MESSAGE,
                        org.hamcrest.Matchers.anyOf(
                                containsString("Vui lòng nhập họ và tên."),
                                containsString("Họ và tên phải từ 2 đến 80 ký tự."),
                                containsString("Địa chỉ email không đúng định dạng."),
                                containsString("Nội dung bình luận phải từ 5 đến 1000 ký tự.")
                        )))
                .andExpect(flash().attributeExists("commentForm"));

        verify(commentPublicService, never()).submitComment(anyString(), any(), anyString());
    }

    @Test
    void submitComment_honeypotFilled_shouldRedirectToForm_withSpamError() throws Exception {
        when(commentPublicService.submitComment(eq("huong-dan-moot"), any(CommentCreateRequest.class), anyString()))
                .thenThrow(new AppException(PortalConstants.E_COMMENT_SPAM_DETECTED, HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/tin-tuc/huong-dan-moot/binh-luan")
                        .with(csrf())
                        .param("authorName", "Spam Bot")
                        .param("content", "Nội dung quảng cáo rác")
                        .param("honeypot", "http://spam.ru"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tin-tuc/huong-dan-moot#comment-form"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE))
                .andExpect(flash().attribute(CommonConstants.FLASH_ERROR_MESSAGE,
                        containsString("Yêu cầu gửi bình luận không hợp lệ.")))
                .andExpect(flash().attributeExists("commentForm"));
    }

    @Test
    void submitComment_rateLimited_shouldRedirectToForm_withRateLimitError() throws Exception {
        when(commentPublicService.submitComment(eq("huong-dan-moot"), any(CommentCreateRequest.class), anyString()))
                .thenThrow(new AppException(PortalConstants.E_COMMENT_RATE_LIMITED, HttpStatus.TOO_MANY_REQUESTS));

        mockMvc.perform(post("/tin-tuc/huong-dan-moot/binh-luan")
                        .with(csrf())
                        .param("authorName", "Người Dùng")
                        .param("content", "Gửi liên tục nhiều lần"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tin-tuc/huong-dan-moot#comment-form"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE))
                .andExpect(flash().attribute(CommonConstants.FLASH_ERROR_MESSAGE,
                        containsString("Bạn đang gửi bình luận quá nhanh.")));
    }

    @Test
    void submitComment_csrfMissing_shouldBeForbidden() throws Exception {
        mockMvc.perform(post("/tin-tuc/huong-dan-moot/binh-luan")
                        .param("authorName", "Nguyễn Văn A")
                        .param("content", "Bình luận thiếu token CSRF"))
                .andExpect(status().isForbidden());

        verify(commentPublicService, never()).submitComment(anyString(), any(), anyString());
    }
}
