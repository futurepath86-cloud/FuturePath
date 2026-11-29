
import {
    collegeDirectory,
    collegeRegions,
    collegeTypes,
    searchColleges,
    getCollegeProvinces,
    getCollegeCities
} from "./college-data.js";

document.addEventListener("DOMContentLoaded", () => {
    const app = document.querySelector("#college-finder");

    if (!app) {
        console.error("College Finder container was not found.");
        return;
    }

    // ==================================================
    // STATE
    // ==================================================

    let filters = {
        search: "",
        region: "All Regions",
        province: "All Provinces",
        city: "All Cities",
        type: "All Types"
    };

    let favorites = [];

    try {
        const savedFavorites = JSON.parse(
            localStorage.getItem("fp_college_favorites") || "[]"
        );

        favorites = Array.isArray(savedFavorites)
            ? savedFavorites
            : [];
    } catch {
        favorites = [];
    }

    // Use a new cache key so failed or incorrect older results
    // are not reused from the previous photo-search version.
    const PHOTO_CACHE_KEY = "fp_college_photo_cache_v2";

    const photoCache = new Map();
    const photoRequests = new Map();

    try {
        const savedPhotos = JSON.parse(
            localStorage.getItem(PHOTO_CACHE_KEY) || "{}"
        );

        Object.entries(savedPhotos).forEach(([id, url]) => {
            if (
                typeof url === "string" &&
                url.startsWith("https://")
            ) {
                photoCache.set(id, url);
            }
        });
    } catch {
        localStorage.removeItem(PHOTO_CACHE_KEY);
    }

    // ==================================================
    // HELPERS
    // ==================================================

    function escapeHTML(value) {
        return String(value ?? "").replace(/[&<>"']/g, char => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        })[char]);
    }

    function normalize(value) {
        return String(value ?? "")
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .replace(/[^a-z0-9 ]/g, " ")
            .replace(/\s+/g, " ")
            .trim();
    }

    function stripHTML(value) {
        const element = document.createElement("div");
        element.innerHTML = String(value ?? "");
        return element.textContent || element.innerText || "";
    }

    function getWebsite(college) {
        return college.website || college.url || "";
    }

    function getImage(college) {
        return college.image ||
            photoCache.get(String(college.id)) ||
            "";
    }

    function savePhotoCache() {
        try {
            localStorage.setItem(
                PHOTO_CACHE_KEY,
                JSON.stringify(Object.fromEntries(photoCache))
            );
        } catch (error) {
            console.warn("Could not save campus photo cache:", error);
        }
    }

    // ==================================================
    // PHOTO MATCHING
    // ==================================================

    const ignoredWords = new Set([
        "the",
        "of",
        "and",
        "in",
        "at",
        "for",
        "a",
        "an",
        "college",
        "university",
        "campus",
        "school",
        "philippines",
        "photo",
        "image",
        "building",
        "institution",
        "international",
        "business"
    ]);

    function getIdentityWords(college) {
        const nameWords = normalize(college.name)
            .split(" ")
            .filter(word =>
                word.length >= 2 &&
                !ignoredWords.has(word)
            );

        const cityWords = normalize(college.city)
            .split(" ")
            .filter(word => word.length >= 3);

        return {
            nameWords,
            cityWords,
            fullName: normalize(college.name),
            city: normalize(college.city)
        };
    }

    function scoreCandidate(candidate, college) {
        const identity = getIdentityWords(college);

        const title = normalize(candidate.title);
        const description = normalize(candidate.description);
        const categories = normalize(candidate.categories || "");
        const combined = `${title} ${description} ${categories}`;

        if (!combined.trim()) {
            return 0;
        }

        let score = 0;

        // Full institution name is the strongest signal.
        if (
            identity.fullName.length > 5 &&
            combined.includes(identity.fullName)
        ) {
            score += 85;
        }

        // Match unique parts of the school's name.
        let matchedNameWords = 0;

        identity.nameWords.forEach(word => {
            if (combined.includes(word)) {
                matchedNameWords++;
            }
        });

        if (identity.nameWords.length > 0) {
            score += (
                matchedNameWords / identity.nameWords.length
            ) * 65;
        }

        // City helps distinguish campuses with similar names.
        let matchedCityWords = 0;

        identity.cityWords.forEach(word => {
            if (combined.includes(word)) {
                matchedCityWords++;
            }
        });

        if (identity.cityWords.length > 0) {
            score += (
                matchedCityWords / identity.cityWords.length
            ) * 25;
        }

        if (title.includes("campus")) {
            score += 8;
        }

        if (title.includes("school")) {
            score += 4;
        }

        if (
            combined.includes("logo") ||
            combined.includes("seal") ||
            combined.includes("crest") ||
            combined.includes("coat of arms") ||
            combined.includes("flag") ||
            combined.includes("map")
        ) {
            score -= 65;
        }

        // Do not use generic photos of unrelated buildings.
        if (
            !matchedNameWords &&
            !combined.includes(identity.fullName)
        ) {
            return 0;
        }

        return score;
    }

    function buildPhotoQueries(college) {
        const name = String(college.name || "").trim();
        const city = String(college.city || "").trim();

        const shortName = name
            .replace(/\s*-\s*.*$/, "")
            .trim();

        return [
            `"${name}" ${city}`,
            `"${shortName}" ${city} Philippines`,
            `${shortName} campus ${city}`
        ];
    }

    // ==================================================
    // SOURCE 1: WIKIMEDIA COMMONS
    // ==================================================

    async function searchWikimedia(college) {
        const queries = buildPhotoQueries(college);

        for (const searchTerm of queries) {
            try {
                const params = new URLSearchParams({
                    action: "query",
                    format: "json",
                    origin: "*",
                    generator: "search",
                    gsrsearch: searchTerm,
                    gsrnamespace: "6",
                    gsrlimit: "20",
                    prop: "imageinfo|categories",
                    iiprop: "url|extmetadata",
                    iiurlwidth: "1200",
                    cllimit: "15"
                });

                const response = await fetch(
                    "https://commons.wikimedia.org/w/api.php?" +
                    params.toString()
                );

                if (!response.ok) {
                    continue;
                }

                const data = await response.json();
                const pages = Object.values(
                    data.query?.pages || {}
                );

                const candidates = pages
                    .map(page => {
                        const info = page.imageinfo?.[0];

                        if (!info) {
                            return null;
                        }

                        const extension = String(
                            page.title || ""
                        ).split(".").pop().toLowerCase();

                        if (
                            !["jpg", "jpeg", "png", "webp"].includes(
                                extension
                            )
                        ) {
                            return null;
                        }

                        const metadata = info.extmetadata || {};

                        const description = [
                            metadata.ImageDescription?.value,
                            metadata.ObjectName?.value,
                            metadata.Artist?.value
                        ]
                            .map(stripHTML)
                            .join(" ");

                        const categoryText = (page.categories || [])
                            .map(category => category.title || "")
                            .join(" ");

                        const candidate = {
                            title: page.title || "",
                            description,
                            categories: categoryText,
                            url: info.thumburl || info.url || ""
                        };

                        candidate.score = scoreCandidate(
                            candidate,
                            college
                        );

                        return candidate;
                    })
                    .filter(candidate =>
                        candidate &&
                        candidate.url &&
                        candidate.score >= 45
                    )
                    .sort((a, b) => b.score - a.score);

                if (candidates.length > 0) {
                    return candidates[0].url;
                }
            } catch (error) {
                console.warn(
                    "Wikimedia search failed:",
                    college.name,
                    error
                );
            }
        }

        return "";
    }

    // ==================================================
    // SOURCE 2: OPENVERSE
    // ==================================================

    async function searchOpenverse(college) {
        const queries = buildPhotoQueries(college);

        for (const searchTerm of queries) {
            try {
                const params = new URLSearchParams({
                    q: searchTerm,
                    page_size: "20",
                    mature: "false"
                });

                const response = await fetch(
                    "https://api.openverse.org/v1/images/?" +
                    params.toString()
                );

                if (!response.ok) {
                    continue;
                }

                const data = await response.json();

                const candidates = (data.results || [])
                    .map(result => {
                        const tags = Array.isArray(result.tags)
                            ? result.tags
                                .map(tag => tag.name || "")
                                .join(" ")
                            : "";

                        const candidate = {
                            title: result.title || "",
                            description: [
                                result.description || "",
                                result.creator || "",
                                tags
                            ].join(" "),
                            categories: tags,
                            url: result.thumbnail || result.url || ""
                        };

                        candidate.score = scoreCandidate(
                            candidate,
                            college
                        );

                        return candidate;
                    })
                    .filter(candidate =>
                        candidate.url &&
                        candidate.score >= 45
                    )
                    .sort((a, b) => b.score - a.score);

                if (candidates.length > 0) {
                    return candidates[0].url;
                }
            } catch (error) {
                console.warn(
                    "Openverse search failed:",
                    college.name,
                    error
                );
            }
        }

        return "";
    }

    // ==================================================
    // PHOTO LOADER
    // ==================================================

    async function findCampusPhoto(college) {
        const id = String(college.id);

        if (college.image) {
            return college.image;
        }

        if (photoCache.has(id)) {
            return photoCache.get(id);
        }

        if (photoRequests.has(id)) {
            return photoRequests.get(id);
        }

        const request = (async () => {
            // Try Wikimedia first.
            let imageUrl = await searchWikimedia(college);

            // Try Openverse if Wikimedia has no suitable match.
            if (!imageUrl) {
                imageUrl = await searchOpenverse(college);
            }

            if (imageUrl) {
                photoCache.set(id, imageUrl);
                savePhotoCache();
            }

            return imageUrl;
        })()
            .catch(error => {
                console.error(
                    `Photo search failed for ${college.name}:`,
                    error
                );

                return "";
            })
            .finally(() => {
                photoRequests.delete(id);
            });

        photoRequests.set(id, request);

        return request;
    }

    function findCollegeCard(id) {
        return Array.from(
            app.querySelectorAll("[data-college-id]")
        ).find(card => card.dataset.collegeId === String(id));
    }

    function showPhotoFallback(college, message) {
        const card = findCollegeCard(college.id);
        const imageContainer = card?.querySelector(".college-image");

        if (!imageContainer) {
            return;
        }

        imageContainer.innerHTML = `
            <div class="image-fallback">
                <span>${escapeHTML(message)}</span>
            </div>
            <span class="image-label">Campus photo</span>
        `;
    }

    function updateCollegePhoto(college, imageUrl) {
        const card = findCollegeCard(college.id);
        const imageContainer = card?.querySelector(".college-image");

        if (!imageContainer) {
            return;
        }

        if (!imageUrl) {
            showPhotoFallback(
                college,
                "Campus photo unavailable"
            );
            return;
        }

        const image = document.createElement("img");

        image.src = imageUrl;
        image.alt = `${college.name} campus`;
        image.loading = "lazy";
        image.referrerPolicy = "no-referrer";

        image.onload = () => {
            imageContainer.innerHTML = "";
            imageContainer.appendChild(image);

            const label = document.createElement("span");
            label.className = "image-label";
            label.textContent = "Campus photo";

            imageContainer.appendChild(label);
        };

        image.onerror = () => {
            photoCache.delete(String(college.id));
            savePhotoCache();

            showPhotoFallback(
                college,
                "Campus photo unavailable"
            );
        };
    }

    async function loadOnePhoto(college) {
        const id = String(college.id);

        if (college.image) {
            updateCollegePhoto(college, college.image);
            return;
        }

        if (photoCache.has(id)) {
            updateCollegePhoto(
                college,
                photoCache.get(id)
            );
            return;
        }

        const imageUrl = await findCampusPhoto(college);

        updateCollegePhoto(college, imageUrl);
    }

    async function loadPhotos(colleges) {
        // Four concurrent searches to avoid overwhelming the APIs.
        const batchSize = 4;

        for (
            let index = 0;
            index < colleges.length;
            index += batchSize
        ) {
            const batch = colleges.slice(
                index,
                index + batchSize
            );

            await Promise.all(
                batch.map(loadOnePhoto)
            );
        }
    }

    // ==================================================
    // COLLEGE CARD
    // ==================================================

    function renderCollegeCard(college) {
        const image = getImage(college);
        const website = getWebsite(college);

        return `
            <article class="college-card">

                <div class="college-image">

                    ${
                        image
                            ? `
                                <img
                                    src="${escapeHTML(image)}"
                                    alt="${escapeHTML(college.name)} campus"
                                    loading="lazy"
                                    referrerpolicy="no-referrer"
                                >
                            `
                            : `
                                <div class="image-fallback">
                                    <span>Searching campus photo...</span>
                                </div>
                            `
                    }

                    <span class="image-label">
                        Campus photo
                    </span>

                </div>

                <div class="college-card-content">

                    <div class="college-card-top">

                        <span class="college-type">
                            ${escapeHTML(college.type || "Institution")}
                        </span>

                        <button
                            class="favorite-button"
                            data-favorite="${escapeHTML(college.id)}"
                            aria-label="Save ${escapeHTML(college.name)}"
                            title="Save college"
                            type="button"
                        >
                            ${
                                favorites.includes(college.id)
                                    ? "★"
                                    : "☆"
                            }
                        </button>

                    </div>

                    <h2>
                        ${escapeHTML(college.name)}
                    </h2>

                    <p class="college-location">
                        ${escapeHTML(college.city || "")}
                        ${
                            college.province
                                ? ", " + escapeHTML(college.province)
                                : ""
                        }
                    </p>

                    <p class="college-region">
                        ${escapeHTML(college.region || "")}
                    </p>

                    ${
                        college.note
                            ? `
                                <p class="college-description">
                                    ${escapeHTML(college.note)}
                                </p>
                            `
                            : ""
                    }

                    <div class="college-card-footer">

                        ${
                            website
                                ? `
                                    <a
                                        href="${escapeHTML(website)}"
                                        target="_blank"
                                        rel="noopener noreferrer"
                                    >
                                        Visit official website
                                        <span>↗</span>
                                    </a>
                                `
                                : `
                                    <span class="no-website">
                                        Website not listed
                                    </span>
                                `
                        }

                    </div>

                </div>

            </article>
        `;
    }

    // ==================================================
    // MAIN RENDER
    // ==================================================

    function render() {
        const results = searchColleges(filters);

        app.innerHTML = `
            <section class="college-finder">

                <header class="college-header">

                    <div class="college-heading">

                        <p class="college-eyebrow">
                            FUTUREPATH • EXPLORE
                        </p>

                        <h1>College Finder</h1>

                        <p>
                            Discover colleges and universities
                            and explore your future opportunities.
                        </p>

                    </div>

                    <div class="college-count">
                        <strong>${results.length}</strong>
                        <span>Matching institutions</span>
                    </div>

                </header>

                <section class="college-search-panel">

                    <div class="search-heading">
                        <h2>Find your future school</h2>

                        <p>
                            Search by institution, location,
                            or school type.
                        </p>
                    </div>

                    <div class="college-filters">

                        <div class="search-input-wrapper">

                            <span class="search-icon">⌕</span>

                            <input
                                id="collegeSearch"
                                type="search"
                                placeholder="Search school, city, or province..."
                                value="${escapeHTML(filters.search)}"
                            >

                        </div>

                        <select id="collegeRegion">

                            <option value="All Regions">
                                All Regions
                            </option>

                            ${collegeRegions.map(region => `
                                <option
                                    value="${escapeHTML(region)}"
                                    ${filters.region === region ? "selected" : ""}
                                >
                                    ${escapeHTML(region)}
                                </option>
                            `).join("")}

                        </select>

                        <select id="collegeProvince">

                            <option value="All Provinces">
                                All Provinces
                            </option>

                            ${getCollegeProvinces(filters.region).map(province => `
                                <option
                                    value="${escapeHTML(province)}"
                                    ${filters.province === province ? "selected" : ""}
                                >
                                    ${escapeHTML(province)}
                                </option>
                            `).join("")}

                        </select>

                        <select id="collegeCity">

                            <option value="All Cities">
                                All Cities
                            </option>

                            ${getCollegeCities(filters.province).map(city => `
                                <option
                                    value="${escapeHTML(city)}"
                                    ${filters.city === city ? "selected" : ""}
                                >
                                    ${escapeHTML(city)}
                                </option>
                            `).join("")}

                        </select>

                        <select id="collegeType">

                            ${collegeTypes.map(type => `
                                <option
                                    value="${escapeHTML(type)}"
                                    ${filters.type === type ? "selected" : ""}
                                >
                                    ${escapeHTML(type)}
                                </option>
                            `).join("")}

                        </select>

                    </div>

                    <div class="filter-summary">
                        Showing
                        <strong>${results.length}</strong>
                        institutions
                    </div>

                </section>

                <section class="college-directory">

                    <div class="directory-heading">

                        <div>
                            <h2>Explore institutions</h2>

                            <p>
                                Browse schools and their campus information.
                            </p>
                        </div>

                    </div>

                    <div class="college-results">

                        ${
                            results.length
                                ? results.map(college => `
                                    <div
                                        class="college-result-item"
                                        data-college-id="${escapeHTML(college.id)}"
                                    >
                                        ${renderCollegeCard(college)}
                                    </div>
                                `).join("")
                                : `
                                    <div class="no-colleges">

                                        <div class="empty-icon">⌕</div>

                                        <h2>No matching schools found</h2>

                                        <p>
                                            Try another search term
                                            or change your filters.
                                        </p>

                                    </div>
                                `
                        }

                    </div>

                </section>

            </section>
        `;

        bindEvents();

        // Start loading photos after all cards are rendered.
        loadPhotos(results);
    }

    // ==================================================
    // EVENTS
    // ==================================================

    function bindEvents() {
        const searchInput = app.querySelector("#collegeSearch");

        searchInput?.addEventListener("input", event => {
            filters.search = event.target.value;

            const cursorPosition = event.target.selectionStart;

            render();

            const updatedInput = app.querySelector("#collegeSearch");

            updatedInput?.focus();

            updatedInput?.setSelectionRange(
                cursorPosition,
                cursorPosition
            );
        });

        app.querySelector("#collegeRegion")
            ?.addEventListener("change", event => {
                filters.region = event.target.value;
                filters.province = "All Provinces";
                filters.city = "All Cities";

                render();
            });

        app.querySelector("#collegeProvince")
            ?.addEventListener("change", event => {
                filters.province = event.target.value;
                filters.city = "All Cities";

                render();
            });

        app.querySelector("#collegeCity")
            ?.addEventListener("change", event => {
                filters.city = event.target.value;

                render();
            });

        app.querySelector("#collegeType")
            ?.addEventListener("change", event => {
                filters.type = event.target.value;

                render();
            });

        app.querySelectorAll("[data-favorite]").forEach(button => {
            button.addEventListener("click", () => {
                const id = button.dataset.favorite;

                favorites = favorites.includes(id)
                    ? favorites.filter(item => item !== id)
                    : [...favorites, id];

                localStorage.setItem(
                    "fp_college_favorites",
                    JSON.stringify(favorites)
                );

                render();
            });
        });
    }

    // ==================================================
    // START
    // ==================================================

    render();
});
