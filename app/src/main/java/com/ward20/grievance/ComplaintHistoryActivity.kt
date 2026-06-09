package com.ward20.grievance

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ComplaintHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        supportActionBar?.apply {
            title = "ఫిర్యాదు చరిత్ర / History"
            setDisplayHomeAsUpEnabled(true)
        }

        val prefs = getSharedPreferences("ward20_prefs", Context.MODE_PRIVATE)
        val historyJson = prefs.getString("complaint_history", "[]") ?: "[]"
        val type = object : TypeToken<List<Map<String, String>>>() {}.type
        val history: List<Map<String, String>> = Gson().fromJson(historyJson, type) ?: emptyList()

        val recycler = findViewById<RecyclerView>(R.id.recycler_history)
        val empty    = findViewById<TextView>(R.id.tv_empty)

        if (history.isEmpty()) {
            recycler.visibility = View.GONE
            empty.visibility = View.VISIBLE
        } else {
            recycler.visibility = View.VISIBLE
            empty.visibility = View.GONE
            recycler.layoutManager = LinearLayoutManager(this)
            recycler.adapter = HistoryAdapter(history)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}

class HistoryAdapter(private val items: List<Map<String, String>>) :
    RecyclerView.Adapter<HistoryAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvStreet: TextView = view.findViewById(R.id.tv_h_street)
        val tvTime:   TextView = view.findViewById(R.id.tv_h_time)
        val tvText:   TextView = view.findViewById(R.id.tv_h_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvStreet.text = "🏘️ ${item["street"] ?: ""}"
        holder.tvTime.text   = "🕐 ${item["time"] ?: ""}"
        holder.tvText.text   = item["text"]?.ifEmpty { "(No transcription)" } ?: "(No transcription)"
    }

    override fun getItemCount() = items.size
}
