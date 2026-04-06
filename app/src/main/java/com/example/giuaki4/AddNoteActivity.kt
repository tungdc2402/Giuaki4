package com.example.giuaki4

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream

class AddNoteActivity : AppCompatActivity() {
    private var imageBase64: String = ""
    private var noteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_note)

        val edT = findViewById<EditText>(R.id.edTitle)
        val edD = findViewById<EditText>(R.id.edDesc)
        val ivP = findViewById<ImageView>(R.id.ivPre)
        val btnRemove = findViewById<Button>(R.id.btnRemoveImage)
        val btnSave = findViewById<Button>(R.id.btnSave)

        // CHẾ ĐỘ SỬA: Nhận dữ liệu cũ
        noteId = intent.getStringExtra("ID")
        if (noteId != null) {
            findViewById<TextView>(R.id.tvHead).text = "Sửa Ghi Chú"
            edT.setText(intent.getStringExtra("T"))
            edD.setText(intent.getStringExtra("D")) // Nhận decription
            imageBase64 = intent.getStringExtra("U") ?: "" // Nhận file (ảnh)

            if (imageBase64.isNotEmpty()) {
                ivP.visibility = View.VISIBLE
                btnRemove.visibility = View.VISIBLE
                val bytes = Base64.decode(imageBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ivP.setImageBitmap(bitmap)
            }
        }

        // CHỌN ẢNH MỚI
        val pick = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                ivP.visibility = View.VISIBLE
                btnRemove.visibility = View.VISIBLE
                ivP.setImageURI(uri)
                imageBase64 = uriToBase64(uri)
            }
        }
        findViewById<Button>(R.id.btnPick).setOnClickListener { pick.launch("image/*") }

        // GỠ ẢNH
        btnRemove.setOnClickListener {
            imageBase64 = ""
            ivP.setImageDrawable(null)
            ivP.visibility = View.GONE
            btnRemove.visibility = View.GONE
        }

        // LƯU DỮ LIỆU (KHỚP TÊN TRƯỜNG ĐỀ BÀI)
        btnSave.setOnClickListener {
            val t = edT.text.toString().trim()
            val d = edD.text.toString().trim()
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

            if (t.isEmpty()) return@setOnClickListener

            val data = hashMapOf(
                "title" to t,
                "decription" to d, // Key decription
                "file" to imageBase64, // Key file
                "userId" to uid
            )

            val db = FirebaseFirestore.getInstance().collection("notes")
            val task = if (noteId == null) db.add(data) else db.document(noteId!!).set(data)
            task.addOnSuccessListener { finish() }
        }
    }

    private fun uriToBase64(uri: Uri): String {
        val inputStream = contentResolver.openInputStream(uri)
        val original = BitmapFactory.decodeStream(inputStream)
        val width = 400
        val height = (width * original.height / original.width)
        val scaled = Bitmap.createScaledBitmap(original, width, height, false)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 40, out)
        return Base64.encodeToString(out.toByteArray(), Base64.DEFAULT)
    }
}