package com.muellmeister.muellmeister

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.muellmeister.muellmeister.databinding.SettingsFragmentBinding
import com.muellmeister.muellmeister.ui.home.HomeFragment
import java.util.*

class SettingsFragment : Fragment() {

    private var _binding: SettingsFragmentBinding? = null
    private val binding get() = _binding!!

    private lateinit var languageSpinner: Spinner
    private var selectedLanguageIndex: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SettingsFragmentBinding.inflate(inflater, container, false)
        val view = binding.root

        // Sprachspinner initialisieren
        languageSpinner = binding.languageSpinner
        val languages = resources.getStringArray(R.array.languages)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        languageSpinner.adapter = adapter

        // Vorherige Auswahl aus den SharedPreferences wiederherstellen
        val sharedPref = requireActivity().getSharedPreferences("MyAppPreferences", Context.MODE_PRIVATE)
        selectedLanguageIndex = sharedPref.getInt("selectedLanguageIndex", 0)
        languageSpinner.setSelection(selectedLanguageIndex)

        languageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                // Merke dir die ausgewählte Position, ändere aber die Sprache noch nicht
                selectedLanguageIndex = position
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        val saveButton: Button = binding.saveButton
        saveButton.setOnClickListener {
            // Wenn der "Save" Button gedrückt wird, wird die ausgewählte Sprache gespeichert
            val selectedLanguage = languages[selectedLanguageIndex]
            saveLanguage(selectedLanguage, selectedLanguageIndex)
            // Hier die Sprache setzen und die Aktivität neustarten, um die Änderungen anzuwenden
            LanguageHelper.setLocale(requireContext(), getLanguageCode(selectedLanguage))
            Log.d("Sprache", getLanguageCode(selectedLanguage))
            openHomeFragment() //requireActivity().recreate()
            Toast.makeText(requireContext(), "Language saved and applied!", Toast.LENGTH_SHORT).show()
            (activity as MainActivity).openHomeFragment()
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun saveLanguage(language: String, position: Int) {
        val sharedPref = requireActivity().getSharedPreferences("MyAppPreferences", Context.MODE_PRIVATE)
        sharedPref.edit().putInt("selectedLanguageIndex", position).apply()
    }

    private fun getLanguageCode(language: String): String {
        return when (language) {
            "English" -> "en"
            "German" -> "de"
            // Hier weitere Sprachen hinzufügen...
            else -> "de" // Standard-Sprache, falls nicht gefunden
        }
    }


    private fun openHomeFragment() {
        // Entferne das SettingsFragment aus dem Backstack, falls vorhanden
        parentFragmentManager.popBackStack()

        // Navigiere zur Home-Seite (HomeFragment) über den FragmentManager der Aktivität
        (activity as MainActivity).openHomeFragment()
    }
}
