package com.myself.fare

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val l = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 80, 40, 40)
        }
        val city = EditText(this).apply { setText(Geo.city); hint = "Город" }
        val save = Button(this).apply {
            text = "Сохранить город"
            setOnClickListener { Geo.city = city.text.toString() }
        }
        val acc = Button(this).apply {
            text = "Включить сервис (Спец. возможности)"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        l.addView(city); l.addView(save); l.addView(acc)
        setContentView(l)
    }
}
