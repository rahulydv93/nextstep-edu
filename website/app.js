(function () {
  "use strict";

  const SUPPORT_EMAIL = "rahulmotla5005@gmail.com";
  const UPI_REGEX = /^[a-zA-Z0-9._-]{2,256}@[a-zA-Z]{2,64}$/;
  const CATEGORIES = ["All", "IIT", "NIT", "IIIT", "Government", "Private", "Medical", "Management", "Law"];
  const STORAGE_SAVED_KEY = "nextstepedu_saved_colleges";

  const colleges = Array.isArray(window.NEXTSTEP_COLLEGES) ? window.NEXTSTEP_COLLEGES : [];
  const exams = Array.isArray(window.NEXTSTEP_EXAMS) ? window.NEXTSTEP_EXAMS : [];

  let activeCategory = "All";
  let savedIds = new Set();
  try {
    const raw = JSON.parse(localStorage.getItem(STORAGE_SAVED_KEY) || "[]");
    if (Array.isArray(raw)) savedIds = new Set(raw);
  } catch (_) {
    savedIds = new Set();
  }

  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined && text !== null) node.textContent = String(text);
    return node;
  }

  function safeHttpsUrl(raw) {
    try {
      const parsed = new URL(raw);
      return parsed.protocol === "https:" ? parsed.href : null;
    } catch (_) {
      return null;
    }
  }

  function persistSaved() {
    try {
      localStorage.setItem(STORAGE_SAVED_KEY, JSON.stringify(Array.from(savedIds)));
    } catch (_) {}
  }

  // Mobile nav
  const navToggle = document.getElementById("navToggle");
  const navLinks = document.getElementById("navLinks");
  if (navToggle && navLinks) {
    navToggle.addEventListener("click", () => navLinks.classList.toggle("open"));
    navLinks.querySelectorAll("a").forEach((link) => {
      link.addEventListener("click", () => navLinks.classList.remove("open"));
    });
  }

  // Stats
  const statColleges = document.getElementById("statColleges");
  if (statColleges) statColleges.textContent = colleges.length + "+";

  // Category Chips
  const categoryChips = document.getElementById("categoryChips");
  const collegeSearch = document.getElementById("collegeSearch");
  const heroSearchForm = document.getElementById("heroSearchForm");
  const heroSearchInput = document.getElementById("heroSearchInput");

  function renderChips() {
    if (!categoryChips) return;
    categoryChips.innerHTML = "";
    CATEGORIES.forEach((cat) => {
      const btn = el("button", cat === activeCategory ? "chip active" : "chip", cat);
      btn.type = "button";
      btn.addEventListener("click", () => {
        activeCategory = cat;
        renderChips();
        renderColleges();
      });
      categoryChips.appendChild(btn);
    });
  }

  function renderColleges() {
    const grid = document.getElementById("collegeGrid");
    const count = document.getElementById("collegeCount");
    if (!grid || !count) return;

    const q = (collegeSearch ? collegeSearch.value : "").trim().toLowerCase();
    const filtered = colleges.filter((c) => {
      const catOk = activeCategory === "All" || c.category === activeCategory;
      const qOk =
        !q ||
        c.name.toLowerCase().includes(q) ||
        c.shortName.toLowerCase().includes(q) ||
        c.city.toLowerCase().includes(q) ||
        c.state.toLowerCase().includes(q) ||
        c.courses.toLowerCase().includes(q) ||
        c.exams.toLowerCase().includes(q);
      return catOk && qOk;
    });

    count.textContent = filtered.length + (filtered.length === 1 ? " college" : " colleges");
    grid.innerHTML = "";

    if (filtered.length === 0) {
      const empty = el("div", "card");
      empty.appendChild(el("strong", null, "No matching colleges found"));
      empty.appendChild(el("p", "muted", "Try clearing the search box or switching to All categories."));
      grid.appendChild(empty);
      return;
    }

    filtered.forEach((c) => {
      const card = el("article", "college-card");
      const top = el("div", "college-card-top");
      top.appendChild(el("span", "pill", c.category));
      top.appendChild(el("span", "muted small", c.ownership));
      card.appendChild(top);

      card.appendChild(el("h3", null, c.shortName));
      card.appendChild(el("p", "muted small", c.city + ", " + c.state + " · " + c.exams));

      const metrics = el("div", "college-metrics");
      const m1 = el("div");
      m1.appendChild(el("span", "muted", "Avg Pkg"));
      m1.appendChild(el("strong", null, "₹" + c.avgL + "L"));
      const m2 = el("div");
      m2.appendChild(el("span", "muted", "Fees/yr"));
      m2.appendChild(el("strong", null, "₹" + c.feesL + "L"));
      const m3 = el("div");
      m3.appendChild(el("span", "muted", "Placed"));
      m3.appendChild(el("strong", null, c.placed + "%"));
      metrics.append(m1, m2, m3);
      card.appendChild(metrics);

      const actions = el("div", "college-actions");
      const isSaved = savedIds.has(c.id);
      const saveBtn = el("button", isSaved ? "saved" : "", isSaved ? "Saved" : "Save");
      saveBtn.type = "button";
      saveBtn.addEventListener("click", () => {
        if (savedIds.has(c.id)) savedIds.delete(c.id);
        else savedIds.add(c.id);
        persistSaved();
        renderColleges();
      });
      actions.appendChild(saveBtn);

      const url = safeHttpsUrl(c.url);
      if (url) {
        const link = el("a", null, "Official Site");
        link.href = url;
        link.target = "_blank";
        link.rel = "noopener noreferrer";
        actions.appendChild(link);
      }

      card.appendChild(actions);
      grid.appendChild(card);
    });
  }

  if (collegeSearch) {
    collegeSearch.addEventListener("input", renderColleges);
  }
  if (heroSearchForm && heroSearchInput && collegeSearch) {
    heroSearchForm.addEventListener("submit", (e) => {
      e.preventDefault();
      collegeSearch.value = heroSearchInput.value;
      activeCategory = "All";
      renderChips();
      renderColleges();
      document.getElementById("colleges").scrollIntoView({ behavior: "smooth" });
    });
  }

  // Class 10 Stream Selector Quiz
  const STREAMS = {
    PCM: { title: "Science (PCM)", color: "#0b4da2", exams: "JEE Main, JEE Advanced, BITSAT, NDA, CUET", careers: "Engineering, AI/Data Science, Architecture, Aviation, Defence" },
    PCB: { title: "Science (PCB)", color: "#0f766e", exams: "NEET UG, AIIMS, IISER, CUET Life Sciences", careers: "MBBS Doctor, BDS, Pharmacy, Biotech, Nursing, Physiotherapy" },
    COMMERCE: { title: "Commerce + Maths", color: "#0284c7", exams: "CUET (DU/SRCC), IPMAT, CA Foundation, CAT", careers: "CA, Finance, Analytics, Investment Banking, MBA" },
    ARTS: { title: "Arts / Humanities", color: "#7c3aed", exams: "CUET, CLAT (Law), UCEED/NID, UPSC", careers: "Law, Civil Services, UX Design, Journalism, Psychology" },
    POLYTECHNIC: { title: "Polytechnic Diploma", color: "#b45309", exams: "State Polytechnic CET -> Lateral B.Tech", careers: "Junior Engineer, Technician, Early Career or B.Tech Lateral Entry" }
  };

  const QUESTIONS = [
    {
      q: "1. Which school subject do you enjoy most?",
      choices: [
        { label: "Mathematics, Physics, coding or puzzles", w: { PCM: 3, COMMERCE: 1 } },
        { label: "Biology, human body, nature or lab work", w: { PCB: 3 } },
        { label: "Business news, budgeting, numbers & markets", w: { COMMERCE: 3 } },
        { label: "Stories, debate, history, society or drawing", w: { ARTS: 3 } },
        { label: "Building or repairing practical machines & gadgets", w: { POLYTECHNIC: 3, PCM: 1 } }
      ]
    },
    {
      q: "2. What kind of career excites you?",
      choices: [
        { label: "Building apps, EVs, rockets or software systems", w: { PCM: 3, POLYTECHNIC: 1 } },
        { label: "Treating patients or healthcare research", w: { PCB: 3 } },
        { label: "Running a business, investing or auditing", w: { COMMERCE: 3 } },
        { label: "Law, public policy, design or journalism", w: { ARTS: 3 } },
        { label: "Hands-on technical work with earlier earning", w: { POLYTECHNIC: 3 } }
      ]
    },
    {
      q: "3. How comfortable are you with Maths?",
      choices: [
        { label: "Very strong — I enjoy algebra & geometry", w: { PCM: 3, COMMERCE: 2 } },
        { label: "Moderate — comfortable with practical calculations", w: { COMMERCE: 2, PCB: 1, POLYTECHNIC: 2 } },
        { label: "Prefer science concepts without heavy calculus", w: { PCB: 3 } },
        { label: "Prefer reading, writing & arguments over Maths", w: { ARTS: 3 } }
      ]
    },
    {
      q: "4. How many years of higher study feel right?",
      choices: [
        { label: "4 years (B.Tech / B.Sc / B.Arch)", w: { PCM: 3 } },
        { label: "5–8 years (MBBS / MD / Research)", w: { PCB: 3 } },
        { label: "3–5 years (B.Com / BBA / CA / MBA)", w: { COMMERCE: 3 } },
        { label: "3–5 years (BA / LLB / Design / Govt exams)", w: { ARTS: 3 } },
        { label: "3 years practical diploma, then job or lateral B.Tech", w: { POLYTECHNIC: 3 } }
      ]
    },
    {
      q: "5. Which weekend project sounds most fun?",
      choices: [
        { label: "Coding a game or automating something", w: { PCM: 3, POLYTECHNIC: 1 } },
        { label: "Volunteering at a health camp or biology club", w: { PCB: 3 } },
        { label: "Starting a mini store or tracking stocks", w: { COMMERCE: 3 } },
        { label: "Making a short film, poster or debate speech", w: { ARTS: 3 } },
        { label: "Repairing electronics, bikes or 3D-printing", w: { POLYTECHNIC: 3 } }
      ]
    },
    {
      q: "6. Which entrance path appeals most?",
      choices: [
        { label: "JEE Main / Advanced / BITSAT / NDA", w: { PCM: 3 } },
        { label: "NEET UG / IISER / Allied Health CUET", w: { PCB: 3 } },
        { label: "CA Foundation / CUET Commerce / IPMAT", w: { COMMERCE: 3 } },
        { label: "CLAT / UCEED / CUET / UPSC later", w: { ARTS: 3 } },
        { label: "State Polytechnic CET", w: { POLYTECHNIC: 3 } }
      ]
    }
  ];

  let quizStep = 0;
  const quizAnswers = {};

  function renderQuiz() {
    const host = document.getElementById("quizContainer");
    if (!host) return;
    host.innerHTML = "";

    if (quizStep < QUESTIONS.length) {
      const current = QUESTIONS[quizStep];
      host.appendChild(el("span", "pill", "Question " + (quizStep + 1) + " of " + QUESTIONS.length));
      const prog = el("div", "quiz-progress");
      const fill = el("div", "quiz-progress-fill");
      fill.style.width = Math.round(((quizStep + 1) / QUESTIONS.length) * 100) + "%";
      prog.appendChild(fill);
      host.appendChild(prog);

      host.appendChild(el("h3", null, current.q));
      const opts = el("div", "quiz-options");
      current.choices.forEach((choice, idx) => {
        const b = el("button", quizAnswers[quizStep] === idx ? "quiz-choice selected" : "quiz-choice", choice.label);
        b.type = "button";
        b.addEventListener("click", () => {
          quizAnswers[quizStep] = idx;
          renderQuiz();
        });
        opts.appendChild(b);
      });
      host.appendChild(opts);

      const row = el("div", "college-actions");
      if (quizStep > 0) {
        const prev = el("button", null, "Previous");
        prev.type = "button";
        prev.addEventListener("click", () => {
          quizStep--;
          renderQuiz();
        });
        row.appendChild(prev);
      }
      const next = el("button", null, quizStep === QUESTIONS.length - 1 ? "See My Stream Match" : "Next Question");
      next.type = "button";
      next.style.background = "#0b4da2";
      next.style.color = "#fff";
      next.style.borderColor = "#0b4da2";
      next.disabled = quizAnswers[quizStep] === undefined;
      next.addEventListener("click", () => {
        quizStep++;
        renderQuiz();
      });
      row.appendChild(next);
      host.appendChild(row);
    } else {
      const totals = { PCM: 0, PCB: 0, COMMERCE: 0, ARTS: 0, POLYTECHNIC: 0 };
      Object.keys(quizAnswers).forEach((qKey) => {
        const ch = QUESTIONS[Number(qKey)].choices[quizAnswers[qKey]];
        if (!ch) return;
        Object.keys(ch.w).forEach((s) => {
          totals[s] += ch.w[s];
        });
      });
      const maxPts = QUESTIONS.length * 3;
      const ranked = Object.keys(STREAMS)
        .map((key) => ({ key, pct: Math.min(100, Math.round((totals[key] / maxPts) * 100)), ...STREAMS[key] }))
        .sort((a, b) => b.pct - a.pct);

      const top = ranked[0];
      host.appendChild(el("span", "badge-emerald", "RECOMMENDED STREAM · " + top.pct + "% FIT"));
      host.appendChild(el("h3", null, top.title));
      host.appendChild(el("p", "muted", "Key Exams: " + top.exams));
      host.appendChild(el("p", "muted", "Careers: " + top.careers));

      const chart = el("div");
      chart.style.marginTop = "18px";
      ranked.forEach((item) => {
        const row = el("div", "bar-row");
        const label = el("div", "bar-label");
        label.appendChild(el("span", null, item.title));
        label.appendChild(el("span", null, item.pct + "%"));
        const track = el("div", "bar-track");
        const bar = el("div", "bar-fill");
        bar.style.width = item.pct + "%";
        bar.style.background = item.color;
        track.appendChild(bar);
        row.append(label, track);
        chart.appendChild(row);
      });
      host.appendChild(chart);

      const retake = el("button", "btn btn-outline", "Retake Quiz");
      retake.type = "button";
      retake.style.marginTop = "12px";
      retake.addEventListener("click", () => {
        Object.keys(quizAnswers).forEach((k) => delete quizAnswers[k]);
        quizStep = 0;
        renderQuiz();
      });
      host.appendChild(retake);
    }
  }

  // Rank Checker
  const rcExam = document.getElementById("rcExam");
  const rcCategory = document.getElementById("rcCategory");
  const rcScore = document.getElementById("rcScore");
  const rcInputLabel = document.getElementById("rcInputLabel");
  const rcSubmit = document.getElementById("rcSubmit");
  const rcResults = document.getElementById("rcResults");

  if (rcExam && rcInputLabel) {
    rcExam.addEventListener("change", () => {
      if (rcExam.value === "JEE Advanced") {
        rcInputLabel.textContent = "Estimated All-India Rank (AIR)";
        rcScore.placeholder = "e.g. 4500";
      } else if (rcExam.value === "NEET UG") {
        rcInputLabel.textContent = "NEET UG Score (0 – 720)";
        rcScore.placeholder = "e.g. 645";
      } else {
        rcInputLabel.textContent = "Percentile (0 – 100)";
        rcScore.placeholder = "e.g. 96.5";
      }
    });
  }

  if (rcSubmit && rcResults && rcExam && rcCategory && rcScore) {
    rcSubmit.addEventListener("click", () => {
      const val = parseFloat(rcScore.value);
      rcResults.innerHTML = "";
      if (Number.isNaN(val)) {
        rcResults.appendChild(el("p", "error-box", "Please enter a valid number first."));
        return;
      }
      const exam = rcExam.value;
      const cat = rcCategory.value;
      const boost = { General: 0, EWS: 1.5, "OBC-NCL": 2.8, SC: 7.5, ST: 11 }[cat] || 0;

      const eligible = colleges
        .filter((c) => {
          return (
            c.exams.toLowerCase().includes(exam.toLowerCase()) ||
            (exam === "CUET" && (c.category === "Government" || c.category === "Private")) ||
            (exam === "CAT" && c.category === "Management") ||
            (exam === "NEET UG" && c.category === "Medical")
          );
        })
        .sort((a, b) => b.avgL - a.avgL);

      let strength = 0;
      if (exam === "NEET UG") {
        strength = Math.min(100, (Math.max(0, Math.min(720, val)) / 720) * 100 + boost * 0.7);
      } else if (exam === "JEE Advanced") {
        const div = { General: 1, EWS: 1.25, "OBC-NCL": 1.55, SC: 2.8, ST: 4.2 }[cat] || 1;
        const adj = Math.max(1, val) / div;
        strength = adj <= 1200 ? 99 : adj <= 3500 ? 95 : adj <= 7500 ? 90 : adj <= 12000 ? 84 : adj <= 18000 ? 78 : 70;
      } else {
        strength = Math.min(100, Math.max(0, Math.min(100, val)) + boost);
      }

      const matches = [];
      eligible.forEach((c, idx) => {
        const rf = 1 - idx / Math.max(1, eligible.length);
        const cut = exam === "JEE Advanced" ? 76 + rf * 22 : exam === "NEET UG" ? 64 + rf * 30 : exam === "CAT" ? 74 + rf * 24 : 66 + rf * 30;
        const diff = strength - cut;
        if (diff >= 2.5) matches.push({ c, band: "Safe", cls: "pill pill-emerald" });
        else if (diff >= -4.0) matches.push({ c, band: "Target", cls: "pill" });
        else if (diff >= -11.0) matches.push({ c, band: "Dream", cls: "pill pill-amber" });
      });

      rcResults.appendChild(el("h3", null, "Estimated Shortlist (" + matches.length + " matches)"));
      if (matches.length === 0) {
        rcResults.appendChild(el("p", "muted", "No close matches found for this score. Try state or private options in the College Finder."));
        return;
      }
      const list = el("div", "tool-list");
      list.style.marginTop = "12px";
      matches.slice(0, 10).forEach((m) => {
        const row = el("div", "tool-item");
        row.style.justifyContent = "space-between";
        const left = el("div");
        left.appendChild(el("strong", null, m.c.shortName));
        left.appendChild(el("small", null, m.c.city + " · Avg ₹" + m.c.avgL + "L · Fees ₹" + m.c.feesL + "L/yr"));
        row.append(left, el("span", m.cls, m.band));
        list.appendChild(row);
      });
      rcResults.appendChild(list);
    });
  }

  // ROI Calculator
  const roiSelect = document.getElementById("roiCollege");
  const roiFields = ["roiTuition", "roiHostel", "roiYears", "roiScholarship", "roiRate", "roiPackage"].map((id) =>
    document.getElementById(id)
  );
  const roiOutput = document.getElementById("roiOutput");

  if (roiSelect) {
    roiSelect.appendChild(new Option("Custom Values", ""));
    colleges.slice(0, 20).forEach((c) => {
      roiSelect.appendChild(new Option(c.shortName + " (Avg ₹" + c.avgL + "L)", String(c.id)));
    });
    roiSelect.addEventListener("change", () => {
      const picked = colleges.find((c) => String(c.id) === roiSelect.value);
      if (!picked) return;
      document.getElementById("roiTuition").value = picked.feesL;
      document.getElementById("roiHostel").value = picked.ownership === "Government" ? 0.7 : 1.3;
      document.getElementById("roiYears").value = picked.category === "Medical" ? 5 : picked.category === "Management" ? 2 : 4;
      document.getElementById("roiPackage").value = picked.avgL;
      updateRoi();
    });
  }

  function updateRoi() {
    if (!roiOutput) return;
    const tuition = Math.max(0, parseFloat(document.getElementById("roiTuition").value) || 0);
    const hostel = Math.max(0, parseFloat(document.getElementById("roiHostel").value) || 0);
    const years = Math.min(7, Math.max(1, parseInt(document.getElementById("roiYears").value, 10) || 4));
    const scholarship = Math.max(0, parseFloat(document.getElementById("roiScholarship").value) || 0);
    const rate = Math.min(25, Math.max(0, parseFloat(document.getElementById("roiRate").value) || 0));
    const pkg = Math.max(0, parseFloat(document.getElementById("roiPackage").value) || 0);

    const netCostL = Math.max(0, (tuition + hostel) * years - scholarship);
    const principal = netCostL * 100000;
    const mr = rate / 12 / 100;
    const emi = principal <= 0 ? 0 : mr === 0 ? principal / 60 : (principal * mr * Math.pow(1 + mr, 60)) / (Math.pow(1 + mr, 60) - 1);
    const inHand = pkg * 0.75;
    const payback = inHand > 0 ? netCostL / inHand : 0;
    const earn5 = pkg * 5 * 1.12;
    const maxV = Math.max(netCostL, earn5, 1);
    const verdict = payback <= 1.2 ? "Excellent ROI" : payback <= 2.5 ? "Strong ROI" : "Compare Scholarships";

    roiOutput.innerHTML = "";
    roiOutput.appendChild(el("span", "badge-emerald", verdict));
    roiOutput.appendChild(el("h3", null, "Est. Payback: " + payback.toFixed(1) + " years"));
    roiOutput.appendChild(el("p", "small", "Assumes ~75% in-hand share and a 5-year education loan estimate."));

    const boxes = el("div", "roi-metrics");
    const b1 = el("div", "roi-box");
    b1.append(el("small", null, "Net Cost"), el("strong", null, "₹" + netCostL.toFixed(1) + "L"));
    const b2 = el("div", "roi-box");
    b2.append(el("small", null, "Est. EMI"), el("strong", null, "₹" + Math.round(emi).toLocaleString("en-IN")));
    const b3 = el("div", "roi-box");
    b3.append(el("small", null, "5-Yr Earn"), el("strong", null, "₹" + earn5.toFixed(0) + "L"));
    boxes.append(b1, b2, b3);
    roiOutput.appendChild(boxes);

    function makeBar(label, value, color) {
      const r = el("div", "bar-row");
      const l = el("div", "bar-label");
      l.append(el("span", null, label), el("span", null, "₹" + value.toFixed(1) + "L"));
      const tr = el("div", "bar-track");
      const fl = el("div", "bar-fill");
      fl.style.width = Math.max(3, (value / maxV) * 100) + "%";
      fl.style.background = color;
      tr.appendChild(fl);
      r.append(l, tr);
      return r;
    }
    roiOutput.append(
      makeBar("Net Degree Cost", netCostL, "#f59e0b"),
      makeBar("5-Year Gross Earnings", earn5, "#10b981")
    );
  }

  roiFields.forEach((f) => {
    if (f) f.addEventListener("input", updateRoi);
  });

  // Exams
  const examGrid = document.getElementById("examGrid");
  if (examGrid) {
    exams.forEach((ex) => {
      const c = el("article", "exam-card");
      const top = el("div", "college-card-top");
      top.appendChild(el("span", "pill", ex.stream));
      top.appendChild(el("span", "muted small", ex.mode));
      c.append(top, el("h3", null, ex.code), el("p", "muted small", ex.body), el("p", "small", ex.desc));
      examGrid.appendChild(c);
    });
  }

  // UPI Booking
  const PLANS = [
    { id: "class10", title: "Class 10 Stream Session", desc: "30-min call + subject roadmap", amount: 299 },
    { id: "shortlist", title: "College Shortlist & ROI Review", desc: "45-min Dream/Target/Safe list", amount: 499 },
    { id: "family", title: "Parent & Family Counselling", desc: "60-min complete admission plan", amount: 799 },
    { id: "custom", title: "Custom Amount", desc: "₹1 to ₹1,00,000", amount: null }
  ];
  let selectedPlanId = "class10";

  function renderPlans() {
    const list = document.getElementById("planList");
    const customWrap = document.getElementById("customAmountWrap");
    if (!list) return;
    list.innerHTML = "";
    PLANS.forEach((p) => {
      const btn = el("button", p.id === selectedPlanId ? "plan-card selected" : "plan-card");
      btn.type = "button";
      const left = el("div");
      left.append(el("strong", null, p.title), el("div", "muted small", p.desc));
      btn.append(left, el("span", "pill pill-emerald", p.amount !== null ? "₹" + p.amount : "Custom"));
      btn.addEventListener("click", () => {
        selectedPlanId = p.id;
        if (customWrap) customWrap.hidden = p.amount !== null;
        renderPlans();
      });
      list.appendChild(btn);
    });
  }

  function getSelectedPlanAndAmount() {
    const plan = PLANS.find((p) => p.id === selectedPlanId) || PLANS[0];
    const amt = plan.amount !== null ? plan.amount : parseFloat(document.getElementById("upiCustomAmount").value);
    return { plan, amt };
  }

  const upiPayBtn = document.getElementById("upiPayBtn");
  const upiMailBtn = document.getElementById("upiMailBtn");
  const upiError = document.getElementById("upiError");

  if (upiPayBtn && upiError) {
    upiPayBtn.addEventListener("click", () => {
      upiError.hidden = true;
      const payeeId = (document.getElementById("upiPayeeId").value || "").trim();
      const payeeName = (document.getElementById("upiPayeeName").value || "NextStepEdu Counselling").trim();
      const payerName = (document.getElementById("upiPayerName").value || "").trim();
      const payerEmail = (document.getElementById("upiPayerEmail").value || "").trim();
      const { plan, amt } = getSelectedPlanAndAmount();

      if (!UPI_REGEX.test(payeeId)) {
        upiError.textContent = "Enter a valid Payee UPI ID (example: name@bank) before launching payment.";
        upiError.hidden = false;
        return;
      }
      if (Number.isNaN(amt) || amt < 1 || amt > 100000) {
        upiError.textContent = "Enter an amount between ₹1 and ₹1,00,000.";
        upiError.hidden = false;
        return;
      }
      if (!payerName || !payerEmail) {
        upiError.textContent = "Please fill in your name and email address.";
        upiError.hidden = false;
        return;
      }

      const txnRef = "NSE" + Math.random().toString(36).slice(2, 10).toUpperCase();
      const params = new URLSearchParams({
        pa: payeeId,
        pn: payeeName.slice(0, 60),
        tr: txnRef,
        tn: (plan.title + " - " + payerName).slice(0, 80),
        am: amt.toFixed(2),
        cu: "INR"
      });
      window.location.href = "upi://pay?" + params.toString();
    });
  }

  if (upiMailBtn) {
    upiMailBtn.addEventListener("click", () => {
      const payerName = (document.getElementById("upiPayerName").value || "").trim();
      const payerEmail = (document.getElementById("upiPayerEmail").value || "").trim();
      const { plan, amt } = getSelectedPlanAndAmount();
      const body = [
        "Hello NextStepEdu Team,",
        "",
        "Plan: " + plan.title,
        "Amount: ₹" + (Number.isNaN(amt) ? "" : amt.toFixed(2)),
        "Name: " + payerName,
        "Email: " + payerEmail,
        "UTR / Transaction ID: (paste here)",
        "",
        "Please verify and share counselling slots."
      ].join("\n");
      const params = new URLSearchParams({
        subject: "NextStepEdu UPI Payment Confirmation",
        body
      });
      window.location.href = "mailto:" + SUPPORT_EMAIL + "?" + params.toString();
    });
  }

  renderChips();
  renderColleges();
  renderQuiz();
  updateRoi();
  renderPlans();
})();
