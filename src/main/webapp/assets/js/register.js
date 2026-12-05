document.addEventListener("DOMContentLoaded", function () {
    const password = document.getElementById("password");
    const confirmation = document.getElementById("confirmPassword");
    const meter = document.querySelector(".password-meter");
    const hint = document.getElementById("passwordHint");
    const phone = document.getElementById("phone");

    if (phone) {
        phone.addEventListener("input", function () {
            phone.value = phone.value.replace(/\D/g, "").slice(0, 10);
        });
    }

    function validatePasswords() {
        if (!password || !confirmation) return;
        confirmation.setCustomValidity(
            confirmation.value && confirmation.value !== password.value
                ? "Mật khẩu xác nhận không khớp."
                : ""
        );

        let strength = 0;
        const value = password.value;
        if (value.length >= 8) strength++;
        if (/[A-Za-z]/.test(value) && /\d/.test(value)) strength++;
        if (/[A-Z]/.test(value) && /[a-z]/.test(value)) strength++;
        if (/[^A-Za-z0-9]/.test(value) && value.length >= 12) strength++;
        meter.dataset.strength = String(strength);
        hint.textContent = [
            "Mật khẩu cần chứa chữ và số.",
            "Mật khẩu yếu",
            "Mật khẩu trung bình",
            "Mật khẩu mạnh",
            "Mật khẩu rất mạnh"
        ][strength];
    }

    if (password && confirmation) {
        password.addEventListener("input", validatePasswords);
        confirmation.addEventListener("input", validatePasswords);
    }
});
