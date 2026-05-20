package com.example.adminapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.adminapp.model.Expense;
import com.example.adminapp.model.Project;

import java.util.List;

public class ProjectDetailActivity extends AppCompatActivity {

    private TextView tvProjectName;
    private Button btnAddExpense, btnBack, btnDelete, btnEdit;
    private String currentProjectId;

    private RecyclerView rvExpenses;
    private ExpenseAdapter expenseAdapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        dbHelper = new DatabaseHelper(this);

        // Ánh xạ
        tvProjectName = findViewById(R.id.tv_detail_project_name);
        btnAddExpense = findViewById(R.id.btn_add_expense);
        btnBack = findViewById(R.id.btn_back_detail);
        btnDelete = findViewById(R.id.btn_delete_project);
        btnEdit = findViewById(R.id.btn_edit_project);
        rvExpenses = findViewById(R.id.rv_expenses);

        rvExpenses.setLayoutManager(new LinearLayoutManager(this));

        currentProjectId = getIntent().getStringExtra("PROJECT_ID");

        btnBack.setOnClickListener(v -> finish());

        btnAddExpense.setOnClickListener(v -> {
            Intent expenseIntent = new Intent(ProjectDetailActivity.this, AddExpenseActivity.class);
            expenseIntent.putExtra("PROJECT_ID", currentProjectId);
            startActivity(expenseIntent);
        });

        btnEdit.setOnClickListener(v -> {
            Intent editIntent = new Intent(ProjectDetailActivity.this, EditProjectActivity.class);
            editIntent.putExtra("PROJECT_ID", currentProjectId);
            startActivity(editIntent);
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(ProjectDetailActivity.this)
                    .setTitle("Delete Project")
                    .setMessage("Are you sure you want to delete this project? All related expenses will also be deleted forever!")
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setPositiveButton("YES, DELETE", (dialog, whichButton) -> {
                        if (dbHelper.deleteProject(currentProjectId)) {
                            Toast.makeText(ProjectDetailActivity.this, "Project Deleted!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(ProjectDetailActivity.this, "Error deleting project", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("CANCEL", null)
                    .show();
        });
    }

    private void loadProjectDetails() {
        if (currentProjectId != null) {
            Project p = dbHelper.getProjectById(currentProjectId);
            if (p != null) {
                tvProjectName.setText(p.getName());
            }

            List<Expense> expenseList = dbHelper.getExpensesByProjectId(currentProjectId);
            expenseAdapter = new ExpenseAdapter(expenseList);
            rvExpenses.setAdapter(expenseAdapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProjectDetails();
    }
}