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
        val auth = FirebaseAuth.getInstance()

        noteId = intent.getStringExtra("ID")
        if (noteId != null) {
            findViewById<TextView>(R.id.tvHead).text = "Sửa Ghi Chú"
            edT.setText(intent.getStringExtra("T"))
            edD.setText(intent.getStringExtra("D"))
            imageBase64 = intent.getStringExtra("U") ?: ""
        }

        val pick = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                ivP.visibility = View.VISIBLE
                ivP.setImageURI(uri)
                imageBase64 = uriToBase64(uri) // Nén ảnh thành văn bản
            }
        }

        findViewById<Button>(R.id.btnPick).setOnClickListener { pick.launch("image/*") }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val t = edT.text.toString().trim()
            val d = edD.text.toString().trim()
            val uid = auth.currentUser?.uid ?: ""

            if (t.isEmpty()) return@setOnClickListener

            val data = hashMapOf(
                "title" to t,
                "description" to d,
                "fileUrl" to imageBase64,
                "userId" to uid // Lưu UID để phân quyền
            )

            val db = FirebaseFirestore.getInstance().collection("notes")
            val task = if (noteId == null) db.add(data) else db.document(noteId!!).set(data)
            task.addOnSuccessListener { finish() }
        }
    }

    private fun uriToBase64(uri: Uri): String {
        val inputStream = contentResolver.openInputStream(uri)
        val original = BitmapFactory.decodeStream(inputStream)
        // Nén ảnh nhỏ lại để không bị lỗi Firestore (Dưới 1MB)
        val width = 400
        val height = (width * original.height / original.width)
        val scaled = Bitmap.createScaledBitmap(original, width, height, false)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 40, out)
        return Base64.encodeToString(out.toByteArray(), Base64.DEFAULT)
    }
}