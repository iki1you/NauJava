// Intl берёт часовой пояс из настроек браузера.
const localTimeFormat = new Intl.DateTimeFormat("ru-RU", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    hourCycle: "h23"
});

for (const time of document.querySelectorAll("time[data-epoch-millis]")) {
    const date = new Date(Number(time.dataset.epochMillis));
    if (!Number.isNaN(date.getTime())) {
        time.textContent = localTimeFormat.format(date);
    }
}
