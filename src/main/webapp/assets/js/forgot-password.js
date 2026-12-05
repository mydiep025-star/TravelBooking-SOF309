document.addEventListener("DOMContentLoaded", function () {
    const otp = document.getElementById("otp");
    const password = document.getElementById("password");
    const confirmation = document.getElementById("confirmPassword");

    if (otp) {
        otp.addEventListener("input", function () {
            otp.value = otp.value.replace(/\D/g, "").slice(0, 6);
        });
    }

    if (password && confirmation) {
        const validateConfirmation = function () {
            confirmation.setCustomValidity(
                confirmation.value && confirmation.value !== password.value
                    ? "Mật khẩu xác nhận không khớp."
                    : ""
            );
        };
        password.addEventListener("input", validateConfirmation);
        confirmation.addEventListener("input", validateConfirmation);
    }
});
