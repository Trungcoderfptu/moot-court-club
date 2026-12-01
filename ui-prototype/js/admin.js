/*
 * JS khu vuc quan tri: menu thu gon va hop xac nhan.
 * Pha B: GOP vao static/js/main.js, thay phan goi window.confirm trong bindConfirmAndSubmitGuard,
 * khong chep de (xem NOTES-PHA-B.md muc P22, A8).
 * Tai file nay TRUOC main.js de hoi xac nhan chay truoc trang thai dang gui.
 * Tuyet doi khong viet chuoi Tieng Viet trong file .js; chu hien thi lay tu HTML.
 */
(function () {
    var DESKTOP_QUERY = "(min-width: 64em)";
    var confirmApproved = false;
    var pendingRequest = null;

    function initAdminApp() {
        if (window.__adminInitialized) {
            return;
        }
        window.__adminInitialized = true;
        initAdminMenu();
        initConfirm();
    }

    /* ---------- Menu thu gon ---------- */

    function initAdminMenu() {
        var header = document.querySelector(".admin-header");
        var toggle = header ? header.querySelector(".admin-header__toggle") : null;
        if (!toggle) {
            return;
        }
        var menu = { header: header, toggle: toggle };
        toggle.addEventListener("click", function () {
            setMenuOpen(menu, !isMenuOpen(menu));
        });
        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && isMenuOpen(menu)) {
                setMenuOpen(menu, false);
                menu.toggle.focus();
            }
        });
        window.matchMedia(DESKTOP_QUERY).addEventListener("change", function () {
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
        var main = document.querySelector("main");
        if (main) {
            main.inert = open;
        }
    }

    /* ---------- Hop xac nhan ---------- */

    /* Thu tu bao ve: <dialog> -> window.confirm -> nut xoa bi khoa san trong HTML khi script khong chay */
    function initConfirm() {
        var dialog = document.getElementById("confirm-dialog");
        if (canUseDialog(dialog)) {
            bindConfirmDialog(dialog);
        }
        document.addEventListener("submit", function (event) {
            guardSubmit(event, dialog);
        });
        unlockGuardedButtons();
    }

    /* Chi mo khoa SAU KHI da gan xong phan hoi xac nhan */
    function unlockGuardedButtons() {
        var buttons = document.querySelectorAll("[data-needs-confirm]");
        Array.prototype.forEach.call(buttons, function (button) {
            button.disabled = false;
        });
        document.body.classList.add("is-confirm-ready");
    }

    function canUseDialog(dialog) {
        return Boolean(dialog
            && typeof dialog.showModal === "function"
            && typeof HTMLFormElement.prototype.requestSubmit === "function"
            && dialog.querySelector("[data-confirm-message]")
            && dialog.querySelector("[data-confirm-accept]")
            && dialog.querySelector("[data-confirm-cancel]"));
    }

    function readConfirmMessage(form, submitter) {
        var fromButton = submitter ? submitter.getAttribute("data-confirm") : null;
        return fromButton || form.getAttribute("data-confirm");
    }

    function guardSubmit(event, dialog) {
        if (event.defaultPrevented || confirmApproved) {
            return;
        }
        var message = readConfirmMessage(event.target, event.submitter);
        if (!message) {
            return;
        }
        if (!canUseDialog(dialog)) {
            askBrowser(event, message);
            return;
        }
        /* Chan truoc, chi gui lai khi nguoi dung dong y: co loi giua chung thi van khong gui */
        event.preventDefault();
        openConfirm(dialog, { form: event.target, submitter: event.submitter, message: message });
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

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initAdminApp);
    } else {
        initAdminApp();
    }
})();
