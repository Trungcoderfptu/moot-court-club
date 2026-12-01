/* Khung JS client cho Moot Court Club (tuyet doi khong hardcode chuoi Tieng Viet trong file .js) */
(function () {
    var DEFAULT_MAX_IMAGE_BYTES = 5 * 1024 * 1024;
    var ALLOWED_IMAGE_EXTENSIONS = ["jpg", "jpeg", "png", "webp"];
    var ALLOWED_IMAGE_MIME_TYPES = ["image/jpeg", "image/png", "image/webp"];
    var PUBLIC_DESKTOP_QUERY = "(min-width: 75em)";
    var ADMIN_DESKTOP_QUERY = "(min-width: 64em)";
    var DEFAULT_TOAST_DURATION = 5000;
    var confirmApproved = false;
    var pendingRequest = null;
    var pageToast = null;

    function parsePositiveInt(rawValue, fallback) {
        var parsed = Number(rawValue);
        return Number.isFinite(parsed) && parsed > 0 ? parsed : fallback;
    }

    function extractFileExtension(fileName) {
        if (!fileName) {
            return "";
        }
        var dotIndex = fileName.lastIndexOf(".");
        if (dotIndex < 0 || dotIndex === fileName.length - 1) {
            return "";
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }

    function validateImageInput(fileInput) {
        if (!fileInput) {
            return { valid: true, message: "" };
        }
        var maxBytes = parsePositiveInt(fileInput.getAttribute("data-max-size-bytes"), DEFAULT_MAX_IMAGE_BYTES);
        var msgNoFile = fileInput.getAttribute("data-msg-no-file") || "";
        var msgTooLarge = fileInput.getAttribute("data-msg-too-large") || "";
        var msgInvalidType = fileInput.getAttribute("data-msg-invalid-type") || "";

        if (!fileInput.files || fileInput.files.length === 0) {
            return { valid: false, message: msgNoFile };
        }

        var file = fileInput.files[0];
        if (!file || typeof file.size !== "number" || file.size <= 0) {
            return { valid: false, message: msgNoFile };
        }

        if (file.size > maxBytes) {
            return { valid: false, message: msgTooLarge };
        }

        var extension = extractFileExtension(file.name || "");
        var mime = (file.type || "").split(";")[0].trim().toLowerCase();
        var validExt = ALLOWED_IMAGE_EXTENSIONS.indexOf(extension) !== -1;
        var validMime = !mime || ALLOWED_IMAGE_MIME_TYPES.indexOf(mime) !== -1;
        if (!validExt || !validMime) {
            return { valid: false, message: msgInvalidType };
        }

        return { valid: true, message: "" };
    }

    function applyFileValidationFeedback(fileInput, feedbackEl, result) {
        if (!fileInput) {
            return;
        }
        if (result.valid) {
            fileInput.classList.remove("is-invalid");
            fileInput.setAttribute("aria-invalid", "false");
            if (feedbackEl) {
                feedbackEl.textContent = "";
                feedbackEl.classList.add("is-hidden");
            }
            return;
        }

        fileInput.classList.add("is-invalid");
        fileInput.setAttribute("aria-invalid", "true");
        if (feedbackEl) {
            feedbackEl.textContent = result.message;
            feedbackEl.classList.remove("is-hidden");
        }
    }

    function bindImageUploadForms() {
        var forms = document.querySelectorAll("form.js-image-upload-form");
        forms.forEach(function (form) {
            var fileInput = form.querySelector("input[type='file']");
            if (!fileInput) {
                return;
            }
            var errorId = fileInput.getAttribute("aria-describedby");
            var feedbackEl = (errorId ? document.getElementById(errorId) : null) || form.querySelector(".field-error");

            fileInput.addEventListener("change", function () {
                if (!fileInput.files || fileInput.files.length === 0) {
                    applyFileValidationFeedback(fileInput, feedbackEl, { valid: true, message: "" });
                    return;
                }
                applyFileValidationFeedback(fileInput, feedbackEl, validateImageInput(fileInput));
            });

            form.addEventListener("submit", function (event) {
                var result = validateImageInput(fileInput);
                applyFileValidationFeedback(fileInput, feedbackEl, result);
                if (!result.valid) {
                    event.preventDefault();
                    fileInput.focus();
                }
            });
        });
    }

    function hardenQuillAgainstRawImages(quill) {
        if (!quill) {
            return;
        }
        if (quill.clipboard && typeof quill.clipboard.addMatcher === "function"
                && window.Quill && typeof window.Quill.import === "function") {
            var Delta = window.Quill.import("delta");
            if (Delta) {
                quill.clipboard.addMatcher("IMG", function (node, delta) {
                    var src = node && typeof node.getAttribute === "function"
                        ? (node.getAttribute("src") || "").trim().toLowerCase()
                        : "";
                    if (src.indexOf("data:") === 0) {
                        return new Delta();
                    }
                    return delta;
                });
            }
        }
        if (quill.root) {
            quill.root.addEventListener("drop", function (event) {
                if (event.dataTransfer && event.dataTransfer.files && event.dataTransfer.files.length > 0) {
                    event.preventDefault();
                }
            });
        }
    }

    function loadQuillInitialHtml(quill, html) {
        if (!quill || !html || !html.trim()) {
            return;
        }
        if (quill.clipboard && typeof quill.clipboard.convert === "function"
                && typeof quill.setContents === "function") {
            var delta = quill.clipboard.convert({ html: html, text: "" });
            quill.setContents(delta, "silent");
            return;
        }
        if (quill.clipboard && typeof quill.clipboard.dangerouslyPasteHTML === "function") {
            quill.clipboard.dangerouslyPasteHTML(html, "silent");
        }
    }

    function enhanceQuillAccessibility(editorEl, quill) {
        if (!editorEl || !quill || !quill.root) {
            return;
        }
        quill.root.setAttribute("role", "textbox");
        quill.root.setAttribute("aria-multiline", "true");
        var labelledBy = editorEl.getAttribute("data-labelledby");
        if (labelledBy) {
            quill.root.setAttribute("aria-labelledby", labelledBy);
        }

        var toolbarModule = typeof quill.getModule === "function" ? quill.getModule("toolbar") : null;
        var toolbar = toolbarModule ? toolbarModule.container : null;
        if (!toolbar || !editorEl.dataset) {
            return;
        }
        var labels = editorEl.dataset;
        var controlNames = {
            ".ql-header .ql-picker-label": labels.labelHeader,
            ".ql-align .ql-picker-label": labels.labelAlign,
            ".ql-bold": labels.labelBold,
            ".ql-italic": labels.labelItalic,
            ".ql-underline": labels.labelUnderline,
            ".ql-strike": labels.labelStrike,
            ".ql-blockquote": labels.labelQuote,
            ".ql-code-block": labels.labelCode,
            ".ql-list[value='ordered']": labels.labelOrdered,
            ".ql-list[value='bullet']": labels.labelBullet,
            ".ql-indent[value='-1']": labels.labelOutdent,
            ".ql-indent[value='+1']": labels.labelIndent,
            ".ql-link": labels.labelLink,
            ".ql-image": labels.labelImage,
            ".ql-clean": labels.labelClean
        };
        Object.keys(controlNames).forEach(function (selector) {
            var control = toolbar.querySelector(selector);
            if (control && controlNames[selector]) {
                control.setAttribute("aria-label", controlNames[selector]);
                control.setAttribute("title", controlNames[selector]);
            }
        });
    }

    window.MootCourtClient = {
        validateImageInput: validateImageInput,
        applyFileValidationFeedback: applyFileValidationFeedback,
        hardenQuillAgainstRawImages: hardenQuillAgainstRawImages,
        loadQuillInitialHtml: loadQuillInitialHtml,
        enhanceQuillAccessibility: enhanceQuillAccessibility
    };

    function lockSubmitterTemporarily(submitter) {
        if (!submitter || (submitter.tagName !== "BUTTON" && submitter.tagName !== "INPUT")) {
            return;
        }
        submitter.setAttribute("data-submit-locked", "true");
        window.setTimeout(function () {
            submitter.disabled = true;
        }, 0);
    }

    /* Thu tu bao ve: <dialog> -> window.confirm -> nut co data-needs-confirm bi khoa san khi script khong chay */
    function bindConfirmAndSubmitGuard() {
        var dialog = document.getElementById("confirm-dialog");
        if (canUseDialog(dialog)) {
            bindConfirmDialog(dialog);
        }
        document.addEventListener("submit", function (event) {
            guardSubmit(event, dialog);
        });

        window.addEventListener("pageshow", function () {
            var lockedButtons = document.querySelectorAll("[data-submit-locked='true']");
            lockedButtons.forEach(function (btn) {
                btn.disabled = false;
                btn.removeAttribute("data-submit-locked");
            });
        });
        unlockGuardedButtons();
    }

    function guardSubmit(event, dialog) {
        if (event.defaultPrevented) {
            return;
        }
        var form = event.target;
        if (!form || typeof form.getAttribute !== "function") {
            return;
        }
        /* Lan gui da duoc dong y trong hop thoai: khong hoi lai nhung van khoa nut */
        if (!confirmApproved && !mayProceed(event, dialog)) {
            return;
        }
        var method = (form.getAttribute("method") || "get").toLowerCase();
        if (method === "post") {
            lockSubmitterTemporarily(event.submitter);
        }
    }

    function readConfirmMessage(form, submitter) {
        var fromButton = submitter && typeof submitter.getAttribute === "function"
            ? submitter.getAttribute("data-confirm")
            : null;
        return fromButton || form.getAttribute("data-confirm");
    }

    /* Tra ve true khi duoc gui ngay; false khi da chan hoac dang cho nguoi dung tra loi */
    function mayProceed(event, dialog) {
        var message = readConfirmMessage(event.target, event.submitter);
        if (!message) {
            return true;
        }
        if (!canUseDialog(dialog)) {
            return askBrowser(event, message);
        }
        /* Chan truoc, chi gui lai khi nguoi dung dong y: co loi giua chung thi van khong gui */
        event.preventDefault();
        openConfirm(dialog, { form: event.target, submitter: event.submitter, message: message });
        return false;
    }

    /* Chi cho gui khi confirm tra ve true; confirm loi thi cung chan */
    function askBrowser(event, message) {
        var agreed = false;
        try {
            agreed = window.confirm(message) === true;
        } finally {
            if (!agreed) {
                event.preventDefault();
            }
        }
        return agreed;
    }

    /* ---------- Hop xac nhan <dialog id="confirm-dialog"> ---------- */

    function canUseDialog(dialog) {
        return Boolean(dialog
            && typeof dialog.showModal === "function"
            && typeof HTMLFormElement.prototype.requestSubmit === "function"
            && dialog.querySelector("[data-confirm-message]")
            && dialog.querySelector("[data-confirm-accept]")
            && dialog.querySelector("[data-confirm-cancel]"));
    }

    function openConfirm(dialog, request) {
        try {
            fillConfirm(dialog, request);
            pendingRequest = request;
            dialog.showModal();
        } catch (error) {
            pendingRequest = null;
            /* Doi su kien submit hien tai ket thuc, neu khong trinh duyet bo qua requestSubmit */
            window.setTimeout(function () {
                if (window.confirm(request.message)) {
                    submitApproved(request);
                }
            }, 0);
        }
    }

    /* Nut dong y mang dung chu cua nut vua bam (Xoa, Xuat ban, Dang xuat...) */
    function fillConfirm(dialog, request) {
        dialog.querySelector("[data-confirm-message]").textContent = request.message;
        var accept = dialog.querySelector("[data-confirm-accept]");
        var label = request.submitter ? request.submitter.textContent.trim() : "";
        accept.textContent = label || accept.getAttribute("data-default-label");
    }

    function bindConfirmDialog(dialog) {
        dialog.querySelector("[data-confirm-accept]").addEventListener("click", function () {
            var request = pendingRequest;
            pendingRequest = null;
            dialog.close();
            if (request) {
                submitApproved(request);
            }
        });
        dialog.querySelector("[data-confirm-cancel]").addEventListener("click", function () {
            dialog.close();
        });
        /* Dong bang nut Huy, phim Esc hoac bam nen mo: bo yeu cau va tra focus */
        dialog.addEventListener("close", function () {
            /* Su kien close den tre: neu hop da mo lai cho lan hoi moi thi khong duoc xoa yeu cau moi */
            if (dialog.open) {
                return;
            }
            if (pendingRequest && pendingRequest.submitter) {
                pendingRequest.submitter.focus();
            }
            pendingRequest = null;
        });
    }

    /* requestSubmit phat su kien submit ngay lap tuc, nen co chi mo trong dung lan gui nay */
    function submitApproved(request) {
        confirmApproved = true;
        try {
            if (request.submitter) {
                request.form.requestSubmit(request.submitter);
            } else {
                request.form.requestSubmit();
            }
        } finally {
            confirmApproved = false;
        }
    }

    /* Chi mo khoa SAU KHI da gan xong phan hoi xac nhan */
    function unlockGuardedButtons() {
        var buttons = document.querySelectorAll("[data-needs-confirm]");
        buttons.forEach(function (button) {
            button.disabled = false;
        });
        document.body.classList.add("is-confirm-ready");
    }

    /* ---------- Trang thai dang gui cho form co data-submit-state ---------- */

    function initSubmitState() {
        document.addEventListener("submit", function (event) {
            if (!event.defaultPrevented && event.target.matches("form[data-submit-state]")) {
                setSubmitting(event.target.querySelector("[data-loading-text]"));
            }
        });
        /* Quay lai bang nut Back thi trinh duyet giu nguyen trang, can mo khoa nut */
        window.addEventListener("pageshow", restoreSubmitButtons);
    }

    function setSubmitting(button) {
        if (!button) {
            return;
        }
        button.setAttribute("data-idle-text", button.textContent);
        button.textContent = button.getAttribute("data-loading-text");
        button.setAttribute("aria-busy", "true");
        /* Khoa sau khi trinh duyet da lay du lieu form, de khong mat name/value cua nut gui */
        window.setTimeout(function () {
            button.disabled = true;
        }, 0);
    }

    function restoreSubmitButtons() {
        var buttons = document.querySelectorAll("[data-idle-text]");
        buttons.forEach(function (button) {
            button.textContent = button.getAttribute("data-idle-text");
            button.removeAttribute("data-idle-text");
            button.removeAttribute("aria-busy");
            button.disabled = false;
        });
    }

    function copyTextWithFallback(text) {
        if (navigator.clipboard && typeof navigator.clipboard.writeText === "function" && window.isSecureContext) {
            return navigator.clipboard.writeText(text);
        }
        return new Promise(function (resolve, reject) {
            var temp = document.createElement("textarea");
            temp.value = text;
            temp.setAttribute("readonly", "");
            temp.className = "sr-only";
            document.body.appendChild(temp);
            temp.select();
            try {
                var copied = document.execCommand("copy");
                document.body.removeChild(temp);
                if (copied) {
                    resolve();
                } else {
                    reject(new Error("Copy failed"));
                }
            } catch (err) {
                document.body.removeChild(temp);
                reject(err);
            }
        });
    }

    function bindCopyButtons() {
        document.addEventListener("click", function (event) {
            var btn = event.target && typeof event.target.closest === "function"
                ? event.target.closest(".js-copy-btn")
                : null;
            if (!btn) {
                return;
            }
            var textToCopy = btn.getAttribute("data-copy-text") || "";
            if (!textToCopy) {
                return;
            }
            var feedbackEl = btn.parentElement ? btn.parentElement.querySelector(".copy-feedback") : null;
            var okMsg = btn.getAttribute("data-msg-copied") || "";
            var errMsg = btn.getAttribute("data-msg-copy-error") || "";

            copyTextWithFallback(textToCopy)
                .then(function () {
                    reportCopySuccess(feedbackEl, okMsg);
                })
                .catch(function () {
                    setCopyFeedback(feedbackEl, errMsg);
                });
        });
    }

    function setCopyFeedback(feedbackEl, message) {
        if (feedbackEl) {
            feedbackEl.textContent = message;
        }
    }

    /* Trang co toast thi bao thanh cong bang toast (khong lap lai duoi nut); trang khong co thi ghi canh nut */
    function reportCopySuccess(feedbackEl, message) {
        if (pageToast && message) {
            setCopyFeedback(feedbackEl, "");
            showToast(pageToast, message);
            return;
        }
        setCopyFeedback(feedbackEl, message);
    }

    /* ---------- Menu thu gon: header public (.site-header) va khu quan tri (.admin-header) ---------- */

    function initNavToggle() {
        var header = document.querySelector(".site-header");
        if (!header) {
            return;
        }
        var menu = {
            header: header,
            toggle: header.querySelector(".site-header__toggle"),
            panel: header.querySelector(".site-header__panel"),
            search: header.querySelector(".site-header__search"),
            desktop: window.matchMedia(PUBLIC_DESKTOP_QUERY)
        };
        if (!menu.toggle || !menu.panel) {
            return;
        }
        bindMenuToggle(menu);
        bindPublicMenu(menu);
        placeSearch(menu);
    }

    function initAdminMenu() {
        var header = document.querySelector(".admin-header");
        var toggle = header ? header.querySelector(".admin-header__toggle") : null;
        if (!toggle) {
            return;
        }
        var menu = { header: header, toggle: toggle };
        bindMenuToggle(menu);
        window.matchMedia(ADMIN_DESKTOP_QUERY).addEventListener("change", function () {
            setMenuOpen(menu, false);
        });
    }

    /* Danh dau muc menu quan tri khop duong dan dang mo; trang con (vd. .../edit) danh dau muc cha */
    function initAdminCurrentPage() {
        var links = document.querySelectorAll(".admin-nav a[href]:not([target])");
        var path = window.location.pathname;
        var best = null;
        links.forEach(function (link) {
            var linkPath = link.pathname;
            var matches = path === linkPath || path.indexOf(linkPath + "/") === 0;
            if (matches && (!best || linkPath.length > best.pathname.length)) {
                best = link;
            }
        });
        if (best) {
            best.setAttribute("aria-current", best.pathname === path ? "page" : "true");
        }
    }

    /* Phan chung cua hai menu: bam nut de mo/dong, Esc de dong */
    function bindMenuToggle(menu) {
        menu.toggle.addEventListener("click", function () {
            setMenuOpen(menu, !isMenuOpen(menu));
        });
        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && isMenuOpen(menu)) {
                setMenuOpen(menu, false);
                menu.toggle.focus();
            }
        });
    }

    function bindPublicMenu(menu) {
        menu.panel.addEventListener("click", function (event) {
            if (event.target.closest("a")) {
                setMenuOpen(menu, false);
            }
        });
        menu.desktop.addEventListener("change", function () {
            setMenuOpen(menu, false);
            placeSearch(menu);
        });
    }

    function isMenuOpen(menu) {
        return menu.header.classList.contains("is-open");
    }

    function setMenuOpen(menu, open) {
        if (open) {
            window.scrollTo({ top: 0, behavior: "instant" });
        }
        menu.header.classList.toggle("is-open", open);
        menu.toggle.setAttribute("aria-expanded", String(open));
        setPageInert(open);
    }

    function setPageInert(inert) {
        var regions = document.querySelectorAll("main, .site-footer");
        regions.forEach(function (region) {
            region.inert = inert;
        });
    }

    /* Tren man hinh nho, o tim kiem dung truoc menu; doi trong DOM de thu tu Tab khop voi thu tu nhin thay */
    function placeSearch(menu) {
        if (!menu.search) {
            return;
        }
        if (menu.desktop.matches) {
            menu.panel.appendChild(menu.search);
        } else {
            menu.panel.insertBefore(menu.search, menu.panel.firstElementChild);
        }
    }

    /* ---------- Modal: data-modal-open, data-modal-close ---------- */

    function initModal() {
        document.addEventListener("click", function (event) {
            var opener = event.target.closest("[data-modal-open]");
            if (opener) {
                openModal(document.getElementById(opener.getAttribute("data-modal-open")), opener);
                return;
            }
            var closer = event.target.closest("[data-modal-close]");
            if (closer) {
                closeModal(closer.closest("dialog"));
            }
        });
        initBackdropClose();
    }

    /* Chi dong khi ca luc nhan va luc tha chuot deu o nen mo, tranh dong nham khi boi den chu */
    function initBackdropClose() {
        var pressedOn = null;
        document.addEventListener("pointerdown", function (event) {
            pressedOn = event.target;
        });
        document.addEventListener("click", function (event) {
            if (event.target === pressedOn && event.target.matches("dialog.modal")) {
                closeModal(event.target);
            }
        });
    }

    function openModal(dialog, opener) {
        if (!dialog || dialog.open) {
            return;
        }
        dialog.addEventListener("close", function () {
            opener.focus();
        }, { once: true });
        dialog.showModal();
    }

    function closeModal(dialog) {
        if (dialog && dialog.open) {
            dialog.close();
        }
    }

    /* ---------- Toast: noi dung lay tu thuoc tinh data-toast-message ---------- */

    function initToast() {
        var element = document.querySelector(".toast");
        var message = element ? element.querySelector(".toast__message") : null;
        if (!message) {
            return;
        }
        pageToast = {
            element: element,
            message: message,
            duration: Number(element.getAttribute("data-toast-duration")) || DEFAULT_TOAST_DURATION,
            timer: null
        };
        bindToastEvents(pageToast);
    }

    function bindToastEvents(toast) {
        document.addEventListener("click", function (event) {
            var trigger = event.target.closest("[data-toast-message]");
            if (trigger) {
                showToast(toast, trigger.getAttribute("data-toast-message"));
            }
        });
        var closeButton = toast.element.querySelector(".toast__close");
        if (closeButton) {
            closeButton.addEventListener("click", function () {
                hideToast(toast);
            });
        }
    }

    function showToast(toast, text) {
        toast.element.classList.add("is-open");
        toast.message.textContent = text;
        scheduleToastHide(toast);
    }

    /* Khong tu an khi nguoi dung dang re chuot hoac dat focus vao toast */
    function scheduleToastHide(toast) {
        window.clearTimeout(toast.timer);
        toast.timer = window.setTimeout(function () {
            if (isToastInUse(toast)) {
                scheduleToastHide(toast);
            } else {
                hideToast(toast);
            }
        }, toast.duration);
    }

    function isToastInUse(toast) {
        return toast.element.matches(":hover") || toast.element.contains(document.activeElement);
    }

    function hideToast(toast) {
        window.clearTimeout(toast.timer);
        toast.element.classList.remove("is-open");
        toast.message.textContent = "";
    }

    /* Phan nao thieu phan tu tren trang thi tu bo qua. Hoi xac nhan phai dang ky truoc trang thai dang gui */
    function initMainApp() {
        if (window.__appInitialized) {
            return;
        }
        window.__appInitialized = true;
        bindImageUploadForms();
        bindConfirmAndSubmitGuard();
        initSubmitState();
        bindCopyButtons();
        initNavToggle();
        initAdminMenu();
        initAdminCurrentPage();
        initModal();
        initToast();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initMainApp);
    } else {
        initMainApp();
    }
})();
