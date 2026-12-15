package com.example.tayloriancampushub;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tayloriancampushub.database.DatabaseHelper;
import com.example.tayloriancampushub.models.Event;

import java.util.ArrayList;

public class git remote -vMainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerViewEvents;
    private ArrayList<Event> eventList;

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

        // 1. Initializing SQLite Database Engine
        dbHelper = new DatabaseHelper(this);

        // 2. Default event data if SQLite database is empty
        eventList = dbHelper.getAllEvents();
        if (eventList.isEmpty()) {
            dbHelper.insertEvent(new Event(
                    0,
                    "Taylor's Career & Food Fest",
                    "Campus event featuring student booths and part-time jobs",
                    "Food & Career",
                    "Grand Hall",
                    20,
                    1
            ));
            eventList = dbHelper.getAllEvents();
            Toast.makeText(this, "SQLite Engine Initialized & Seeded!", Toast.LENGTH_SHORT).show();
        }

        // 3. Binding SQLite Data to RecyclerView
        recyclerViewEvents = findViewById(R.id.recyclerViewEvents);
        if (recyclerViewEvents != null) {
            recyclerViewEvents.setLayoutManager(new LinearLayoutManager(this));
            // Groupmates can attach custom EventAdapter here
        }
    }
}