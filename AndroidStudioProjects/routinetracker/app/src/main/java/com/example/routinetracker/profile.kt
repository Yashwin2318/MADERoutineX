package com.example.routinetracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Profile : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var db: FirebaseFirestore

    private lateinit var nameText: TextView

    private lateinit var emailText: TextView

    private lateinit var scoreText: TextView

    private lateinit var achievementsBtn: Button

    private lateinit var logoutBtn: Button

    private lateinit var deleteAccountBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        // KEEP THIS if file name is profile_page.xml
        setContentView(R.layout.profile_page)

        auth = FirebaseAuth.getInstance()

        db = FirebaseFirestore.getInstance()

        // ================= VIEWS =================

        nameText =
            findViewById(R.id.nameText)

        emailText =
            findViewById(R.id.emailText)

        scoreText =
            findViewById(R.id.scoreText)

        achievementsBtn =
            findViewById(R.id.achievementsBtn)

        logoutBtn =
            findViewById(R.id.logoutBtn)

        deleteAccountBtn =
            findViewById(R.id.deleteAccountBtn)

        // ================= BACK =================

        findViewById<ImageView>(R.id.backBtn)
            .setOnClickListener {

                finish()
            }

        // ================= LOAD PROFILE =================

        loadProfile()

        // ================= ACHIEVEMENTS =================

        achievementsBtn.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    Achievements::class.java
                )
            )
        }

        // ================= LOGOUT =================

        logoutBtn.setOnClickListener {

            auth.signOut()

            startActivity(
                Intent(
                    this,
                    MainActivity::class.java
                )
            )

            finishAffinity()
        }

        // ================= DELETE ACCOUNT =================

        deleteAccountBtn.setOnClickListener {

            showDeleteDialog()
        }
    }

    private fun loadProfile() {

        val uid =
            auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {

                nameText.text =
                    it.getString("name")
                        ?: "User"

                emailText.text =
                    it.getString("email")
                        ?: "No Email"

                val score =
                    it.getDouble("totalScore")
                        ?: 0.0

                scoreText.text =
                    "${score.toInt()} pts"
            }
    }

    // ================= DELETE DIALOG =================

    private fun showDeleteDialog() {

        AlertDialog.Builder(this)

            .setTitle("Delete Account")

            .setMessage(
                "This will permanently delete your account and all data."
            )

            .setPositiveButton("Delete") {
                    _,
                    _ ->

                deleteAccount()
            }

            .setNegativeButton(
                "Cancel",
                null
            )

            .show()
    }

    // ================= DELETE ACCOUNT =================

    private fun deleteAccount() {

        val user =
            auth.currentUser ?: return

        val uid =
            user.uid

        db.collection("users")
            .document(uid)
            .delete()

        user.delete()
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Account Deleted",
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(
                    Intent(
                        this,
                        MainActivity::class.java
                    )
                )

                finishAffinity()
            }
    }
}