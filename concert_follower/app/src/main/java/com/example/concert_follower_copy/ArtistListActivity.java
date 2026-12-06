package com.example.concert_follower_copy;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Switch;
import android.widget.Toast;

import java.io.FileOutputStream;
import java.io.InvalidClassException;
import java.util.Collections;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class ArtistListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Event> list;

    ArrayList<Event> favList;
    ArtistAdapter adapter;
    EditText bandNameInput;
    Button optionsBtn;
    FirebaseFirestore db;

    Switch favSwitch;
    Switch orderButton;
    boolean isFavNow;
    boolean isLatestOn;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_artist_list);

        list = new ArrayList<>();
        favList = new ArrayList<Event>();

        optionsBtn = findViewById(R.id.options);
        favSwitch = findViewById(R.id.switchButton);
        orderButton = findViewById(R.id.orderButton);

        bandNameInput = findViewById(R.id.bandNameText);

        recyclerView = findViewById(R.id.artistsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ArtistAdapter(this, list);
        recyclerView.setAdapter(adapter);
        FirebaseApp.initializeApp(this);
        db = FirebaseFirestore.getInstance();

        bandNameInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filterList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        favSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isFavNow = !isFavNow;

            if (isFavNow) {
                adapter.filterList(favList);
            }else{
                adapter.filterList(list);
            }
        });
        orderButton.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isLatestOn = !isLatestOn;

            Collections.reverse(list);
            Collections.reverse(favList);

            if (isFavNow) {
                adapter.filterList(favList);
            }else{
                adapter.filterList(list);
            }
        });

        optionsBtn.setOnClickListener(view -> {
            Intent intent = new Intent(ArtistListActivity.this, OptionsActivity.class);
            startActivity(intent);
        });


        fetchAllEvents(db);
        fillFavEventList(db);
    }

    private void fetchAllEvents(FirebaseFirestore db) {
        String uid = getIntent().getStringExtra("uid");

        db.collection("events")
                .orderBy("year")
                .orderBy("month")
                .orderBy("day")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        list.clear();
                        for (DocumentSnapshot document : task.getResult()) {
                            String title = document.getString("title");
                            String location = document.getString("location");
                            int day = document.getLong("day").intValue();
                            int month = document.getLong("month").intValue();
                            int year = document.getLong("year").intValue();
                            String url = document.getString("url");
                            boolean isEventNew = document.getBoolean("new");

                            Event event = new Event(title, location, day, month, year,url,isEventNew);
                            list.add(event);
                        }

                        adapter = new ArtistAdapter(this, list);
                        recyclerView.setAdapter(adapter);
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Failed to fetch events!", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error fetching events: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void fillFavEventList (FirebaseFirestore db) {

        if (!favList.isEmpty()){
            Toast.makeText(this, "Return empty: " , Toast.LENGTH_LONG).show();

            return;
        }


        String uid = getIntent().getStringExtra("uid");

        Toast.makeText(this, "Start collecting events..." , Toast.LENGTH_LONG).show();

        db.collection("users").document(uid)
                .get()
                .addOnCompleteListener(userTask -> {
                    if (userTask.isSuccessful() && userTask.getResult() != null) {
                        ArrayList<String> userArtists = (ArrayList<String>) userTask.getResult().get("value");

                        if (userArtists != null && !userArtists.isEmpty()) {
                            db.collection("events")
                                    .orderBy("year")
                                    .orderBy("month")
                                    .orderBy("day")
                                    .get()
                                    .addOnCompleteListener(eventTask -> {
                                        if (eventTask.isSuccessful() && eventTask.getResult() != null) {
                                            for (DocumentSnapshot document : eventTask.getResult()) {
                                                String title = document.getString("title");
                                                String titleLower = title != null ? title.toLowerCase() : "";

                                                for (String artist : userArtists) {
                                                    String favArtist = artist.toLowerCase();

                                                    // Check if the artist name is a substring of the event title
                                                    if (titleLower.contains(favArtist)) {

                                                        String location = document.getString("location");
                                                        int day = document.getLong("day").intValue();
                                                        int month = document.getLong("month").intValue();
                                                        int year = document.getLong("year").intValue();
                                                        String url = document.getString("url");
                                                        boolean isEventNew = document.getBoolean("new");


                                                        Event event = new Event(title, location, day, month, year,url,isEventNew);
                                                        favList.add(event);
                                                        break;
                                                    }
                                                }
                                            }
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Error fetching events: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    });
                        }}
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error fetching user data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });

        return;
    }

}



