package com.reparafacil.reparafacil

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class GuideActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guide)

        val listView: ListView = findViewById(R.id.listGuides)
        val guides = arrayOf(
            "Guía para reparar Windows: Actualizar drivers",
            "Guía para configurar WSL2 en Windows",
            "Guía para solucionar problemas en Linux",
            "Guía para optimizar Android"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, guides)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            // Show guide details, perhaps in a new activity or dialog
            // For now, log or toast
        }
    }
}
