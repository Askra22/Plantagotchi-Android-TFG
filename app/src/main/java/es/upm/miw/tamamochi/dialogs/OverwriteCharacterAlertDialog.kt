package es.upm.miw.tamamochi.dialogs

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDialog
import androidx.appcompat.app.AppCompatDialogFragment
import es.upm.miw.tamamochi.MainActivity
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.activities.CharacterCreationActivity

class OverwriteCharacterAlertDialog : AppCompatDialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): AppCompatDialog {
        val main: MainActivity? = checkNotNull(getActivity() as MainActivity?)

        val builder = AlertDialog.Builder(main!!)
        builder
            .setTitle(R.string.txtOverwriteCharacterAlertDialogTitle)
            .setMessage(R.string.txtOverwriteCharacterAlertDialogQuestion)
            .setPositiveButton(
                getString(R.string.txtOverwriteCharacterAlertDialogAffirmative),
                object : DialogInterface.OnClickListener {
                    override fun onClick(dialog: DialogInterface?, which: Int) {
                        val intent = Intent(main, CharacterCreationActivity::class.java)
                        startActivity(intent)
                    }
                }
            )
            .setNegativeButton(
                getString(R.string.txtOverwriteCharacterAlertDialogNegative),
                object : DialogInterface.OnClickListener {
                    override fun onClick(dialog: DialogInterface, which: Int) {
                        dialog.cancel()
                    }
                }
            )

        return builder.create()
    }
}
