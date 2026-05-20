package com.example.adminapp;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.adminapp.model.Project;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvProjects;
    private Button btnGoToAdd, btnUploadCloud;
    private EditText edtSearch;
    private DatabaseHelper dbHelper;
    private ProjectAdapter adapter;
    private List<Project> projectList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        rvProjects = findViewById(R.id.rv_projects);
        btnGoToAdd = findViewById(R.id.btn_go_to_add);
        btnUploadCloud = findViewById(R.id.btn_upload_cloud);
        edtSearch = findViewById(R.id.edt_search);

        rvProjects.setLayoutManager(new LinearLayoutManager(this));

        btnGoToAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddProjectActivity.class);
            startActivity(intent);
        });

        btnUploadCloud.setOnClickListener(v -> {
            uploadDataToFirebase();
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchProjects(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadProjects() {
        projectList = dbHelper.getAllProjects();
        adapter = new ProjectAdapter(projectList);
        rvProjects.setAdapter(adapter);
    }

    private void searchProjects(String keyword) {
        projectList = dbHelper.searchProjects(keyword);
        adapter = new ProjectAdapter(projectList);
        rvProjects.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        String currentKeyword = edtSearch.getText().toString();
        if (currentKeyword.isEmpty()) {
            loadProjects();
        } else {
            searchProjects(currentKeyword);
        }
    }

    private void uploadDataToFirebase() {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No Internet Connection! Please turn on Wi-Fi/4G.", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Project> allProjects = dbHelper.getAllProjects();
        if (allProjects.isEmpty()) {
            Toast.makeText(this, "No projects to upload!", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference myRef = FirebaseDatabase.getInstance("https://expensetrackercloud-4dc11-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("projects");

        myRef.setValue(allProjects)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this, "Uploaded Successfully to Cloud! ", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Upload Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager != null ? connectivityManager.getActiveNetworkInfo() : null;
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }
}