package es.upm.miw.tamamochi

import android.app.ActivityManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.AuthUI.IdpConfig
import com.firebase.ui.auth.AuthUI.IdpConfig.EmailBuilder
import com.firebase.ui.auth.AuthUI.IdpConfig.GoogleBuilder
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import es.upm.miw.tamamochi.activities.CharacterCreationActivity
import es.upm.miw.tamamochi.activities.CharacterListActivity
import es.upm.miw.tamamochi.activities.GameMainActivity
import es.upm.miw.tamamochi.dialogs.OverwriteCharacterAlertDialog
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import es.upm.miw.tamamochi.domain.services.ExternalWeatherService
import es.upm.miw.tamamochi.domain.services.ServiceRestarter
import es.upm.miw.tamamochi.domain.services.TamamochiNotificationManager
import es.upm.miw.tamamochi.domain.services.TamamochiPollingService
import java.util.Arrays

class MainActivity : AppCompatActivity() {
    private var mAuth: FirebaseAuth? = null

    var playButton: Button? = null
    var loginButton: Button? = null
    var createButton: Button? = null
    var characterListButton: Button? = null

    private var tamamochiViewModel: TamamochiViewModel? = null
    private var characterRepository: CharacterRepository? = null

    var signInLauncher: ActivityResultLauncher<Intent?>? = null

    var playerCharacter: Character? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        instantiateLayoutItems()

        mAuth = FirebaseAuth.getInstance()

        // Magia de Kotlin: Reemplazamos el callback verboso por una función Lambda limpia
        signInLauncher = registerForActivityResult(FirebaseAuthUIActivityResultContract()) { result ->
            if (result != null) {
                onSignInResult(result)
            }
        }

        tamamochiViewModel = TamamochiViewModel.getInstance()
        characterRepository = CharacterRepository.getInstance()
    }

    private fun instantiateLayoutItems() {
        playButton = findViewById<Button>(R.id.playButton)
        loginButton = findViewById<Button>(R.id.loginButton)
        createButton = findViewById<Button>(R.id.createButton)
        characterListButton = findViewById<Button>(R.id.characterListButton)
    }

    public override fun onStart() {
        super.onStart()
        // Check if user is signed in (non-null) and update UI accordingly.
        val currentUser = mAuth!!.getCurrentUser()
        updateUI(currentUser)
        setButtonListeners()
        startServices()
    }

    private fun setButtonListeners() {
        loginButton!!.setOnClickListener {
            val providers = listOf(
                EmailBuilder().build(),
                GoogleBuilder().build()
            )
            val signInIntent = AuthUI.getInstance()
                .createSignInIntentBuilder()
                .setAvailableProviders(providers)
                .build()
            signInLauncher!!.launch(signInIntent)
        }

        playButton!!.setOnClickListener {
            val intent = if (playerCharacter == null) {
                Intent(applicationContext, CharacterCreationActivity::class.java)
            } else {
                tamamochiViewModel!!.setCharacter(playerCharacter!!)
                Intent(applicationContext, GameMainActivity::class.java)
            }
            startActivity(intent)
        }

        createButton!!.setOnClickListener {
            OverwriteCharacterAlertDialog().show(
                supportFragmentManager,
                "OVERWRITE_DIALOG"
            )
        }

        characterListButton!!.setOnClickListener {
            val intent = Intent(applicationContext, CharacterListActivity::class.java)
            startActivity(intent)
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
        broadcastIntent.setAction("restartservice")
        broadcastIntent.setClass(this, ServiceRestarter::class.java)
        this.sendBroadcast(broadcastIntent)
        super.onDestroy()
    }

    private fun onSignInResult(result: FirebaseAuthUIAuthenticationResult) {
        val response = result.getIdpResponse()
        if (result.getResultCode() == RESULT_OK) {
            // Successfully signed in
            val user = FirebaseAuth.getInstance().getCurrentUser()
            updateUI(user)
            // ...
        } else {
            // Sign in failed. If response is null the user canceled the
            // sign-in flow using the back button. Otherwise check
            // response.getError().getErrorCode() and handle the error.
            // ...
        }
    }

    private fun isMyServiceRunning(serviceClass: Class<*>): Boolean {
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.Companion.MAX_VALUE)) {
            if (serviceClass.getName() == service.service.getClassName()) {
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
            playButton?.visibility = View.VISIBLE
            createButton?.visibility = View.VISIBLE
            characterListButton?.visibility = View.VISIBLE
            loginButton?.visibility = View.INVISIBLE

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
            playButton?.visibility = View.INVISIBLE
            createButton?.visibility = View.INVISIBLE
            characterListButton?.visibility = View.INVISIBLE
            loginButton?.visibility = View.VISIBLE
        }
    }

    companion object {
        const val TAG: String = "MiW"
    }
}