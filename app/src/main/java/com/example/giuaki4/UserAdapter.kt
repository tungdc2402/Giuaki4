package com.example.giuaki4

import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView

// Lớp dữ liệu cho User
data class AppUser(val uid: String = "", val email: String = "", val role: String = "")

class UserAdapter(
    private var userList: List<AppUser>,
    private val onDelete: (String) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserVH>() {

    class UserVH(v: View) : RecyclerView.ViewHolder(v) {
        val txtEmail: TextView = v.findViewById(R.id.txtUserEmail)
        val txtRole: TextView = v.findViewById(R.id.txtUserRole)
        val btnDel: Button = v.findViewById(R.id.btnDeleteUser)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserVH(v)
    }

    override fun onBindViewHolder(holder: UserVH, position: Int) {
        val user = userList[position]
        holder.txtEmail.text = user.email
        holder.txtRole.text = "Quyền: ${user.role}"

        // Bấm nút Xóa
        holder.btnDel.setOnClickListener {
            onDelete(user.uid)
        }
    }

    override fun getItemCount() = userList.size

    fun setData(newList: List<AppUser>) {
        this.userList = newList
        notifyDataSetChanged()
    }
}