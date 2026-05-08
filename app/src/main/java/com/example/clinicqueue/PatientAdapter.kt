package com.example.clinicqueue

import android.graphics.Color
import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PatientAdapter(
    private val list: List<Patient>,
    private val onClick: (Patient) -> Unit,
    private val onLongClick: (Patient) -> Unit
) : RecyclerView.Adapter<PatientAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvId)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.patient_card, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val patient = list[position]

        holder.tvId.text = patient.id
        holder.tvName.text = patient.name
        holder.tvStatus.text = patient.status

        when (patient.status) {
            "waiting" -> holder.tvStatus.setTextColor(Color.parseColor("#1E88E5"))
            "serving" -> holder.tvStatus.setTextColor(Color.parseColor("#E53935"))
            "done" -> holder.tvStatus.setTextColor(Color.parseColor("#43A047"))
        }

        holder.itemView.setOnClickListener { onClick(patient) }
        holder.itemView.setOnLongClickListener {
            onLongClick(patient)
            true
        }
    }
}