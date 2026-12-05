package com.example.utils

import com.example.domain.AppLanguage

fun biText(language: AppLanguage, bn: String, en: String): String {
    return if (language == AppLanguage.BENGALI) bn else en
}

object AppStrings {
    fun home(lang: AppLanguage) = biText(lang, "হোম", "Home")
    fun courses(lang: AppLanguage) = biText(lang, "কোর্স", "Courses")
    fun search(lang: AppLanguage) = biText(lang, "সার্চ", "Search")
    fun bookmarks(lang: AppLanguage) = biText(lang, "বুকমার্ক", "Bookmarks")
    fun profile(lang: AppLanguage) = biText(lang, "প্রোফাইল", "Profile")

    fun welcomeTitle(lang: AppLanguage) = biText(
        lang,
        "স্বাগতম, মোবাইল রিপেয়ার একাডেমিতে",
        "Welcome to Mobile Repair Academy"
    )

    fun welcomeSubtitle(lang: AppLanguage) = biText(
        lang,
        "বেসিক ইলেকট্রনিক্স থেকে বোর্ড-লেভেল আইসি রিপেয়ার পর্যন্ত ধাপে ধাপে শিখুন।",
        "Learn step-by-step from basic electronics to board-level IC repair."
    )

    fun searchHint(lang: AppLanguage) = biText(
        lang,
        "Charging, Power IC, UFS, পেজ নম্বর খুঁজুন...",
        "Search Charging, Power IC, UFS, page #..."
    )

    fun safetyNoticeTitle(lang: AppLanguage) = biText(
        lang,
        "সতর্কতা ও নিরাপত্তা নির্দেশিকা",
        "Safety & Technical Notice"
    )

    fun safetyDisclaimer(lang: AppLanguage) = biText(
        lang,
        "হার্ডওয়্যার রিপেয়ার ঝুঁকিপূর্ণ: ব্যাটারি সংযোগ বিচ্ছিন্ন করে কাজ শুরু করুন। ডায়োড/ভোল্টেজ মান মডেলভেদে ভিন্ন হতে পারে—সর্বদা স্কিম্যাটিক যাচাই করুন এবং উচ্চ ঝুঁকির কাজে দক্ষ তত্ত্বাবধানে অনুশীলন করুন।",
        "Hardware repair carries real risk: always disconnect the battery first. Diode/voltage measurements vary by phone model—verify schematics and practice high-risk hot-air work under qualified supervision."
    )

    fun continueOffline(lang: AppLanguage) = biText(
        lang,
        "অফলাইনে শিখুন (লগইন ছাড়া)",
        "Continue Offline (No Sign-In)"
    )

    fun signInWithGoogle(lang: AppLanguage) = biText(
        lang,
        "Google দিয়ে সাইন-ইন করুন",
        "Sign in with Google"
    )
}
