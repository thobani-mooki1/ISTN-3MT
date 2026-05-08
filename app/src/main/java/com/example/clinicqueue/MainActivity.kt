package com.example.clinicqueue

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.Timestamp

data class Patient(
    val id: String,
    val name: String,
    val queueNumber: Long,
    val status: String
)

class MainActivity : AppCompatActivity() {

    lateinit var patientName: EditText
    lateinit var addBtn: Button
    lateinit var btnNext: Button
    lateinit var recyclerView: RecyclerView

    lateinit var tvNowServing: TextView
    lateinit var tvNowName: TextView

    val db = FirebaseFirestore.getInstance()
    val patientList = ArrayList<Patient>()

    lateinit var adapter: PatientAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        patientName = findViewById(R.id.patientName)
        addBtn = findViewById(R.id.addPatientBtn)
        btnNext = findViewById(R.id.btnNext)
        recyclerView = findViewById(R.id.recyclerView)

        tvNowServing = findViewById(R.id.tvNowServing)
        tvNowName = findViewById(R.id.tvNowName)

        recyclerView.layoutManager = LinearLayoutManager(this)

        loadPatients()

        addBtn.setOnClickListener {
            val name = patientName.text.toString()

            if (name.isEmpty()) {
                Toast.makeText(this, "Enter patient name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            createPatient(name)
        }

        btnNext.setOnClickListener {
            serveNextPatient()
        }
    }

    private fun createPatient(name: String) {

        db.collection("ClinicQueue")
            .get()
            .addOnSuccessListener { snapshot ->

                val queueNumber = snapshot.size() + 1
                val patientId = "P" + String.format("%03d", queueNumber)

                val patient = hashMapOf(
                    "patientName" to name,
                    "queueNumber" to queueNumber,
                    "patientId" to patientId,
                    "status" to "waiting",
                    "timestamp" to Timestamp.now()
                )

                db.collection("ClinicQueue")
                    .document(patientId)
                    .set(patient)

                patientName.text.clear()
            }
    }

    private fun loadPatients() {

        db.collection("ClinicQueue")
            .orderBy("queueNumber", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->

                if (snapshot == null) return@addSnapshotListener

                patientList.clear()

                var currentServing: Patient? = null

                for (doc in snapshot.documents) {

                    val name = doc.getString("patientName") ?: ""
                    val number = doc.getLong("queueNumber") ?: 0
                    val status = doc.getString("status") ?: "waiting"

                    val patient = Patient(doc.id, name, number, status)
                    patientList.add(patient)

                    if (status == "serving") {
                        currentServing = patient
                    }
                }

                // UPDATE NOW SERVING UI
                if (currentServing != null) {
                    tvNowServing.text = currentServing!!.id
                    tvNowName.text = currentServing!!.name
                } else {
                    tvNowServing.text = "NONE"
                    tvNowName.text = "No patient"
                }

                adapter = PatientAdapter(
                    patientList,
                    onClick = { showDetails(it) },
                    onLongClick = { showOptions(it) }
                )

                recyclerView.adapter = adapter
            }
    }

    private fun serveNextPatient() {

        val current = patientList.firstOrNull { it.status == "serving" }

        if (current != null) {
            db.collection("ClinicQueue")
                .document(current.id)
                .update("status", "done")
        }

        val next = patientList.firstOrNull { it.status == "waiting" }

        if (next != null) {
            db.collection("ClinicQueue")
                .document(next.id)
                .update("status", "serving")
        } else {
            Toast.makeText(this, "No waiting patients", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDetails(patient: Patient) {
        AlertDialog.Builder(this)
            .setTitle("Patient Details")
            .setMessage("ID: ${patient.id}\nName: ${patient.name}\nQueue: ${patient.queueNumber}\nStatus: ${patient.status}")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showOptions(patient: Patient) {
        val options = arrayOf("Edit", "Mark as Done", "Delete")

        AlertDialog.Builder(this)
            .setTitle("Choose Action")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> editPatient(patient)
                    1 -> markAsDone(patient)
                    2 -> deletePatient(patient)
                }
            }
            .show()
    }

    private fun markAsDone(patient: Patient) {
        db.collection("ClinicQueue")
            .document(patient.id)
            .update("status", "done")
    }

    private fun deletePatient(patient: Patient) {
        db.collection("ClinicQueue")
            .document(patient.id)
            .delete()
    }

    private fun editPatient(patient: Patient) {

        val input = EditText(this)
        input.setText(patient.name)

        AlertDialog.Builder(this)
            .setTitle("Edit Name")
            .setView(input)
            .setPositiveButton("Update") { _, _ ->
                val newName = input.text.toString()
                db.collection("ClinicQueue")
                    .document(patient.id)
                    .update("patientName", newName)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}