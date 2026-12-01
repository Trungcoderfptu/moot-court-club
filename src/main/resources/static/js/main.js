/* Khung JS client cho Moot Court Club (tuyet doi khong hardcode chuoi Tieng Viet trong file .js) */
(function () {
    var DEFAULT_MAX_IMAGE_BYTES = 5 * 1024 * 1024;
    var ALLOWED_IMAGE_EXTENSIONS = ["jpg", "jpeg", "png", "webp"];
    var ALLOWED_IMAGE_MIME_TYPES = ["image/jpeg", "image/png", "image/webp"];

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

    function bindConfirmAndSubmitGuard() {
        document.addEventListener("submit", function (event) {
            if (event.defaultPrevented) {
                return;
            }
            var form = event.target;
            if (!form || typeof form.getAttribute !== "function") {
                return;
            }
            var submitter = event.submitter;
            var confirmMessage = (submitter && typeof submitter.getAttribute === "function"
                ? submitter.getAttribute("data-confirm")
                : null) || form.getAttribute("data-confirm");
            if (confirmMessage && !window.confirm(confirmMessage)) {
                event.preventDefault();
                return;
            }
            var method = (form.getAttribute("method") || "get").toLowerCase();
            if (method === "post") {
                lockSubmitterTemporarily(submitter);
            }
        });

        window.addEventListener("pageshow", function () {
            var lockedButtons = document.querySelectorAll("[data-submit-locked='true']");
            lockedButtons.forEach(function (btn) {
                btn.disabled = false;
                btn.removeAttribute("data-submit-locked");
            });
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
                    if (feedbackEl) {
                        feedbackEl.textContent = okMsg;
                    }
                })
                .catch(function () {
                    if (feedbackEl) {
                        feedbackEl.textContent = errMsg;
                    }
                });
        });
    }

    function initMainApp() {
        if (window.__appInitialized) {
            return;
        }
        window.__appInitialized = true;
        bindImageUploadForms();
        bindConfirmAndSubmitGuard();
        bindCopyButtons();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initMainApp);
    } else {
        initMainApp();
    }
})();
