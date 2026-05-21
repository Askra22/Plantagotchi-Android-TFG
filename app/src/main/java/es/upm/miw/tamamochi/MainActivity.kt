package es.upm.miw.tamamochi

import android.app.ActivityManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.AuthUI.IdpConfig.EmailBuilder
import com.firebase.ui.auth.AuthUI.IdpConfig.GoogleBuilder
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import es.upm.miw.tamamochi.domain.services.ExternalWeatherService
import es.upm.miw.tamamochi.domain.services.PrefsManager
import es.upm.miw.tamamochi.domain.services.ServiceRestarter
import es.upm.miw.tamamochi.domain.services.TamamochiNotificationManager
import es.upm.miw.tamamochi.domain.services.TamamochiPollingService
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private var mAuth: FirebaseAuth? = null

    // Vistas de UI
    private var loginContainer: View? = null // Contenedor global del login
    private var loginButton: Button? = null
    private var bottomNavigation: BottomNavigationView? = null
    private var navHostFragmentView: View? = null

    private var tamamochiViewModel: TamamochiViewModel? = null
    private var characterRepository: CharacterRepository? = null

    var signInLauncher: ActivityResultLauncher<Intent?>? = null
    var playerCharacter: Character? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = PrefsManager(this)
        val locale = Locale(prefs.appLanguage)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        instantiateLayoutItems()
        setupNavigation()

        mAuth = FirebaseAuth.getInstance()

        signInLauncher = registerForActivityResult(FirebaseAuthUIActivityResultContract()) { result ->
            if (result != null) {
                onSignInResult(result)
            }
        }
        Character.setTimeMultiplier(prefs.timeMultiplier)
        tamamochiViewModel = TamamochiViewModel.getInstance()
        characterRepository = CharacterRepository.getInstance()
    }

    private fun instantiateLayoutItems() {
        loginContainer = findViewById(R.id.loginContainer) // Referencia al contenedor completo
        loginButton = findViewById(R.id.loginButton)
        bottomNavigation = findViewById(R.id.bottom_navigation)
        navHostFragmentView = findViewById(R.id.nav_host_fragment)
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        bottomNavigation?.setupWithNavController(navController)
    }

    public override fun onStart() {
        super.onStart()
        val currentUser = mAuth!!.currentUser
        updateUI(currentUser)
        setButtonListeners()
        startServices()
    }

    private fun setButtonListeners() {
        loginButton?.setOnClickListener {
            val providers = listOf(
                EmailBuilder().build(),
                GoogleBuilder().build()
            )

            // AQUÍ INYECTAMOS TU TEMA PERSONALIZADO A FIREBASE UI
            val signInIntent = AuthUI.getInstance()
                .createSignInIntentBuilder()
                .setAvailableProviders(providers)
                .setTheme(R.style.Theme_PlantagotchiAuth)
                // .setLogo(R.drawable.tu_logo) // Descomenta esto si tienes un icono del TFG en tu carpeta res/drawable
                .build()

            signInLauncher!!.launch(signInIntent)
        }
    }

    fun startServices() {
        startService(Intent(this, ExternalWeatherService::class.java))
        if (!isMyServiceRunning(TamamochiPollingService::class.java)) {
            val pollingServiceIntent = Intent(this, TamamochiPollingService::class.java)
            startService(pollingServiceIntent)
        }
        if (!isMyServiceRunning(TamamochiNotificationManager::class.java)) {
            val notifServiceIntent = Intent(this, TamamochiNotificationManager::class.java)
            startService(notifServiceIntent)
        }
    }

    override fun onDestroy() {
        val broadcastIntent = Intent()
        broadcastIntent.action = "restartservice"
        broadcastIntent.setClass(this, ServiceRestarter::class.java)
        this.sendBroadcast(broadcastIntent)
        super.onDestroy()
    }

    private fun onSignInResult(result: FirebaseAuthUIAuthenticationResult) {
        if (result.resultCode == RESULT_OK) {
            val user = FirebaseAuth.getInstance().currentUser
            updateUI(user)
        }
    }

    private fun isMyServiceRunning(serviceClass: Class<*>): Boolean {
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                Log.i("Service status", "Running")
                return true
            }
        }
        Log.i("Service status", "Not running")
        return false
    }

    private fun updateUI(currentUser: FirebaseUser?) {
        if (currentUser != null) {
            tamamochiViewModel?.currentUser = currentUser

            loginContainer?.visibility = View.GONE

            navHostFragmentView?.visibility = View.VISIBLE
            bottomNavigation?.visibility = View.VISIBLE

            findViewById<View>(R.id.menuConstraintView)?.let { view ->
                Snackbar.make(
                    view,
                    "${getString(R.string.welcomeMessage)} ${currentUser.displayName}!",
                    Snackbar.LENGTH_SHORT
                ).show()
            }

            tamamochiViewModel?.character?.observe(this) { character ->
                playerCharacter = character
            }
        } else {
            // Mostramos el login y ocultamos la app principal
            loginContainer?.visibility = View.VISIBLE

            navHostFragmentView?.visibility = View.GONE
            bottomNavigation?.visibility = View.GONE
        }
    }

    companion object {
        const val TAG: String = "MiW"
    }
}