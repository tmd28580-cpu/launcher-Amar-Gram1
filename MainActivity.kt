package com.borhan.village

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("spots", MODE_PRIVATE) }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(VillageView(this))
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {}

    fun say(t: String) = Toast.makeText(this, t, Toast.LENGTH_SHORT).show()

    fun open(key: String) {
        if (key == "home") return drawer()
        val saved = prefs.getString(key, null)?.let { packageManager.getLaunchIntentForPackage(it) }
        val intent = saved ?: when (key) {
            "phone" -> Intent(Intent.ACTION_DIAL)
            "post" -> category(Intent.CATEGORY_APP_MESSAGING)
            "boat" -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            "tree" -> category(Intent.CATEGORY_APP_GALLERY)
            else -> category(Intent.CATEGORY_APP_BROWSER)
        }
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            say("অ্যাপ পাওয়া যায়নি, চেপে ধরে বেছে নিন")
        }
    }

    private fun category(c: String) = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, c)

    fun assign(key: String) {
        if (key == "home") return drawer()
        drawer { pkg ->
            prefs.edit().putString(key, pkg).apply()
            say("সেট হয়ে গেছে")
        }
    }

    fun drawer(pick: ((String) -> Unit)? = null) {
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val all = packageManager.queryIntentActivities(main, 0)
            .map { it.loadLabel(packageManager).toString() to it.activityInfo }
            .sortedBy { it.first.lowercase() }
        var shown = all
        val names = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1)
        names.addAll(all.map { it.first })
        val search = EditText(this).apply { hint = "অ্যাপ খুঁজুন"; setSingleLine() }
        val list = ListView(this).apply { adapter = names }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(search)
            addView(list)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle(if (pick == null) "সব অ্যাপ" else "কোন অ্যাপ রাখবেন?")
            .setView(box).show()
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                shown = all.filter { it.first.contains(s.toString(), true) }
                names.clear()
                names.addAll(shown.map { it.first })
            }
        })
        list.setOnItemClickListener { _, _, i, _ ->
            val info = shown[i].second
            dialog.dismiss()
            if (pick != null) pick(info.packageName)
            else startActivity(Intent(main)
                .setComponent(ComponentName(info.packageName, info.name))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
