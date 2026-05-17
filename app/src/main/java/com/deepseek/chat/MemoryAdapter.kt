package com.deepseek.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class MemoryAdapter(
    private var memories: List<Memory>,
    private val onEditClick: (Memory) -> Unit,
    private val onDeleteClick: (Memory) -> Unit
) : RecyclerView.Adapter<MemoryAdapter.MemoryViewHolder>() {

    inner class MemoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val keyTextView: TextView = itemView.findViewById(R.id.memoryKeyTextView)
        val valueTextView: TextView = itemView.findViewById(R.id.memoryValueTextView)
        val dateTextView: TextView = itemView.findViewById(R.id.memoryDateTextView)
        val editButton: ImageButton = itemView.findViewById(R.id.editMemoryButton)
        val deleteButton: ImageButton = itemView.findViewById(R.id.deleteMemoryButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_memory, parent, false)
        return MemoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: MemoryViewHolder, position: Int) {
        val memory = memories[position]
        holder.keyTextView.text = memory.key
        holder.valueTextView.text = memory.value
        
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        holder.dateTextView.text = dateFormat.format(memory.updatedAt)
        
        holder.editButton.setOnClickListener {
            onEditClick(memory)
        }
        holder.deleteButton.setOnClickListener {
            onDeleteClick(memory)
        }
    }

    override fun getItemCount(): Int = memories.size

    fun setMemories(memories: List<Memory>) {
        this.memories = memories
        notifyDataSetChanged()
    }
}
