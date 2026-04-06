package com.example.giuaki4

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class UserManagementActivity : AppCompatActivity() {
    private lateinit var userAdapter: UserAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

        val rv = findViewById<RecyclerView>(R.id.rvUsers)
        rv.layoutManager = LinearLayoutManager(this)

        userAdapter = UserAdapter(mutableListOf()) { uid ->
            // XỬ LÝ XÓA USER (Yêu cầu Admin)
            showDeleteConfirmDialog(uid)
        }
        rv.adapter = userAdapter

        // Lấy danh sách từ Firestore
        db.collection("users").addSnapshotListener { sn, _ ->
            val list = sn?.map { doc ->
                AppUser(
                    uid = doc.id,
                    email = doc.getString("email") ?: "Không có email",
                    role = doc.getString("role") ?: "user"
                )
            } ?: listOf()
            userAdapter.setData(list)
        }
    }

    private fun showDeleteConfirmDialog(uid: String) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa tài khoản này khỏi hệ thống không?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("users").document(uid).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã xóa người dùng thành công", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}