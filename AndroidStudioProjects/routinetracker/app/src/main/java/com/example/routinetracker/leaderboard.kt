package com.example.routinetracker

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class Leaderboard : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    private lateinit var leaderboardContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.leaderboard_page)

        db = FirebaseFirestore.getInstance()

        leaderboardContainer =
            findViewById(R.id.leaderboardContainer)

        // BACK

        findViewById<LinearLayout>(R.id.backBtn)
            .setOnClickListener {

                finish()
            }

        loadLeaderboard()
    }

    private fun loadLeaderboard() {

        db.collection("users")
            .orderBy("totalScore")
            .get()
            .addOnSuccessListener {

                leaderboardContainer.removeAllViews()

                for (doc in it.documents.reversed()) {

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

                    val nameText =
                        TextView(this).apply {

                            text = name

                            textSize = 18f

                            setTextColor(Color.WHITE)

                            layoutParams =
                                LinearLayout.LayoutParams(
                                    0,
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    1f
                                )
                        }

                    val scoreText =
                        TextView(this).apply {

                            text =
                                "${score.toInt()} pts"

                            textSize = 16f

                            setTextColor(
                                Color.parseColor("#A78BFA")
                            )
                        }

                    card.addView(nameText)

                    card.addView(scoreText)

                    leaderboardContainer.addView(card)
                }
            }
    }
}