document.addEventListener("click", (event) => {
    const button = event.target.closest(".quote-button");
    if (!button) {
        return;
    }
    const textarea = document.querySelector("#reply-body");
    if (!textarea) {
        return;
    }
    const quote = `>>${button.dataset.quote}\n`;
    const start = textarea.selectionStart ?? textarea.value.length;
    const end = textarea.selectionEnd ?? textarea.value.length;
    textarea.value = textarea.value.slice(0, start) + quote + textarea.value.slice(end);
    textarea.focus();
    textarea.selectionStart = textarea.selectionEnd = start + quote.length;
});
