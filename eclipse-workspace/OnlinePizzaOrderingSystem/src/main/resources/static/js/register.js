/**
 * register.js  –  Customer Registration Page (US-001)
 * =====================================================
 * Handles all client-side behaviour for the registration form:
 *
 *   1. Bootstrap 5 custom validation (novalidate + was-validated pattern)
 *   2. Real-time confirm-password match check
 *   3. Password strength indicator (4 criteria, 3 levels)
 *   4. Password visibility toggle
 *   5. Phone input  –  digits-only filter
 *   6. Username     –  lowercase / sanitise in real-time
 *   7. Submit button loading state (prevents duplicate submissions)
 *   8. Success alert auto-dismiss after 5 seconds
 *
 * Project : OnlinePizzaOrderingSystem
 * Author  : OnlinePizzaOrderingSystem Team
 * Version : 1.0
 */

'use strict';

/* =============================================================================
   Entry Point – wait for the DOM to be fully loaded
   ============================================================================= */
document.addEventListener('DOMContentLoaded', () => {

    /* -------------------------------------------------------------------------
       Element references
       ------------------------------------------------------------------------- */
    const form               = document.getElementById('registrationForm');
    const passwordInput      = document.getElementById('password');
    const confirmInput       = document.getElementById('confirmPassword');
    const confirmFeedback    = document.getElementById('confirmPasswordFeedback');
    const toggleBtn          = document.getElementById('togglePassword');
    const toggleIcon         = document.getElementById('togglePasswordIcon');
    const strengthContainer  = document.getElementById('strengthContainer');
    const strengthFill       = document.getElementById('strengthFill');
    const strengthText       = document.getElementById('strengthText');
    const phoneInput         = document.getElementById('phone');
    const usernameInput      = document.getElementById('username');
    const registerBtn        = document.getElementById('registerBtn');
    const btnLabel           = document.getElementById('btnLabel');
    const btnLoading         = document.getElementById('btnLoading');
    const successAlert       = document.getElementById('successAlert');

    /* =========================================================================
       1.  Bootstrap 5 Custom Form Validation
       ========================================================================= */
    if (form) {
        form.addEventListener('submit', (event) => {
            const passwordsMatch = checkPasswordMatch();

            if (!form.checkValidity() || !passwordsMatch) {
                event.preventDefault();
                event.stopPropagation();
            } else {
                // Show loading state on the submit button
                setButtonLoading(true);
            }

            // Add Bootstrap's .was-validated class to trigger inline feedback
            form.classList.add('was-validated');
        });
    }

    /* =========================================================================
       2.  Real-time Confirm-Password Match Validation
       ========================================================================= */

    /**
     * Compares password and confirmPassword, applies custom validity so Bootstrap
     * can show the .is-invalid styling on the confirm field.
     *
     * @returns {boolean} true when passwords match and confirm is non-empty
     */
    function checkPasswordMatch() {
        if (!passwordInput || !confirmInput) return true;

        const pwd     = passwordInput.value;
        const confirm = confirmInput.value;

        if (confirm === '') {
            confirmInput.setCustomValidity('Please confirm your password.');
            if (confirmFeedback) confirmFeedback.textContent = 'Please confirm your password.';
            return false;
        }

        if (pwd !== confirm) {
            confirmInput.setCustomValidity('Passwords do not match.');
            if (confirmFeedback) confirmFeedback.textContent = 'Passwords do not match.';
            return false;
        }

        // Clear the custom validity – field is valid
        confirmInput.setCustomValidity('');
        return true;
    }

    // Re-validate in real-time as user types in either field
    if (confirmInput) {
        confirmInput.addEventListener('input', checkPasswordMatch);
    }

    if (passwordInput) {
        passwordInput.addEventListener('input', () => {
            // Re-check confirm only after the user has started typing it
            if (confirmInput && confirmInput.value !== '') {
                checkPasswordMatch();
            }
        });
    }

    /* =========================================================================
       3.  Password Strength Indicator
       ========================================================================= */

    /**
     * Evaluates password strength based on four criteria.
     *
     * Scoring:
     *   +1  Length ≥ 8
     *   +1  Contains a digit
     *   +1  Mixed case (upper + lower)
     *   +1  Contains a special character
     *
     * @param   {string} pwd  The raw password string
     * @returns {{ level: string, label: string }}
     */
    function getPasswordStrength(pwd) {
        let score = 0;
        if (pwd.length >= 8)                              score++;
        if (/[0-9]/.test(pwd))                           score++;
        if (/[A-Z]/.test(pwd) && /[a-z]/.test(pwd))     score++;
        if (/[^A-Za-z0-9]/.test(pwd))                   score++;

        if (score <= 1) return { level: 'weak',   label: '🔴 Weak password'   };
        if (score <= 2) return { level: 'medium',  label: '🟡 Medium password' };
        return               { level: 'strong',  label: '🟢 Strong password'  };
    }

    if (passwordInput && strengthContainer && strengthFill && strengthText) {
        passwordInput.addEventListener('input', () => {
            const pwd = passwordInput.value;

            if (pwd.length === 0) {
                // Hide indicator when field is empty
                strengthContainer.style.display = 'none';
                strengthFill.className = 'strength-fill';
                strengthText.textContent = '';
                return;
            }

            const { level, label } = getPasswordStrength(pwd);

            strengthContainer.style.display = 'block';
            strengthFill.className = `strength-fill ${level}`;
            strengthText.textContent = label;
        });
    }

    /* =========================================================================
       4.  Password Visibility Toggle
       ========================================================================= */
    if (toggleBtn && passwordInput && toggleIcon) {
        toggleBtn.addEventListener('click', () => {
            const isHidden = passwordInput.type === 'password';

            // Toggle input type
            passwordInput.type = isHidden ? 'text' : 'password';

            // Swap icon class
            toggleIcon.classList.toggle('bi-eye',       !isHidden);
            toggleIcon.classList.toggle('bi-eye-slash',  isHidden);

            // Update accessible label
            toggleBtn.setAttribute('aria-label', isHidden ? 'Hide password' : 'Show password');
        });
    }

    /* =========================================================================
       5.  Phone Input – Digits Only Filter
       ========================================================================= */
    if (phoneInput) {
        // Strip any non-digit character on every input event
        phoneInput.addEventListener('input', () => {
            const pos = phoneInput.selectionStart;
            phoneInput.value = phoneInput.value.replace(/\D/g, '');
            try { phoneInput.setSelectionRange(pos, pos); } catch (_) { /* ignore */ }
        });

        // Block non-numeric key presses
        phoneInput.addEventListener('keypress', (e) => {
            if (!/[0-9]/.test(e.key) && !e.ctrlKey && !e.metaKey) {
                e.preventDefault();
            }
        });
    }

    /* =========================================================================
       6.  Username – Lowercase & Sanitise in Real-Time
       ========================================================================= */
    if (usernameInput) {
        usernameInput.addEventListener('input', () => {
            const pos = usernameInput.selectionStart;
            // Convert to lowercase and strip disallowed characters
            usernameInput.value = usernameInput.value
                .toLowerCase()
                .replace(/[^a-z0-9_]/g, '');
            try { usernameInput.setSelectionRange(pos, pos); } catch (_) { /* ignore */ }
        });
    }

    /* =========================================================================
       7.  Submit Button Loading State
       ========================================================================= */

    /**
     * Toggles the submit button between its normal and loading state.
     *
     * @param {boolean} loading  Pass true to show the spinner, false to restore
     */
    function setButtonLoading(loading) {
        if (!registerBtn || !btnLabel || !btnLoading) return;

        registerBtn.disabled = loading;

        if (loading) {
            btnLabel.classList.add('d-none');
            btnLoading.classList.remove('d-none');
        } else {
            btnLabel.classList.remove('d-none');
            btnLoading.classList.add('d-none');
        }
    }

    // Safety net: re-enable the button after 12 s in case of a network error
    // so the user can try again without a hard refresh
    if (form) {
        form.addEventListener('submit', () => {
            setTimeout(() => setButtonLoading(false), 12000);
        });
    }

    /* =========================================================================
       8.  Success Alert – Auto-dismiss after 5 seconds
       ========================================================================= */
    if (successAlert) {
        // Scroll the alert smoothly into view
        successAlert.scrollIntoView({ behavior: 'smooth', block: 'center' });

        // Auto-dismiss via Bootstrap's Alert API
        const DISMISS_DELAY = 5000; // 5 seconds
        setTimeout(() => {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(successAlert);
            if (bsAlert) bsAlert.close();
        }, DISMISS_DELAY);
    }

}); // end DOMContentLoaded
