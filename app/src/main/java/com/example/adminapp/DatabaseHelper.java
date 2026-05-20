package com.example.adminapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.adminapp.model.Project;
import com.example.adminapp.model.Expense;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ProjectExpense.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE projects (id TEXT PRIMARY KEY, name TEXT, description TEXT, start_date TEXT, end_date TEXT, manager TEXT, status TEXT, budget REAL, special_requirements TEXT, client_info TEXT)");
        db.execSQL("CREATE TABLE expenses (id TEXT PRIMARY KEY, project_id TEXT, amount REAL, date TEXT, currency TEXT, type TEXT, method TEXT, claimant TEXT, payment_status TEXT, description TEXT, location TEXT, FOREIGN KEY(project_id) REFERENCES projects(id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS projects");
        db.execSQL("DROP TABLE IF EXISTS expenses");
        onCreate(db);
    }

    public long insertProject(Project p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("id", p.getId()); v.put("name", p.getName()); v.put("description", p.getDescription());
        v.put("start_date", p.getStartDate()); v.put("end_date", p.getEndDate()); v.put("manager", p.getManager());
        v.put("status", p.getStatus()); v.put("budget", p.getBudget());
        v.put("special_requirements", p.getSpecialRequirements()); v.put("client_info", p.getClientInfo());
        return db.insert("projects", null, v);
    }

    public List<Project> getAllProjects() {
        List<Project> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery("SELECT * FROM projects", null);
        if (c.moveToFirst()) {
            do { list.add(cursorToProject(c)); } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public List<Project> searchProjects(String keyword) {
        List<Project> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery("SELECT * FROM projects WHERE name LIKE ? OR start_date LIKE ?", new String[]{"%"+keyword+"%", "%"+keyword+"%"});
        if (c.moveToFirst()) {
            do { list.add(cursorToProject(c)); } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public Project getProjectById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM projects WHERE id = ?", new String[]{id});
        if (c != null && c.moveToFirst()) {
            Project p = cursorToProject(c);
            p.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
            p.setEndDate(c.getString(c.getColumnIndexOrThrow("end_date")));
            p.setManager(c.getString(c.getColumnIndexOrThrow("manager")));
            p.setSpecialRequirements(c.getString(c.getColumnIndexOrThrow("special_requirements")));
            p.setClientInfo(c.getString(c.getColumnIndexOrThrow("client_info")));
            c.close();
            return p;
        }
        return null;
    }

    public boolean updateProject(Project p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", p.getName()); v.put("description", p.getDescription());
        v.put("start_date", p.getStartDate()); v.put("end_date", p.getEndDate());
        v.put("manager", p.getManager()); v.put("status", p.getStatus()); v.put("budget", p.getBudget());
        v.put("special_requirements", p.getSpecialRequirements()); v.put("client_info", p.getClientInfo());

        int result = db.update("projects", v, "id = ?", new String[]{p.getId()});
        db.close();
        return result > 0;
    }

    public boolean deleteProject(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("expenses", "project_id = ?", new String[]{id});
        int result = db.delete("projects", "id = ?", new String[]{id});
        return result > 0;
    }

    private Project cursorToProject(Cursor c) {
        Project p = new Project();
        p.setId(c.getString(c.getColumnIndexOrThrow("id")));
        p.setName(c.getString(c.getColumnIndexOrThrow("name")));
        p.setStartDate(c.getString(c.getColumnIndexOrThrow("start_date")));
        p.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        p.setBudget(c.getDouble(c.getColumnIndexOrThrow("budget")));
        return p;
    }

    public long insertExpense(Expense e) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("id", e.getId()); v.put("project_id", e.getProjectId()); v.put("amount", e.getAmount());
        v.put("date", e.getDate()); v.put("type", e.getType());
        return db.insert("expenses", null, v);
    }

    public List<Expense> getExpensesByProjectId(String pid) {
        List<Expense> list = new ArrayList<>();
        Cursor c = this.getReadableDatabase().rawQuery("SELECT * FROM expenses WHERE project_id = ?", new String[]{pid});
        if (c.moveToFirst()) {
            do {
                Expense e = new Expense();
                e.setId(c.getString(c.getColumnIndexOrThrow("id")));
                e.setAmount(c.getDouble(c.getColumnIndexOrThrow("amount")));
                e.setDate(c.getString(c.getColumnIndexOrThrow("date")));
                e.setType(c.getString(c.getColumnIndexOrThrow("type")));
                list.add(e);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }
}