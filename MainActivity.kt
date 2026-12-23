package com.jarvis.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.TextView
import android.content.Context
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var heard: TextView
    private lateinit var reply: TextView
    private lateinit var tts: TextToSpeech
    private val requestSpeech = 1001
    private val requestPermissions = 1002

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        status = findViewById(R.id.status)
        heard = findViewById(R.id.heard)
        reply = findViewById(R.id.reply)
        tts = TextToSpeech(this, this)
        findViewById<Button>(R.id.listen).setOnClickListener { listen() }
        val permissions = arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
        val missing = permissions.filter { ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) requestPermissions(missing.toTypedArray(), requestPermissions)
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts.language = Locale.getDefault()
            say("JARVIS online. Awaiting your command.")
        }
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS is listening")
        }
        try { startActivityForResult(intent, requestSpeech) }
        catch (_: Exception) { respond("Speech recognition service is unavailable on this phone.") }
    }

    @Deprecated("Legacy activity result API for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestSpeech && resultCode == RESULT_OK) {
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            heard.text = text
            handleCommand(text)
        }
    }

    private fun handleCommand(raw: String) {
        val c = raw.lowercase(Locale.ROOT).trim()
        when {
            c.startsWith("search ") || c.startsWith("google ") || c.startsWith("search karo ") -> {
                val q = raw.substringAfter(" ", raw)
                val url = "https://www.google.com/search?q=" + Uri.encode(q)
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                respond("Opening Google search.")
            }
            c.startsWith("youtube ") || c.contains("youtube par") -> {
                val q = raw.substringAfter("youtube", "").replace("par", "").replace("search", "").trim()
                val url = "https://www.youtube.com/results?search_query=" + Uri.encode(q)
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                respond("Opening YouTube search.")
            }
            c.startsWith("open ") || c.startsWith("launch ") || c.startsWith(" kholo ") -> {
                val name = c.removePrefix("open ").removePrefix("launch ").removePrefix("khol do").trim()
                val pkg = when {
                    "youtube" in name -> "com.google.android.youtube"
                    "instagram" in name -> "com.instagram.android"
                    "whatsapp" in name -> "com.whatsapp"
                    "chrome" in name -> "com.android.chrome"
                    "camera" in name -> "com.oplus.camera"
                    else -> null
                }
                val launch = pkg?.let { packageManager.getLaunchIntentForPackage(it) }
                if (launch != null) { startActivity(launch); respond("Opening $name.") }
                else respond("I could not find that app. Try its exact supported name.")
            }
            c.startsWith("call ") || c.startsWith("phone ") -> {
                val target = raw.substringAfter(" ").trim()
                val i = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(target)))
                startActivity(i)
                respond("Opening the dialer. Please confirm the call.")
            }
            c.contains("camera") || c.contains("what is near") || c.contains("mere paas kya") -> {
                val i = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
                if (i.resolveActivity(packageManager) != null) startActivity(i)
                respond("Opening camera. Visual recognition module is not yet connected in this starter build.")
            }
            c.contains("swipe") || c.contains("swipe karo") -> {
                respond("Enable JARVIS Accessibility in Android Settings before gesture control can work. Gesture command integration is a next implementation step.")
            }
            c.contains("unlock") || c.contains("password") || c.contains("pin") -> {
                respond("For your security, Android handles lock-screen PIN entry. JARVIS will not store or type your PIN.")
            }
            else -> respond("I don't have a verified action for that command, so I did nothing.")
        }
    }

    private fun respond(message: String) {
        reply.text = message
        status.text = "COMMAND PROCESSED"
        say(message)
    }

    private fun say(message: String) {
        if (::tts.isInitialized) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}
