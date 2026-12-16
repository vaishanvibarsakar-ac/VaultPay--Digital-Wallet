
document.addEventListener("DOMContentLoaded", function () {

    // Get the amount input field
    const amountInput = document.querySelector('input[name="amount"]');

    // Quick amount selection
    const amountButtons = document.querySelectorAll(".amount-btn");

    amountButtons.forEach(function (button) {
        button.addEventListener("click", function () {
            const amount = button.getAttribute("data-amount");

            if (amountInput) {
                amountInput.value = amount;
            }
        });
    });

    // Generate an idempotency key for the top-up request
    const idempotencyInput = document.getElementById("idempotencyKey");

    if (idempotencyInput && !idempotencyInput.value) {
        if (window.crypto && window.crypto.randomUUID) {
            idempotencyInput.value = window.crypto.randomUUID();
        } else {
            idempotencyInput.value =
                Date.now() + "-" + Math.random().toString(36).substring(2);
        }
    }

    // Basic top-up amount validation
    const topUpForm = document.querySelector('form[action*="top-up"]');

    if (topUpForm && amountInput) {
        topUpForm.addEventListener("submit", function (event) {
            const amount = parseFloat(amountInput.value);

            if (isNaN(amount) || amount < 1 || amount > 100000) {
                event.preventDefault();
                alert("Please enter an amount between ₹1 and ₹1,00,000.");
                amountInput.focus();
            }
        });
    }

});
