document.addEventListener("DOMContentLoaded", async () => {
    try {
        const response = await fetch("/api/student/settings", {
            method: "GET",
            headers: {
                "Accept": "application/json"
            },
            credentials: "same-origin"
        });

        if (!response.ok) {
            return;
        }

        const settings = await response.json();

        if (settings.theme) {
            document.documentElement.dataset.theme = settings.theme;
        }

        if (settings.accentColor) {
            document.documentElement.dataset.accent = settings.accentColor;
        }

        if (settings.language) {
            document.documentElement.lang =
                settings.language === "fil" ? "fil" : "en";
        }

    } catch (error) {
        console.error("Could not load student preferences:", error);
    }
});