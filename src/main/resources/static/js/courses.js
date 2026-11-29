
/* ============================================
   FUTUREPATH COURSE FINDER
   Two-volume interactive educational e-book
============================================ */

"use strict";

/* --------------------------------------------
   COURSE DATA
-------------------------------------------- */

const academicCourses = [
    {
        category: "Arts, Humanities & Social Sciences",
        name: "BA Psychology",
        intro: "Studies human behavior, thoughts, emotions, and mental processes.",
        subjects: "General Psychology; Developmental Psychology; Social Psychology; Research Methods; Statistics.",
        skills: "Observation, research, communication, critical thinking, ethical decision-making.",
        tools: "Research questionnaires, statistical software, reference books, interview forms, computers.",
        careers: "Human Resources Assistant; Research Assistant; Guidance Support Staff; Community Program Assistant.",
        work: "Conducting surveys, organizing research information, preparing reports, and supporting community programs.",
        enjoy: "Students interested in understanding people, behavior, emotions, and social relationships."
    },
    {
        category: "Arts, Humanities & Social Sciences",
        name: "BA Communication",
        intro: "Focuses on how information and messages are created, shared, and understood.",
        subjects: "Communication Theory; Journalism; Media Studies; Public Relations; Broadcasting; Digital Communication.",
        skills: "Writing, public speaking, media literacy, interviewing, storytelling, teamwork.",
        tools: "Cameras, microphones, audio recorders, editing software, writing tools.",
        careers: "Writer; Media Assistant; Public Relations Assistant; Content Associate; Production Assistant.",
        work: "Writing articles, producing media content, preparing communication campaigns, and conducting interviews.",
        enjoy: "Students who enjoy writing, speaking, storytelling, media, and creative communication."
    },
    {
        category: "Business, Finance & Management",
        name: "BS Accountancy",
        intro: "Focuses on financial records, auditing, taxation, and business reporting.",
        subjects: "Financial Accounting; Cost Accounting; Auditing; Taxation; Business Law; Management Accounting.",
        skills: "Numeracy, analysis, organization, attention to detail, ethical judgment.",
        tools: "Calculators, spreadsheets, accounting software, ledgers, financial reports.",
        careers: "Accounting Assistant; Audit Associate; Bookkeeping Staff; Tax Associate.",
        work: "Preparing financial statements, organizing transactions, checking records, and assisting with audits.",
        enjoy: "Students who enjoy mathematics, organization, accuracy, and understanding business finances."
    },
    {
        category: "Business, Finance & Management",
        name: "BS Business Administration",
        intro: "Studies how organizations operate, manage resources, and make business decisions.",
        subjects: "Management; Marketing; Economics; Human Resources; Finance; Operations Management.",
        skills: "Planning, communication, leadership, decision-making, teamwork.",
        tools: "Spreadsheets, presentation software, business reports, project-planning tools.",
        careers: "Business Analyst Assistant; Marketing Associate; HR Assistant; Sales Coordinator; Operations Assistant.",
        work: "Preparing business plans, coordinating projects, analyzing market information, and organizing operations.",
        enjoy: "Students interested in leadership, entrepreneurship, management, and business operations."
    },
    {
        category: "Natural Sciences & Mathematics",
        name: "BS Biology",
        intro: "Studies living organisms, their structures, functions, origins, and environments.",
        subjects: "Botany; Zoology; Genetics; Ecology; Microbiology; Cell and Molecular Biology.",
        skills: "Observation, laboratory practice, research, data recording, scientific reasoning.",
        tools: "Microscopes, slides, laboratory glassware, specimen tools, scientific references.",
        careers: "Laboratory Assistant; Research Assistant; Science Educator; Environmental Program Assistant.",
        work: "Observing specimens, conducting laboratory activities, recording scientific data, and assisting with research.",
        enjoy: "Students curious about living organisms, nature, laboratory work, and scientific discovery."
    },
    {
        category: "Natural Sciences & Mathematics",
        name: "BS Mathematics",
        intro: "Focuses on mathematical theories, patterns, quantitative reasoning, and problem-solving.",
        subjects: "Calculus; Algebra; Statistics; Mathematical Analysis; Geometry; Differential Equations.",
        skills: "Logical reasoning, quantitative analysis, accuracy, problem-solving.",
        tools: "Scientific calculators, mathematical software, spreadsheets, statistical tools.",
        careers: "Data Analyst; Mathematics Educator; Research Assistant; Statistical Assistant.",
        work: "Analyzing numerical data, solving mathematical problems, preparing statistical reports, and modeling patterns.",
        enjoy: "Students who enjoy numbers, patterns, logic, and solving complex problems."
    },
    {
        category: "Education & Teacher Training",
        name: "Bachelor of Elementary Education",
        intro: "Prepares students to teach children in elementary school and support their learning.",
        subjects: "Child Development; Teaching Strategies; Assessment; Curriculum Development; Educational Technology.",
        skills: "Communication, lesson planning, classroom organization, assessment.",
        tools: "Lesson plans, teaching aids, books, presentation tools, educational software.",
        careers: "Elementary School Teacher; Learning Support Assistant; Tutor; Education Program Assistant.",
        work: "Preparing lesson plans, creating learning materials, assessing student progress, and supporting classroom activities.",
        enjoy: "Students who enjoy teaching, helping children learn, and explaining ideas."
    },
    {
        category: "Education & Teacher Training",
        name: "Bachelor of Secondary Education",
        intro: "Prepares students to teach specialized subjects at the junior or senior high school level.",
        subjects: "Teaching Methods; Educational Psychology; Assessment; Curriculum; Subject Specialization.",
        skills: "Public speaking, subject knowledge, planning, classroom management, evaluation.",
        tools: "Presentation tools, textbooks, learning platforms, assessment materials.",
        careers: "Secondary School Teacher; Tutor; Learning Support Assistant; Education Program Assistant.",
        work: "Teaching specialized subjects, preparing assessments, developing classroom activities, and evaluating learning.",
        enjoy: "Students who enjoy explaining subjects, public speaking, mentoring, and education."
    },
    {
        category: "Law, Public Safety & Criminal Justice",
        name: "BS Criminology",
        intro: "Studies crime, criminal behavior, law enforcement, and the criminal justice system.",
        subjects: "Criminal Law; Criminal Investigation; Forensic Science; Ethics; Correctional Administration.",
        skills: "Observation, documentation, communication, analysis, responsible decision-making.",
        tools: "Evidence documentation tools, legal references, case records, forensic laboratory equipment.",
        careers: "Crime Research Assistant; Corrections Staff; Public Safety Support Staff; Justice-related roles.",
        work: "Reviewing case information, documenting records, studying crime patterns, and supporting public safety research.",
        enjoy: "Students interested in justice systems, public safety, investigation, and legal studies."
    },
    {
        category: "Law, Public Safety & Criminal Justice",
        name: "BA Political Science",
        intro: "Studies government, political systems, public policy, institutions, and international relations.",
        subjects: "Political Theory; Comparative Politics; Public Administration; International Relations; Philippine Government.",
        skills: "Research, writing, critical thinking, public speaking, policy analysis.",
        tools: "Research databases, reference materials, presentation software, policy documents.",
        careers: "Policy Assistant; Research Assistant; Legislative Staff Assistant; Public Administration Staff.",
        work: "Researching public policies, preparing reports, analyzing government programs, and organizing civic information.",
        enjoy: "Students interested in government, history, society, public policy, and international affairs."
    }
];

