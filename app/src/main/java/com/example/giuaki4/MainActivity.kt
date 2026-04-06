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

        // Ánh xạ View
        val rv = findViewById<RecyclerView>(R.id.rvNotes)
        val btnLogout = findViewById<ImageButton>(R.id.btnLogout)
        val btnManageUsers = findViewById<ImageButton>(R.id.btnManageUsers) // Nút quản lý User (ID mới)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)

        rv.layoutManager = LinearLayoutManager(this)

        // Khởi tạo Adapter với logic Xóa và Sửa
        adapter = NoteAdapter(mutableListOf(), role, { id ->
            // Xử lý Xóa Note
            db.collection("notes").document(id).delete()
                .addOnSuccessListener { Toast.makeText(this, "Đã xóa ghi chú", Toast.LENGTH_SHORT).show() }
        }, { note ->
            // Xử lý Sửa Note: Chuyển dữ liệu sang AddNoteActivity
            val it = Intent(this, AddNoteActivity::class.java)
            it.putExtra("ID", note.id)
            it.putExtra("T", note.title)
            it.putExtra("D", note.description)
            it.putExtra("U", note.fileUrl)
            startActivity(it)
        })
        rv.adapter = adapter

        // 1. KIỂM TRA QUYỀN (ROLE) VÀ LỌC DỮ LIỆU (YÊU CẦU 3)
        val currentUid = auth.currentUser?.uid
        if (currentUid != null) {
            db.collection("users").document(currentUid).get().addOnSuccessListener { doc ->
                role = doc.getString("role") ?: "user"
                adapter.updateRole(role)

                // LOGIC PHÂN HỆ ADMIN:
                if (role == "admin") {
                    // Nếu là Admin: Hiện nút Quản lý Người Dùng
                    btnManageUsers.visibility = View.VISIBLE
                    btnManageUsers.setOnClickListener {
                        startActivity(Intent(this, UserManagementActivity::class.java))
                    }
                    Toast.makeText(this, "Xin chào Admin!", Toast.LENGTH_SHORT).show()
                } else {
                    btnManageUsers.visibility = View.GONE
                }

                // Tải danh sách ghi chú dựa trên Role
                loadNotes(role, currentUid)
            }
        }

        // Nút thêm mới Note
        fabAdd.setOnClickListener {
            startActivity(Intent(this, AddNoteActivity::class.java))
        }

        // Nút Đăng xuất
        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadNotes(userRole: String, uid: String) {
        val dbColl = FirebaseFirestore.getInstance().collection("notes")

        // PHÂN QUYỀN TRUY XUẤT:
        // Admin: Thấy TOÀN BỘ ghi chú hệ thống
        // User: Chỉ thấy ghi chú do chính mình tạo (userId trùng với UID)
        val query = if (userRole == "admin") {
            dbColl
        } else {
            dbColl.whereEqualTo("userId", uid)
        }

        query.addSnapshotListener { sn, _ ->
            val list = sn?.map { doc ->
                Note(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    description = doc.getString("description") ?: "",
                    fileUrl = doc.getString("fileUrl") ?: "",
                    userId = doc.getString("userId") ?: ""
                )
            } ?: listOf()
            adapter.setData(list)
        }
    }
}