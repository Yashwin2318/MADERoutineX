package com.example.routinetracker

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Achievements : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    private lateinit var auth: FirebaseAuth

    private lateinit var achievementsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.achievements_page)

        db = FirebaseFirestore.getInstance()

        auth = FirebaseAuth.getInstance()

        achievementsContainer =
            findViewById(R.id.achievementsContainer)

        // BACK

        findViewById<LinearLayout>(R.id.backBtn)
            .setOnClickListener {

                finish()
            }

        loadAchievements()
    }

    private fun loadAchievements() {

        val uid =
            auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {

                val score =
                    it.getDouble("totalScore")
                        ?: 0.0

                val achievements =
                    listOf(

                        Achievement(
                            "Beginner 🔰",
                            "Reach 10 points",
                            10
                        ),

                        Achievement(
                            "Consistent 🌱",
                            "Reach 25 points",
                            25
                        ),

                        Achievement(
                            "Focused ⚡",
                            "Reach 50 points",
                            50
                        ),

                        Achievement(
                            "Productivity Master 🏆",
                            "Reach 100 points",
                            100
                        ),

                        Achievement(
                            "Discipline King 👑",
                            "Reach 200 points",
                            200
                        )
                    )

                achievementsContainer.removeAllViews()

                for (achievement in achievements) {

                    val unlocked =
                        score >= achievement.required

                    val card =
                        LinearLayout(this).apply {

                            orientation =
                                LinearLayout.VERTICAL

                            setPadding(
                                32,
                                32,
                                32,
                                32
                            )

                            val params =
                                LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                )

                            params.bottomMargin = 20

                            layoutParams = params

                            background =
                                getDrawable(R.drawable.card_bg)

                            if (unlocked) {

                                setBackgroundColor(
                                    Color.parseColor("#6D28D9")
                                )
                            }
                        }

                    val title =
                        TextView(this).apply {

                            text =
                                achievement.title

                            textSize = 18f

                            setTextColor(
                                Color.WHITE
                            )
                        }

                    val desc =
                        TextView(this).apply {

                            text =
                                achievement.description

                            textSize = 13f

                            setTextColor(
                                Color.parseColor("#D1D5DB")
                            )
                        }

                    val status =
                        TextView(this).apply {

                            text =
                                if (unlocked)
                                    "Unlocked ✅"
                                else
                                    "Locked 🔒"

                            textSize = 14f

                            gravity =
                                Gravity.END

                            setTextColor(
                                if (unlocked)
                                    Color.GREEN
                                else
                                    Color.GRAY
                            )
                        }

                    card.addView(title)

                    card.addView(desc)

                    card.addView(status)

                    achievementsContainer.addView(card)
                }
            }
    }

    data class Achievement(

        val title: String,

        val description: String,

        val required: Int
    )
}