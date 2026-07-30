package com.sunnah365.learn.ui

import com.sunnah365.learn.data.Phase

/** Fixed UI chrome text (buttons, labels, section headers) — separate from
 * the 23 days' actual content in assets/content/days.json. This copy rarely
 * changes, so it stays in code rather than the data file. */
object AppStrings {
    fun welcomeTitle(lang: String) = "Sunnah365"

    fun welcomeSubtitle(lang: String) = if (lang == "hi")
        "हर दिन नबी ﷺ के साथ पाँच शांत मिनट।"
    else
        "Five quiet minutes with the Prophet ﷺ, every day."

    fun beginGently(lang: String) = if (lang == "hi") "शुरू करें, धीरे से" else "Begin, gently"

    fun yourDays(lang: String) = if (lang == "hi") "आपके 23 दिन" else "Your 23 days"

    fun dayOfTotal(lang: String, day: Int, total: Int, phaseLabel: String) = if (lang == "hi")
        "$total में से दिन $day · $phaseLabel"
    else
        "Day $day of $total · $phaseLabel"

    fun continueLabel(lang: String) = if (lang == "hi") "जारी रखें" else "Continue"

    fun phaseLabel(lang: String, phase: Phase): String = when (phase) {
        Phase.SAFAR -> if (lang == "hi") "सफ़र · प्रेम की कहानियाँ" else "Safar · stories of love"
        Phase.AMAL -> if (lang == "hi") "अमल · छोटे कर्म" else "Amal · small living"
        Phase.TAALLUQ -> if (lang == "hi") "तअल्लुक़ · उनकी कोमलता" else "Ta'alluq · his tenderness"
    }

    fun dayShort(lang: String, day: Int) = if (lang == "hi") "दिन $day" else "Day $day"

    fun aMomentToReflect(lang: String, day: Int) = if (lang == "hi")
        "दिन $day · चिंतन का एक क्षण"
    else
        "Day $day · A moment to reflect"

    fun aSmallAmal(lang: String, day: Int) = if (lang == "hi") "दिन $day · एक छोटा अमल" else "Day $day · A small amal"

    fun noWrongAnswer(lang: String) = if (lang == "hi")
        "यहाँ कोई गलत उत्तर नहीं है..."
    else
        "There's no wrong answer here..."

    fun skipForNow(lang: String) = if (lang == "hi") "अभी के लिए छोड़ें" else "Skip for now"

    fun illTryThisToday(lang: String) = if (lang == "hi") "मैं आज यह करने की कोशिश करूँगा" else "I'll try this today"

    fun celebrationLine(lang: String) = if (lang == "hi") "यह प्रेम बस बढ़ता रहे।" else "May this love only grow."

    fun dayCompleteLabel(lang: String, day: Int) = if (lang == "hi") "दिन $day, पूर्ण।" else "Day $day, complete."

    fun returnHome(lang: String) = if (lang == "hi") "घर लौटें" else "Return home"

    fun back(lang: String) = if (lang == "hi") "‹ वापस" else "‹ Back"

    fun lockedTitle(lang: String, day: Int) = if (lang == "hi")
        "दिन $day अभी उगा नहीं है।"
    else
        "Day $day hasn't risen yet."

    fun lockedSubtitle(lang: String) = if (lang == "hi")
        "कुछ चीज़ें सूर्योदय की प्रतीक्षा के लायक होती हैं।"
    else
        "Some things are worth waiting for the sunrise."
}
