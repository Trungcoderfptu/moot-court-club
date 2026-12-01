(function () {
    function initSettingsForm() {
        if (window.__settingsFormInitialized) {
            return;
        }
        var form = document.getElementById("settings-form");
        var editorEl = document.getElementById("settings-quill-editor");
        var contentInput = document.getElementById("settings-about-us-input");

        if (!form || !editorEl || !contentInput || typeof window.Quill !== "function") {
            return;
        }
        window.__settingsFormInitialized = true;

        var placeholder = editorEl.getAttribute("data-placeholder") || "";

        var quill = new window.Quill(editorEl, {
            theme: "snow",
            placeholder: placeholder,
            modules: {
                toolbar: [
                    [{ header: [1, 2, 3, false] }],
                    ["bold", "italic", "underline", "strike"],
                    ["blockquote", "code-block"],
                    [{ list: "ordered" }, { list: "bullet" }],
                    [{ align: [] }, { indent: "-1" }, { indent: "+1" }],
                    ["link"],
                    ["clean"]
                ]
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
            var html = quill.root.innerHTML;
            if (html === "<p><br></p>") {
                contentInput.value = "";
            } else {
                contentInput.value = html;
            }
        }

        quill.on("text-change", function () {
            syncQuillToInput();
        });

        form.addEventListener("submit", function () {
            syncQuillToInput();
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initSettingsForm);
    } else {
        initSettingsForm();
    }
})();
