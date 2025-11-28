package com.example.todolistapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    EditText etTask;
    Button btnAdd;
    ListView list_view;
    ArrayList<String> taskList;
    ArrayAdapter<String> adapter;

    AppDatabase db;
    List<Task> dbTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        etTask=(EditText) findViewById(R.id.etTask);
        btnAdd=(Button) findViewById(R.id.btnAdd);
        list_view=(ListView) findViewById(R.id.list_view);

        db = AppDatabase.getInstance(this);

        dbTask = db.taskDao().getAllTasks();

        taskList=new ArrayList<>();
        for (Task t : dbTask){
            taskList.add(t.title);
        }
        adapter=new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, taskList);
        list_view.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            String taskText = etTask.getText().toString();

            if (!taskText.isEmpty()){

                Task task=new Task();
                task.title = taskText;
                db.taskDao().insert(task);

                taskList.add(taskText);
                adapter.notifyDataSetChanged();

                etTask.setText("");
            }
        });

        list_view.setOnItemClickListener((parent, view, position, id) -> {
            Task oldTask = dbTask.get(position);

            EditText edit=new EditText(MainActivity.this);
            edit.setText(oldTask.title);

            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Edit Task")
                    .setView(edit)
                    .setPositiveButton("Update",((dialog, which) -> {
                        String newTitle = edit.getText().toString();

                        oldTask.title = newTitle;
                        db.taskDao().update(oldTask);

                        taskList.set(position,newTitle);
                        adapter.notifyDataSetChanged();
                    }))
                    .setNegativeButton("Cancel",null)
                    .show();
        });

        list_view.setOnItemLongClickListener((parent, view, position, id) -> {
            Task deleteTask = dbTask.get(position);

            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Delete Task?")
                    .setMessage("Are you sure")
                    .setPositiveButton("Delete",((dialog, which) -> {
                        db.taskDao().delete(deleteTask);
                        taskList.remove(position);
                        adapter.notifyDataSetChanged();
                    }))
                    .setNegativeButton("Cancel",null)
                    .show();

            return true;
        });
    }
}