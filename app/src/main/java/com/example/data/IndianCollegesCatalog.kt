package com.example.data

private fun makeCollege(
    name: String,
    shortName: String,
    category: String,
    ownership: String,
    city: String,
    state: String,
    est: Int,
    rankLabel: String,
    rating: Float,
    courses: String,
    exams: String,
    feesL: Double,
    avgL: Double,
    highL: Double,
    placedPct: Int,
    website: String,
    imageKey: String = when (category) {
        "Medical" -> "medical"
        "IIT", "NIT", "IIIT" -> "engineering"
        else -> "campus"
    },
    sponsored: Boolean = false,
    recruiters: String = when (category) {
        "Medical" -> "AIIMS Residency, Apollo, Fortis, Medanta, ICMR"
        "Management" -> "McKinsey, BCG, Bain, Goldman Sachs, HUL, Amazon"
        "Law" -> "AZB & Partners, Khaitan & Co, Cyril Amarchand, Trilegal"
        else -> "Google, Microsoft, Amazon, TCS, Infosys, Qualcomm"
    },
    eligibility: String = when (category) {
        "Medical" -> "10+2 with PCB & English + qualifying NEET UG percentile."
        "Management" -> "Bachelor's degree (50%+ aggregate) + valid entrance percentile."
        "Law" -> "10+2 any stream (45%+ aggregate) + national law entrance rank."
        "IIT" -> "10+2 PCM (75% criteria / top 20%ile) + JEE Advanced rank."
        else -> "10+2 relevant stream + valid national/institute entrance score."
    },
    admission: String = when (category) {
        "Medical" -> "NEET UG → MCC / State Medical Counselling."
        "Management" -> "Entrance Test → Shortlist → WAT / GD & Personal Interview."
        "Law" -> "CLAT / AILET → National Law University Counselling."
        "IIT" -> "JEE Main → JEE Advanced → JoSAA Seat Allocation."
        "NIT" -> "JEE Main → JoSAA / CSAB Counselling."
        else -> "Entrance Exam → Merit List → Institute Counselling."
    },
): CollegeEntity {
    val medL = (avgL * 0.87 * 10).toInt() / 10.0
    val feeLabel = if (feesL < 0.2) "₹${(feesL * 100000).toInt()} / year (highly subsidized ref)"
    else "₹${feesL}L / year (approx. demo reference)"
    val y1 = (avgL * 0.88 * 10).toInt() / 10.0
    val y2 = (avgL * 0.94 * 10).toInt() / 10.0
    val bTop = (avgL * 1.32 * 10).toInt() / 10.0
    val bMid = (avgL * 0.95 * 10).toInt() / 10.0
    val bLow = (avgL * 0.72 * 10).toInt() / 10.0
    val branches = when (category) {
        "Medical" -> "MBBS:$bLow|MD/MS:$bTop|Allied:$bMid"
        "Management" -> "Finance:$bTop|Consulting:$avgL|Marketing:$bLow"
        "Law" -> "Corp Law:$bTop|Disputes:$bMid|Policy:$bLow"
        else -> "CSE/IT:$bTop|ECE/EE:$bMid|Core:$bLow"
    }
    return CollegeEntity(
        name = name,
        shortName = shortName,
        category = category,
        ownership = ownership,
        city = city,
        state = state,
        establishedYear = est,
        nirfRankLabel = rankLabel,
        rating = rating,
        coursesCsv = courses,
        eligibility = eligibility,
        admissionProcess = admission,
        examsAcceptedCsv = exams,
        annualFeesLakhs = feesL,
        feeSummary = feeLabel,
        hostelInfo = "On-campus hostel accommodation, dining mess, library & Wi-Fi (confirm seat allocation on official site).",
        highestPackageLpa = highL,
        averagePackageLpa = avgL,
        medianPackageLpa = medL,
        placementPercent = placedPct,
        studentsPlaced = (placedPct * 6).coerceAtLeast(120),
        companiesVisited = when (category) {
            "Medical" -> 35
            "Law" -> 52
            else -> 185
        },
        topRecruitersCsv = recruiters,
        branchPlacementsSummary = branches,
        yearlyPlacementsSummary = "2023:$y1|2024:$y2|2025:$avgL",
        placementSource = "Demo / Reference Estimate (2025 — verify official NIRF report)",
        placementYear = "2025",
        scholarshipsInfo = if (ownership == "Government")
            "Central/State NSP schemes, Merit-cum-Means waivers & SC/ST tuition exemptions."
        else
            "Institute merit scholarships, need-based aid & education loan assistance.",
        websiteUrl = website,
        imageKey = imageKey,
        sponsored = sponsored,
    )
}

