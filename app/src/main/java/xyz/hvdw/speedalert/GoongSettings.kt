package xyz.hvdw.speedalert

import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

internal fun SettingsActivity.setupGoong() {
    val toggle = findViewById<Switch>(R.id.goongEnabled)
    val button = findViewById<Button>(R.id.goongKey)
    fun refresh() {
        val saved = GoongSecret.read(this) != null
        toggle.isEnabled = saved
        toggle.isChecked = saved && GoongSecret.enabled(this)
        button.setText(if (saved) R.string.goong_edit else R.string.goong_add)
    }
    refresh()
    toggle.setOnCheckedChangeListener { _, enabled -> GoongSecret.enable(this, enabled) }
    button.setOnClickListener {
        val input = EditText(this).apply {
            hint = "Goong API key"
            setSingleLine()
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            isSaveEnabled = false
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
        }
        fun change(action: () -> Unit) {
            try { action() } catch (_: Exception) {
                Toast.makeText(this, R.string.goong_failed, Toast.LENGTH_LONG).show()
            }
            refresh()
        }
        val builder = AlertDialog.Builder(this)
            .setTitle(button.text)
            .setMessage(R.string.goong_notice)
            .setView(input)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.goong_save, null)
        if (toggle.isEnabled) builder.setNeutralButton(R.string.goong_delete) { _, _ ->
            change { GoongSecret.delete(this) }
        }
        val dialog = builder.create()
        dialog.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val token = input.text.toString().trim()
            if (token.isBlank() || token.any { it.isWhitespace() }) {
                input.error = getString(R.string.goong_invalid)
            } else {
                change {
                    GoongSecret.save(this, token)
                    GoongSecret.enable(this, true)
                    dialog.dismiss()
                }
            }
        }
    }
}
