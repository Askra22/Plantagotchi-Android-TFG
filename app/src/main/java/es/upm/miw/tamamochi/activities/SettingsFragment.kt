package es.upm.miw.tamamochi.activities

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.firebase.ui.auth.AuthUI
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial
import es.upm.miw.tamamochi.MainActivity
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.services.PrefsManager

class SettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.activity_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val viewModel = TamamochiViewModel.getInstance()
        val user = viewModel.currentUser

        view.findViewById<TextView>(R.id.tvUserEmail).text = user?.email ?: getString(R.string.txtUnknownUser)

        val prefs = PrefsManager(requireContext())

        val switchNotif = view.findViewById<SwitchMaterial>(R.id.switchNotifications)
        switchNotif.isChecked = prefs.notificationsEnabled
        switchNotif.setOnCheckedChangeListener { _, isChecked ->
            prefs.notificationsEnabled = isChecked
        }

        val sliderTime = view.findViewById<Slider>(R.id.sliderTimeMultiplier)
        sliderTime.value = prefs.timeMultiplier.toFloat()
        sliderTime.addOnChangeListener { _, value, _ ->
            val newMultiplier = value.toLong()
            prefs.timeMultiplier = newMultiplier
            Character.setTimeMultiplier(newMultiplier)
        }

        val spinnerLanguage = view.findViewById<Spinner>(R.id.spinnerLanguage)
        val languages = arrayOf(getString(R.string.txtLangSpanish), getString(R.string.txtLangEnglish))
        val langCodes = arrayOf("es", "en")

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLanguage.adapter = adapter

        val currentLangIndex = langCodes.indexOf(prefs.appLanguage).takeIf { it >= 0 } ?: 0
        spinnerLanguage.setSelection(currentLangIndex)

        var isFirstSelection = true
        spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (isFirstSelection) {
                    isFirstSelection = false
                    return
                }
                val selectedCode = langCodes[position]
                if (prefs.appLanguage != selectedCode) {
                    prefs.appLanguage = selectedCode
                    val intent = Intent(requireContext(), MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        view.findViewById<Button>(R.id.btnLogout).setOnClickListener {
            AuthUI.getInstance()
                .signOut(requireContext())
                .addOnCompleteListener {
                    val intent = Intent(requireContext(), MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
        }
    }
}