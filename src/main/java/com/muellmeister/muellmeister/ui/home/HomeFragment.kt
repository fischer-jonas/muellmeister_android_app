package com.muellmeister.muellmeister.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.muellmeister.muellmeister.R
import com.muellmeister.muellmeister.SettingsFragment
import com.muellmeister.muellmeister.databinding.FragmentHomeBinding
import com.muellmeister.muellmeister.MainActivity
import android.util.Log




class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private lateinit var text_home: TextView
    private lateinit var saveButton: Button

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root
        val viewHome = inflater.inflate(R.layout.fragment_home, container, false)
        val viewSettings = inflater.inflate(R.layout.settings_fragment, container, false)

        text_home = viewHome.findViewById(R.id.text_home)

        var saveButton: Button = viewSettings.findViewById(R.id.saveButton)
        saveButton.setOnClickListener {
            // Hier wird das TextView sichtbar gemacht
          //  text_home.visibility = View.VISIBLE
            (requireActivity() as MainActivity).openSettingsFragment()
        }
        text_home.visibility = View.INVISIBLE
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                // Das HomeFragment informieren, dass Einstellungen geöffnet werden
                hideText()

                // SettingsFragment öffnen
                parentFragmentManager.beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(R.id.fragment_container, SettingsFragment())
                    .addToBackStack(null)
                    .commit()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    fun hideText() {
        text_home.visibility = View.INVISIBLE
        Log.d("Hide", "Value is: $text_home.visibility")
    }
}
