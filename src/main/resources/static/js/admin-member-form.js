(function () {
    var urlInput = document.getElementById("member-avatar-url");
    var previewImg = document.getElementById("member-avatar-preview");
    if (!urlInput || !previewImg) {
        return;
    }
    urlInput.addEventListener("input", function () {
        var val = (urlInput.value || "").trim();
        if (val) {
            previewImg.src = val;
            previewImg.classList.remove("is-hidden");
        } else {
            previewImg.src = "";
            previewImg.classList.add("is-hidden");
        }
    });
    previewImg.addEventListener("error", function () {
        previewImg.classList.add("is-hidden");
    });
})();
