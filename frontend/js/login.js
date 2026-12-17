// Validates the form in the browser. The server checks again later (Chapter 10): never trust the client.
const form = document.querySelector("#login");
const message = document.querySelector("#login-message");

function check(input, test, text) {
  const error = document.querySelector(`#${input.id}-error`);
  const ok = test(input.value);
  error.textContent = ok ? "" : text;
  input.setAttribute("aria-invalid", String(!ok));
  return ok;
}

form.addEventListener("submit", (event) => {
  event.preventDefault();
  const emailOk = check(form.email, (v) => /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(v.trim()),
    "Enter an email like sara@example.com");             // the same rule as Email.java (P3)
  const passwordOk = check(form.password, (v) => v.length >= 8,
    "The password needs at least 8 characters");
  if (emailOk && passwordOk) {
    message.className = "message";
    message.textContent = `Welcome back, ${form.email.value.trim().toLowerCase()}! (Logging in for real arrives in Chapter 10.)`;
  }
});
