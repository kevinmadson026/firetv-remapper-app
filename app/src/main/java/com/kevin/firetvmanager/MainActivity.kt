package com.kevin.firetvmanager

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.google.android.material.tabs.TabLayoutMediator
import com.kevin.firetvmanager.databinding.ActivityMainBinding
import com.kevin.firetvmanager.ui.PagerAdapter

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: Prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)

        applySavedTheme()
        applySavedLocale()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.viewPager.adapter = PagerAdapter(this)
        binding.viewPager.offscreenPageLimit = 4
        binding.viewPager.isUserInputEnabled = false

        val titles = listOf(
            getString(R.string.tab_connection),
            getString(R.string.tab_packages),
            getString(R.string.tab_editor),
            getString(R.string.tab_control)
        )
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = titles[position]
        }.attach()

        setupThemeToggle()
        setupLanguageSpinner()
    }

    private fun applySavedTheme() {
        val targetMode = if (prefs.isDarkMode) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
            AppCompatDelegate.setDefaultNightMode(targetMode)
        }
    }

    private fun setupThemeToggle() {
        updateThemeIcon()
        binding.btnThemeToggle.setOnClickListener {
            prefs.isDarkMode = !prefs.isDarkMode
            val targetMode = if (prefs.isDarkMode) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            AppCompatDelegate.setDefaultNightMode(targetMode)
            updateThemeIcon()
        }
    }

    private fun updateThemeIcon() {
        if (prefs.isDarkMode) {
            binding.btnThemeToggle.setImageResource(R.drawable.ic_sun)
        } else {
            binding.btnThemeToggle.setImageResource(R.drawable.ic_moon)
        }
    }

    private fun applySavedLocale() {
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        val currentTag = if (!currentLocales.isEmpty) currentLocales.toLanguageTags() else ""
        val savedLang = prefs.language
        if (currentTag.isEmpty() || !currentTag.startsWith(savedLang.take(2), ignoreCase = true)) {
            val localeList = LocaleListCompat.forLanguageTags(savedLang)
            AppCompatDelegate.setApplicationLocales(localeList)
        }
    }

    private fun setupLanguageSpinner() {
        val languages = listOf("PT-BR 🇧🇷", "EN-US 🇺🇸")
        val langTags = listOf("pt-BR", "en-US")

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerLanguage.adapter = adapter

        val currentSaved = prefs.language
        val initialIndex = if (currentSaved.startsWith("en", ignoreCase = true)) 1 else 0
        binding.spinnerLanguage.setSelection(initialIndex, false)

        binding.spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedTag = langTags[position]
                if (!prefs.language.equals(selectedTag, ignoreCase = true)) {
                    prefs.language = selectedTag
                    val localeList = LocaleListCompat.forLanguageTags(selectedTag)
                    AppCompatDelegate.setApplicationLocales(localeList)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
}