const appliedCourses = [
    {
        category: "Information Technology & Computing",
        name: "BS Information Technology",
        intro: "Focuses on developing, maintaining, securing, and managing computer-based systems.",
        subjects: "Programming; Database Management; Computer Networks; Web Development; Systems Analysis; Cybersecurity Fundamentals.",
        skills: "Troubleshooting, coding, logical thinking, teamwork, technical communication.",
        tools: "Computers, keyboards, routers, network cables, databases, code editors, development software.",
        careers: "IT Support Specialist; Web Developer; Junior Systems Administrator; QA Tester; Database Assistant.",
        work: "Developing websites, managing databases, troubleshooting computer systems, and supporting network operations.",
        enjoy: "Students who enjoy computers, programming, technology, and solving technical problems."
    },
    {
        category: "Information Technology & Computing",
        name: "BS Computer Science",
        intro: "Studies computing principles, algorithms, software, and the foundations of computer systems.",
        subjects: "Algorithms; Data Structures; Programming Languages; Operating Systems; Artificial Intelligence; Software Engineering.",
        skills: "Programming, mathematics, analytical thinking, debugging, problem-solving.",
        tools: "Computers, code editors, version-control tools, development environments, testing software.",
        careers: "Software Developer; Junior Programmer; Systems Analyst; QA Engineer; Data Associate.",
        work: "Writing programs, designing algorithms, testing software, and developing computing solutions.",
        enjoy: "Students who enjoy logic, mathematics, software development, and complex problem-solving."
    },
    {
        category: "Engineering & Technology",
        name: "BS Civil Engineering",
        intro: "Focuses on planning, designing, constructing, and maintaining infrastructure.",
        subjects: "Structural Engineering; Surveying; Construction Materials; Hydraulics; Geotechnical Engineering.",
        skills: "Technical drawing, calculations, planning, teamwork, problem-solving.",
        tools: "Drafting tools, measuring instruments, surveying equipment, CAD software.",
        careers: "Civil Engineering Assistant; Site Engineer Trainee; CAD Technician; Project Assistant.",
        work: "Preparing structural drawings, assisting with construction plans, measuring sites, and reviewing project information.",
        enjoy: "Students interested in buildings, infrastructure, mathematics, and technical design."
    },
    {
        category: "Engineering & Technology",
        name: "BS Electronics Engineering",
        intro: "Studies electronic circuits, communication systems, devices, and electronic equipment.",
        subjects: "Circuit Analysis; Electronics; Signals and Systems; Communication Systems; Microprocessors.",
        skills: "Circuit analysis, troubleshooting, technical design, careful testing.",
        tools: "Multimeters, circuit boards, oscilloscopes, breadboards, simulation software.",
        careers: "Electronics Engineer Trainee; Test Engineer; Technical Support Engineer; Electronics Technician.",
        work: "Testing electronic components, designing circuits, analyzing signals, and assisting with equipment development.",
        enjoy: "Students interested in electronics, circuits, communication technology, and technical experiments."
    },
    {
        category: "Health & Medical Sciences",
        name: "BS Nursing",
        intro: "Prepares students to provide patient care, promote health, and support individuals and communities.",
        subjects: "Anatomy; Physiology; Pharmacology; Nursing Practice; Community Health; Health Assessment.",
        skills: "Communication, critical thinking, teamwork, documentation, patient-care skills.",
        tools: "Stethoscope, thermometer, blood pressure apparatus, medical charts, clinical learning equipment.",
        careers: "Registered Nurse after applicable education and licensure; Community Health Nurse; Other nursing roles.",
        work: "Supporting patient care, documenting health information, assisting with health education, and participating in clinical learning.",
        enjoy: "Students interested in healthcare, science, patient support, and community wellness."
    },
    {
        category: "Health & Medical Sciences",
        name: "BS Medical Technology",
        intro: "Focuses on laboratory testing and analysis that help healthcare professionals monitor health conditions.",
        subjects: "Clinical Chemistry; Hematology; Microbiology; Immunology; Clinical Microscopy; Laboratory Management.",
        skills: "Laboratory analysis, accuracy, documentation, quality control, scientific reasoning.",
        tools: "Microscope, test tubes, centrifuge, pipettes, laboratory analyzers.",
        careers: "Medical Laboratory Scientist after applicable licensure; Laboratory Assistant; Research Laboratory Staff.",
        work: "Analyzing laboratory samples, recording test results, maintaining quality standards, and assisting with laboratory research.",
        enjoy: "Students interested in laboratory science, careful analysis, biology, and healthcare."
    },
    {
        category: "Hospitality, Tourism & Culinary Arts",
        name: "BS Hospitality Management",
        intro: "Studies hotel, restaurant, and hospitality operations, including guest services.",
        subjects: "Front Office Operations; Housekeeping; Food and Beverage Service; Event Management; Hospitality Marketing.",
        skills: "Customer service, organization, teamwork, communication, service recovery.",
        tools: "Reservation systems, point-of-sale systems, service equipment, management software.",
        careers: "Hotel Staff; Guest Services Associate; Restaurant Supervisor Trainee; Event Coordinator.",
        work: "Coordinating guest services, assisting with hotel operations, organizing events, and supporting restaurant management.",
        enjoy: "Students who enjoy service, hospitality, organizing events, and working with people."
    },
    {
        category: "Hospitality, Tourism & Culinary Arts",
        name: "BS Tourism Management",
        intro: "Focuses on travel services, tourism operations, destination management, and visitor experiences.",
        subjects: "Tourism Planning; Travel Management; Tourism Marketing; Tour Guiding; Destination Management.",
        skills: "Communication, planning, customer service, cultural awareness, organization.",
        tools: "Booking systems, maps, travel software, itinerary tools, reference materials.",
        careers: "Travel Consultant; Tourism Officer; Tour Coordinator; Reservations Assistant.",
        work: "Preparing travel itineraries, coordinating tours, assisting travelers, and researching destinations.",
        enjoy: "Students interested in travel, culture, geography, tourism, and customer service."
    },
    {
        category: "Architecture, Arts & Design",
        name: "BS Architecture",
        intro: "Studies the planning and design of buildings and spaces, combining creativity and technical knowledge.",
        subjects: "Architectural Design; Building Technology; History of Architecture; Structures; Site Planning.",
        skills: "Spatial thinking, technical drawing, creativity, research, design communication.",
        tools: "Drafting ruler, compass, scale models, drawing materials, CAD software.",
        careers: "Architectural Assistant; CAD Technician; Model-Making Assistant; Design Assistant.",
        work: "Creating architectural drawings, developing building concepts, preparing scale models, and studying spaces.",
        enjoy: "Students who enjoy drawing, design, buildings, creative problem-solving, and technical planning."
    },
    {
        category: "Architecture, Arts & Design",
        name: "Bachelor of Multimedia Arts",
        intro: "Combines visual design, digital media, animation, photography, and creative production.",
        subjects: "Graphic Design; Photography; Animation; Video Production; Digital Illustration; Interactive Media.",
        skills: "Visual communication, creativity, editing, storytelling, project coordination.",
        tools: "Drawing tablet, camera, microphone, graphics software, video-editing tools.",
        careers: "Graphic Designer; Video Editor; Multimedia Artist; Production Assistant; Digital Content Creator.",
        work: "Creating digital illustrations, editing videos, producing graphics, and developing multimedia projects.",
        enjoy: "Students who enjoy art, photography, animation, editing, and digital creativity."
    },
    {
        category: "Agriculture, Fisheries & Environmental Studies",
        name: "BS Agriculture",
        intro: "Focuses on crop and livestock production, soil management, farm systems, and sustainable agriculture.",
        subjects: "Crop Science; Soil Science; Plant Physiology; Crop Protection; Animal Science; Agricultural Economics; Agricultural Machinery; Farm Management.",
        skills: "Crop production, soil testing, pest identification, farm planning, livestock care, research.",
        tools: "Farm machinery, soil testing kits, environmental meters, planting tools, irrigation systems.",
        careers: "Agriculturist; Farm Manager; Agricultural Technician; Crop Production Specialist; Research Assistant; Agricultural Extension Worker.",
        work: "Monitoring crops, conducting soil tests, assisting with farm planning, and studying sustainable production methods.",
        enjoy: "Students interested in plants, farming, food production, sustainability, and the environment."
    },
    {
        category: "Agriculture, Fisheries & Environmental Studies",
        name: "BS Fisheries",
        intro: "Focuses on the study, cultivation, management, and conservation of fish and other aquatic resources.",
        subjects: "Principles of Fisheries; Aquaculture; Fish Biology; Fish Nutrition; Fish Health; Oceanography; Fisheries Management; Water Quality.",
        skills: "Fish breeding, aquaculture monitoring, water-quality testing, fish identification, research, conservation.",
        tools: "Aquaculture tanks, water-quality kits, fishing nets, microscopes, laboratory equipment, measuring instruments.",
        careers: "Fisheries Technologist; Aquaculture Technician; Fish Farm Manager; Hatchery Technician; Fisheries Research Assistant.",
        work: "Monitoring aquatic environments, assisting with fish-rearing activities, testing water quality, and supporting fisheries research.",
        enjoy: "Students interested in aquatic life, marine environments, aquaculture, and resource conservation."
    },
    {
        category: "Maritime & Transportation Programs",
        name: "BS Marine Transportation",
        intro: "Prepares students for navigation, ship operations, and maritime transportation responsibilities.",
        subjects: "Navigation; Seamanship; Maritime Safety; Ship Operations; Cargo Handling.",
        skills: "Navigation, teamwork, communication, situational awareness, decision-making.",
        tools: "Navigation charts, compass, training simulators, maritime instruments.",
        careers: "Deck Cadet and, after required training, sea service, and certification, deck officer roles.",
        work: "Studying navigation, practicing maritime procedures in training environments, and learning ship operations.",
        enjoy: "Students interested in ships, navigation, maritime operations, and transportation."
    },
    {
        category: "Maritime & Transportation Programs",
        name: "BS Marine Engineering",
        intro: "Studies the operation, maintenance, and management of ship machinery and engineering systems.",
        subjects: "Marine Engines; Thermodynamics; Electrical Systems; Marine Auxiliary Machinery; Workshop Practice.",
        skills: "Mechanical analysis, troubleshooting, technical documentation, teamwork.",
        tools: "Engine models, measuring tools, workshop equipment, engineering instruments.",
        careers: "Engine Cadet and, after required training, sea service, and certification, marine engineering officer roles.",
        work: "Studying marine engine systems, learning equipment maintenance concepts, and practicing engineering documentation.",
        enjoy: "Students interested in mechanical systems, engines, engineering, and maritime technology."
    }
];

