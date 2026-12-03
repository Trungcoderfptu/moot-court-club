package com.mootcourtclub.web.util;

import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Thông báo flash (PRG).
 */
public final class FlashMessageUtil {

    private FlashMessageUtil() {
    }

    /**
     * Trang đích phải chuyển hướng thêm một lần (ví dụ xóa mục cuối của trang cuối)
     * thì mang theo thông báo flash đang có.
     */
    public static void carryOver(Model model, RedirectAttributes redirectAttributes) {
        for (String key : List.of(CommonConstants.FLASH_SUCCESS_MESSAGE, CommonConstants.FLASH_ERROR_MESSAGE)) {
            Object message = model.getAttribute(key);
            if (message != null) {
                redirectAttributes.addFlashAttribute(key, message);
            }
        }
    }
}
