package com.example.projecttranslate

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.EditText
import kotlinx.android.synthetic.main.activity_main.*
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import java.util.*
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

class MainActivity : AppCompatActivity() {
    private lateinit var tts: TextToSpeech

    private fun translateText(text: String) {

        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.PERSIAN)
            .build()

        val translator = Translation.getClient(options)

        translator.downloadModelIfNeeded()
            .addOnSuccessListener {

                translator.translate(text)
                    .addOnSuccessListener { translatedText ->

                        result.setText(translatedText)

                    }
                    .addOnFailureListener {

                        result.setText("خطا در ترجمه")

                    }

            }
            .addOnFailureListener {

                result.setText("خطا در دانلود مدل")

            }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {

        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        if (requestCode == 100 &&
            resultCode == RESULT_OK) {

            val results =
                data?.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                )

            edittext.setText(results?.get(0))
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val edt = edittext
        val btnTranslate = translate
        val btnRecord = record
        val btnPlayRecord = playrecord
        val txtResult = result


        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.language = Locale("en", "US")

            }
        }

        btnPlayRecord.setOnClickListener {

            tts.speak(
                edt.text.toString(),
                TextToSpeech.QUEUE_FLUSH,
                null,
                null
            )

        }

        btnRecord.setOnClickListener {

            val intent =
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "en-US"
            )

            startActivityForResult(intent, 100)


        }
        btnTranslate.setOnClickListener {

            val text = edt.text.toString()

            if (text.length > 0) {
                result.setText("در حال ترجمه...")
                translateText(text)
            }
        }


    }


}