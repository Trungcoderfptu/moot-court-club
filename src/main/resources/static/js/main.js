/* Khung JS client cho Moot Court Club (tuyet doi khong hardcode chuoi Tieng Viet trong file .js) */
(function () {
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
        bindConfirmAndSubmitGuard();
        bindCopyButtons();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initMainApp);
    } else {
        initMainApp();
    }
})();
