/* Khung JS client cho Moot Court Club (tuyet doi khong hardcode chuoi Tieng Viet trong file .js) */
(function () {
    var DESKTOP_QUERY = "(min-width: 75em)";
    var DEFAULT_TOAST_DURATION = 5000;

    function initMainApp() {
        if (window.__appInitialized) {
            return;
        }
        window.__appInitialized = true;

        initNavToggle();
        initModal();
        initToast();
    }

    /* ---------- Menu dien thoai ---------- */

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
            desktop: window.matchMedia(DESKTOP_QUERY)
        };
        if (!menu.toggle || !menu.panel) {
            return;
        }
        bindMenuEvents(menu);
        placeSearch(menu);
    }

    function bindMenuEvents(menu) {
        menu.toggle.addEventListener("click", function () {
            setMenuOpen(menu, !isMenuOpen(menu));
        });
        menu.panel.addEventListener("click", function (event) {
            if (event.target.closest("a")) {
                setMenuOpen(menu, false);
            }
        });
        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && isMenuOpen(menu)) {
                setMenuOpen(menu, false);
                menu.toggle.focus();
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
        Array.prototype.forEach.call(regions, function (region) {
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

    /* ---------- Modal ---------- */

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
        if (!element) {
            return;
        }
        var toast = {
            element: element,
            message: element.querySelector(".toast__message"),
            duration: Number(element.getAttribute("data-toast-duration")) || DEFAULT_TOAST_DURATION,
            timer: null
        };
        bindToastEvents(toast);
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

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initMainApp);
    } else {
        initMainApp();
    }
})();
