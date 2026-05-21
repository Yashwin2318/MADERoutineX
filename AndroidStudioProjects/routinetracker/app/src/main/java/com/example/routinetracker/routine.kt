package com.example.routinetracker

import android.app.DatePickerDialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class Routine : AppCompatActivity() {

    // ================= FIREBASE =================

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // ================= ROUTINES =================

    private lateinit var listview: ListView
    private lateinit var adapter: ArrayAdapter<String>

    private lateinit var emptyView: TextView
    private lateinit var addroutinebtn: TextView
    private lateinit var routineCountText: TextView

    // ================= TABS =================

    private lateinit var routinesTab: LinearLayout
    private lateinit var progressTab: ScrollView

    private lateinit var tabRoutines: TextView
    private lateinit var tabProgress: TextView

    // ================= PROGRESS =================

    private lateinit var selectedDateText: TextView

    private lateinit var completedCount: TextView
    private lateinit var totalCount: TextView
    private lateinit var scoreText: TextView

    private lateinit var progressLabel: TextView
    private lateinit var progressPercent: TextView

    private lateinit var dayProgress: ProgressBar

    private lateinit var progressRoutinesContainer: LinearLayout

    private lateinit var finishBtn: Button

    private lateinit var barChart: BarChart

    private lateinit var heatmapGrid: GridLayout

    // ================= AI =================

    private lateinit var moodInput: EditText
    private lateinit var analyzeMoodBtn: Button

    private lateinit var tiredChip: TextView
    private lateinit var stressChip: TextView
    private lateinit var calmChip: TextView

    private lateinit var aiReasonText: TextView

    // ================= DATA =================

    private val items = ArrayList<String>()
    private val itemIds = ArrayList<String>()

    private val checkBoxes = ArrayList<CheckBox>()

    private val MAX_ROUTINES = 5

    // ================= DATE =================

    private var selectedDate = ""

    private val dateFormat =
        SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

    private val displayFormat =
        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        )

    // ================= CACHE =================

    private lateinit var prefs: SharedPreferences

    private val gson = Gson()

    // ================= COLORS =================

    private val colorPurple =
        Color.parseColor("#6D28D9")

    private val colorGray =
        Color.parseColor("#9CA3AF")

    private val colorWhite =
        Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.routinee)

        // ================= FIREBASE =================

        auth = FirebaseAuth.getInstance()

        db = FirebaseFirestore.getInstance()

        // ================= CACHE =================

        prefs =
            getSharedPreferences(
                "RoutineTracker",
                MODE_PRIVATE
            )

        // ================= ROUTINES =================

        listview =
            findViewById(R.id.routineListView)

        emptyView =
            findViewById(R.id.emptyText)

        addroutinebtn =
            findViewById(R.id.addroutinebtn)

        routineCountText =
            findViewById(R.id.routineCountText)

        // ================= TABS =================

        routinesTab =
            findViewById(R.id.routinesTab)

        progressTab =
            findViewById(R.id.progressTab)

        tabRoutines =
            findViewById(R.id.tabRoutines)

        tabProgress =
            findViewById(R.id.tabProgress)

        // ================= PROGRESS =================

        selectedDateText =
            findViewById(R.id.selectedDateText)

        completedCount =
            findViewById(R.id.completedCount)

        totalCount =
            findViewById(R.id.totalCount)

        scoreText =
            findViewById(R.id.scoreText)

        progressLabel =
            findViewById(R.id.progressLabel)

        progressPercent =
            findViewById(R.id.progressPercent)

        dayProgress =
            findViewById(R.id.dayProgress)

        progressRoutinesContainer =
            findViewById(R.id.progressRoutinesContainer)

        finishBtn =
            findViewById(R.id.finishBtn)

        barChart =
            findViewById(R.id.progressBarChart)

        heatmapGrid =
            findViewById(R.id.heatmapGrid)

        // ================= AI =================

        moodInput =
            findViewById(R.id.moodInput)

        analyzeMoodBtn =
            findViewById(R.id.analyzeMoodBtn)

        tiredChip =
            findViewById(R.id.tiredChip)

        stressChip =
            findViewById(R.id.stressChip)

        calmChip =
            findViewById(R.id.calmChip)

        aiReasonText =
            findViewById(R.id.aiReasonText)

        // ================= DATE =================

        val today =
            Calendar.getInstance()

        selectedDate =
            dateFormat.format(today.time)

        selectedDateText.text =
            displayFormat.format(today.time)

        // ================= ADAPTER =================

        adapter =
            object : ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                items
            ) {

                override fun getView(
                    position: Int,
                    convertView: View?,
                    parent: ViewGroup
                ): View {

                    val view =
                        super.getView(
                            position,
                            convertView,
                            parent
                        )

                    val text =
                        view.findViewById<TextView>(
                            android.R.id.text1
                        )

                    text.setTextColor(colorWhite)

                    text.textSize = 16f

                    text.setPadding(
                        32,
                        32,
                        32,
                        32
                    )

                    view.setBackgroundResource(
                        R.drawable.card_bg
                    )

                    return view
                }
            }

        listview.adapter = adapter

        listview.emptyView = emptyView

        // ================= LOAD =================

        loadRoutinesFromCache()

        syncWithFirestore()

        loadHeatmap()

        // ================= BACK =================

        findViewById<LinearLayout>(R.id.homeicon)
            .setOnClickListener {

                finish()
            }

        // ================= ADD ROUTINE =================

        addroutinebtn.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    AddRoutine::class.java
                )
            )
        }

        // ================= DELETE ROUTINE =================

        listview.setOnItemLongClickListener {
                _,
                _,
                position,
                _ ->

            deleteRoutine(position)

            true
        }

        // ================= DATE PICKER =================

        findViewById<Button>(R.id.pickDateBtn)
            .setOnClickListener {

                showDatePicker()
            }

        // ================= TABS =================

        tabRoutines.setOnClickListener {

            switchTab("routines")
        }

        tabProgress.setOnClickListener {

            switchTab("progress")
        }

        // ================= FINISH DAY =================

        finishBtn.setOnClickListener {

            saveProgressAndScore()
        }

        // ================= AI =================

        analyzeMoodBtn.setOnClickListener {

            val mood =
                moodInput.text.toString().lowercase()

            if (items.isEmpty()) {

                Toast.makeText(
                    this,
                    "Add routines first",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (
                mood.contains("tired") ||
                mood.contains("sleepy") ||
                mood.contains("lazy")
            ) {

                tiredChip.text = "tired - 82%"
                stressChip.text = "stress - 30%"
                calmChip.text = "calm + 10%"

                aiReasonText.text =
                    "Low energy detected. Easier routines moved to top."

                items.sortBy {
                    it.length
                }
            }

            else if (
                mood.contains("stress") ||
                mood.contains("anxious")
            ) {

                tiredChip.text = "tired - 40%"
                stressChip.text = "stress - 90%"
                calmChip.text = "calm + 5%"

                aiReasonText.text =
                    "Stress detected. Smaller routines prioritized."

                items.sortBy {
                    it.length
                }
            }

            else {

                tiredChip.text = "tired - 10%"
                stressChip.text = "stress - 5%"
                calmChip.text = "calm + 95%"

                aiReasonText.text =
                    "High focus detected. Important routines prioritized."

                items.sortByDescending {
                    it.length
                }
            }

            adapter.notifyDataSetChanged()

            Toast.makeText(
                this,
                "Routine optimized by AI",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onResume() {

        super.onResume()

        syncWithFirestore()

        loadHeatmap()

        loadChartData()
    }

    // ================= DELETE ROUTINE =================

    private fun deleteRoutine(position: Int) {

        val uid =
            auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .collection("routines")
            .document(itemIds[position])
            .delete()

        items.removeAt(position)

        itemIds.removeAt(position)

        adapter.notifyDataSetChanged()

        updateUI()

        saveRoutinesToCache()

        Toast.makeText(
            this,
            "Routine Deleted",
            Toast.LENGTH_SHORT
        ).show()
    }

    // ================= UPDATE UI =================

    private fun updateUI() {

        routineCountText.text =
            "${items.size} / $MAX_ROUTINES routines"
    }

    // ================= SWITCH TAB =================

    private fun switchTab(tab: String) {

        if (tab == "routines") {

            routinesTab.visibility = View.VISIBLE

            progressTab.visibility = View.GONE
        }

        else {

            routinesTab.visibility = View.GONE

            progressTab.visibility = View.VISIBLE

            buildProgressCheckboxes()

            updateScore()

            loadChartData()

            loadHeatmap()
        }
    }

    // ================= DATE PICKER =================

    private fun showDatePicker() {

        val cal =
            Calendar.getInstance()

        DatePickerDialog(
            this,

            { _, year, month, day ->

                val picked =
                    Calendar.getInstance()

                picked.set(year, month, day)

                selectedDate =
                    dateFormat.format(picked.time)

                selectedDateText.text =
                    displayFormat.format(picked.time)
            },

            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)

        ).show()
    }

    // ================= CHECKBOXES =================

    private fun buildProgressCheckboxes() {

        progressRoutinesContainer.removeAllViews()

        checkBoxes.clear()

        for (i in items.indices) {

            val row =
                LinearLayout(this).apply {

                    orientation =
                        LinearLayout.HORIZONTAL

                    gravity =
                        Gravity.CENTER_VERTICAL
                }

            val name =
                TextView(this).apply {

                    text = items[i]

                    setTextColor(colorWhite)

                    layoutParams =
                        LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1f
                        )
                }

            val checkBox =
                CheckBox(this)

            checkBoxes.add(checkBox)

            checkBox.setOnCheckedChangeListener { _, _ ->

                updateScore()
            }

            row.addView(name)

            row.addView(checkBox)

            progressRoutinesContainer.addView(row)
        }

        updateScore()
    }

    // ================= SCORE =================

    private fun updateScore() {

        val completed =
            checkBoxes.count {
                it.isChecked
            }

        val total =
            items.size

        val percent =
            if (total > 0)
                (completed * 100) / total
            else
                0

        completedCount.text =
            completed.toString()

        totalCount.text =
            total.toString()

        scoreText.text =
            "$percent%"

        progressLabel.text =
            "$completed of $total done"

        progressPercent.text =
            "$percent%"

        dayProgress.progress =
            percent
    }

    // ================= SAVE PROGRESS =================

    private fun saveProgressAndScore() {

        val uid =
            auth.currentUser?.uid ?: return

        val completed =
            checkBoxes.count {
                it.isChecked
            }

        val total =
            items.size

        val percent =
            if (total > 0)
                (completed * 100) / total
            else
                0

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {

                val current =
                    it.getDouble("totalScore")
                        ?: 0.0

                val updated =
                    current + completed

                db.collection("users")
                    .document(uid)
                    .update(
                        "totalScore",
                        updated
                    )
                    .addOnSuccessListener {

                        val progress =
                            hashMapOf(

                                "completed" to completed,

                                "total" to total,

                                "percent" to percent,

                                "score" to updated,

                                "date" to selectedDate,

                                "timestamp" to System.currentTimeMillis()
                            )

                        db.collection("users")
                            .document(uid)
                            .collection("progress")
                            .document(selectedDate)
                            .set(progress)
                            .addOnSuccessListener {

                                Toast.makeText(
                                    this,
                                    "Day Completed!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                // NEXT DAY

                                val cal =
                                    Calendar.getInstance()

                                cal.time =
                                    dateFormat.parse(selectedDate)!!

                                cal.add(
                                    Calendar.DAY_OF_MONTH,
                                    1
                                )

                                selectedDate =
                                    dateFormat.format(cal.time)

                                selectedDateText.text =
                                    displayFormat.format(cal.time)

                                // RESET

                                for (box in checkBoxes) {

                                    box.isChecked = false
                                }

                                updateScore()

                                loadChartData()

                                loadHeatmap()
                            }
                    }
            }
    }

    // ================= BAR CHART =================

    private fun loadChartData() {

        val uid =
            auth.currentUser?.uid ?: return

        val entries =
            ArrayList<BarEntry>()

        val labels =
            ArrayList<String>()

        val progressMap =
            HashMap<String, Float>()

        db.collection("users")
            .document(uid)
            .collection("progress")
            .get()
            .addOnSuccessListener { result ->

                for (doc in result) {

                    val date =
                        doc.getString("date")
                            ?: continue

                    val completed =
                        doc.getDouble("completed")
                            ?.toFloat()
                            ?: 0f

                    progressMap[date] =
                        completed
                }

                for (i in 6 downTo 0) {

                    val cal =
                        Calendar.getInstance()

                    cal.add(
                        Calendar.DAY_OF_MONTH,
                        -i
                    )

                    val fullDate =
                        dateFormat.format(cal.time)

                    val label =
                        SimpleDateFormat(
                            "dd/MM",
                            Locale.getDefault()
                        ).format(cal.time)

                    labels.add(label)

                    val value =
                        progressMap[fullDate]
                            ?: 0f

                    entries.add(
                        BarEntry(
                            (6 - i).toFloat(),
                            value
                        )
                    )
                }

                setupBarChart(
                    entries,
                    labels
                )
            }
    }

    private fun setupBarChart(
        entries: ArrayList<BarEntry>,
        labels: ArrayList<String>
    ) {

        val dataSet =
            BarDataSet(
                entries,
                "Progress"
            )

        dataSet.color =
            colorPurple

        val data =
            BarData(dataSet)

        barChart.data =
            data

        barChart.description.isEnabled =
            false

        barChart.legend.isEnabled =
            false

        barChart.xAxis.apply {

            valueFormatter =
                IndexAxisValueFormatter(labels)

            position =
                XAxis.XAxisPosition.BOTTOM

            granularity = 1f

            textColor =
                colorGray
        }

        barChart.axisRight.isEnabled =
            false

        barChart.invalidate()
    }

    // ================= HEATMAP =================

    private fun loadHeatmap() {

        val uid =
            auth.currentUser?.uid ?: return

        heatmapGrid.removeAllViews()

        db.collection("users")
            .document(uid)
            .collection("progress")
            .get()
            .addOnSuccessListener { result ->

                val progressMap =
                    HashMap<String, Int>()

                for (doc in result) {

                    val date =
                        doc.getString("date")
                            ?: continue

                    val completed =
                        doc.getDouble("completed")
                            ?.toInt()
                            ?: 0

                    progressMap[date] =
                        completed
                }

                for (i in 34 downTo 0) {

                    val cal =
                        Calendar.getInstance()

                    cal.add(
                        Calendar.DAY_OF_MONTH,
                        -i
                    )

                    val date =
                        dateFormat.format(cal.time)

                    val completed =
                        progressMap[date]
                            ?: 0

                    val box =
                        View(this)

                    val size =
                        resources.displayMetrics.density * 18

                    val params =
                        GridLayout.LayoutParams()

                    params.width =
                        size.toInt()

                    params.height =
                        size.toInt()

                    params.setMargins(
                        6,
                        6,
                        6,
                        6
                    )

                    box.layoutParams =
                        params

                    val color =
                        when {

                            completed == 0 ->
                                "#1F2937"

                            completed == 1 ->
                                "#4C1D95"

                            completed <= 3 ->
                                "#6D28D9"

                            completed <= 5 ->
                                "#8B5CF6"

                            else ->
                                "#C4B5FD"
                        }

                    box.setBackgroundColor(
                        Color.parseColor(color)
                    )

                    heatmapGrid.addView(box)
                }
            }
    }

    // ================= CACHE =================

    private fun loadRoutinesFromCache() {

        val json =
            prefs.getString(
                "routines",
                null
            ) ?: return

        val type =
            object :
                TypeToken<MutableList<RoutineData>>() {}.type

        val routines:
                MutableList<RoutineData> =
            gson.fromJson(json, type)

        items.clear()

        itemIds.clear()

        for (routine in routines) {

            items.add(routine.title)

            itemIds.add(routine.id)
        }

        adapter.notifyDataSetChanged()

        updateUI()
    }

    private fun saveRoutinesToCache() {

        val routines =
            items.indices.map {

                RoutineData(
                    itemIds[it],
                    items[it]
                )
            }

        prefs.edit()
            .putString(
                "routines",
                gson.toJson(routines)
            )
            .apply()
    }

    // ================= FIRESTORE =================

    private fun syncWithFirestore() {

        val uid =
            auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .collection("routines")
            .orderBy("timestamp")
            .get()
            .addOnSuccessListener {

                items.clear()

                itemIds.clear()

                for (doc in it) {

                    val title =
                        doc.getString("title")
                            ?: continue

                    items.add(title)

                    itemIds.add(doc.id)
                }

                adapter.notifyDataSetChanged()

                updateUI()

                saveRoutinesToCache()
            }
    }

    // ================= MODEL =================

    data class RoutineData(

        val id: String,

        val title: String
    )
}