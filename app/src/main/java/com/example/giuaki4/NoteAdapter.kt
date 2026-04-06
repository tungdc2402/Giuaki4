package com.example.giuaki4

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView

class NoteAdapter(
    private var notes: MutableList<Note>,
    private var role: String,
    private val onDelete: (String) -> Unit,
    private val onEdit: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tvTitle)
        val desc: TextView = v.findViewById(R.id.tvDesc)
        val img: ImageView = v.findViewById(R.id.imgNote)
        val adminPanel: LinearLayout = v.findViewById(R.id.layoutAdmin)
        val btnDel: ImageButton = v.findViewById(R.id.btnDelete)
        val btnEdit: ImageButton = v.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val note = notes[position]
        holder.title.text = note.title
        holder.desc.text = note.decription // Sử dụng decription

        // Giải mã và hiển thị ảnh từ chuỗi 'file'
        if (note.file.isNotEmpty()) {
            holder.img.visibility = View.VISIBLE
            try {
                val bytes = Base64.decode(note.file, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                holder.img.setImageBitmap(bitmap)
            } catch (e: Exception) { holder.img.visibility = View.GONE }
        } else {
            holder.img.visibility = View.GONE
        }

        // Luôn hiện nút vì danh sách đã được lọc theo quyền ở MainActivity
        holder.adminPanel.visibility = View.VISIBLE

        holder.btnDel.setOnClickListener { onDelete(note.id) }
        holder.btnEdit.setOnClickListener { onEdit(note) }
    }

    override fun getItemCount() = notes.size

    fun setData(newList: List<Note>) {
        notes.clear()
        notes.addAll(newList)
        notifyDataSetChanged()
    }

    fun updateRole(newRole: String) {
        this.role = newRole
        notifyDataSetChanged()
    }
}