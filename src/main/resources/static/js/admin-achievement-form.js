(function () {
    function initAchievementForm() {
        if (window.__achievementFormInitialized) {
            return;
        }
        var urlInput = document.getElementById("achievement-image-url");
        var previewImg = document.getElementById("achievement-image-preview");
        if (!urlInput || !previewImg) {
            return;
        }
        window.__achievementFormInitialized = true;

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
        document.addEventListener("DOMContentLoaded", initAchievementForm);
    } else {
        initAchievementForm();
    }
})();
