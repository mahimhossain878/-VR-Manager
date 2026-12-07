package com.vrmanager.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var detailText: TextView

    private val permissionRequestCode = 4101
    private val modulePickerRequestCode = 5101

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == permissionRequestCode) {
                refreshStatus()
                toast(if (grantResult == PackageManager.PERMISSION_GRANTED)
                    "Shizuku permission granted" else "Permission not granted")
            }
        }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        refreshStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(0xFFF4F6FA.toInt())
        }

        val title = TextView(this).apply {
            text = "VR MANAGER"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF172554.toInt())
        }

        val subtitle = TextView(this).apply {
            text = "Root-free Android control center"
            textSize = 14f
            setTextColor(0xFF64748B.toInt())
            setPadding(0, 6, 0, 24)
        }

        statusText = TextView(this).apply {
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF0F172A.toInt())
            setPadding(0, 18, 0, 8)
        }

        detailText = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFF475569.toInt())
            setPadding(0, 4, 0, 18)
        }

        val requestButton = makeButton("Request Shizuku permission") {
            requestShizukuPermission()
        }
        val openButton = makeButton("Open Shizuku app") {
            openShizuku()
        }
        val refreshButton = makeButton("Refresh status") {
            refreshStatus()
        }
        val importModuleButton = makeButton("Import compatible module (.zip)") {
            pickModuleFile()
        }

        val note = TextView(this).apply {
            text = "Important: Shizuku started through Wireless Debugging provides ADB/Shell-level access, not true root. Features requiring su/root cannot be granted by this app."
            textSize = 12f
            setTextColor(0xFF92400E.toInt())
            setPadding(14, 16, 14, 16)
            setBackgroundColor(0xFFFEF3C7.toInt())
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(statusText)
        root.addView(detailText)
        root.addView(requestButton)
        root.addView(openButton)
        root.addView(refreshButton)
        root.addView(importModuleButton)
        root.addView(note)

        setContentView(root)

        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListener(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)

        refreshStatus()
    }

    private fun makeButton(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
        }
    }


    private fun pickModuleFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/zip"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                "application/zip",
                "application/x-zip-compressed",
                "application/octet-stream"
            ))
        }
        try {
            startActivityForResult(intent, modulePickerRequestCode)
        } catch (_: Exception) {
            toast("No file picker is available on this device.")
        }
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != modulePickerRequestCode || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        importModuleSafely(uri)
    }

    private fun importModuleSafely(uri: Uri) {
        // Import only stores the archive. It does NOT execute scripts, install
        // privileged code, or grant root. A later module format needs validation.
        try {
            val displayName = contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) cursor.getString(nameIndex) else null
            } ?: "module.zip"

            if (!displayName.lowercase().endsWith(".zip")) {
                toast("Please select a .zip archive.")
                return
            }

            val dir = File(filesDir, "imported_modules")
            if (!dir.exists() && !dir.mkdirs()) {
                toast("Could not create module storage.")
                return
            }

            val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val destination = File(dir, safeName)
            val temp = File(dir, "$safeName.tmp")
            var total = 0L

            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(temp).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > 20L * 1024L * 1024L) {
                            throw IllegalArgumentException("File exceeds 20 MB limit.")
                        }
                        output.write(buffer, 0, count)
                    }
                }
            } ?: throw IllegalStateException("Unable to read selected file.")

            if (!temp.renameTo(destination)) {
                temp.delete()
                throw IllegalStateException("Could not save imported module.")
            }

            toast("Imported for review: ${destination.name}. Not installed or executed.")
        } catch (e: Exception) {
            toast("Import failed: ${e.message ?: "unknown error"}")
        }
    }

    private fun requestShizukuPermission() {
        try {
            if (!Shizuku.pingBinder()) {
                toast("Shizuku service is not running. Open Shizuku first.")
                return
            }

            if (Shizuku.isPreV11()) {
                toast("This Shizuku version is not supported.")
                return
            }

            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                toast("Permission is already granted.")
                refreshStatus()
            } else {
                Shizuku.requestPermission(permissionRequestCode)
            }
        } catch (e: Exception) {
            toast("Shizuku error: ${e.message ?: "unknown error"}")
        }
    }

    private fun refreshStatus() {
        val running = try { Shizuku.pingBinder() } catch (_: Exception) { false }

        if (!running) {
            statusText.text = "● Shizuku: Not connected"
            detailText.text = "Start Shizuku using Wireless Debugging, then return here."
            return
        }

        val granted = try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) {
            false
        }

        val uid = try { Shizuku.getUid() } catch (_: Exception) { -1 }

        statusText.text = if (granted) "● Shizuku: Connected / Allowed"
                          else "● Shizuku: Connected / Permission needed"

        detailText.text = buildString {
            append("Service UID: ")
            append(if (uid == 2000) "2000 (ADB/Shell)" else uid)
            append("\nAndroid: ")
            append(android.os.Build.VERSION.RELEASE)
            append(" (API ")
            append(android.os.Build.VERSION.SDK_INT)
            append(")\nDevice: ")
            append(android.os.Build.MANUFACTURER)
            append(" ")
            append(android.os.Build.MODEL)
            append("\nApp permission: ")
            append(if (granted) "Granted" else "Not granted")
        }
    }

    private fun openShizuku() {
        val intent = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
        if (intent != null) startActivity(intent)
        else toast("Shizuku app is not installed.")
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }
}
