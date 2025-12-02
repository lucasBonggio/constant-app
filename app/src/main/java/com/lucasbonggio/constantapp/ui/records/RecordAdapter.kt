package com.lucasbonggio.constantapp.ui.records

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.lucasbonggio.constantapp.R
import com.lucasbonggio.constantapp.domain.model.RecordDTO

class RecordAdapter(private val records: MutableList<RecordDTO>) :
    RecyclerView.Adapter<RecordAdapter.RecordViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecordViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.record_item, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: RecordViewHolder,
        position: Int
    ) {
        holder.bind(records[position])
    }

    override fun getItemCount() = records.size

    fun updateRecords(newRecords : List<RecordDTO>){
        records.addAll(newRecords)
        notifyDataSetChanged()
    }

    inner class RecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        private val tvHabitName = itemView.findViewById<TextView>(R.id.tvHabitName)
        private val tvDateRecord = itemView.findViewById<TextView>(R.id.tvDateRecord)
        private val ivCheck = itemView.findViewById<ImageView>(R.id.ivCheck)
        private val tvHourRecord = itemView.findViewById<TextView>(R.id.tvHourRecord)

        fun bind(record: RecordDTO) {
            tvHabitName.text = record.habitName
            tvDateRecord.text = record.date
            tvHourRecord.text = record.createdAt
        }
    }

}