/**
 * Expanded pan-India reference directory (60+ premier institutes across 20+ states/UTs).
 * All package & fee numbers are clearly labelled as Demo / Reference estimates until
 * cross-checked with official NIRF or institute filings.
 */
object IndianCollegesCatalog {
    val all: List<CollegeEntity> = listOf(
        // === IITs (16) ===
        makeCollege("Indian Institute of Technology Bombay", "IIT Bombay", "IIT", "Government", "Mumbai", "Maharashtra", 1958, "Top 3 Engineering (Ref)", 4.9f, "B.Tech CSE, EE, Mechanical, Aerospace, B.S. Economics, M.Tech, MBA", "JEE Advanced, GATE, CAT, UCEED", 2.3, 23.5, 165.0, 91, "https://www.iitb.ac.in"),
        makeCollege("Indian Institute of Technology Delhi", "IIT Delhi", "IIT", "Government", "New Delhi", "Delhi", 1961, "Top 2 Engineering (Ref)", 4.9f, "B.Tech CSE, Maths & Computing, EE, B.Des, M.Tech, MBA", "JEE Advanced, GATE, CAT, IIT JAM", 2.25, 22.8, 120.0, 89, "https://home.iitd.ac.in", imageKey = "campus"),
        makeCollege("Indian Institute of Technology Madras", "IIT Madras", "IIT", "Government", "Chennai", "Tamil Nadu", 1959, "#1 Engineering (Ref)", 5.0f, "B.Tech CSE, EE, Aerospace, B.S. Data Science, M.Tech, MBA", "JEE Advanced, GATE, CAT, IIT JAM", 2.15, 22.4, 130.0, 90, "https://www.iitm.ac.in"),
        makeCollege("Indian Institute of Technology Kanpur", "IIT Kanpur", "IIT", "Government", "Kanpur", "Uttar Pradesh", 1959, "Top 5 Engineering (Ref)", 4.9f, "B.Tech CSE, EE, Aerospace, B.S. Economics, M.Tech, MBA", "JEE Advanced, GATE, CAT", 2.2, 22.1, 140.0, 89, "https://www.iitk.ac.in"),
        makeCollege("Indian Institute of Technology Kharagpur", "IIT Kharagpur", "IIT", "Government", "Kharagpur", "West Bengal", 1951, "Top 6 Engineering (Ref)", 4.8f, "B.Tech CSE, ECE, B.Arch, LLB (IP), M.Tech, MBA", "JEE Advanced, GATE, CAT", 2.2, 20.6, 118.0, 87, "https://www.iitkgp.ac.in"),
        makeCollege("Indian Institute of Technology Roorkee", "IIT Roorkee", "IIT", "Government", "Roorkee", "Uttarakhand", 1847, "Top 7 Engineering (Ref)", 4.8f, "B.Tech CSE, ECE, Civil, Data Science & AI, B.Arch, MBA", "JEE Advanced, GATE, CAT", 2.2, 20.2, 105.0, 87, "https://www.iitr.ac.in"),
        makeCollege("Indian Institute of Technology Guwahati", "IIT Guwahati", "IIT", "Government", "Guwahati", "Assam", 1994, "Top 8 Engineering (Ref)", 4.8f, "B.Tech CSE, MnC, ECE, B.Des, M.Tech", "JEE Advanced, GATE, UCEED", 2.25, 21.0, 110.0, 86, "https://www.iitg.ac.in"),
        makeCollege("Indian Institute of Technology Hyderabad", "IIT Hyderabad", "IIT", "Government", "Hyderabad", "Telangana", 2008, "Top 10 Engineering (Ref)", 4.7f, "B.Tech CSE, AI, EE, B.Des, M.Tech", "JEE Advanced, GATE, UCEED", 2.2, 20.4, 90.0, 85, "https://www.iith.ac.in"),
        makeCollege("Indian Institute of Technology (BHU) Varanasi", "IIT BHU", "IIT", "Government", "Varanasi", "Uttar Pradesh", 1919, "Top 12 Engineering (Ref)", 4.7f, "B.Tech CSE, ECE, Pharma, Mechanical, M.Tech", "JEE Advanced, GATE", 2.15, 20.0, 95.0, 85, "https://www.iitbhu.ac.in"),
        makeCollege("Indian Institute of Technology Indore", "IIT Indore", "IIT", "Government", "Indore", "Madhya Pradesh", 2009, "Top 15 Engineering (Ref)", 4.6f, "B.Tech CSE, EE, Mechanical, Space Science, M.Tech", "JEE Advanced, GATE", 2.2, 18.8, 68.0, 84, "https://www.iiti.ac.in"),
        makeCollege("Indian Institute of Technology Gandhinagar", "IIT Gandhinagar", "IIT", "Government", "Gandhinagar", "Gujarat", 2008, "Top 20 Engineering (Ref)", 4.6f, "B.Tech CSE, AI, EE, Chemical, M.Sc", "JEE Advanced, GATE, IIT JAM", 2.25, 17.5, 62.0, 83, "https://iitgn.ac.in"),
        makeCollege("Indian Institute of Technology Ropar", "IIT Ropar", "IIT", "Government", "Rupnagar", "Punjab", 2008, "Top 25 Engineering (Ref)", 4.5f, "B.Tech CSE, MnC, EE, Mechanical", "JEE Advanced, GATE", 2.2, 17.2, 55.0, 82, "https://www.iitrpr.ac.in"),
        makeCollege("Indian Institute of Technology Patna", "IIT Patna", "IIT", "Government", "Patna", "Bihar", 2008, "Top 35 Engineering (Ref)", 4.4f, "B.Tech CSE, AI & DS, ECE, Civil", "JEE Advanced, GATE", 2.2, 16.5, 58.0, 81, "https://www.iitp.ac.in"),
        makeCollege("Indian Institute of Technology Bhubaneswar", "IIT Bhubaneswar", "IIT", "Government", "Bhubaneswar", "Odisha", 2008, "Top 40 Engineering (Ref)", 4.4f, "B.Tech CSE, ECE, EE, Mechanical", "JEE Advanced, GATE", 2.2, 15.8, 52.0, 80, "https://www.iitbbs.ac.in"),
        makeCollege("Indian Institute of Technology Mandi", "IIT Mandi", "IIT", "Government", "Mandi", "Himachal Pradesh", 2009, "Top 35 Engineering (Ref)", 4.5f, "B.Tech CSE, Data Science, EE, Bioengineering", "JEE Advanced, GATE", 2.2, 16.2, 54.0, 81, "https://www.iitmandi.ac.in"),
        makeCollege("Indian Institute of Technology Jodhpur", "IIT Jodhpur", "IIT", "Government", "Jodhpur", "Rajasthan", 2008, "Top 30 Engineering (Ref)", 4.5f, "B.Tech CSE, AI & DS, EE, Mechanical", "JEE Advanced, GATE", 2.2, 16.0, 56.0, 82, "https://www.iitj.ac.in"),

        // === NITs (10) ===
        makeCollege("National Institute of Technology Tiruchirappalli", "NIT Trichy", "NIT", "Government", "Tiruchirappalli", "Tamil Nadu", 1964, "Top NIT (Ref)", 4.7f, "B.Tech CSE, ECE, Mechanical, B.Arch, MCA, MBA", "JEE Main, GATE, CAT, NIMCET", 1.65, 16.4, 52.8, 90, "https://www.nitt.edu"),
        makeCollege("National Institute of Technology Karnataka Surathkal", "NIT Surathkal", "NIT", "Government", "Mangaluru", "Karnataka", 1960, "Top 2 NIT (Ref)", 4.7f, "B.Tech CSE, IT, ECE, AI, Mechanical, MBA", "JEE Main, GATE, CAT", 1.65, 16.2, 54.7, 89, "https://www.nitk.ac.in"),
        makeCollege("National Institute of Technology Warangal", "NIT Warangal", "NIT", "Government", "Warangal", "Telangana", 1959, "Top 3 NIT (Ref)", 4.6f, "B.Tech CSE, ECE, EEE, Mechanical, M.Tech", "JEE Main, GATE, NIMCET", 1.65, 15.6, 52.0, 87, "https://www.nitw.ac.in"),
        makeCollege("National Institute of Technology Rourkela", "NIT Rourkela", "NIT", "Government", "Rourkela", "Odisha", 1961, "Top 4 NIT (Ref)", 4.6f, "B.Tech CSE, ECE, EE, B.Arch, Int. M.Sc", "JEE Main, GATE, CAT", 1.7, 13.8, 51.0, 85, "https://www.nitrkl.ac.in"),
        makeCollege("National Institute of Technology Calicut", "NIT Calicut", "NIT", "Government", "Kozhikode", "Kerala", 1961, "Top 5 NIT (Ref)", 4.6f, "B.Tech CSE, ECE, EE, B.Arch, MBA", "JEE Main, GATE, CAT", 1.6, 13.4, 50.0, 84, "https://nitc.ac.in"),
        makeCollege("Motilal Nehru National Institute of Technology", "MNNIT Allahabad", "NIT", "Government", "Prayagraj", "Uttar Pradesh", 1961, "Premier North NIT", 4.5f, "B.Tech CSE, IT, ECE, Mechanical, MCA", "JEE Main, GATE, NIMCET", 1.65, 15.0, 58.0, 85, "https://www.mnnit.ac.in"),
        makeCollege("Malaviya National Institute of Technology", "MNIT Jaipur", "NIT", "Government", "Jaipur", "Rajasthan", 1963, "Top NIT West (Ref)", 4.5f, "B.Tech CSE, ECE, AI & DS, B.Arch, MBA", "JEE Main, GATE, CAT", 1.65, 12.6, 48.0, 82, "https://mnit.ac.in"),
        makeCollege("Visvesvaraya National Institute of Technology", "VNIT Nagpur", "NIT", "Government", "Nagpur", "Maharashtra", 1960, "Top NIT Central", 4.5f, "B.Tech CSE, ECE, EEE, Metallurgy, B.Arch", "JEE Main, GATE", 1.65, 11.8, 44.0, 81, "https://vnit.ac.in"),
        makeCollege("National Institute of Technology Kurukshetra", "NIT Kurukshetra", "NIT", "Government", "Kurukshetra", "Haryana", 1963, "Popular NIT North", 4.4f, "B.Tech CSE, IT, ECE, Mechanical, MBA", "JEE Main, GATE, CAT", 1.65, 12.4, 46.0, 81, "https://nitkkr.ac.in"),
        makeCollege("National Institute of Technology Silchar", "NIT Silchar", "NIT", "Government", "Silchar", "Assam", 1967, "Top NE NIT (Ref)", 4.3f, "B.Tech CSE, ECE, EE, Mechanical, Civil", "JEE Main, GATE", 1.6, 11.5, 44.0, 80, "https://www.nits.ac.in"),

        // === IIITs (6) ===
        makeCollege("International Institute of Information Technology Hyderabad", "IIIT Hyderabad", "IIIT", "Private", "Hyderabad", "Telangana", 1998, "Premier CS Research", 4.8f, "B.Tech CSE, ECE, Dual Degree CS+MS, M.Tech AI", "JEE Main, UGEE, PGEE", 4.0, 28.1, 102.0, 95, "https://www.iiit.ac.in"),
        makeCollege("Indian Institute of Information Technology Allahabad", "IIIT Allahabad", "IIIT", "Government", "Prayagraj", "Uttar Pradesh", 1999, "Top Govt IIIT (Ref)", 4.7f, "B.Tech IT, ECE, Business Informatics, M.Tech", "JEE Main, GATE, CAT", 1.8, 22.4, 72.0, 92, "https://www.iiita.ac.in"),
        makeCollege("International Institute of Information Technology Bangalore", "IIIT Bangalore", "IIIT", "Private", "Bengaluru", "Karnataka", 1999, "Top Tech Campus", 4.7f, "Int. M.Tech CSE, Int. M.Tech ECE, M.Sc Digital Society", "JEE Main, GATE", 4.6, 26.2, 65.0, 93, "https://www.iiitb.ac.in"),
        makeCollege("Indraprastha Institute of Information Technology Delhi", "IIIT Delhi", "IIIT", "Government", "New Delhi", "Delhi", 2008, "Top State IIIT", 4.6f, "B.Tech CSE, CSAI, CSAM, CSD, ECE, M.Tech", "JEE Main, JAC Delhi, GATE", 4.5, 20.6, 51.0, 89, "https://www.iiitd.ac.in"),
        makeCollege("ABV-IIIT and Management Gwalior", "IIITM Gwalior", "IIIT", "Government", "Gwalior", "Madhya Pradesh", 1997, "Oldest Govt IIIT", 4.5f, "B.Tech CSE, Int. IT+MBA, Int. IT+M.Tech", "JEE Main, GATE, CAT", 1.9, 17.5, 48.0, 86, "https://www.iiitm.ac.in"),
        makeCollege("Indian Institute of Information Technology Lucknow", "IIIT Lucknow", "IIIT", "Government", "Lucknow", "Uttar Pradesh", 2015, "Fast-Rising IIIT", 4.5f, "B.Tech CSE, CSAI, CSB, IT, M.Sc Data Science", "JEE Main, GATE", 2.8, 21.0, 59.0, 91, "https://iiitl.ac.in"),

        // === Medical Colleges & AIIMS (8) ===
        makeCollege("All India Institute of Medical Sciences Delhi", "AIIMS Delhi", "Medical", "Government", "New Delhi", "Delhi", 1956, "#1 Medical (Ref)", 5.0f, "MBBS, B.Sc Nursing, MD, MS, M.Ch, Ph.D", "NEET UG, INI-CET", 0.06, 14.5, 24.0, 96, "https://www.aiims.edu"),
        makeCollege("All India Institute of Medical Sciences Jodhpur", "AIIMS Jodhpur", "Medical", "Government", "Jodhpur", "Rajasthan", 2012, "Top New AIIMS", 4.7f, "MBBS, B.Sc Nursing, MD/MS, MPH", "NEET UG, INI-CET", 0.06, 12.2, 20.0, 93, "https://www.aiimsjodhpur.edu.in"),
        makeCollege("All India Institute of Medical Sciences Bhubaneswar", "AIIMS BBSR", "Medical", "Government", "Bhubaneswar", "Odisha", 2012, "Top East AIIMS", 4.7f, "MBBS, B.Sc Nursing, MD/MS", "NEET UG, INI-CET", 0.06, 11.8, 19.0, 92, "https://aiimsbhubaneswar.nic.in"),
        makeCollege("Christian Medical College Vellore", "CMC Vellore", "Medical", "Private", "Vellore", "Tamil Nadu", 1900, "Top 3 Medical (Ref)", 4.8f, "MBBS, B.Sc Nursing, BPT, Allied Health, MD/MS", "NEET UG, NEET PG", 0.55, 11.4, 18.0, 94, "https://www.cmch-vellore.edu"),
        makeCollege("Armed Forces Medical College Pune", "AFMC Pune", "Medical", "Government", "Pune", "Maharashtra", 1948, "Premier Defence Med", 4.8f, "MBBS, MD/MS, B.Sc Nursing", "NEET UG, MCC AFMC", 0.1, 13.0, 21.0, 98, "https://afmc.nic.in"),
        makeCollege("JIPMER Puducherry", "JIPMER", "Medical", "Government", "Puducherry", "Puducherry", 1823, "Top 5 Medical (Ref)", 4.8f, "MBBS, B.Sc Allied Health, MD/MS, DM", "NEET UG, INI-CET", 0.15, 12.6, 20.5, 95, "https://jipmer.edu.in"),
        makeCollege("Maulana Azad Medical College", "MAMC Delhi", "Medical", "Government", "New Delhi", "Delhi", 1958, "Top Delhi GMC", 4.7f, "MBBS, BDS, MD/MS", "NEET UG, NEET PG", 0.08, 12.0, 19.0, 93, "https://www.mamc.ac.in"),
        makeCollege("King George's Medical University", "KGMU Lucknow", "Medical", "Government", "Lucknow", "Uttar Pradesh", 1911, "Top UP Medical Univ", 4.6f, "MBBS, BDS, B.Sc Nursing, MD/MS", "NEET UG, NEET PG", 0.55, 10.6, 17.0, 90, "https://www.kgmu.org"),

        // === Management / IIMs (8) ===
        makeCollege("Indian Institute of Management Ahmedabad", "IIM Ahmedabad", "Management", "Government", "Ahmedabad", "Gujarat", 1961, "#1 Management (Ref)", 4.9f, "PGP (MBA), PGP-FABM, PGPX, Ph.D", "CAT, GMAT", 12.5, 34.4, 115.0, 100, "https://www.iima.ac.in"),
        makeCollege("Indian Institute of Management Bangalore", "IIM Bangalore", "Management", "Government", "Bengaluru", "Karnataka", 1973, "Top 2 Management (Ref)", 4.9f, "PGP (MBA), PGPBA, EPGP, Ph.D", "CAT, GMAT", 12.3, 35.1, 110.0, 100, "https://www.iimb.ac.in"),
        makeCollege("Indian Institute of Management Calcutta", "IIM Calcutta", "Management", "Government", "Kolkata", "West Bengal", 1961, "Top 3 Finance IIM", 4.9f, "MBA, MBAEx, PGDBA, Ph.D", "CAT, GMAT", 12.8, 34.0, 105.0, 100, "https://www.iimcal.ac.in"),
        makeCollege("Indian Institute of Management Lucknow", "IIM Lucknow", "Management", "Government", "Lucknow", "Uttar Pradesh", 1984, "Top 5 IIM (Ref)", 4.8f, "PGP (MBA), PGP-ABM, PGP-SM", "CAT, GMAT", 10.4, 30.0, 75.0, 98, "https://www.iiml.ac.in"),
        makeCollege("Indian Institute of Management Kozhikode", "IIM Kozhikode", "Management", "Government", "Kozhikode", "Kerala", 1996, "Top 5 Management (Ref)", 4.8f, "PGP, PGP-Finance, PGP-LSM", "CAT, GMAT", 10.3, 28.0, 72.0, 97, "https://www.iimk.ac.in"),
        makeCollege("Indian Institute of Management Indore", "IIM Indore", "Management", "Government", "Indore", "Madhya Pradesh", 1996, "Top 8 IIM + IPM", 4.7f, "IPM (5-yr BBA+MBA), PGP, EPGP", "CAT, IPMAT", 10.5, 25.7, 70.0, 96, "https://www.iimidr.ac.in"),
        makeCollege("Faculty of Management Studies Delhi", "FMS Delhi", "Management", "Government", "New Delhi", "Delhi", 1954, "Best MBA ROI (Ref)", 4.8f, "MBA Full-Time, Executive MBA, Ph.D", "CAT", 1.15, 34.1, 102.0, 99, "https://fms.edu"),
        makeCollege("XLRI Xavier School of Management", "XLRI Jamshedpur", "Management", "Private", "Jamshedpur", "Jharkhand", 1949, "Top Private B-School", 4.8f, "PGDM (BM), PGDM (HRM), GMP", "XAT, GMAT", 14.3, 29.8, 75.0, 99, "https://www.xlri.ac.in"),

        // === Government Universities, Science & Law (9) ===
        makeCollege("Indian Institute of Science", "IISc Bengaluru", "Government", "Government", "Bengaluru", "Karnataka", 1909, "#1 University & Research", 5.0f, "B.S. Research, B.Tech MnC, M.Tech, M.Sc, Ph.D", "JEE Advanced, JEE Main, GATE, IAT", 0.35, 24.5, 86.0, 92, "https://iisc.ac.in"),
        makeCollege("University of Delhi (North Campus)", "DU Delhi", "Government", "Government", "New Delhi", "Delhi", 1922, "Top Central Univ", 4.7f, "B.Com (Hons), B.A. Eco (Hons), B.Sc, LLB, M.A.", "CUET UG, CUET PG", 0.18, 9.8, 36.0, 80, "https://www.du.ac.in"),
        makeCollege("Jawaharlal Nehru University", "JNU Delhi", "Government", "Government", "New Delhi", "Delhi", 1969, "Top 2 Univ (Ref)", 4.7f, "B.A. Languages, M.A. Eco/IR, MCA, B.Tech+MS", "CUET UG, CUET PG, JEE Main", 0.08, 8.6, 22.0, 76, "https://www.jnu.ac.in"),
        makeCollege("Banaras Hindu University", "BHU Varanasi", "Government", "Government", "Varanasi", "Uttar Pradesh", 1916, "Top Central Univ", 4.6f, "B.Sc, B.Com, B.A., MBBS, LLB, MBA", "CUET UG, NEET UG, CAT", 0.12, 9.2, 28.0, 78, "https://www.bhu.ac.in"),
        makeCollege("Delhi Technological University", "DTU Delhi", "Government", "Government", "New Delhi", "Delhi", 1941, "Top State Govt Engg", 4.5f, "B.Tech CSE, IT, Software, ECE, BBA, M.Tech", "JEE Main, GATE, CMAT", 2.36, 15.2, 85.3, 84, "https://www.dtu.ac.in", imageKey = "engineering"),
        makeCollege("Jadavpur University", "Jadavpur Univ", "Government", "Government", "Kolkata", "West Bengal", 1955, "Top ROI State Univ", 4.6f, "B.E. CSE, ECE, IT, B.Sc, B.A., M.E.", "WBJEE, GATE, CUET", 0.06, 11.4, 57.0, 86, "https://jadavpuruniversity.in"),
        makeCollege("Anna University (CEG Guindy)", "Anna University", "Government", "Government", "Chennai", "Tamil Nadu", 1794, "Top TN State Univ", 4.5f, "B.E. CSE, ECE, Mechanical, B.Tech IT, MBA", "TNEA, GATE, TANCET", 0.55, 8.5, 36.0, 82, "https://www.annauniv.edu"),
        makeCollege("National Law School of India University", "NLSIU Bengaluru", "Law", "Government", "Bengaluru", "Karnataka", 1986, "#1 Law Univ (Ref)", 4.9f, "B.A. LLB (Hons), 3-yr LLB, LLM, MPP", "CLAT UG, CLAT PG", 3.4, 17.5, 28.0, 95, "https://www.nls.ac.in"),
        makeCollege("National Law University Delhi", "NLU Delhi", "Law", "Government", "New Delhi", "Delhi", 2008, "Top 2 Law Univ (Ref)", 4.8f, "B.A. LLB (Hons), LLM, Ph.D", "AILET", 3.2, 16.2, 24.0, 92, "https://nludelhi.ac.in"),

        // === Private Universities (7) ===
        makeCollege("BITS Pilani (Pilani Campus)", "BITS Pilani", "Private", "Private", "Pilani", "Rajasthan", 1964, "Top Private Engg", 4.7f, "B.E. CSE, ECE, B.Pharm, M.Sc Eco + B.E. Dual", "BITSAT, GATE", 5.6, 19.7, 60.8, 88, "https://www.bits-pilani.ac.in", sponsored = true),
        makeCollege("Vellore Institute of Technology", "VIT Vellore", "Private", "Private", "Vellore", "Tamil Nadu", 1984, "Popular Private Univ", 4.4f, "B.Tech CSE, AI/ML, ECE, BBA, M.Tech", "VITEEE, GATE", 2.0, 9.9, 52.0, 83, "https://vit.ac.in"),
        makeCollege("Manipal Institute of Technology", "MIT Manipal", "Private", "Private", "Manipal", "Karnataka", 1957, "Popular Private Engg", 4.4f, "B.Tech CSE, AI & ML, ECE, Aeronautical", "MET, GATE", 4.8, 11.8, 51.0, 82, "https://manipal.edu/mit.html", sponsored = true),
        makeCollege("SRM Institute of Science and Technology", "SRM Chennai", "Private", "Private", "Chennai", "Tamil Nadu", 1985, "Major Private Univ", 4.2f, "B.Tech CSE, Data Science, MBBS, MBA", "SRMJEEE, NEET UG, CAT", 3.5, 7.6, 48.0, 79, "https://www.srmist.edu.in"),
        makeCollege("Thapar Institute of Engineering & Technology", "Thapar Patiala", "Private", "Private", "Patiala", "Punjab", 1956, "Top Punjab Private", 4.5f, "B.E. CSE, COE, ECE, Mechanical, MBA", "JEE Main, GATE", 4.9, 11.9, 55.0, 83, "https://www.thapar.edu"),
        makeCollege("Amity University Noida", "Amity Noida", "Private", "Private", "Noida", "Uttar Pradesh", 2005, "Multi-Stream Private", 4.1f, "B.Tech, BBA, BCA, B.A. LLB, MBA, Design", "Amity Test, CUET, JEE Main", 3.4, 6.2, 32.0, 75, "https://www.amity.edu"),
        makeCollege("Ashoka University", "Ashoka Univ", "Private", "Private", "Sonipat", "Haryana", 2014, "Top Liberal Arts", 4.6f, "B.A./B.Sc (Hons) Economics, CS, Psychology, History", "Ashoka AAT, SAT, CUET", 10.5, 11.2, 35.0, 84, "https://www.ashoka.edu.in"),
    )
}
