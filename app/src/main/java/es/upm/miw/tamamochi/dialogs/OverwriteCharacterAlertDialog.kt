package es.upm.miw.tamamochi.dialogs

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDialog
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.navigation.fragment.findNavController
import es.upm.miw.tamamochi.R

class OverwriteCharacterAlertDialog : AppCompatDialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): AppCompatDialog {
        val builder = AlertDialog.Builder(requireContext())
        builder
            .setTitle(R.string.txtOverwriteCharacterAlertDialogTitle)
            .setMessage(R.string.txtOverwriteCharacterAlertDialogQuestion)
            .setPositiveButton(getString(R.string.txtOverwriteCharacterAlertDialogAffirmative)) { _, _ ->
                findNavController().navigate(R.id.characterCreationFragment)
            }
            .setNegativeButton(getString(R.string.txtOverwriteCharacterAlertDialogNegative)) { dialog, _ ->
                dialog.cancel()
            }

        return builder.create()
    }
}