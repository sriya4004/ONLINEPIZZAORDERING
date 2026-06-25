/**
 * login.js
 * Handles client-side behavior for the Login form.
 */

document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('loginForm');
    const toggleBtn = document.getElementById('togglePassword');
    const passwordInput = document.getElementById('password');
    const toggleIcon = document.getElementById('togglePasswordIcon');
    const loginBtn = document.getElementById('loginBtn');
    const btnLabel = document.getElementById('btnLabel');
    const btnLoading = document.getElementById('btnLoading');
    const successAlert = document.getElementById('successAlert');
    const errorAlert = document.getElementById('errorAlert');

    // Bootstrap validation & Loading state
    if (form) {
        form.addEventListener('submit', (e) => {
            if (!form.checkValidity()) {
                e.preventDefault();
                e.stopPropagation();
            } else {
                if (loginBtn) loginBtn.disabled = true;
                if (btnLabel) btnLabel.classList.add('d-none');
                if (btnLoading) btnLoading.classList.remove('d-none');
            }
            form.classList.add('was-validated');
        });
    }

    // Toggle Password Visibility
    if (toggleBtn && passwordInput && toggleIcon) {
        toggleBtn.addEventListener('click', () => {
            const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
            passwordInput.setAttribute('type', type);
            toggleIcon.classList.toggle('bi-eye');
            toggleIcon.classList.toggle('bi-eye-slash');
        });
    }

    // Auto-dismiss alerts after 5 seconds
    const dismissAlert = (alertEl) => {
        if (alertEl) {
            setTimeout(() => {
                const bsAlert = new bootstrap.Alert(alertEl);
                bsAlert.close();
            }, 5000);
        }
    };

    dismissAlert(successAlert);
    dismissAlert(errorAlert);
});
