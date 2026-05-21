package com.example.routinetracker

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText

    private lateinit var loginBtn: Button
    private lateinit var signupRedirect: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        // AUTO LOGIN
        if (auth.currentUser != null) {

            startActivity(
                Intent(this, homepage::class.java)
            )

            finish()
        }

        emailInput = findViewById(R.id.emailInput)

        passwordInput = findViewById(R.id.passwordInput)

        loginBtn = findViewById(R.id.loginBtn)

        signupRedirect = findViewById(R.id.signupText)

        loginBtn.setOnClickListener {

            loginUser()
        }

        signupRedirect.setOnClickListener {

            startActivity(
                Intent(this, Signup::class.java)
            )
        }
    }

    private fun loginUser() {

        val email =
            emailInput.text.toString().trim()

        val password =
            passwordInput.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {

            Toast.makeText(
                this,
                "Fill all fields",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        loginBtn.text = "Signing In..."

        auth.signInWithEmailAndPassword(
            email,
            password
        )
            .addOnCompleteListener {

                loginBtn.text = "Login"

                if (it.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Login Successful",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(
                        Intent(this, homepage::class.java)
                    )

                    finish()

                } else {

                    Toast.makeText(
                        this,
                        it.exception?.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}