/* --------------------------------------------
   VOLUME DEFINITIONS
-------------------------------------------- */

const volumes = {
    academic: {
        label: "VOLUME 01",
        title: "Academic & Theoretical Programs",
        subtitle: "Theory • Research • Analysis • Professional Knowledge",
        courses: academicCourses,
        questionsPerCourse: 7,
        theme: "academic"
    },
    applied: {
        label: "VOLUME 02",
        title: "Applied & Skill-Based Programs",
        subtitle: "Practice • Technical Skills • Applied Learning",
        courses: appliedCourses,
        questionsPerCourse: 5,
        theme: "applied"
    }
};

/* --------------------------------------------
   APPLICATION STATE
-------------------------------------------- */

let activeVolume = null;
let bookPages = [];
let currentPage = 0;
let quizQuestions = [];
let currentQuestion = 0;
let quizAnswers = {};
let touchStartX = 0;

const $ = id => document.getElementById(id);

function saveLocal(key, value) {
    try {
        localStorage.setItem(
            "futurepath_" + key,
            JSON.stringify(value)
        );
    } catch (error) {
        console.warn("Could not save Course Finder data.", error);
    }
}

function loadLocal(key, fallback) {
    try {
        return JSON.parse(
            localStorage.getItem("futurepath_" + key)
        ) ?? fallback;
    } catch {
        return fallback;
    }
}

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

