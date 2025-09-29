package com.reparafacil.reparafacil

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class ForumActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ArrayAdapter<String>
    private val posts = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forum)

        db = FirebaseFirestore.getInstance()

        val listView: ListView = findViewById(R.id.listPosts)
        val editPost: EditText = findViewById(R.id.editPost)
        val btnPost: Button = findViewById(R.id.btnPost)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, posts)
        listView.adapter = adapter

        loadPosts()

        btnPost.setOnClickListener {
            val text = editPost.text.toString()
            if (text.isNotEmpty()) {
                addPost(text)
                editPost.text.clear()
            }
        }
    }

    private fun loadPosts() {
        db.collection("posts").get().addOnSuccessListener { documents ->
            posts.clear()
            for (document in documents) {
                posts.add(document.getString("content") ?: "")
            }
            adapter.notifyDataSetChanged()
        }.addOnFailureListener {
            Toast.makeText(this, "Error loading posts", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addPost(content: String) {
        val post = hashMapOf("content" to content, "timestamp" to System.currentTimeMillis())
        db.collection("posts").add(post).addOnSuccessListener {
            loadPosts()
        }.addOnFailureListener {
            Toast.makeText(this, "Error posting", Toast.LENGTH_SHORT).show()
        }
    }
}
