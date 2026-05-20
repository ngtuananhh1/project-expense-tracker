package com.example.adminapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.adminapp.model.Expense;

public class AddExpenseActivity extends AppCompatActivity {

    private EditText edtId, edtAmount, edtDate, edtClaimant, edtDesc, edtLocation;
    private Spinner spinCurrency, spinType, spinMethod, spinStatus;
    private Button btnSave, btnBack;
    private DatabaseHelper dbHelper;
    private String projectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        dbHelper = new DatabaseHelper(this);

        projectId = getIntent().getStringExtra("PROJECT_ID");

        edtId = findViewById(R.id.edt_expense_id);
        edtAmount = findViewById(R.id.edt_expense_amount);
        edtDate = findViewById(R.id.edt_expense_date);
        edtClaimant = findViewById(R.id.edt_claimant);
        edtDesc = findViewById(R.id.edt_expense_desc);
        edtLocation = findViewById(R.id.edt_expense_location);

        spinCurrency = findViewById(R.id.spinner_currency);
        spinType = findViewById(R.id.spinner_expense_type);
        spinMethod = findViewById(R.id.spinner_payment_method);
        spinStatus = findViewById(R.id.spinner_payment_status);

        btnSave = findViewById(R.id.btn_save_expense);
        btnBack = findViewById(R.id.btn_back_expense);

        setupSpinners();

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void setupSpinners() {
        String[] currencies = {"USD", "EUR", "VND", "GBP"};
        String[] types = {"Travel", "Equipment", "Materials", "Services", "Software/Licenses", "Labour costs", "Utilities", "Miscellaneous"};
        String[] methods = {"Cash", "Credit Card", "Bank Transfer", "Cheque"};
        String[] statuses = {"Paid", "Pending", "Reimbursed"};

        spinCurrency.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, currencies));
        spinType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));
        spinMethod.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, methods));
        spinStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));
    }

    private void saveExpense() {
        String id = edtId.getText().toString().trim();
        String amountStr = edtAmount.getText().toString().trim();
        String date = edtDate.getText().toString().trim();
        String claimant = edtClaimant.getText().toString().trim();
        String desc = edtDesc.getText().toString().trim();
        String location = edtLocation.getText().toString().trim();

        if (id.isEmpty()) { edtId.setError("Required!"); edtId.requestFocus(); return; }
        if (amountStr.isEmpty()) { edtAmount.setError("Required!"); edtAmount.requestFocus(); return; }
        if (date.isEmpty()) { edtDate.setError("Required!"); edtDate.requestFocus(); return; }
        if (claimant.isEmpty()) { edtClaimant.setError("Required!"); edtClaimant.requestFocus(); return; }

        double amount;
        try { amount = Double.parseDouble(amountStr); }
        catch (NumberFormatException e) { edtAmount.setError("Invalid number!"); return; }

        Expense expense = new Expense();
        expense.setId(id);
        expense.setProjectId(projectId);
        expense.setAmount(amount);
        expense.setDate(date);
        expense.setClaimant(claimant);
        expense.setDescription(desc);
        expense.setLocation(location);
        expense.setCurrency(spinCurrency.getSelectedItem().toString());
        expense.setType(spinType.getSelectedItem().toString());
        expense.setPaymentMethod(spinMethod.getSelectedItem().toString());
        expense.setPaymentStatus(spinStatus.getSelectedItem().toString());

        long result = dbHelper.insertExpense(expense);
        if (result != -1) {
            Toast.makeText(this, "Expense Saved!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error Saving Expense! ID might exist.", Toast.LENGTH_LONG).show();
        }
    }
}