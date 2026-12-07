package com.vrmanager.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import rikka.shizuku.Shizuku
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {
    private val bg = Color.rgb(18, 15, 14)
    private val panel = Color.rgb(43, 39, 36)
    private val panel2 = Color.rgb(55, 49, 44)
    private val accent = Color.rgb(255, 174, 126)
    private val text = Color.rgb(245, 241, 237)
    private val muted = Color.rgb(190, 181, 173)
    private val permissionRequestCode = 4101
    private val modulePickerRequestCode = 5101
    private lateinit var content: LinearLayout
    private var selectedTab = 0

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == permissionRequestCode) {
            toast(if (grantResult == PackageManager.PERMISSION_GRANTED) "Shizuku permission granted" else "Permission not granted")
            renderHome()
        }
    }
    private val binderReceivedListener = Shizuku.OnBinderReceivedListener { renderHome() }
    private val binderDeadListener = Shizuku.OnBinderDeadListener { renderHome() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListener(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        buildShell()
        renderHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun rounded(color: Int, radius: Int = 20): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(22), dp(22), dp(12))
        }
        header.addView(label("VR Manager", 27, text, true))
        header.addView(label("Rootless Android Control Center", 13, muted, false).apply {
            setPadding(0, dp(3), 0, 0)
        })
        root.addView(header)
        val scroll = ScrollView(this).apply { isFillViewport = true }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(18))
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = rounded(panel2, 28)
        }
        val tabs = listOf("⌂\nHome", "◉\nApps", "◆\nPlugins", "⚙\nSettings")
        tabs.forEachIndexed { index, title ->
            val b = TextView(this).apply {
                text = title
                gravity = Gravity.CENTER
                textSize = 12f
                setTextColor(if (index == selectedTab) bg else text)
                setPadding(dp(12), dp(9), dp(12), dp(9))
                if (index == selectedTab) background = rounded(accent, 24)
                setOnClickListener {
                    selectedTab = index
                    buildShell()
                    renderSelected()
                }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        val navWrap = LinearLayout(this).apply {
            setPadding(dp(20), dp(4), dp(20), dp(12))
            addView(nav)
        }
        root.addView(navWrap)
        setContentView(root)
    }

    private fun label(value: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(16), dp(18), dp(16))
        background = rounded(panel, 22)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
    }

    private fun addHeading(title: String, subtitle: String? = null) {
        content.addView(label(title, 21, text, true).apply { setPadding(dp(2), dp(8), 0, dp(12)) })
        if (subtitle != null) content.addView(label(subtitle, 13, muted, false).apply {
            setPadding(dp(2), 0, 0, dp(14))
        })
    }

    private fun addButton(parent: LinearLayout, title: String, action: () -> Unit) {
        val b = TextView(this).apply {
            text = title; textSize = 14f; gravity = Gravity.CENTER
            setTextColor(bg); setTypeface(null, Typeface.BOLD)
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = rounded(accent, 15)
            setOnClickListener { action() }
        }
        parent.addView(b, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) })
    }

    private fun addSecondary(parent: LinearLayout, title: String, action: () -> Unit) {
        val b = TextView(this).apply {
            text = title; textSize = 14f; gravity = Gravity.CENTER
            setTextColor(text); setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(panel2, 15)
            setOnClickListener { action() }
        }
        parent.addView(b, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    }

    private fun renderSelected() {
        when (selectedTab) {
            0 -> renderHome()
            1 -> renderApps()
            2 -> renderPlugins()
            else -> renderSettings()
        }
    }

    private fun renderHome() {
        content.removeAllViews()
        addHeading("Dashboard", "Your device and service overview")
        val running = try { Shizuku.pingBinder() } catch (_: Exception) { false }
        val granted = running && try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Exception) { false }
        val uid = if (running) try { Shizuku.getUid() } catch (_: Exception) { -1 } else -1
        val hero = card().apply { background = rounded(Color.rgb(116, 68, 37), 24) }
        hero.addView(label(if (running) "● RUNNING" else "● NOT CONNECTED", 23, text, true))
        hero.addView(label("Shizuku service  •  UID ${if (uid < 0) "—" else uid}", 14, text, false).apply { setPadding(0, dp(8), 0, dp(12)) })
        hero.addView(label(if (granted) "Permission: Allowed" else "Permission: ${if (running) "Needed" else "Waiting for Shizuku"}", 14, text, true))
        addButton(hero, "Request Shizuku Permission") { requestShizukuPermission() }
        addSecondary(hero, "Open Shizuku") { openShizuku() }
        content.addView(hero)
        val summary = card()
        summary.addView(label("DEVICE INFORMATION", 12, accent, true))
        summary.addView(label("${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}", 19, text, true).apply { setPadding(0, dp(8), 0, dp(5)) })
        summary.addView(label("Android ${android.os.Build.VERSION.RELEASE}  (API ${android.os.Build.VERSION.SDK_INT})", 14, muted, false))
        summary.addView(label("Kernel: ${System.getProperty("os.version") ?: "Unknown"}", 13, muted, false).apply { setPadding(0, dp(6), 0, 0) })
        content.addView(summary)
        val modules = card()
        val files = moduleFiles()
        modules.addView(label("PLUGIN LIBRARY", 12, accent, true))
        modules.addView(label("${files.size} imported ZIP module(s)", 19, text, true).apply { setPadding(0, dp(8), 0, dp(4)) })
        modules.addView(label("Imported archives are stored for review. They are not executed or granted privileged access.", 13, muted, false))
        addButton(modules, "Import Compatible Module (.zip)") { pickModuleFile() }
        addSecondary(modules, "View Plugins") { renderPlugins() }
        content.addView(modules)
        val info = card()
        info.addView(label("Important", 16, accent, true))
        info.addView(label("Shizuku provides ADB/Shell-level access, not true root. Root-only modules and system-level changes cannot be enabled by this app. Only use modules you trust.", 13, muted, false))
        content.addView(info)
    }

    private fun renderPlugins() {
        content.removeAllViews()
        addHeading("Plugin Manager", "Imported modules stored on this device")
        val import = card()
        import.addView(label("MODULE IMPORT", 12, accent, true))
        import.addView(label("Add a ZIP archive", 18, text, true).apply { setPadding(0, dp(7), 0, dp(3)) })
        import.addView(label("Archives are saved locally for inspection. Import does not install or run scripts.", 13, muted, false))
        addButton(import, "＋  Import ZIP Module") { pickModuleFile() }
        content.addView(import)
        val files = moduleFiles()
        if (files.isEmpty()) {
            val empty = card()
            empty.addView(label("No modules imported yet", 16, text, true))
            empty.addView(label("Your imported ZIP files will appear here.", 13, muted, false).apply { setPadding(0, dp(6), 0, 0) })
            content.addView(empty)
        } else {
            files.forEach { file ->
                val c = card()
                c.addView(label("◆  ${file.name}", 16, text, true))
                c.addView(label("${file.length() / 1024} KB  •  Stored locally", 12, muted, false).apply { setPadding(0, dp(5), 0, dp(4)) })
                addSecondary(c, "Delete archive") {
                    if (file.delete()) { toast("Module archive deleted"); renderPlugins() }
                    else toast("Could not delete archive")
                }
                content.addView(c)
            }
        }
    }

    private fun renderApps() {
        content.removeAllViews()
        addHeading("Privilege Manager", "App launch and Shizuku access overview")
        val running = try { Shizuku.pingBinder() } catch (_: Exception) { false }
        val granted = running && try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Exception) { false }
        val c = card()
        c.addView(label("Shizuku: ${if (!running) "Not connected" else if (granted) "Connected / Allowed" else "Permission needed"}", 17, text, true))
        c.addView(label("This screen shows the access state for VR Manager. It does not grant permissions to other apps.", 13, muted, false).apply { setPadding(0, dp(7), 0, dp(6)) })
        addButton(c, "Request / Refresh Permission") { requestShizukuPermission(); renderApps() }
        addSecondary(c, "Open Shizuku App") { openShizuku() }
        content.addView(c)
        val apps = card()
        apps.addView(label("INSTALLED APP ACCESS", 12, accent, true))
        apps.addView(label("Android controls app permissions individually. Use Android Settings or Shizuku to manage other apps; VR Manager will not silently change them.", 13, muted, false).apply { setPadding(0, dp(7), 0, 0) })
        addButton(apps, "Open Android App Settings") {
            startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_SETTINGS))
        }
        content.addView(apps)
    }

    private fun renderSettings() {
        content.removeAllViews()
        addHeading("Settings", "VR Manager preferences and environment")
        val env = card()
        env.addView(label("ENVIRONMENT", 12, accent, true))
        env.addView(label("Shizuku service", 17, text, true).apply { setPadding(0, dp(9), 0, dp(4)) })
        env.addView(label(if (try { Shizuku.pingBinder() } catch (_: Exception) { false }) "Service is available" else "Service is not running", 13, muted, false))
        addButton(env, "Refresh Status") { renderSettings(); toast("Status refreshed") }
        addSecondary(env, "Open Shizuku") { openShizuku() }
        content.addView(env)
        val about = card()
        about.addView(label("GENERAL", 12, accent, true))
        about.addView(label("VR Manager  •  Version 1.0", 17, text, true).apply { setPadding(0, dp(9), 0, dp(5)) })
        about.addView(label("Dark interface with warm orange accents. Module archives remain inside app-private storage.", 13, muted, false))
        content.addView(about)
        val device = card()
        device.addView(label("DEVICE DETAILS", 12, accent, true))
        device.addView(label("Manufacturer: ${android.os.Build.MANUFACTURER}\nModel: ${android.os.Build.MODEL}\nDevice: ${android.os.Build.DEVICE}\nAndroid: ${android.os.Build.VERSION.RELEASE}\nSDK: ${android.os.Build.VERSION.SDK_INT}\nABI: ${android.os.Build.SUPPORTED_ABIS.joinToString()}", 13, muted, false).apply { setPadding(0, dp(9), 0, 0) })
        content.addView(device)
    }

    private fun moduleFiles(): List<File> {
        val dir = File(filesDir, "imported_modules")
        return dir.listFiles()?.filter { it.isFile && it.name.endsWith(".zip", true) }?.sortedBy { it.name } ?: emptyList()
    }

    private fun pickModuleFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/zip"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream"))
        }
        try { startActivityForResult(intent, modulePickerRequestCode) }
        catch (_: Exception) { toast("No file picker is available.") }
    }

    @Deprecated("Deprecated by Android, retained for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == modulePickerRequestCode && resultCode == RESULT_OK) data?.data?.let { importModuleSafely(it) }
    }

    private fun importModuleSafely(uri: Uri) {
        try {
            val name = contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && index >= 0) cursor.getString(index) else null
            } ?: "module.zip"
            if (!name.lowercase().endsWith(".zip")) { toast("Please select a .zip archive."); return }
            val dir = File(filesDir, "imported_modules")
            if (!dir.exists() && !dir.mkdirs()) throw IllegalStateException("Could not create module storage.")
            val safe = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val target = File(dir, safe)
            val temp = File(dir, "$safe.tmp")
            var total = 0L
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(temp).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val n = input.read(buffer); if (n < 0) break
                        total += n
                        if (total > 20L * 1024 * 1024) throw IllegalArgumentException("File exceeds 20 MB limit.")
                        output.write(buffer, 0, n)
                    }
                }
            } ?: throw IllegalStateException("Unable to read selected file.")
            if (!temp.renameTo(target)) { temp.delete(); throw IllegalStateException("Could not save module.") }
            toast("Imported for review: ${target.name}")
            renderPlugins()
        } catch (e: Exception) { toast("Import failed: ${e.message ?: "unknown error"}") }
    }

    private fun requestShizukuPermission() {
        try {
            if (!Shizuku.pingBinder()) { toast("Start Shizuku using Wireless Debugging first."); return }
            if (Shizuku.isPreV11()) { toast("This Shizuku version is not supported."); return }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                toast("Permission is already granted.")
            } else Shizuku.requestPermission(permissionRequestCode)
        } catch (e: Exception) { toast("Shizuku error: ${e.message ?: "unknown error"}") }
    }

    private fun openShizuku() {
        val intent = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
        if (intent != null) startActivity(intent) else toast("Shizuku app is not installed.")
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    override fun onResume() { super.onResume(); if (::content.isInitialized) renderSelected() }
    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        super.onDestroy()
    }
}
