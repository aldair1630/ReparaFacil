package com.reparafacil.reparafacil

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.room.Room
import com.reparafacil.reparafacil.db.AppDatabase
import com.reparafacil.reparafacil.db.GuideEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OfflineActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: ArrayAdapter<String>
    private val guides = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_offline)

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "rep-fac-db"
        ).build()

        val listView: ListView = findViewById(R.id.listOfflineGuides)
        val btnSync: Button = findViewById(R.id.btnSync)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, guides)
        listView.adapter = adapter

        loadGuides()

        btnSync.setOnClickListener {
            syncGuides()
        }
    }

    private fun loadGuides() {
        CoroutineScope(Dispatchers.IO).launch {
            val guideEntities = db.guideDao().getAllGuides()
            guides.clear()
            guides.addAll(guideEntities.map { it.title })
            withContext(Dispatchers.Main) {
                adapter.notifyDataSetChanged()
            }
        }
    }

    private fun syncGuides() {
        val sampleGuides = listOf(
            GuideEntity("1", "Guía Windows Drivers", "Paso 1: Abrir Device Manager..."),
            GuideEntity("2", "Guía Linux Docker", "Paso 1: Instalar Docker...")
        )
        CoroutineScope(Dispatchers.IO).launch {
            db.guideDao().insertGuides(sampleGuides)
            loadGuides()
        }
    }
}
