package com.buildleansaas.linkwashmobile

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

// Share target with no UI: receives text, cleans the first link, copies it, closes.
class ShareReceiverActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.action == Intent.ACTION_SEND) {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (text != null && LinkWash.isSingleUrl(text)) {
                val cleaned = LinkWash.cleanUrl(text.trim())
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("link", cleaned))
                Toast.makeText(this, "Clean link copied", Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }
}
