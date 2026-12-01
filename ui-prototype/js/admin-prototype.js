/*
 * CHI DUNG CHO BAN TINH, khong chuyen sang src/ (ban that dung static/js/admin-article-form.js).
 * - Chan viec gui bieu mau vi khong co backend, bao bang toast.
 * - Dung Quill va modal thu vien anh theo cung cau truc voi ban that de xem giao dien.
 * Chu hien thi lay tu thuoc tinh data-* tren HTML. Tai sau main.js (va sau quill.js neu co).
 */
(function () {
    var RESTORE_DELAY = 1200;
    var TOAST_DURATION = 4000;
    /* Giong thanh cong cu trong admin-article-form.js */
    var TOOLBAR = [
        [{ header: [1, 2, 3, false] }],
        ["bold", "italic", "underline", "strike"],
        ["blockquote", "code-block"],
        [{ list: "ordered" }, { list: "bullet" }],
        [{ align: [] }, { indent: "-1" }, { indent: "+1" }],
        ["link", "image"],
        ["clean"]
    ];
    var toastTimer = null;

    /* ---------- Gui bieu mau ---------- */

    function showPrototypeToast() {
        var toast = document.querySelector(".toast");
        if (!toast) {
            return;
        }
        toast.querySelector(".toast__message").textContent = document.body.getAttribute("data-prototype-submit");
        toast.classList.add("is-open");
        window.clearTimeout(toastTimer);
        toastTimer = window.setTimeout(function () {
            toast.classList.remove("is-open");
        }, TOAST_DURATION);
    }

    /* Nghe o window nen chay sau cung: chi toi day khi bieu mau thuc su se duoc gui */
    function stopSubmit(event) {
        if (event.defaultPrevented) {
            return;
        }
        event.preventDefault();
        showPrototypeToast();
        /* Gia lap tai trang xong de nut het trang thai dang gui */
        window.setTimeout(function () {
            window.dispatchEvent(new Event("pageshow"));
        }, RESTORE_DELAY);
    }

    /* ---------- Trinh soan thao ---------- */

    function createEditor() {
        var element = document.getElementById("quill-editor");
        var input = document.getElementById("article-content-input");
        if (!element || !input || typeof window.Quill !== "function") {
            return null;
        }
        var quill = new window.Quill(element, {
            theme: "snow",
            placeholder: element.getAttribute("data-placeholder") || "",
            modules: { toolbar: TOOLBAR }
        });
        if (input.value.trim()) {
            quill.setContents(quill.clipboard.convert({ html: input.value, text: "" }), "silent");
        }
        quill.on("text-change", function () {
            input.value = quill.root.innerHTML;
        });
        nameEditor(element, quill);
        return quill;
    }

    /* Dat ten cho vung soan thao va cac nut cong cu de trinh doc man hinh doc duoc */
    function nameEditor(element, quill) {
        quill.root.setAttribute("role", "textbox");
        quill.root.setAttribute("aria-multiline", "true");
        quill.root.setAttribute("aria-labelledby", element.getAttribute("data-labelledby"));
        var toolbar = quill.getModule("toolbar").container;
        var labels = element.dataset;
        var names = {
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
        Object.keys(names).forEach(function (selector) {
            var control = toolbar.querySelector(selector);
            if (control && names[selector]) {
                control.setAttribute("aria-label", names[selector]);
                control.setAttribute("title", names[selector]);
            }
        });
    }

    /* ---------- Modal thu vien anh ---------- */

    function initMediaPicker(quill) {
        var dialog = document.getElementById("media-picker-dialog");
        if (!dialog) {
            return;
        }
        var picker = {
            dialog: dialog,
            quill: quill,
            target: "thumbnail",
            status: document.getElementById("modal-media-status"),
            grid: document.getElementById("modal-media-grid"),
            file: document.getElementById("modal-media-file")
        };
        bindOpeners(picker);
        document.getElementById("modal-media-close").addEventListener("click", function () {
            dialog.close();
        });
        document.getElementById("modal-media-upload-btn").addEventListener("click", function () {
            demoUpload(picker);
        });
        picker.file.addEventListener("change", function () {
            setStatus(picker, "", false);
        });
    }

    function bindOpeners(picker) {
        Array.prototype.forEach.call(document.querySelectorAll("[data-media-target]"), function (button) {
            button.addEventListener("click", function () {
                openPicker(picker, button.getAttribute("data-media-target"));
            });
        });
        if (picker.quill) {
            picker.quill.getModule("toolbar").addHandler("image", function () {
                openPicker(picker, "editor");
            });
        }
    }

    function openPicker(picker, target) {
        picker.target = target;
        renderGrid(picker);
        picker.dialog.showModal();
    }

    function setStatus(picker, text, isError) {
        picker.status.textContent = text || "";
        picker.status.classList.toggle("field-error", Boolean(isError));
        picker.file.classList.toggle("is-invalid", Boolean(isError));
        picker.file.setAttribute("aria-invalid", String(Boolean(isError)));
    }

    /* data-demo-state tren <dialog> cho xem trang thai trong, dang tai, loi */
    function renderGrid(picker) {
        var state = picker.dialog.getAttribute("data-demo-state");
        var messages = { empty: "data-msg-empty", loading: "data-msg-loading", error: "data-msg-load-error" };
        picker.grid.textContent = "";
        setStatus(picker, "", false);
        var pageInfo = document.getElementById("modal-media-page-info");
        document.getElementById("modal-media-prev").disabled = true;
        document.getElementById("modal-media-next").disabled = true;
        pageInfo.textContent = "";
        if (messages[state]) {
            picker.status.textContent = picker.dialog.getAttribute(messages[state]);
            picker.status.classList.toggle("field-error", state === "error");
            return;
        }
        var items = document.getElementById("media-demo-items").content.querySelectorAll("img");
        Array.prototype.forEach.call(items, function (item) {
            picker.grid.appendChild(createCard(picker, item.getAttribute("src"), item.getAttribute("alt")));
        });
        pageInfo.textContent = picker.dialog.getAttribute("data-msg-page-prefix") + " 1 / 1";
    }

    /* Cung cau truc voi renderMediaGrid cua ban that: article > img, p, button */
    function createCard(picker, source, name) {
        var card = document.createElement("article");
        var image = document.createElement("img");
        image.setAttribute("src", source);
        image.setAttribute("alt", name);
        image.setAttribute("width", "140");
        image.setAttribute("loading", "lazy");
        var title = document.createElement("p");
        title.textContent = name;
        var button = document.createElement("button");
        button.type = "button";
        button.textContent = picker.dialog.getAttribute("data-msg-select-btn");
        button.addEventListener("click", function () {
            picker.dialog.close();
            applyMedia(picker, source);
        });
        card.appendChild(image);
        card.appendChild(title);
        card.appendChild(button);
        return card;
    }

    function applyMedia(picker, source) {
        if (picker.target === "thumbnail") {
            var preview = document.getElementById("thumbnail-preview");
            document.getElementById("article-thumbnail-url").value = source;
            preview.setAttribute("src", source);
            preview.classList.remove("is-hidden");
        } else if (picker.quill) {
            var range = picker.quill.getSelection(true);
            var index = range ? range.index : picker.quill.getLength();
            picker.quill.insertEmbed(index, "image", source, "user");
            picker.quill.setSelection(index + 1, 0, "silent");
        }
    }

    function demoUpload(picker) {
        if (!picker.file.files.length) {
            setStatus(picker, picker.dialog.getAttribute("data-msg-no-file"), true);
            picker.file.focus();
            return;
        }
        setStatus(picker, picker.dialog.getAttribute("data-msg-uploading"), false);
        window.setTimeout(function () {
            setStatus(picker, picker.dialog.getAttribute("data-msg-upload-error"), true);
        }, RESTORE_DELAY);
    }

    window.addEventListener("submit", stopSubmit);
    initMediaPicker(createEditor());
})();
