/* Script rieng cho form soan thao bai viet (Quill Editor + Modal Thu vien anh) */
/* Tuyet doi khong hardcode chuoi Tieng Viet trong file .js; doc tu thuoc tinh data-* tren HTML */
(function () {
    function getCsrfHeaders() {
        var headers = {};
        var tokenMeta = document.querySelector("meta[name='_csrf']");
        var headerMeta = document.querySelector("meta[name='_csrf_header']");
        if (tokenMeta && headerMeta) {
            headers[headerMeta.getAttribute("content")] = tokenMeta.getAttribute("content");
            return headers;
        }
        var csrfInput = document.querySelector("#article-form input[name='_csrf']");
        if (csrfInput) {
            headers["X-CSRF-TOKEN"] = csrfInput.value;
        }
        return headers;
    }

    function initArticleForm() {
        if (window.__articleFormInitialized) {
            return;
        }
        var form = document.getElementById("article-form");
        var editorEl = document.getElementById("quill-editor");
        var contentInput = document.getElementById("article-content-input");
        if (!form || !editorEl || !contentInput || typeof window.Quill !== "function") {
            return;
        }
        window.__articleFormInitialized = true;

        var dialog = document.getElementById("media-picker-dialog");
        var titleInput = document.getElementById("article-title");
        var categoryInput = document.getElementById("article-category");
        var statusInput = document.getElementById("article-status");
        var summaryBanner = document.getElementById("article-form-error-summary");
        var thumbnailInput = document.getElementById("article-thumbnail-url");
        var thumbnailPreview = document.getElementById("thumbnail-preview");
        var openForThumbBtn = document.getElementById("open-media-for-thumbnail");
        var openForEditorBtn = document.getElementById("open-media-for-editor");

        var currentTarget = "thumbnail";
        var currentPage = 0;

        var quill = new window.Quill(editorEl, {
            theme: "snow",
            placeholder: editorEl.getAttribute("data-placeholder") || "",
            modules: {
                toolbar: {
                    container: [
                        [{ header: [1, 2, 3, false] }],
                        ["bold", "italic", "underline", "strike"],
                        ["blockquote", "code-block"],
                        [{ list: "ordered" }, { list: "bullet" }],
                        [{ align: [] }, { indent: "-1" }, { indent: "+1" }],
                        ["link", "image"],
                        ["clean"]
                    ],
                    handlers: {
                        image: function () {
                            openMediaPicker("editor");
                        }
                    }
                }
            }
        });

        if (window.MootCourtClient) {
            if (typeof window.MootCourtClient.hardenQuillAgainstRawImages === "function") {
                window.MootCourtClient.hardenQuillAgainstRawImages(quill);
            }
            if (typeof window.MootCourtClient.loadQuillInitialHtml === "function") {
                window.MootCourtClient.loadQuillInitialHtml(quill, contentInput.value);
            } else if (contentInput.value && contentInput.value.trim().length > 0) {
                quill.clipboard.dangerouslyPasteHTML(contentInput.value);
            }
            if (typeof window.MootCourtClient.enhanceQuillAccessibility === "function") {
                window.MootCourtClient.enhanceQuillAccessibility(editorEl, quill);
            }
        } else if (contentInput.value && contentInput.value.trim().length > 0) {
            quill.clipboard.dangerouslyPasteHTML(contentInput.value);
        }

        function syncQuillToInput() {
            contentInput.value = quill.root.innerHTML;
        }

        function hasQuillVisibleContent() {
            var plainText = (quill.getText() || "").replace(/\u00a0/g, " ").trim();
            if (plainText.length > 0) {
                return true;
            }
            return quill.root.querySelector("img") !== null;
        }

        function getFieldErrorElement(fieldName) {
            return form.querySelector("[data-field-error='" + fieldName + "']");
        }

        function setFieldValidationState(fieldName, controlEl, isValid) {
            var errorEl = getFieldErrorElement(fieldName);
            if (isValid) {
                if (controlEl) {
                    controlEl.classList.remove("is-invalid");
                    controlEl.setAttribute("aria-invalid", "false");
                }
                if (errorEl) {
                    errorEl.textContent = "";
                    errorEl.classList.add("is-hidden");
                }
                return;
            }

            if (controlEl) {
                controlEl.classList.add("is-invalid");
                controlEl.setAttribute("aria-invalid", "true");
            }
            if (errorEl) {
                var requiredMsg = errorEl.getAttribute("data-msg-required") || "";
                if (!errorEl.textContent || errorEl.textContent.trim().length === 0) {
                    errorEl.textContent = requiredMsg;
                }
                errorEl.classList.remove("is-hidden");
            }
        }

        function refreshSummaryBanner() {
            if (!summaryBanner) {
                return;
            }
            var hasVisibleFieldError = form.querySelector(".field-error:not(.is-hidden)") !== null;
            if (!hasVisibleFieldError) {
                summaryBanner.classList.add("is-hidden");
            }
        }

        function validateRequiredFields() {
            var checks = [
                {
                    field: "title",
                    control: titleInput,
                    valid: !!(titleInput && titleInput.value.trim().length > 0)
                },
                {
                    field: "categoryId",
                    control: categoryInput,
                    valid: !!(categoryInput && categoryInput.value.trim().length > 0)
                },
                {
                    field: "content",
                    control: editorEl,
                    valid: hasQuillVisibleContent()
                },
                {
                    field: "status",
                    control: statusInput,
                    valid: !!(statusInput && statusInput.value.trim().length > 0)
                }
            ];

            var firstInvalid = null;
            checks.forEach(function (item) {
                setFieldValidationState(item.field, item.control, item.valid);
                if (!item.valid && !firstInvalid) {
                    firstInvalid = item;
                }
            });

            if (!firstInvalid) {
                if (summaryBanner) {
                    summaryBanner.classList.add("is-hidden");
                }
                return true;
            }

            if (summaryBanner) {
                summaryBanner.textContent = summaryBanner.getAttribute("data-msg-summary") || "";
                summaryBanner.classList.remove("is-hidden");
            }

            if (firstInvalid.field === "content") {
                quill.focus();
                editorEl.scrollIntoView({ behavior: "smooth", block: "center" });
            } else if (firstInvalid.control) {
                firstInvalid.control.focus();
                firstInvalid.control.scrollIntoView({ behavior: "smooth", block: "center" });
            }
            return false;
        }

        quill.on("text-change", function () {
            syncQuillToInput();
            if (hasQuillVisibleContent()) {
                setFieldValidationState("content", editorEl, true);
                refreshSummaryBanner();
            }
        });

        if (titleInput) {
            titleInput.addEventListener("input", function () {
                if (titleInput.value.trim().length > 0) {
                    setFieldValidationState("title", titleInput, true);
                    refreshSummaryBanner();
                }
            });
        }
        if (categoryInput) {
            categoryInput.addEventListener("change", function () {
                if (categoryInput.value.trim().length > 0) {
                    setFieldValidationState("categoryId", categoryInput, true);
                    refreshSummaryBanner();
                }
            });
        }
        if (statusInput) {
            statusInput.addEventListener("change", function () {
                if (statusInput.value.trim().length > 0) {
                    setFieldValidationState("status", statusInput, true);
                    refreshSummaryBanner();
                }
            });
        }

        [
            { id: "article-slug", field: "slug" },
            { id: "article-summary", field: "summary" },
            { id: "article-thumbnail-url", field: "thumbnailUrl" },
            { id: "article-meta-description", field: "metaDescription" }
        ].forEach(function (entry) {
            var el = document.getElementById(entry.id);
            if (el) {
                el.addEventListener("input", function () {
                    setFieldValidationState(entry.field, el, true);
                    refreshSummaryBanner();
                });
            }
        });

        form.addEventListener("submit", function (event) {
            syncQuillToInput();
            if (!validateRequiredFields()) {
                event.preventDefault();
            }
        });

        if (thumbnailInput && thumbnailPreview) {
            thumbnailInput.addEventListener("input", function () {
                updateThumbnailPreview(thumbnailInput.value);
            });
        }

        function updateThumbnailPreview(url) {
            if (!thumbnailPreview) {
                return;
            }
            var trimmed = url ? url.trim() : "";
            if (trimmed.length > 0) {
                thumbnailPreview.setAttribute("src", trimmed);
                thumbnailPreview.classList.remove("is-hidden");
            } else {
                thumbnailPreview.removeAttribute("src");
                thumbnailPreview.classList.add("is-hidden");
            }
        }

        function applySelectedMedia(filePath) {
            if (!filePath) {
                return;
            }
            if (currentTarget === "thumbnail") {
                if (thumbnailInput) {
                    thumbnailInput.value = filePath;
                    updateThumbnailPreview(filePath);
                }
            } else {
                var range = quill.getSelection(true);
                var index = range ? range.index : quill.getLength();
                quill.insertEmbed(index, "image", filePath, "user");
                quill.setSelection(index + 1, 0, "silent");
                syncQuillToInput();
            }
        }

        var statusEl = document.getElementById("modal-media-status");
        var gridEl = document.getElementById("modal-media-grid");
        var pageInfoEl = document.getElementById("modal-media-page-info");
        var prevBtn = document.getElementById("modal-media-prev");
        var nextBtn = document.getElementById("modal-media-next");
        var closeBtn = document.getElementById("modal-media-close");
        var fileInput = document.getElementById("modal-media-file");
        var uploadBtn = document.getElementById("modal-media-upload-btn");

        function setModalStatus(text, isError) {
            if (!statusEl) {
                return;
            }
            statusEl.textContent = text || "";
            if (isError) {
                statusEl.classList.add("field-error");
            } else {
                statusEl.classList.remove("field-error");
            }
        }

        function setModalFileInvalidState(isInvalid, message) {
            if (fileInput) {
                if (isInvalid) {
                    fileInput.classList.add("is-invalid");
                    fileInput.setAttribute("aria-invalid", "true");
                } else {
                    fileInput.classList.remove("is-invalid");
                    fileInput.setAttribute("aria-invalid", "false");
                }
            }
            if (isInvalid) {
                setModalStatus(message || (dialog ? dialog.getAttribute("data-msg-upload-error") : ""), true);
            } else {
                setModalStatus(message || "", false);
            }
        }

        function validateModalFileInput() {
            if (!fileInput) {
                return { valid: false, message: dialog ? dialog.getAttribute("data-msg-no-file") : "" };
            }
            if (window.MootCourtClient && typeof window.MootCourtClient.validateImageInput === "function") {
                return window.MootCourtClient.validateImageInput(fileInput);
            }
            if (!fileInput.files || fileInput.files.length === 0) {
                return { valid: false, message: dialog ? dialog.getAttribute("data-msg-no-file") : "" };
            }
            return { valid: true, message: "" };
        }

        function openMediaPicker(target) {
            if (!dialog) {
                return;
            }
            currentTarget = target || "thumbnail";
            currentPage = 0;
            setModalFileInvalidState(false, "");
            if (typeof dialog.showModal === "function") {
                dialog.showModal();
            } else {
                dialog.setAttribute("open", "open");
            }
            loadMediaPage(0);
        }

        function closeMediaPicker() {
            if (!dialog) {
                return;
            }
            if (typeof dialog.close === "function") {
                dialog.close();
            } else {
                dialog.removeAttribute("open");
            }
        }

        function renderMediaGrid(data) {
            if (!gridEl) {
                return;
            }
            gridEl.textContent = "";
            var items = data && Array.isArray(data.content) ? data.content : [];
            if (items.length === 0) {
                setModalStatus(dialog.getAttribute("data-msg-empty") || "");
            } else {
                setModalStatus("");
            }

            var selectLabel = dialog.getAttribute("data-msg-select-btn") || "Select";
            items.forEach(function (item) {
                var card = document.createElement("article");
                var img = document.createElement("img");
                img.setAttribute("src", item.filePath || "");
                img.setAttribute("alt", item.fileName || "");
                img.setAttribute("width", "140");
                img.setAttribute("loading", "lazy");

                var title = document.createElement("p");
                title.textContent = item.fileName || "";

                var btn = document.createElement("button");
                btn.type = "button";
                btn.textContent = selectLabel;
                btn.addEventListener("click", function () {
                    applySelectedMedia(item.filePath);
                    closeMediaPicker();
                });

                card.appendChild(img);
                card.appendChild(title);
                card.appendChild(btn);
                gridEl.appendChild(card);
            });

            var totalPages = data && typeof data.totalPages === "number" ? data.totalPages : 0;
            var pageNum = data && typeof data.page === "number" ? data.page : 0;
            var prefix = dialog.getAttribute("data-msg-page-prefix") || "";
            if (pageInfoEl) {
                pageInfoEl.textContent = totalPages > 0 ? (prefix + " " + (pageNum + 1) + " / " + totalPages).trim() : "";
            }
            if (prevBtn) {
                prevBtn.disabled = !(data && data.hasPrevious);
            }
            if (nextBtn) {
                nextBtn.disabled = !(data && data.hasNext);
            }
        }

        function loadMediaPage(page) {
            if (!dialog) {
                return;
            }
            currentPage = Math.max(0, page);
            var listUrl = dialog.getAttribute("data-api-list-url");
            setModalStatus(dialog.getAttribute("data-msg-loading") || "");

            fetch(listUrl + "?page=" + currentPage + "&size=12", {
                method: "GET",
                credentials: "same-origin"
            })
                .then(function (resp) {
                    if (!resp.ok) {
                        throw new Error("HTTP " + resp.status);
                    }
                    return resp.json();
                })
                .then(renderMediaGrid)
                .catch(function () {
                    setModalStatus(dialog.getAttribute("data-msg-load-error") || "", true);
                });
        }

        function handleQuickUpload() {
            if (!dialog || !fileInput) {
                return;
            }
            var validation = validateModalFileInput();
            if (!validation.valid) {
                setModalFileInvalidState(true, validation.message);
                fileInput.focus();
                return;
            }
            setModalFileInvalidState(false, "");

            var uploadUrl = dialog.getAttribute("data-api-upload-url");
            var subFolder = dialog.getAttribute("data-subfolder") || "articles";
            var formData = new FormData();
            formData.append("file", fileInput.files[0]);
            formData.append("subFolder", subFolder);

            setModalStatus(dialog.getAttribute("data-msg-uploading") || "", false);
            if (uploadBtn) {
                uploadBtn.disabled = true;
            }

            fetch(uploadUrl, {
                method: "POST",
                headers: getCsrfHeaders(),
                body: formData,
                credentials: "same-origin"
            })
                .then(function (resp) {
                    if (!resp.ok) {
                        return resp.json().catch(function () {
                            return null;
                        }).then(function (errBody) {
                            var msg = errBody && errBody.message
                                ? errBody.message
                                : (dialog.getAttribute("data-msg-upload-error") || "");
                            throw new Error(msg);
                        });
                    }
                    return resp.json();
                })
                .then(function (created) {
                    fileInput.value = "";
                    setModalFileInvalidState(false, "");
                    applySelectedMedia(created.filePath);
                    loadMediaPage(0);
                    closeMediaPicker();
                })
                .catch(function (err) {
                    setModalFileInvalidState(true, err && err.message ? err.message : (dialog.getAttribute("data-msg-upload-error") || ""));
                })
                .finally(function () {
                    if (uploadBtn) {
                        uploadBtn.disabled = false;
                    }
                });
        }

        if (fileInput) {
            fileInput.addEventListener("change", function () {
                if (!fileInput.files || fileInput.files.length === 0) {
                    setModalFileInvalidState(false, "");
                    return;
                }
                var validation = validateModalFileInput();
                setModalFileInvalidState(!validation.valid, validation.message);
            });
        }

        if (openForThumbBtn) {
            openForThumbBtn.addEventListener("click", function () {
                openMediaPicker("thumbnail");
            });
        }
        if (openForEditorBtn) {
            openForEditorBtn.addEventListener("click", function () {
                openMediaPicker("editor");
            });
        }
        if (prevBtn) {
            prevBtn.addEventListener("click", function () {
                loadMediaPage(currentPage - 1);
            });
        }
        if (nextBtn) {
            nextBtn.addEventListener("click", function () {
                loadMediaPage(currentPage + 1);
            });
        }
        if (closeBtn) {
            closeBtn.addEventListener("click", closeMediaPicker);
        }
        if (uploadBtn) {
            uploadBtn.addEventListener("click", handleQuickUpload);
        }
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initArticleForm);
    } else {
        initArticleForm();
    }
})();