function splitItems(value) {
    return String(value || "")
        .split(";")
        .map(item => item.trim())
        .filter(Boolean);
}

/* --------------------------------------------
   READING PROGRESS
-------------------------------------------- */

function getReadingProgress(volume) {
    const saved = loadLocal(
        "readingProgress_" + volume.theme,
        null
    );

    if (!saved || !Number.isInteger(saved.page)) {
        return 0;
    }

    const pages = buildBookPages(volume);

    const safePage = Math.max(
        0,
        Math.min(saved.page, pages.length - 1)
    );

    // The book uses two-page spreads.
    return safePage - (safePage % 2);
}

function saveReadingProgress() {
    if (!activeVolume || !bookPages.length) return;

    saveLocal("readingProgress_" + activeVolume.theme, {
        page: currentPage,
        updatedAt: new Date().toISOString()
    });

    updateLibraryProgress();
}

function updateLibraryProgress() {
    Object.keys(volumes).forEach(key => {
        const volume = volumes[key];
        const savedPage = getReadingProgress(volume);
        const pages = buildBookPages(volume);

        const percentage = Math.min(
            100,
            Math.round(((savedPage + 2) / pages.length) * 100)
        );

        const progressText = $("progress-" + key);
        const progressBar = $("progress-bar-" + key);
        const resumeButton = $("resume-" + key);

        if (progressText) {
            progressText.textContent = percentage + "% completed";
        }

        if (progressBar) {
            progressBar.style.width = percentage + "%";
        }

        if (resumeButton) {
            resumeButton.textContent =
                savedPage > 0
                    ? "Continue Reading"
                    : "Start Reading";
        }
    });
}

/* --------------------------------------------
   BOOK PAGE CREATION
-------------------------------------------- */

