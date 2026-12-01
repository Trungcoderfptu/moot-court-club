/*
 * CHI DUNG CHO BAN TINH, khong chuyen sang src/. Khong co backend nen chan viec gui bieu mau
 * va bao bang toast. Chu hien thi lay tu data-prototype-submit tren <body>.
 * Tai sau main.js.
 */
(function () {
    var RESTORE_DELAY = 1200;
    var TOAST_DURATION = 4000;
    var toastTimer = null;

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

    window.addEventListener("submit", stopSubmit);
})();
