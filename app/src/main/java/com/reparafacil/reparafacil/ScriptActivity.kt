package com.reparafacil.reparafacil

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import java.io.File
import java.io.IOException

class ScriptActivity : AppCompatActivity() {

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_script)

        val listView: ListView = findViewById(R.id.listScripts)
        val scripts = arrayOf(
            "Script para instalar Python en Windows",
            "Script para configurar Docker en Linux",
            "Script para optimizar WSL2"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, scripts)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val url = when (position) {
                0 -> "https://example.com/python_install.bat"
                1 -> "https://example.com/docker_setup.sh"
                2 -> "https://example.com/wsl2_optimize.sh"
                else -> ""
            }
            downloadScript(url, scripts[position])
        }
    }

    private fun downloadScript(url: String, name: String) {
        val request = Request.Builder().url(url).build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@ScriptActivity, "Download failed", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.let { body ->
                    val file = File(getExternalFilesDir(null), "$name.sh")
                    file.writeBytes(body.bytes())
                    runOnUiThread {
                        Toast.makeText(this@ScriptActivity, "Downloaded to ${file.absolutePath}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }
}