function makePage(title, body, kicker = "FUTUREPATH COURSE COLLECTION") {
    return { title, body, kicker };
}

function buildBookPages(volume) {
    const pages = [];

    pages.push(makePage(
        volume.title,
        `<div class="book-cover-page">
            <span>${volume.label}</span>
            <h2>${escapeHTML(volume.title)}</h2>
            <p>${escapeHTML(volume.subtitle)}</p>
            <p>FUTUREPATH EDUCATIONAL E-BOOK</p>
        </div>`,
        "BOOK COVER"
    ));

    const contents = volume.courses
        .map(course =>
            `<li>${escapeHTML(course.category)} — ${escapeHTML(course.name)}</li>`
        ).join("");

    pages.push(makePage(
        "Table of Contents",
        `<p>Explore the programs included in this volume.</p>
         <ol>${contents}</ol>`,
        "CONTENTS"
    ));

    pages.push(makePage(
        "Welcome to Your Learning Journey",
        `<p>This volume introduces academic and professional programs
        through their subjects, skills, learning experiences, and
        possible career directions.</p>
        <p>Read each guide carefully. Compare the topics and activities
        with your interests, strengths, and goals.</p>
        <p>Remember that a course is a starting point for learning.
        Actual career requirements may include further education,
        training, certification, or professional licensure.</p>`,
        "INTRODUCTION"
    ));

    let previousCategory = "";

    volume.courses.forEach(course => {

        if (course.category !== previousCategory) {
            previousCategory = course.category;

            pages.push(makePage(
                course.category,
                `<p>This section explores programs under
                <strong>${escapeHTML(course.category)}</strong>.</p>
                <p>Read about the subjects, practical learning,
                skills, and career directions associated with
                these programs.</p>`,
                "PROGRAM AREA"
            ));
        }

        pages.push(makePage(
            course.name,
            `<p class="page-kicker">COURSE INTRODUCTION</p>
             <h3>What is this program about?</h3>
             <p>${escapeHTML(course.intro)}</p>
             <h3>What students learn</h3>
             <p>${escapeHTML(course.subjects)}</p>
             <h3>Who might enjoy this program?</h3>
             <p>${escapeHTML(course.enjoy)}</p>`,
            course.category
        ));

        pages.push(makePage(
            "Subjects & Learning",
            `<h3>Major subjects</h3>
             <ul>${splitItems(course.subjects).map(item =>
                 `<li>${escapeHTML(item)}</li>`).join("")}</ul>
             <h3>Learning focus</h3>
             <p>${escapeHTML(course.intro)}</p>
             <p>Course subjects vary by institution and curriculum.
             Always review the official program curriculum.</p>`,
            course.name
        ));

        pages.push(makePage(
            "Skills & Tools",
            `<h3>Skills developed</h3>
             <p>${escapeHTML(course.skills)}</p>
             <h3>Examples of tools and learning resources</h3>
             <p>${escapeHTML(course.tools)}</p>
             <h3>Example work</h3>
             <p>${escapeHTML(course.work)}</p>`,
            course.name
        ));

        pages.push(makePage(
            "Career Pathways",
            `<h3>Possible career directions</h3>
             <ul>${splitItems(course.careers).map(item =>
                 `<li>${escapeHTML(item)}</li>`).join("")}</ul>
             <p>Career opportunities depend on qualifications,
             experience, employer requirements, and applicable
             professional regulations.</p>
             <h3>Think about it</h3>
             <p>Can you imagine enjoying the subjects and activities
             involved in this program?</p>`,
            course.name
        ));
    });

    pages.push(makePage(
        "Before You Decide",
        `<p>You have explored the programs in this volume.</p>
         <p>Think about the subjects you enjoyed reading,
         the skills you would like to develop, and the work
         environments you may want to explore.</p>
         <p>Research actual college curricula and speak with
         teachers, guidance personnel, and qualified professionals
         before making an enrollment decision.</p>`,
        "VOLUME SUMMARY"
    ));

    pages.push(makePage(
        "Knowledge Check",
        `<h3>You've reached the end of this volume!</h3>
         <p>You can take the knowledge quiz from the bookshelf
         at any time, even if you have not finished reading.</p>
         <p>Your quiz recommendations will be based only on
         the programs included in this volume.</p>`,
        "QUIZ SECTION"
    ));

    return pages;
}

/* --------------------------------------------
   BOOK RENDERING
-------------------------------------------- */

function renderPageElement(page, pageNumber) {
    return `
        <div class="page-content">
            <span class="page-kicker">${escapeHTML(page.kicker)}</span>
            <h2>${escapeHTML(page.title)}</h2>
            ${page.body}
        </div>
        <span class="page-number">${pageNumber}</span>
    `;
}

function renderBook() {
    if (!bookPages.length) return;

    const left = $("leftPage");
    const right = $("rightPage");

    const leftIndex = currentPage;
    const rightIndex = currentPage + 1;

    left.innerHTML = bookPages[leftIndex]
        ? renderPageElement(bookPages[leftIndex], leftIndex + 1)
        : "";

    right.innerHTML = bookPages[rightIndex]
        ? renderPageElement(bookPages[rightIndex], rightIndex + 1)
        : "";

    $("pageIndicator").textContent =
        `Pages ${leftIndex + 1}–${Math.min(rightIndex + 1, bookPages.length)} of ${bookPages.length}`;

    $("previousPage").disabled = currentPage === 0;
    $("nextPage").disabled = currentPage + 2 >= bookPages.length;

    $("currentChapterLabel").textContent =
        bookPages[currentPage]?.kicker || "COURSE COLLECTION";

    updateReadingProgress();
    updateBookmarkButton();
    saveReadingProgress();

    const book = $("interactiveBook");

    book.classList.remove("page-turning");
    void book.offsetWidth;
    book.classList.add("page-turning");
}

