/* Khung JS client cho Moot Court Club (tuyet doi khong hardcode chuoi Tieng Viet trong file .js) */
(function () {
    var DEFAULT_MAX_IMAGE_BYTES = 5 * 1024 * 1024;
    var ALLOWED_IMAGE_EXTENSIONS = ["jpg", "jpeg", "png", "webp"];
    var ALLOWED_IMAGE_MIME_TYPES = ["image/jpeg", "image/png", "image/webp"];
    var PUBLIC_DESKTOP_QUERY = "(min-width: 64em)";
    var ADMIN_DESKTOP_QUERY = "(min-width: 64em)";
    var DEFAULT_TOAST_DURATION = 5000;
    var MENU_CLOSE_DELAY = 250;
    var HERO_DEFAULT_INTERVAL = 6000;
    var HERO_SWIPE_MIN_PX = 50;
    var HERO_TITLE_SIZE_CLASSES = ["hero__title--md", "hero__title--sm"];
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
            desktop: window.matchMedia(PUBLIC_DESKTOP_QUERY)
        };
        if (!menu.toggle || !menu.panel) {
            return;
        }
        bindMenuToggle(menu);
        bindPublicMenu(menu);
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

    /* ---------- Menu nhieu cap: moi .site-menu__item.has-children dong/mo bang lop is-open ---------- */

    function initSiteMenu() {
        var nav = document.querySelector(".site-nav");
        if (!nav) {
            return;
        }
        var tree = {
            nav: nav,
            desktop: window.matchMedia(PUBLIC_DESKTOP_QUERY),
            timers: new Map()
        };
        bindBranchClicks(tree);
        bindBranchHover(tree);
        bindBranchDismiss(tree);
        resetBranches(tree);
        tree.desktop.addEventListener("change", function () {
            resetBranches(tree);
        });
    }

    function branchItems(tree) {
        return Array.prototype.slice.call(tree.nav.querySelectorAll(".site-menu__item.has-children"));
    }

    function branchToggle(item) {
        return item.querySelector(":scope > .site-menu__row > .site-menu__toggle");
    }

    function setBranch(tree, item, open) {
        window.clearTimeout(tree.timers.get(item));
        item.classList.toggle("is-open", open);
        item.classList.remove("is-flipped");
        var toggle = branchToggle(item);
        if (toggle) {
            toggle.setAttribute("aria-expanded", String(open));
        }
        if (!open) {
            delete item.dataset.openedByHover;
            item.querySelectorAll(".site-menu__item.is-open").forEach(function (child) {
                setBranch(tree, child, false);
            });
        } else if (tree.desktop.matches) {
            closeUnrelatedBranches(tree, item);
            flipBranchIfNeeded(item);
        }
    }

    function closeUnrelatedBranches(tree, keep) {
        branchItems(tree).forEach(function (item) {
            if (item !== keep && !item.contains(keep) && item.classList.contains("is-open")) {
                setBranch(tree, item, false);
            }
        });
    }

    /* Nhanh vuot mep phai thi mo sang trai */
    function flipBranchIfNeeded(item) {
        var sub = item.querySelector(":scope > .site-menu__sub");
        if (sub && sub.getBoundingClientRect().right > document.documentElement.clientWidth - 8) {
            item.classList.add("is-flipped");
        }
    }

    /* Man hep: mo san nhanh chua trang dang xem; man rong: dong het */
    function resetBranches(tree) {
        branchItems(tree).forEach(function (item) {
            var holdsCurrent = Boolean(item.querySelector(":scope > .site-menu__sub [aria-current], :scope > .site-menu__sub .is-trail"));
            setBranch(tree, item, !tree.desktop.matches && holdsCurrent);
        });
    }

    function bindBranchClicks(tree) {
        tree.nav.addEventListener("click", function (event) {
            var toggle = event.target.closest(".site-menu__toggle");
            if (!toggle) {
                return;
            }
            var item = toggle.closest(".site-menu__item");
            if (item.classList.contains("is-open") && item.dataset.openedByHover) {
                delete item.dataset.openedByHover;
                return;
            }
            setBranch(tree, item, !item.classList.contains("is-open"));
        });
    }

    /* Chi chuot (khong phai cham) tren man rong: re vao thi mo, roi ra thi dong sau mot nhip */
    function bindBranchHover(tree) {
        branchItems(tree).forEach(function (item) {
            item.addEventListener("pointerenter", function (event) {
                if (!tree.desktop.matches || event.pointerType !== "mouse") {
                    return;
                }
                window.clearTimeout(tree.timers.get(item));
                if (!item.classList.contains("is-open")) {
                    setBranch(tree, item, true);
                    item.dataset.openedByHover = "true";
                }
            });
            item.addEventListener("pointerleave", function (event) {
                if (!tree.desktop.matches || event.pointerType !== "mouse") {
                    return;
                }
                tree.timers.set(item, window.setTimeout(function () {
                    setBranch(tree, item, false);
                }, MENU_CLOSE_DELAY));
            });
        });
    }

    /* Man rong: Esc dong cap dang mo va tra focus ve nut cua no; focus hoac bam ra ngoai thi dong */
    function bindBranchDismiss(tree) {
        tree.nav.addEventListener("keydown", function (event) {
            var item = event.key === "Escape" && tree.desktop.matches
                ? event.target.closest(".site-menu__item.is-open") : null;
            if (item) {
                event.stopPropagation();
                setBranch(tree, item, false);
                var toggle = branchToggle(item);
                if (toggle) {
                    toggle.focus();
                }
            }
        });
        tree.nav.addEventListener("focusout", function (event) {
            if (!tree.desktop.matches || !event.relatedTarget) {
                return;
            }
            branchItems(tree).forEach(function (item) {
                if (item.classList.contains("is-open") && !item.contains(event.relatedTarget)) {
                    setBranch(tree, item, false);
                }
            });
        });
        document.addEventListener("click", function (event) {
            if (tree.desktop.matches && !tree.nav.contains(event.target)) {
                resetBranches(tree);
            }
        });
    }

    /* ---------- O tim kiem tren header: the details mo bang kinh lup ---------- */

    function initHeaderSearch() {
        var search = document.querySelector(".header-search");
        if (!search) {
            return;
        }
        var summary = search.querySelector("summary");
        var input = search.querySelector("input[type='search']");
        search.addEventListener("toggle", function () {
            if (search.open && input) {
                input.focus();
            }
        });
        search.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && search.open) {
                event.stopPropagation();
                search.open = false;
                summary.focus();
            }
        });
        document.addEventListener("click", function (event) {
            if (search.open && !search.contains(event.target)) {
                search.open = false;
            }
        });
    }

    /* ---------- Slider hero trang chu: chu o data-*, slide hien tai o data-index, trang thai o data-state ---------- */

    function initHeroSlider() {
        var root = document.querySelector("[data-hero-slider]");
        var slides = root ? Array.prototype.slice.call(root.querySelectorAll(".hero__slide")) : [];
        if (!slides.length) {
            return;
        }
        var slider = {
            root: root,
            slides: slides,
            track: root.querySelector(".hero__track"),
            dots: root.querySelector(".hero__dots"),
            toggle: root.querySelector(".hero__toggle"),
            index: 0,
            userPaused: false,
            hovering: false,
            focusing: false,
            timer: null,
            interval: Number(root.getAttribute("data-interval")) || HERO_DEFAULT_INTERVAL,
            motion: window.matchMedia("(prefers-reduced-motion: reduce)")
        };
        labelHeroSlides(slider);
        bindHeroTitleFit(slider);
        if (slides.length < 2) {
            return;
        }
        root.classList.add("is-multi");
        buildHeroDots(slider);
        bindHeroControls(slider);
        showHeroSlide(slider, 0);
        refreshHeroAutoplay(slider);
    }

    function labelHeroSlides(slider) {
        var template = slider.root.getAttribute("data-label-slide") || "";
        slider.slides.forEach(function (slide, position) {
            slide.setAttribute("role", "group");
            slide.setAttribute("aria-roledescription", "slide");
            slide.setAttribute("aria-label", fillHeroLabel(template, position + 1, slider.slides.length));
        });
    }

    function fillHeroLabel(template, number, total) {
        return template.replace("{n}", number).replace("{total}", total);
    }

    function buildHeroDots(slider) {
        var template = slider.root.getAttribute("data-label-dot") || "";
        slider.slides.forEach(function (slide, position) {
            var dot = document.createElement("button");
            dot.type = "button";
            dot.className = "hero__dot";
            dot.setAttribute("aria-label", fillHeroLabel(template, position + 1, slider.slides.length));
            dot.addEventListener("click", function () {
                showHeroSlide(slider, position);
                refreshHeroAutoplay(slider);
            });
            slider.dots.appendChild(dot);
        });
    }

    /* Chi slide dang hien nhan focus va doc boi trinh doc man hinh (inert); chuyen vong tron */
    function showHeroSlide(slider, target) {
        var total = slider.slides.length;
        slider.index = (target + total) % total;
        slider.root.setAttribute("data-index", String(slider.index));
        slider.slides.forEach(function (slide, position) {
            slide.inert = position !== slider.index;
        });
        Array.prototype.forEach.call(slider.dots.children, function (dot, position) {
            if (position === slider.index) {
                dot.setAttribute("aria-current", "true");
            } else {
                dot.removeAttribute("aria-current");
            }
        });
    }

    function bindHeroControls(slider) {
        var root = slider.root;
        root.querySelector(".hero__nav--prev").addEventListener("click", function () {
            showHeroSlide(slider, slider.index - 1);
            refreshHeroAutoplay(slider);
        });
        root.querySelector(".hero__nav--next").addEventListener("click", function () {
            showHeroSlide(slider, slider.index + 1);
            refreshHeroAutoplay(slider);
        });
        slider.toggle.addEventListener("click", function () {
            slider.userPaused = !slider.userPaused;
            refreshHeroAutoplay(slider);
        });
        bindHeroHoldEvents(slider);
        bindHeroKeys(slider);
        bindHeroSwipe(slider);
        document.addEventListener("visibilitychange", function () {
            refreshHeroAutoplay(slider);
        });
        slider.motion.addEventListener("change", function () {
            refreshHeroAutoplay(slider);
        });
    }

    /* Dung tu chuyen khi re chuot hoac focus nam trong slider */
    function bindHeroHoldEvents(slider) {
        var root = slider.root;
        root.addEventListener("mouseenter", function () {
            slider.hovering = true;
            refreshHeroAutoplay(slider);
        });
        root.addEventListener("mouseleave", function () {
            slider.hovering = false;
            refreshHeroAutoplay(slider);
        });
        root.addEventListener("focusin", function () {
            slider.focusing = true;
            refreshHeroAutoplay(slider);
        });
        root.addEventListener("focusout", function (event) {
            slider.focusing = Boolean(event.relatedTarget && root.contains(event.relatedTarget));
            refreshHeroAutoplay(slider);
        });
    }

    /* Mui ten trai/phai chi hoat dong khi focus dang o cac nut dieu khien (khong o link trong slide) */
    function bindHeroKeys(slider) {
        slider.root.addEventListener("keydown", function (event) {
            var onControl = event.target.closest(".hero__bar, .hero__nav");
            if (!onControl || (event.key !== "ArrowLeft" && event.key !== "ArrowRight")) {
                return;
            }
            event.preventDefault();
            showHeroSlide(slider, slider.index + (event.key === "ArrowRight" ? 1 : -1));
            refreshHeroAutoplay(slider);
        });
    }

    /* Nghe tren ca khung slider (khong chi duong truot) de vuot duoc ca khi bat dau tu dai bam o mep */
    function bindHeroSwipe(slider) {
        var startX = null;
        var startY = null;
        slider.root.addEventListener("pointerdown", function (event) {
            if (event.pointerType === "mouse") {
                return;
            }
            startX = event.clientX;
            startY = event.clientY;
        });
        slider.root.addEventListener("pointerup", function (event) {
            if (startX === null) {
                return;
            }
            var deltaX = event.clientX - startX;
            var deltaY = event.clientY - startY;
            startX = null;
            if (Math.abs(deltaX) >= HERO_SWIPE_MIN_PX && Math.abs(deltaX) > Math.abs(deltaY)) {
                showHeroSlide(slider, slider.index + (deltaX < 0 ? 1 : -1));
                refreshHeroAutoplay(slider);
            }
        });
        slider.root.addEventListener("pointercancel", function () {
            startX = null;
        });
    }

    /* Mot cho duy nhat quyet dinh co tu chuyen hay khong, dong bo nut Tam dung, aria-live va dong ho */
    function refreshHeroAutoplay(slider) {
        var running = !slider.userPaused && !slider.motion.matches
            && !slider.hovering && !slider.focusing && !document.hidden;
        window.clearInterval(slider.timer);
        slider.timer = null;
        if (running) {
            slider.timer = window.setInterval(function () {
                showHeroSlide(slider, slider.index + 1);
            }, slider.interval);
        }
        var paused = slider.userPaused || slider.motion.matches;
        slider.root.setAttribute("data-state", paused ? "paused" : "playing");
        slider.track.setAttribute("aria-live", running ? "off" : "polite");
        updateHeroToggleLabel(slider, paused);
    }

    function updateHeroToggleLabel(slider, paused) {
        var label = slider.root.getAttribute(paused ? "data-label-play" : "data-label-pause");
        if (label) {
            slider.toggle.setAttribute("aria-label", label);
        }
    }

    /* Tieu de toi da 3 dong: dai hon thi them lop nho dan (--md, --sm); het co moi bi cat boi line-clamp */
    function bindHeroTitleFit(slider) {
        var lastWidth = 0;
        var fit = function () {
            lastWidth = slider.root.clientWidth;
            slider.slides.forEach(function (slide) {
                var title = slide.querySelector(".hero__title");
                if (title) {
                    fitHeroTitle(title);
                }
            });
        };
        fit();
        if (document.fonts && document.fonts.ready) {
            document.fonts.ready.then(fit);
        }
        if (window.ResizeObserver) {
            new ResizeObserver(function () {
                if (slider.root.clientWidth !== lastWidth) {
                    window.requestAnimationFrame(fit);
                }
            }).observe(slider.root);
        }
    }

    function fitHeroTitle(title) {
        HERO_TITLE_SIZE_CLASSES.forEach(function (name) {
            title.classList.remove(name);
        });
        var step = 0;
        while (title.scrollHeight > title.clientHeight + 1 && step < HERO_TITLE_SIZE_CLASSES.length) {
            title.classList.add(HERO_TITLE_SIZE_CLASSES[step]);
            step += 1;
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
        showResultToast(pageToast);
    }

    /* Thong bao thanh cong tra ve sau khi chuyen trang (data-autotoast) duoc hien them dang toast */
    function showResultToast(toast) {
        var result = document.querySelector("[data-autotoast]");
        if (result) {
            showToast(toast, result.textContent.trim());
        }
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
        initSiteMenu();
        initHeaderSearch();
        initAdminMenu();
        initAdminCurrentPage();
        initModal();
        initToast();
        initHeroSlider();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initMainApp);
    } else {
        initMainApp();
    }
})();
