package com.example.giuaki4

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    private lateinit var adapter: NoteAdapter
    private var role = "user"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val rv = findViewById<RecyclerView>(R.id.rvNotes)
        val btnLogout = findViewById<ImageButton>(R.id.btnLogout)
        val btnManageUsers = findViewById<ImageButton>(R.id.btnManageUsers)

        rv.layoutManager = LinearLayoutManager(this)

        adapter = NoteAdapter(mutableListOf(), role, { id ->
            db.collection("notes").document(id).delete()
        }, { note ->
            val it = Intent(this, AddNoteActivity::class.java)
            it.putExtra("ID", note.id)
            it.putExtra("T", note.title)
            it.putExtra("D", note.decription) // Truyền decription
            it.putExtra("U", note.file)       // Truyền file (ảnh)
            startActivity(it)
        })
        rv.adapter = adapter

        val currentUid = auth.currentUser?.uid
        if (currentUid != null) {
            db.collection("users").document(currentUid).get().addOnSuccessListener { doc ->
                role = doc.getString("role") ?: "user"
                adapter.updateRole(role)

                if (role == "admin") {
                    btnManageUsers.visibility = View.VISIBLE
                    btnManageUsers.setOnClickListener {
                        startActivity(Intent(this, UserManagementActivity::class.java))
                    }
                }

                loadNotes(role, currentUid)
            }
        }

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddNoteActivity::class.java))
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadNotes(userRole: String, uid: String) {
        val dbColl = FirebaseFirestore.getInstance().collection("notes")
        val query = if (userRole == "admin") dbColl else dbColl.whereEqualTo("userId", uid)

        query.addSnapshotListener { sn, _ ->
            val list = sn?.map { doc ->
                Note(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    decription = doc.getString("decription") ?: "", // Lấy đúng key decription
                    file = doc.getString("file") ?: "",             // Lấy đúng key file
                    userId = doc.getString("userId") ?: ""
                )
            } ?: listOf()
            adapter.setData(list)
        }
    }
}