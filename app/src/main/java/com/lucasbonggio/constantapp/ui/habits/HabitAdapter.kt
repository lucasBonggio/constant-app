package com.lucasbonggio.constantapp.ui.habits

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.lucasbonggio.constantapp.R
import com.lucasbonggio.constantapp.domain.model.HabitDTO

class HabitAdapter(val habits: MutableList<HabitDTO>):
    RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    var onRecordClick: ((HabitDTO) -> Unit)? = null
    var onUpdateClick: ((HabitDTO) -> Unit)? = null
    var onDeleteClick: ((HabitDTO) -> Unit)? = null
    var onItemClick: ((HabitDTO) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view =  LayoutInflater.from(parent.context).inflate(R.layout.habit_item, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.bind(habit)
    }

    override fun getItemCount() = habits.size

    fun updateHabits(newHabits: List<HabitDTO>) {
        habits.clear()
        habits.addAll(newHabits)
        notifyDataSetChanged()
    }

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val btnCheck = itemView.findViewById<ImageButton>(R.id.btnCheck)
        private val btnSettings = itemView.findViewById<ImageButton>(R.id.btnSettings)
        private val btnTrash = itemView.findViewById<ImageButton>(R.id.btnTrash)
        private val tvName = itemView.findViewById<TextView>(R.id.tvName)

        fun bind(habit: HabitDTO) {
            tvName.text = habit.name

            itemView.setOnClickListener { onItemClick?.invoke(habit) }
            btnCheck.setOnClickListener { onRecordClick?.invoke(habit)}
            btnSettings.setOnClickListener {onUpdateClick?.invoke(habit)}
            btnTrash.setOnClickListener {
                showDeleteConfirmationDialog(itemView.context, habit){ confirmedHabit ->
                    onDeleteClick?.invoke(confirmedHabit)
                }
            }
        }



        private fun showDeleteConfirmationDialog(
            context: Context,
            habit: HabitDTO,
            onConfirm: (HabitDTO) -> Unit
        ){
            AlertDialog.Builder(context)
                .setTitle("Eliminate habit")
                .setMessage("Are you sure you want to delete the habit '${habit.name}'? This action cannot be undone.")
                .setPositiveButton("Delete"){_, _ ->
                    onConfirm(habit)
                }
                .setNegativeButton("Cancel"){ dialog, _ ->
                    dialog.dismiss()
                }
                .create()
                .show()
        }
    }
}