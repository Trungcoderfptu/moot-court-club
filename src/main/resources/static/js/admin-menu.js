/* Trang quan tri menu: hien o dich theo loai lien ket va hop thoai xoa muc co muc con.
 * Khong co JavaScript thi moi o dich deu hien, nut Xoa van khoa. Chu hien thi doc tu data-*. */
(function () {
    if (window.__menuAdminInitialized) {
        return;
    }
    window.__menuAdminInitialized = true;

    function bindLinkTypeFields() {
        var select = document.querySelector("[data-link-type]");
        if (!select) {
            return;
        }
        var fields = document.querySelectorAll("[data-link-field]");
        var update = function () {
            fields.forEach(function (field) {
                var types = field.getAttribute("data-link-field").split(" ");
                field.classList.toggle("is-hidden", types.indexOf(select.value) === -1);
            });
        };
        select.addEventListener("change", update);
        update();
    }

    function openDeleteDialog(dialog, button) {
        var form = dialog.querySelector("form");
        var message = dialog.querySelector("[data-template]");
        form.setAttribute("action", button.getAttribute("data-action"));
        message.textContent = message.getAttribute("data-template")
            .replace("{title}", button.getAttribute("data-title"))
            .replace("{count}", button.getAttribute("data-count"));
        form.reset();
        dialog.showModal();
    }

    function bindDeleteDialog() {
        var dialog = document.getElementById("menu-delete-dialog");
        if (!dialog) {
            return;
        }
        document.addEventListener("click", function (event) {
            var button = event.target.closest("[data-delete-branch]");
            if (button) {
                openDeleteDialog(dialog, button);
                return;
            }
            if (event.target.closest("[data-menu-delete-cancel]") || event.target === dialog) {
                dialog.close();
            }
        });
    }

    bindLinkTypeFields();
    bindDeleteDialog();
})();
