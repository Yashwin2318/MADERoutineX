package com.example.routinetracker

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AddRoutine : AppCompatActivity() {

    private lateinit var backBtn: ImageView

    private lateinit var routineInput: EditText

    private lateinit var saveBtn: Button

    private lateinit var auth: FirebaseAuth

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_routine)

        auth = FirebaseAuth.getInstance()

        db = FirebaseFirestore.getInstance()

        backBtn =
            findViewById(R.id.backBtn)

        routineInput =
            findViewById(R.id.routineInput)

        saveBtn =
            findViewById(R.id.saveBtn)

        backBtn.setOnClickListener {

            finish()
        }

        saveBtn.setOnClickListener {

            saveRoutine()
        }
    }

    private fun saveRoutine() {

        val title =
            routineInput.text.toString().trim()

        if (title.isEmpty()) {

            Toast.makeText(
                this,
                "Enter routine name",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val uid =
            auth.currentUser?.uid ?: return

        val routine =
            hashMapOf(

                "title" to title,

                "timestamp" to System.currentTimeMillis()
            )

        db.collection("users")
            .document(uid)
            .collection("routines")
            .add(routine)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Routine Added!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
    }
}