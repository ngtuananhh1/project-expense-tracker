package com.example.adminapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.adminapp.model.Project;

public class EditProjectActivity extends AppCompatActivity {

    private EditText edtId, edtName, edtDescription, edtStartDate, edtEndDate, edtManager, edtBudget, edtSpecialReq, edtClientInfo;
    private Spinner spinnerStatus;
    private Button btnUpdate, btnBack;
    private DatabaseHelper dbHelper;
    private String projectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_project);

        dbHelper = new DatabaseHelper(this);
        projectId = getIntent().getStringExtra("PROJECT_ID");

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
        btnUpdate = findViewById(R.id.btn_update_project);
        btnBack = findViewById(R.id.btn_back);

        String[] statusOptions = {"Active", "Completed", "On Hold"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statusOptions);
        spinnerStatus.setAdapter(adapter);

        loadOldData();

        btnBack.setOnClickListener(v -> finish());
        btnUpdate.setOnClickListener(v -> updateProjectData());
    }

    private void loadOldData() {
        Project oldProject = dbHelper.getProjectById(projectId);
        if (oldProject != null) {
            edtId.setText(oldProject.getId());
            edtName.setText(oldProject.getName());
            edtDescription.setText(oldProject.getDescription());
            edtStartDate.setText(oldProject.getStartDate());
            edtEndDate.setText(oldProject.getEndDate());
            edtManager.setText(oldProject.getManager());
            edtBudget.setText(String.valueOf(oldProject.getBudget()));
            edtSpecialReq.setText(oldProject.getSpecialRequirements());
            edtClientInfo.setText(oldProject.getClientInfo());

            for (int i = 0; i < spinnerStatus.getCount(); i++) {
                if (spinnerStatus.getItemAtPosition(i).toString().equals(oldProject.getStatus())) {
                    spinnerStatus.setSelection(i);
                    break;
                }
            }
        }
    }

    private void updateProjectData() {
        String name = edtName.getText().toString().trim();
        String desc = edtDescription.getText().toString().trim();
        String startDate = edtStartDate.getText().toString().trim();
        String endDate = edtEndDate.getText().toString().trim();
        String manager = edtManager.getText().toString().trim();
        String budgetStr = edtBudget.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();

        if (name.isEmpty() || desc.isEmpty() || startDate.isEmpty() || endDate.isEmpty() || manager.isEmpty() || budgetStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        Project updatedProject = new Project();
        updatedProject.setId(projectId);
        updatedProject.setName(name);
        updatedProject.setDescription(desc);
        updatedProject.setStartDate(startDate);
        updatedProject.setEndDate(endDate);
        updatedProject.setManager(manager);
        updatedProject.setBudget(Double.parseDouble(budgetStr));
        updatedProject.setStatus(status);
        updatedProject.setSpecialRequirements(edtSpecialReq.getText().toString().trim());
        updatedProject.setClientInfo(edtClientInfo.getText().toString().trim());

        if (dbHelper.updateProject(updatedProject)) {
            Toast.makeText(this, "Project Updated!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update Failed!", Toast.LENGTH_SHORT).show();
        }
    }
}