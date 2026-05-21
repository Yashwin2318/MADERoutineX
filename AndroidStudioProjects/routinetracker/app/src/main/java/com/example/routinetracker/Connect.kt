package com.example.routinetracker

import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Connect : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    private lateinit var auth: FirebaseAuth

    private lateinit var usersContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_connect)

        db = FirebaseFirestore.getInstance()

        auth = FirebaseAuth.getInstance()

        usersContainer =
            findViewById(R.id.usersContainer)

        // ================= BACK BUTTON =================

        findViewById<LinearLayout>(R.id.backBtn)
            .setOnClickListener {

                finish()
            }

        loadUsers()
    }

    private fun loadUsers() {

        val currentUid =
            auth.currentUser?.uid ?: return

        db.collection("users")
            .get()
            .addOnSuccessListener { result ->

                usersContainer.removeAllViews()

                for (doc in result) {

                    val uid = doc.id

                    if (uid == currentUid)
                        continue

                    val name =
                        doc.getString("name")
                            ?: "Unknown"

                    val score =
                        doc.getDouble("totalScore")
                            ?: 0.0

                    val card =
                        LinearLayout(this).apply {

                            orientation =
                                LinearLayout.HORIZONTAL

                            gravity =
                                Gravity.CENTER_VERTICAL

                            setPadding(
                                32,
                                32,
                                32,
                                32
                            )

                            background =
                                getDrawable(R.drawable.card_bg)

                            val params =
                                LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                )

                            params.bottomMargin = 20

                            layoutParams = params
                        }

                    // ================= USER INFO =================

                    val infoLayout =
                        LinearLayout(this).apply {

                            orientation =
                                LinearLayout.VERTICAL

                            layoutParams =
                                LinearLayout.LayoutParams(
                                    0,
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    1f
                                )
                        }

                    val nameText =
                        TextView(this).apply {

                            text = name

                            textSize = 18f

                            setTextColor(
                                android.graphics.Color.WHITE
                            )
                        }

                    val scoreText =
                        TextView(this).apply {

                            text =
                                "${score.toInt()} pts"

                            textSize = 13f

                            setTextColor(
                                android.graphics.Color.parseColor("#9CA3AF")
                            )
                        }

                    infoLayout.addView(nameText)

                    infoLayout.addView(scoreText)

                    // ================= CONNECT BUTTON =================

                    val connectBtn =
                        MaterialButton(this).apply {

                            text = "Connect"

                            setTextColor(
                                android.graphics.Color.WHITE
                            )

                            setBackgroundColor(
                                android.graphics.Color.parseColor("#DC2626")
                            )
                        }

                    // ================= CONNECTION STATUS =================

                    val connectionId =
                        "${currentUid}_$uid"

                    db.collection("connections")
                        .document(connectionId)
                        .get()
                        .addOnSuccessListener {

                            if (it.exists()) {

                                val status =
                                    it.getString("status")

                                when (status) {

                                    "pending" -> {

                                        connectBtn.text =
                                            "Waiting"

                                        connectBtn.setBackgroundColor(
                                            android.graphics.Color.parseColor("#F59E0B")
                                        )
                                    }

                                    "connected" -> {

                                        connectBtn.text =
                                            "Connected"

                                        connectBtn.setBackgroundColor(
                                            android.graphics.Color.parseColor("#16A34A")
                                        )
                                    }
                                }
                            }
                        }

                    // ================= BUTTON CLICK =================

                    connectBtn.setOnClickListener {

                        db.collection("connections")
                            .document(connectionId)
                            .get()
                            .addOnSuccessListener {

                                if (!it.exists()) {

                                    val data =
                                        hashMapOf(

                                            "fromUid" to currentUid,

                                            "toUid" to uid,

                                            "status" to "pending"
                                        )

                                    db.collection("connections")
                                        .document(connectionId)
                                        .set(data)

                                    connectBtn.text =
                                        "Waiting"

                                    connectBtn.setBackgroundColor(
                                        android.graphics.Color.parseColor("#F59E0B")
                                    )

                                    Toast.makeText(
                                        this,
                                        "Connection Request Sent",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                else {

                                    db.collection("connections")
                                        .document(connectionId)
                                        .update(
                                            "status",
                                            "connected"
                                        )

                                    connectBtn.text =
                                        "Connected"

                                    connectBtn.setBackgroundColor(
                                        android.graphics.Color.parseColor("#16A34A")
                                    )

                                    Toast.makeText(
                                        this,
                                        "Connected Successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                    }

                    card.addView(infoLayout)

                    card.addView(connectBtn)

                    usersContainer.addView(card)
                }
            }
    }
}