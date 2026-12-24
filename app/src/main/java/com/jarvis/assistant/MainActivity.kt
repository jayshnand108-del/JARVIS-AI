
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
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tvStatus: TextView
    private lateinit var tvResponse: TextView
    private lateinit var btnListen: Button
    private lateinit var tts: TextToSpeech

    private val speechRequestCode = 100
    private val permissionRequestCode = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        tvResponse = findViewById(R.id.tvResponse)
        btnListen = findViewById(R.id.btnListen)

        tts = TextToSpeech(this, this)

        btnListen.setOnClickListener {
            checkPermissionAndListen()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("en", "IN")
        }
    }

    private fun checkPermissionAndListen() {
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                permissionRequestCode
            )
        } else {
            startListening()
        }
    }

    private fun startListening() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault()
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak to JARVIS"
            )

            startActivityForResult(intent, speechRequestCode)
            tvStatus.text = "LISTENING..."
        } catch (e: Exception) {
            tvStatus.text = "VOICE SERVICE UNAVAILABLE"
            speak("Voice recognition is not available.")
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == speechRequestCode && resultCode == RESULT_OK) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val command = results?.firstOrNull()?.lowercase(Locale.getDefault())

            if (!command.isNullOrBlank()) {
                tvResponse.text = "You said:\n$command"
                handleCommand(command)
            }

            tvStatus.text = "SYSTEM ONLINE"
        }
    }

    private fun handleCommand(command: String) {
        when {
            command.contains("instagram") -> {
                openApp("com.instagram.android", "Instagram")
            }

            command.contains("whatsapp") -> {
                openApp("com.whatsapp", "WhatsApp")
            }

            command.contains("facebook") -> {
                openApp("com.facebook.katana", "Facebook")
            }

            command.contains("youtube") -> {
                openAppOrWebsite(
                    "com.google.android.youtube",
                    "https://www.youtube.com"
                )
            }

            command.contains("google") || command.contains("search") -> {
                val query = command
                    .replace("search", "")
                    .replace("google", "")
                    .replace("open", "")
                    .trim()

                if (query.isBlank()) {
                    speak("Opening Google")
                    openUrl("https://www.google.com")
                } else {
                    speak("Searching Google")
                    openUrl(
                        "https://www.google.com/search?q=${Uri.encode(query)}"
                    )
                }
            }

            command.contains("camera") -> {
                speak("Opening camera")
                openIntent(Intent("android.media.action.IMAGE_CAPTURE"))
            }

            command.contains("call") -> {
                val number = command.filter { it.isDigit() || it == '+' }

                if (number.isNotBlank()) {
                    speak("Opening phone dialer")
                    openIntent(
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
                    )
                } else {
                    speak("Please say the phone number.")
                }
            }

            command.contains("time") -> {
                val time = java.text.SimpleDateFormat(
                    "hh:mm a",
                    Locale.getDefault()
                ).format(java.util.Date())

                speak("The time is $time")
                tvResponse.text = "Current time: $time"
            }

            command.contains("hello") || command.contains("hi jarvis") -> {
                speak("Hello. How can I help you?")
            }

            command.contains("stop") || command.contains("exit") -> {
                speak("Okay. I am ready when you need me.")
                tvStatus.text = "SYSTEM ONLINE"
            }

            else -> {
                speak("I did not understand that command.")
            }
        }
    }

    private fun openApp(packageName: String, appName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent != null) {
            speak("Opening $appName")
            openIntent(launchIntent)
        } else {
            speak("$appName is not installed on this phone.")
        }
    }

    private fun openAppOrWebsite(packageName: String, url: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent != null) {
            openIntent(launchIntent)
        } else {
            openUrl(url)
        }
    }

    private fun openUrl(url: String) {
        openIntent(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    private fun openIntent(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open this action",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun speak(message: String) {
        tvResponse.text = message
        tts.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "JARVIS_RESPONSE"
        )
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