function turnPage(direction) {
    const next = currentPage + direction * 2;

    if (next < 0) return;

    if (next >= bookPages.length) {
        openVolumeQuiz();
        return;
    }

    currentPage = next;
    renderBook();
}

function updateReadingProgress() {
    const percentage = Math.round(
        ((currentPage + 2) / bookPages.length) * 100
    );

    const value = Math.min(100, percentage);

    $("readingPercentage").textContent = value + "%";
    $("readingProgressBar").style.width = value + "%";
}

/* --------------------------------------------
   TABLE OF CONTENTS
-------------------------------------------- */

function renderContents() {
    const list = $("tocList");

    const categories = [
        ...new Set(activeVolume.courses.map(course => course.category))
    ];

    list.innerHTML = categories.map(category => {
        const course = activeVolume.courses.find(
            item => item.category === category
        );

        const pageIndex = bookPages.findIndex(page =>
            page.title === course.name
        );

        return `
            <button type="button"
                    class="toc-item"
                    data-page-index="${pageIndex}">
                ${escapeHTML(category)}
            </button>
        `;
    }).join("");

    list.querySelectorAll("[data-page-index]").forEach(button => {
        button.addEventListener("click", () => {
            const index = Number(button.dataset.pageIndex);

            currentPage = Math.max(
                0,
                index - (index % 2)
            );

            renderBook();

            if (window.innerWidth <= 1000) {
                $("readerToc").classList.remove("open");
            }
        });
    });
}

/* --------------------------------------------
   BOOKMARKS
-------------------------------------------- */

function getBookmarks() {
    return loadLocal("courseBookmarks", []);
}

function updateBookmarkButton() {
    const key = activeVolume.label + "-" + currentPage;
    const saved = getBookmarks().includes(key);

    $("bookmarkButton").classList.toggle("saved", saved);

    $("bookmarkButton").innerHTML = saved
        ? '<i data-lucide="bookmark-check"></i> Bookmarked'
        : '<i data-lucide="bookmark"></i> Bookmark';

    if (window.lucide) lucide.createIcons();
}

function toggleBookmark() {
    const key = activeVolume.label + "-" + currentPage;
    let bookmarks = getBookmarks();

    if (bookmarks.includes(key)) {
        bookmarks = bookmarks.filter(item => item !== key);
    } else {
        bookmarks.push(key);
    }

    saveLocal("courseBookmarks", bookmarks);
    updateBookmarkButton();
}

/* --------------------------------------------
   QUIZ QUESTION GENERATION
-------------------------------------------- */

function makeQuizQuestion(prompt, correct, distractors, courseName) {
    const choices = [
        correct,
        ...distractors.filter(item => item !== correct).slice(0, 3)
    ];

    const shuffled = [...choices].sort(() => Math.random() - 0.5);

    return {
        prompt,
        options: shuffled,
        answer: shuffled.indexOf(correct),
        course: courseName
    };
}

function generateVolumeQuiz(volume) {
    const courses = volume.courses;
    const questions = [];

    courses.forEach(course => {
        const otherCourses = courses.filter(
            item => item.name !== course.name
        );

        const otherNames = otherCourses.map(item => item.name);
        const otherSubjects = otherCourses.map(item => item.subjects);
        const otherSkills = otherCourses.map(item => item.skills);
        const otherTools = otherCourses.map(item => item.tools);
        const otherCareers = otherCourses.map(item => item.careers);

        const otherCategories = [
            ...new Set(otherCourses.map(item => item.category))
        ];

        const templates = [
            makeQuizQuestion(
                `Which program focuses on this description: "${course.intro}"`,
                course.name,
                otherNames,
                course.name
            ),
            makeQuizQuestion(
                `Which category includes ${course.name}?`,
                course.category,
                otherCategories,
                course.name
            ),
            makeQuizQuestion(
                `Which subjects are associated with ${course.name}?`,
                course.subjects,
                otherSubjects,
                course.name
            ),
            makeQuizQuestion(
                `Which skills are developed in ${course.name}?`,
                course.skills,
                otherSkills,
                course.name
            ),
            makeQuizQuestion(
                `Which tools or resources are associated with ${course.name}?`,
                course.tools,
                otherTools,
                course.name
            ),
            makeQuizQuestion(
                `Which career directions may be related to ${course.name}?`,
                course.careers,
                otherCareers,
                course.name
            ),
            makeQuizQuestion(
                `Which activity is an example of work related to ${course.name}?`,
                course.work,
                otherCourses.map(item => item.work),
                course.name
            )
        ];

        questions.push(
            ...templates.slice(0, volume.questionsPerCourse)
        );
    });

    return questions;
}

/* --------------------------------------------
   QUIZ DISPLAY
-------------------------------------------- */

