package com.myself.fare

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val prefs = getSharedPreferences("fare_prefs", Context.MODE_PRIVATE)
        Geo.city = prefs.getString("city", "Санкт-Петербург") ?: "Санкт-Петербург"

        val l = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 80, 40, 40)
        }
        val city = EditText(this).apply {
            setText(Geo.city)
            hint = "Город"
        }
        val save = Button(this).apply {
            text = "Сохранить город"
            setOnClickListener {
                val value = city.text.toString().trim()
                Geo.city = value
                prefs.edit().putString("city", value).apply()
                Toast.makeText(this@MainActivity, "Сохранено: $value", Toast.LENGTH_SHORT).show()
            }
        }
        val acc = Button(this).apply {
            text = "Включить сервис (Спец. возможности)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        l.addView(city)
        l.addView(save)
        l.addView(acc)
        setContentView(l)
    }
}
