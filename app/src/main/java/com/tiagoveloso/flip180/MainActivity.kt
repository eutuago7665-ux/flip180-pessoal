package com.tiagoveloso.flip180

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvPermissionStatus: TextView
    private lateinit var btnToggleRotation: MaterialButton
    private lateinit var btnGrantOverlay: MaterialButton
    private lateinit var btnPrivacy: MaterialButton

    private val stateListener: (Boolean) -> Unit = {
        updateUi()
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        if (Settings.canDrawOverlays(this)) {
            OverlayRotationService.start(this)
        }
        updateUi()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rootContainer = findViewById<View>(R.id.rootContainer)
        ViewCompat.setOnApplyWindowInsetsListener(rootContainer) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvStatus = findViewById(R.id.tvStatus)
        tvPermissionStatus = findViewById(R.id.tvPermissionStatus)
        btnToggleRotation = findViewById(R.id.btnToggleRotation)
        btnGrantOverlay = findViewById(R.id.btnGrantOverlay)
        btnPrivacy = findViewById(R.id.btnPrivacy)

        btnToggleRotation.setOnClickListener {
            handleToggleClick()
        }

        btnGrantOverlay.setOnClickListener {
            showOverlayDisclosureDialog()
        }

        btnPrivacy.setOnClickListener {
            showPrivacyDialog()
        }
    }

    override fun onStart() {
        super.onStart()
        OverlayRotationService.addStateListener(stateListener)
    }

    override fun onResume() {
        super.onResume()
        updateUi()
    }

    override fun onStop() {
        OverlayRotationService.removeStateListener(stateListener)
        super.onStop()
    }

    private fun handleToggleClick() {
        if (OverlayRotationService.isRunning) {
            OverlayRotationService.stop(this)
            updateUi()
            return
        }

        if (!Settings.canDrawOverlays(this)) {
            showOverlayDisclosureDialog()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }

        OverlayRotationService.start(this)
        updateUi()
    }

    private fun showOverlayDisclosureDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_overlay_title)
            .setMessage(R.string.dialog_overlay_message)
            .setPositiveButton(R.string.dialog_overlay_positive) { _, _ ->
                openOverlayPermissionSettings()
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }

    private fun showPrivacyDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_privacy_title)
            .setMessage(R.string.dialog_privacy_message)
            .setPositiveButton(R.string.dialog_ok, null)
            .show()
    }

    private fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    private fun updateUi() {
        val hasOverlayPermission = Settings.canDrawOverlays(this)
        val isActive = OverlayRotationService.isRunning

        tvStatus.setText(if (isActive) R.string.status_active else R.string.status_inactive)
        tvStatus.setTextColor(
            ContextCompat.getColor(
                this,
                if (isActive) R.color.status_active else R.color.status_inactive
            )
        )
        tvPermissionStatus.setText(
            if (hasOverlayPermission) R.string.permission_granted else R.string.permission_missing
        )
        btnToggleRotation.setText(if (isActive) R.string.btn_disable_180 else R.string.btn_enable_180)
        btnGrantOverlay.visibility = if (hasOverlayPermission) View.GONE else View.VISIBLE
    }
}