function openVolumeQuiz() {
    if (!activeVolume) return;

    $("bookReader").hidden = true;
    $("courseLibrary").hidden = true;
    $("courseQuiz").hidden = false;

    quizQuestions = generateVolumeQuiz(activeVolume);
    currentQuestion = 0;
    quizAnswers = {};

    $("quizTitle").textContent =
        activeVolume.label + " Knowledge Quiz";

    $("quizDescription").textContent =
        `Answer all ${quizQuestions.length} questions based on ${activeVolume.title}.`;

    $("quizResult").hidden = true;
    $("quizCard").hidden = false;

    renderQuestion();

    $("courseQuiz").scrollIntoView({
        behavior: "smooth",
        block: "start"
    });
}

function openStandaloneVolumeQuiz(key) {
    activeVolume = volumes[key];

    if (!activeVolume) return;

    bookPages = buildBookPages(activeVolume);

    $("courseLibrary").hidden = true;
    $("bookReader").hidden = true;

    openVolumeQuiz();
}

function renderQuestion() {
    const question = quizQuestions[currentQuestion];

    if (!question) return;

    const total = quizQuestions.length;
    const percentage = Math.round(
        (currentQuestion / total) * 100
    );

    $("quizQuestionNumber").textContent =
        `Question ${currentQuestion + 1} of ${total}`;

    $("quizProgressPercentage").textContent =
        percentage + "%";

    $("quizProgressBar").style.width =
        percentage + "%";

    $("quizQuestionContent").innerHTML = `
        <span class="course-label">
            QUESTION ${currentQuestion + 1}
        </span>

        <h3 class="quiz-question">
            ${escapeHTML(question.prompt)}
        </h3>

        <div class="quiz-options">
            ${question.options.map((option, index) => `
                <button type="button"
                        class="quiz-option ${quizAnswers[currentQuestion] === index ? "selected" : ""}"
                        data-answer="${index}">
                    <span>${String.fromCharCode(65 + index)}.</span>
                    ${escapeHTML(option)}
                </button>
            `).join("")}
        </div>
    `;

    $("quizQuestionContent")
        .querySelectorAll("[data-answer]")
        .forEach(button => {
            button.addEventListener("click", () => {
                quizAnswers[currentQuestion] =
                    Number(button.dataset.answer);

                renderQuestion();
            });
        });

    $("previousQuestion").disabled =
        currentQuestion === 0;

    $("nextQuestion").textContent =
        currentQuestion === total - 1
            ? "Submit Quiz"
            : "Next";

    if (window.lucide) lucide.createIcons();
}

function submitQuiz() {
    const unanswered = quizQuestions.filter(
        (_, index) => quizAnswers[index] === undefined
    );

    if (unanswered.length > 0) {
        alert(
            `Please answer all questions. ${unanswered.length} remain unanswered.`
        );
        return;
    }

    const courseScores = {};

    quizQuestions.forEach((question, index) => {
        if (!courseScores[question.course]) {
            courseScores[question.course] = {
                correct: 0,
                total: 0
            };
        }

        courseScores[question.course].total++;

        if (quizAnswers[index] === question.answer) {
            courseScores[question.course].correct++;
        }
    });

    const score = quizQuestions.filter(
        (question, index) =>
            quizAnswers[index] === question.answer
    ).length;

    const recommendations = Object.entries(courseScores)
        .map(([name, result]) => ({
            name,
            percentage: result.correct / result.total
        }))
        .sort((a, b) => b.percentage - a.percentage)
        .slice(0, 3);

    $("quizCard").hidden = true;
    $("quizResult").hidden = false;

    $("quizProgressBar").style.width = "100%";
    $("quizProgressPercentage").textContent = "100%";

    $("quizScore").textContent =
        `You scored ${score} out of ${quizQuestions.length} (${Math.round(score / quizQuestions.length * 100)}%).`;

    $("courseRecommendations").innerHTML = `
        <h3>Programs to explore further</h3>
        <p>These suggestions are based on your quiz performance,
        not a final assessment of your interests or abilities.</p>

        <div class="quiz-recommendation-list">
            ${recommendations.map(item => `
                <div class="quiz-recommendation">
                    <strong>${escapeHTML(item.name)}</strong>
                    <span>${Math.round(item.percentage * 100)}% correct</span>
                </div>
            `).join("")}
        </div>

        <button type="button"
                class="open-volume-button"
                id="retakeQuiz">
            Retake Quiz
        </button>

        <button type="button"
                class="reader-back-button"
                id="returnToLibrary">
            Return to Bookshelf
        </button>
    `;

    saveLocal("quiz_" + activeVolume.theme, {
        score,
        total: quizQuestions.length,
        recommendations,
        completedAt: new Date().toISOString()
    });

    $("retakeQuiz").addEventListener("click", () => {
        openVolumeQuiz();
    });

    $("returnToLibrary").addEventListener("click", () => {
        returnToLibrary();
    });

    $("quizResult").scrollIntoView({
        behavior: "smooth",
        block: "center"
    });
}

/* --------------------------------------------
   BOOKSHELF QUIZ ACCESS
-------------------------------------------- */

