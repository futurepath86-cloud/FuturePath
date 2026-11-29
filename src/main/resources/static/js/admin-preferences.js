/* =========================================
   FUTUREPATH ADMIN PREFERENCES
   Loads saved Admin preferences independently
   from Student preferences.
========================================= */

(function () {

    "use strict";

    const SETTINGS_API = "/api/admin/settings";

    // APPLY SAVED PREFERENCES
    function applyPreferences(settings) {

        const theme = settings.theme || "light";
        const accent = settings.accentColor || "purple";
        const language = settings.language || "en";

        document.documentElement.dataset.theme = theme;
        document.documentElement.dataset.accent = accent;
        document.documentElement.lang = language;

        // Update settings controls when present
        const themeSelect = document.getElementById("theme");
        const accentSelect = document.getElementById("accentColor");
        const languageSelect = document.getElementById("language");

        if (themeSelect) {
            themeSelect.value = theme;
        }

        if (accentSelect) {
            accentSelect.value = accent;
        }

        if (languageSelect) {
            languageSelect.value = language;
        }
    }

    // LOAD PREFERENCES FROM BACKEND
    async function loadAdminPreferences() {

        try {

            const response = await fetch(SETTINGS_API, {
                method: "GET",
                cache: "no-store"
            });

            if (!response.ok) {
                throw new Error("Unable to load administrator preferences.");
            }

            const settings = await response.json();

            applyPreferences(settings);

        } catch (error) {

            console.error("Admin preferences:", error);

        }
    }

    // SAVE PREFERENCES
    async function saveAdminPreferences(settings) {

        try {

            const response = await fetch(SETTINGS_API, {
                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(settings)
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(
                    data.message || "Unable to save preferences."
                );
            }

            applyPreferences(data);

            return {
                success: true,
                message: data.message
            };

        } catch (error) {

            console.error(error);

            return {
                success: false,
                message: error.message
            };
        }
    }

    // MAKE FUNCTIONS AVAILABLE TO ADMIN PAGES
    window.AdminPreferences = {
        load: loadAdminPreferences,
        save: saveAdminPreferences,
        apply: applyPreferences
    };

    // AUTOMATICALLY LOAD WHEN PAGE OPENS
    if (document.readyState === "loading") {

        document.addEventListener(
            "DOMContentLoaded",
            loadAdminPreferences
        );

    } else {

        loadAdminPreferences();

    }

})();