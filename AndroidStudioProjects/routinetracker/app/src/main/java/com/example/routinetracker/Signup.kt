package com.example.routinetracker

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Signup : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var db: FirebaseFirestore

    private lateinit var nameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var confirmPasswordInput: EditText

    private lateinit var signupBtn: Button

    private lateinit var loginRedirect: TextView

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.sign_up)

        auth = FirebaseAuth.getInstance()

        db = FirebaseFirestore.getInstance()

        // ================= INPUTS =================

        nameInput =
            findViewById(R.id.nameInput)

        emailInput =
            findViewById(R.id.emailInput)

        passwordInput =
            findViewById(R.id.passwordInput)

        confirmPasswordInput =
            findViewById(R.id.confirmPasswordInput)

        signupBtn =
            findViewById(R.id.signupBtn)

        // FIXED
        loginRedirect =
            findViewById(R.id.loginRedirect)

        // ================= SIGNUP =================

        signupBtn.setOnClickListener {

            registerUser()
        }

        // ================= LOGIN REDIRECT =================

        loginRedirect.setOnClickListener {

            finish()
        }
    }

    private fun registerUser() {

        val name =
            nameInput.text.toString().trim()

        val email =
            emailInput.text.toString().trim()

        val password =
            passwordInput.text.toString().trim()

        val confirmPassword =
            confirmPasswordInput.text.toString().trim()

        // ================= VALIDATION =================

        if (
            name.isEmpty() ||
            email.isEmpty() ||
            password.isEmpty() ||
            confirmPassword.isEmpty()
        ) {

            Toast.makeText(
                this,
                "Fill all fields",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (password != confirmPassword) {

            Toast.makeText(
                this,
                "Passwords do not match",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (password.length < 6) {

            Toast.makeText(
                this,
                "Password must be 6+ characters",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        signupBtn.text =
            "Creating Account..."

        // ================= FIREBASE =================

        auth.createUserWithEmailAndPassword(
            email,
            password
        )
            .addOnCompleteListener {

                if (it.isSuccessful) {

                    val uid =
                        auth.currentUser?.uid ?: ""

                    val user =
                        hashMapOf(

                            "name" to name,

                            "email" to email,

                            "totalScore" to 0
                        )

                    db.collection("users")
                        .document(uid)
                        .set(user)

                    Toast.makeText(
                        this,
                        "Account Created",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(
                        Intent(
                            this,
                            homepage::class.java
                        )
                    )

                    finish()
                }

                else {

                    signupBtn.text =
                        "Create Account"

                    Toast.makeText(
                        this,
                        it.exception?.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}