function renderLibraryQuizAccess() {
    const library = $("courseLibrary");

    if (!library || $("volumeQuizAccess")) return;

    const panel = document.createElement("section");

    panel.id = "volumeQuizAccess";
    panel.className = "volume-quiz-access";

    panel.innerHTML = `
        <div class="quiz-access-heading">
            <span class="course-label">KNOWLEDGE CHECK</span>
            <h3>Test What You've Learned</h3>
            <p>
                You can take either volume's quiz anytime.
                You do not need to finish reading the book first.
            </p>
        </div>

        <div class="quiz-access-grid">

            <div class="quiz-access-card">
                <span class="course-label">VOLUME 01</span>
                <h4>Academic & Theoretical Programs</h4>
                <p>70 questions covering the academic programs.</p>

                <button type="button"
                        class="open-volume-button"
                        data-volume-quiz="academic">
                    Take Volume 01 Quiz
                </button>
            </div>

            <div class="quiz-access-card">
                <span class="course-label">VOLUME 02</span>
                <h4>Applied & Skill-Based Programs</h4>
                <p>70 questions covering the applied programs.</p>

                <button type="button"
                        class="open-volume-button"
                        data-volume-quiz="applied">
                    Take Volume 02 Quiz
                </button>
            </div>

        </div>
    `;

    library.appendChild(panel);

    panel.querySelectorAll("[data-volume-quiz]").forEach(button => {
        button.addEventListener("click", () => {
            openStandaloneVolumeQuiz(
                button.dataset.volumeQuiz
            );
        });
    });
}

/* --------------------------------------------
   VOLUME NAVIGATION
-------------------------------------------- */

function openVolume(key, startFromBeginning = false) {
    activeVolume = volumes[key];

    if (!activeVolume) return;

    bookPages = buildBookPages(activeVolume);

    currentPage = startFromBeginning
        ? 0
        : getReadingProgress(activeVolume);

    $("courseLibrary").hidden = true;
    $("courseQuiz").hidden = true;
    $("bookReader").hidden = false;

    $("readerVolumeLabel").textContent =
        activeVolume.label;

    $("readerVolumeTitle").textContent =
        activeVolume.title;

    $("readerToc").classList.remove("open");

    renderContents();
    renderBook();

    $("bookReader").scrollIntoView({
        behavior: "smooth",
        block: "start"
    });

    if (window.lucide) lucide.createIcons();
}

function returnToLibrary() {
    saveReadingProgress();

    $("courseQuiz").hidden = true;
    $("bookReader").hidden = true;
    $("courseLibrary").hidden = false;

    activeVolume = null;
    bookPages = [];

    updateLibraryProgress();

    $("courseLibrary").scrollIntoView({
        behavior: "smooth",
        block: "start"
    });
}

/* --------------------------------------------
   EVENT LISTENERS
-------------------------------------------- */

function initializeCourseFinder() {

    renderLibraryQuizAccess();
    updateLibraryProgress();

    document.querySelectorAll("[data-open-volume]").forEach(button => {
        button.addEventListener("click", () => {
            openVolume(button.dataset.openVolume);
        });
    });

    $("backToLibrary").addEventListener(
        "click",
        returnToLibrary
    );

    $("previousPage").addEventListener("click", () => {
        turnPage(-1);
    });

    $("nextPage").addEventListener("click", () => {
        if (currentPage + 2 >= bookPages.length) {
            openVolumeQuiz();
        } else {
            turnPage(1);
        }
    });

    $("bookmarkButton").addEventListener(
        "click",
        toggleBookmark
    );

    $("toggleTableOfContents").addEventListener("click", () => {
        $("readerToc").classList.toggle("open");
    });

    $("closeTableOfContents").addEventListener("click", () => {
        $("readerToc").classList.remove("open");
    });

    $("previousQuestion").addEventListener("click", () => {
        if (currentQuestion > 0) {
            currentQuestion--;
            renderQuestion();
        }
    });

    $("nextQuestion").addEventListener("click", () => {
        if (currentQuestion < quizQuestions.length - 1) {
            currentQuestion++;
            renderQuestion();
        } else {
            submitQuiz();
        }
    });

    /* TOUCH SWIPING */

    $("interactiveBook").addEventListener("touchstart", event => {
        touchStartX = event.changedTouches[0].screenX;
    }, { passive: true });

    $("interactiveBook").addEventListener("touchend", event => {
        const difference =
            event.changedTouches[0].screenX - touchStartX;

        if (Math.abs(difference) > 50) {
            turnPage(difference < 0 ? 1 : -1);
        }
    }, { passive: true });

    /* KEYBOARD NAVIGATION */

    document.addEventListener("keydown", event => {
        if ($("bookReader").hidden) return;

        if (event.key === "ArrowRight") {
            turnPage(1);
        }

        if (event.key === "ArrowLeft") {
            turnPage(-1);
        }
    });

    /* MOUSE DRAGGING */

    let dragStart = null;

    $("interactiveBook").addEventListener("mousedown", event => {
        dragStart = event.clientX;
    });

    $("interactiveBook").addEventListener("mouseup", event => {
        if (dragStart === null) return;

        const difference = event.clientX - dragStart;

        if (Math.abs(difference) > 70) {
            turnPage(difference < 0 ? 1 : -1);
        }

        dragStart = null;
    });

    /* SAVE WHEN THE STUDENT LEAVES THE PAGE */

    window.addEventListener("pagehide", saveReadingProgress);

    document.addEventListener("visibilitychange", () => {
        if (document.visibilityState === "hidden") {
            saveReadingProgress();
        }
    });

    if (window.lucide) {
        lucide.createIcons();
    }
}

document.addEventListener(
    "DOMContentLoaded",
    initializeCourseFinder
);
