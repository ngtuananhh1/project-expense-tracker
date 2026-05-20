package com.example.adminapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.adminapp.model.Project;

public class AddProjectActivity extends AppCompatActivity {

    private EditText edtId, edtName, edtDescription, edtStartDate, edtEndDate, edtManager, edtBudget, edtSpecialReq, edtClientInfo;
    private Spinner spinnerStatus;
    private Button btnSave, btnBack;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_project);

        dbHelper = new DatabaseHelper(this);

        edtId = findViewById(R.id.edt_project_id);
        edtName = findViewById(R.id.edt_project_name);
        edtDescription = findViewById(R.id.edt_description);
        edtStartDate = findViewById(R.id.edt_start_date);
        edtEndDate = findViewById(R.id.edt_end_date);
        edtManager = findViewById(R.id.edt_manager);
        edtBudget = findViewById(R.id.edt_budget);
        edtSpecialReq = findViewById(R.id.edt_special_req);
        edtClientInfo = findViewById(R.id.edt_client_info);
        spinnerStatus = findViewById(R.id.spinner_status);

        btnSave = findViewById(R.id.btn_save_project);
        btnBack = findViewById(R.id.btn_back);

        String[] statusOptions = {"Active", "Completed", "On Hold"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statusOptions);
        spinnerStatus.setAdapter(adapter);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProject();
            }
        });
    }

    private void saveProject() {
        String id = edtId.getText().toString().trim();
        String name = edtName.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String startDate = edtStartDate.getText().toString().trim();
        String endDate = edtEndDate.getText().toString().trim();
        String manager = edtManager.getText().toString().trim();
        String budgetStr = edtBudget.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();

        String specialReq = edtSpecialReq.getText().toString().trim();
        String clientInfo = edtClientInfo.getText().toString().trim();

        if (id.isEmpty()) { edtId.setError("Required!"); edtId.requestFocus(); return; }
        if (name.isEmpty()) { edtName.setError("Required!"); edtName.requestFocus(); return; }
        if (desc.isEmpty()) { edtDescription.setError("Required!"); edtDescription.requestFocus(); return; }
        if (startDate.isEmpty()) { edtStartDate.setError("Required!"); edtStartDate.requestFocus(); return; }
        if (endDate.isEmpty()) { edtEndDate.setError("Required!"); edtEndDate.requestFocus(); return; }
        if (manager.isEmpty()) { edtManager.setError("Required!"); edtManager.requestFocus(); return; }
        if (budgetStr.isEmpty()) { edtBudget.setError("Required!"); edtBudget.requestFocus(); return; }

        double budget;
        try {
            budget = Double.parseDouble(budgetStr);
        } catch (NumberFormatException e) {
            edtBudget.setError("Invalid number!");
            edtBudget.requestFocus();
            return;
        }

        Project newProject = new Project();
        newProject.setId(id);
        newProject.setName(name);
        newProject.setDescription(desc);
        newProject.setStartDate(startDate);
        newProject.setEndDate(endDate);
        newProject.setManager(manager);
        newProject.setBudget(budget);
        newProject.setStatus(status);
        newProject.setSpecialRequirements(specialReq);
        newProject.setClientInfo(clientInfo);

        long result = dbHelper.insertProject(newProject);

        if (result != -1) {
            Toast.makeText(this, "Project Saved Successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error Saving Project! ID might already exist.", Toast.LENGTH_LONG).show();
        }
    }
}