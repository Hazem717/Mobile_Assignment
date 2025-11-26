package com.example.assignmentmobile

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collectLatest

class MainActivity : AppCompatActivity() {

    private lateinit var etTask: EditText
    private lateinit var btnAdd: Button
    private lateinit var datePicker: DatePicker
    private lateinit var btnFilter: Button
    private lateinit var btnShowAll: Button
    private lateinit var listView: ListView

    private lateinit var dao: TaskDao
    private val taskList = mutableListOf<Task>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etTask = findViewById(R.id.etTask)
        btnAdd = findViewById(R.id.btnAdd)
        datePicker = findViewById(R.id.datePicker)
        btnFilter = findViewById(R.id.btnFilter)
        btnShowAll = findViewById(R.id.btnShowAll)
        listView = findViewById(R.id.listViewTasks)

        dao = TaskDatabase.getDatabase(this).taskDao()

        adapter = ArrayAdapter(this, R.layout.list_item_task, R.id.tvTask, ArrayList())
        listView.adapter = adapter

        lifecycleScope.launch {
            dao.getAllTasks().collectLatest { tasks ->
                updateListView(tasks)
            }
        }

        btnAdd.setOnClickListener {
            val name = etTask.text.toString().trim()
            if (name.isNotEmpty()) {
                val date = getSelectedDate()
                val task = Task(taskName = name, createdDate = date)

                lifecycleScope.launch(Dispatchers.IO) {
                    dao.insert(task)
                    withContext(Dispatchers.Main) {
                        etTask.text.clear()
                        Toast.makeText(this@MainActivity, "Task added!", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Enter task name", Toast.LENGTH_SHORT).show()
            }
        }

        btnFilter.setOnClickListener {
            val date = getSelectedDate()
            lifecycleScope.launch {
                dao.getTasksByDate(date).collectLatest { tasks ->
                    updateListView(tasks)
                }
            }
        }

        btnShowAll.setOnClickListener {
            lifecycleScope.launch {
                dao.getAllTasks().collectLatest { tasks ->
                    updateListView(tasks)
                }
            }
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val task = taskList[position]
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, task.taskName)
            }
            startActivity(Intent.createChooser(intent, "Share Task"))
        }
    }

    private fun updateListView(tasks: List<Task>) {
        taskList.clear()
        taskList.addAll(tasks)
        adapter.clear()
        adapter.addAll(tasks.map { "${it.taskName} — ${it.createdDate}" })
        adapter.notifyDataSetChanged()
    }

    private fun getSelectedDate(): String {
        val day = datePicker.dayOfMonth
        val month = datePicker.month + 1
        val year = datePicker.year
        return String.format("%04d-%02d-%02d", year, month, day)hnhnn
    }
}