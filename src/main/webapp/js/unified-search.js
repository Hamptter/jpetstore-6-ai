(function () {
    "use strict";

    const panel = document.getElementById("imageSearchPanel");
    const input = document.getElementById("petSearchInput");
    const toggle = document.getElementById("imageSearchToggle");
    const close = document.getElementById("closeImagePanel");
    const file = document.getElementById("petImageFile");
    const zone = document.getElementById("petDropZone");
    const preview = document.getElementById("petImagePreview");
    const photo = document.getElementById("petPreviewPhoto");
    const name = document.getElementById("petPreviewName");
    const remove = document.getElementById("removePetImage");
    const error = document.getElementById("petImageError");

    if (!panel || !file) return;

    let imageUrl = null;

    function showPanel(show) {
        panel.hidden = !show;
        toggle.setAttribute("aria-expanded", String(show));
    }

    function resetImage() {
        if (imageUrl) URL.revokeObjectURL(imageUrl);
        imageUrl = null;
        file.value = "";
        photo.removeAttribute("src");
        name.textContent = "";
        error.textContent = "";
        preview.hidden = true;
        zone.hidden = false;
    }

    function showImage(selected) {
        if (!selected) {
            resetImage();
            return;
        }

        if (!selected.type.startsWith("image/")) {
            resetImage();
            error.textContent = "Please select an image file.";
            return;
        }

        if (imageUrl) URL.revokeObjectURL(imageUrl);

        imageUrl = URL.createObjectURL(selected);
        photo.src = imageUrl;
        name.textContent = selected.name;
        error.textContent = "";
        zone.hidden = true;
        preview.hidden = false;
        showPanel(true);
    }

    input.addEventListener("focus", () => showPanel(true));
    input.addEventListener("click", () => showPanel(true));
    toggle.addEventListener("click", () => showPanel(panel.hidden));
    close.addEventListener("click", () => showPanel(false));

    zone.addEventListener("click", () => file.click());
    file.addEventListener("change", () => showImage(file.files[0]));

    remove.addEventListener("click", resetImage);

    zone.addEventListener("dragover", event => {
        event.preventDefault();
        zone.classList.add("dragging");
    });

    zone.addEventListener("dragleave", () => {
        zone.classList.remove("dragging");
    });

    zone.addEventListener("drop", event => {
        event.preventDefault();
        zone.classList.remove("dragging");

        const selected = event.dataTransfer.files[0];

        if (!selected) return;

        if (!selected.type.startsWith("image/")) {
            error.textContent = "Please drop an image file.";
            return;
        }

        try {
            const transfer = new DataTransfer();
            transfer.items.add(selected);
            file.files = transfer.files;
            showImage(selected);
        } catch (e) {
            error.textContent = "Please click to select your image.";
        }
    });

    document.addEventListener("click", event => {
        if (!document.getElementById("SearchContent").contains(event.target)) {
            showPanel(false);
        }
    });

    document.addEventListener("keydown", event => {
        if (event.key === "Escape") showPanel(false);
    });
})();