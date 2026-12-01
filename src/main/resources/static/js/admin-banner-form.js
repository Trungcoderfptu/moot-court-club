(function () {
    function initBannerForm() {
        if (window.__bannerFormInitialized) {
            return;
        }
        var urlInput = document.getElementById("banner-image-url");
        var previewImg = document.getElementById("banner-image-preview");
        if (!urlInput || !previewImg) {
            return;
        }
        window.__bannerFormInitialized = true;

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
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initBannerForm);
    } else {
        initBannerForm();
    }
})();
