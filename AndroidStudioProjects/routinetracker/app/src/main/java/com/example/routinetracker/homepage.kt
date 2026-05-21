package com.example.routinetracker

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class homepage : AppCompatActivity() {

    // ================= FIREBASE =================

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // ================= USER =================

    private lateinit var welcomeText: TextView
    private lateinit var profileInitials: TextView

    // ================= QUOTE =================

    private lateinit var quoteText: TextView
    private lateinit var refreshBtn: Button
    private lateinit var loadingBar: ProgressBar

    // ================= NAVIGATION =================

    private lateinit var routineBtn: LinearLayout
    private lateinit var leaderboardBtn: LinearLayout
    private lateinit var connectBtn: LinearLayout
    private lateinit var profileBtn: LinearLayout

    // ================= API =================

    private lateinit var api: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.home_page)

        // ================= FIREBASE =================

        auth = FirebaseAuth.getInstance()

        db = FirebaseFirestore.getInstance()

        // ================= VIEWS =================

        welcomeText =
            findViewById(R.id.welcomeText)

        profileInitials =
            findViewById(R.id.profileInitials)

        quoteText =
            findViewById(R.id.quoteText)

        refreshBtn =
            findViewById(R.id.refreshBtn)

        loadingBar =
            findViewById(R.id.loadingBar)

        routineBtn =
            findViewById(R.id.routineBtn)

        leaderboardBtn =
            findViewById(R.id.leaderboardBtn)

        connectBtn =
            findViewById(R.id.connectBtn)

        profileBtn =
            findViewById(R.id.profileBtn)

        // ================= RETROFIT =================

        val retrofit = Retrofit.Builder()
            .baseUrl("https://zenquotes.io/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()

        api =
            retrofit.create(ApiService::class.java)

        // ================= LOAD =================

        loadUserData()

        loadQuote()

        // ================= REFRESH =================

        refreshBtn.setOnClickListener {

            loadQuote()
        }

        // ================= ROUTINES =================

        routineBtn.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    Routine::class.java
                )
            )
        }

        // ================= LEADERBOARD =================

        leaderboardBtn.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    Leaderboard::class.java
                )
            )
        }

        // ================= CONNECT =================

        connectBtn.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    Connect::class.java
                )
            )
        }

        // ================= PROFILE =================

        profileBtn.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    Profile::class.java
                )
            )
        }
    }

    // ================= USER DATA =================

    private fun loadUserData() {

        val uid =
            auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {

                val name =
                    it.getString("name")
                        ?: "User"

                welcomeText.text =
                    "Welcome Back, $name 👋"

                profileInitials.text =
                    getInitials(name)
            }
    }

    // ================= INITIALS =================

    private fun getInitials(
        name: String
    ): String {

        val words =
            name.split(" ")

        return when {

            words.size >= 2 -> {

                "${words[0][0]}${words[1][0]}"
                    .uppercase()
            }

            name.isNotEmpty() -> {

                name.substring(0, 1)
                    .uppercase()
            }

            else -> "U"
        }
    }

    // ================= QUOTE =================

    private fun loadQuote() {

        loadingBar.visibility =
            View.VISIBLE

        quoteText.text =
            "Loading motivation..."

        lifecycleScope.launch {

            try {

                val response =
                    api.getQuote()

                if (response.isNotEmpty()) {

                    val quote =
                        response[0]

                    quoteText.text =
                        "\"${quote.q}\"\n\n— ${quote.a}"

                } else {

                    quoteText.text =
                        "Stay consistent. Small progress matters."
                }

            } catch (e: Exception) {

                quoteText.text =
                    "Push yourself because no one else will do it for you."

                Toast.makeText(
                    this@homepage,
                    "Offline mode",
                    Toast.LENGTH_SHORT
                ).show()
            }

            loadingBar.visibility =
                View.GONE
        }
    }
}