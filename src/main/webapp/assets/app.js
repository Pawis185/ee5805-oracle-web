document.querySelectorAll('[data-birth-date]').forEach((input) => {
  const now = new Date();
  input.max = new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
});

document.querySelectorAll('[data-loading-form]').forEach((form) => {
  form.addEventListener('submit', (event) => {
    const interestBoxes = form.querySelectorAll('input[name="interests"]');
    if (interestBoxes.length && !Array.from(interestBoxes).some((input) => input.checked)) {
      event.preventDefault();
      interestBoxes[0].focus();
      form.querySelector('.choice-fieldset').classList.add('field-error');
      return;
    }
    const button = form.querySelector('button[type="submit"]');
    if (button) {
      button.disabled = true;
      button.textContent = button.dataset.loadingLabel || 'Working…';
      button.classList.add('is-loading');
    }
  });
});
