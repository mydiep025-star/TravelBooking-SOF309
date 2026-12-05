document.addEventListener("DOMContentLoaded", function () {
    const password = document.getElementById("password");
    const button = document.querySelector(".password-toggle");
    if (!password || !button) return;

    button.addEventListener("click", function () {
        const show = password.type === "password";
        password.type = show ? "text" : "password";
        button.setAttribute("aria-pressed", String(show));
        button.setAttribute("aria-label", show ? "Ẩn mật khẩu" : "Hiện mật khẩu");
        const icon = button.querySelector("i");
        if (icon) {
            icon.classList.toggle("fa-eye", !show);
            icon.classList.toggle("fa-eye-slash", show);
        }
        password.focus();
    });
});
