package com.example.employeemanagementproject.database;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.employeemanagementproject.models.Task;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EmployeeDB";
    private static final int DATABASE_VERSION = 4;
    private static final String TAG = "DatabaseHelper";

    // Table Names
    public static final String TABLE_EMPLOYEES = "employees";
    public static final String TABLE_ATTENDANCE = "attendance";
    public static final String TABLE_LEAVES = "leaves";
    public static final String TABLE_TASKS = "tasks";
    public static final String TABLE_SALARY = "salary";
    public static final String TABLE_LEAVE_APPLICATIONS = "leave_applications";

    // Common column names
    public static final String KEY_ID = "id";
    public static final String KEY_CREATED_AT = "created_at";

    // Employees Table Columns
    public static final String KEY_NAME = "name";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_PHONE = "phone";
    public static final String KEY_ADDRESS = "address";
    public static final String KEY_DEPARTMENT = "department";
    public static final String KEY_DESIGNATION = "designation";
    public static final String KEY_JOIN_DATE = "join_date";
    public static final String KEY_PASSWORD = "password";
    public static final String KEY_ROLE = "role";

    // Attendance table columns
    public static final String KEY_EMPLOYEE_ID = "employee_id";
    public static final String KEY_DATE = "date";
    public static final String KEY_STATUS = "status";
    public static final String KEY_CHECK_IN = "check_in";
    public static final String KEY_CHECK_OUT = "check_out";
    public static final String KEY_TIME = "time";

    // Leave Applications Table Columns
    public static final String KEY_LEAVE_ID = "leave_id";
    public static final String KEY_LEAVE_TYPE = "leave_type";
    public static final String KEY_START_DATE = "start_date";
    public static final String KEY_END_DATE = "end_date";
    public static final String KEY_REASON = "reason";
    public static final String KEY_APPLIED_DATE = "applied_date";

    // Create table statements
    private static final String CREATE_TABLE_EMPLOYEES = "CREATE TABLE IF NOT EXISTS " + TABLE_EMPLOYEES +
            "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            KEY_NAME + " TEXT," +
            KEY_EMAIL + " TEXT UNIQUE," +
            KEY_PHONE + " TEXT," +
            KEY_ADDRESS + " TEXT," +
            KEY_DEPARTMENT + " TEXT," +
            KEY_DESIGNATION + " TEXT," +
            KEY_JOIN_DATE + " TEXT," +
            KEY_PASSWORD + " TEXT," +
            KEY_ROLE + " TEXT," +
            KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";

    private static final String CREATE_TABLE_ATTENDANCE = "CREATE TABLE IF NOT EXISTS " + TABLE_ATTENDANCE +
            "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            KEY_EMPLOYEE_ID + " INTEGER," +
            KEY_DATE + " TEXT," +
            KEY_STATUS + " TEXT," +
            KEY_CHECK_IN + " TEXT," +
            KEY_CHECK_OUT + " TEXT," +
            KEY_TIME + " INTEGER," +
            "FOREIGN KEY(" + KEY_EMPLOYEE_ID + ") REFERENCES " + TABLE_EMPLOYEES + "(" + KEY_ID + ") ON DELETE CASCADE)";

    private static final String CREATE_TABLE_LEAVES = "CREATE TABLE IF NOT EXISTS " + TABLE_LEAVES +
            "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            "employee_id INTEGER," +
            "start_date TEXT," +
            "end_date TEXT," +
            "reason TEXT," +
            "status TEXT," +
            "type TEXT," +
            "FOREIGN KEY(employee_id) REFERENCES " + TABLE_EMPLOYEES + "(id))";

    private static final String CREATE_TABLE_TASKS = "CREATE TABLE IF NOT EXISTS " + TABLE_TASKS +
            "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            "employee_id INTEGER NOT NULL," +
            "previous_employee_id INTEGER," +
            "title TEXT NOT NULL," +
            "description TEXT NOT NULL," +
            "status TEXT NOT NULL," +
            "priority TEXT NOT NULL," +
            "due_date INTEGER," +
            "assigned_date INTEGER," +
            "completed_date INTEGER," +
            "FOREIGN KEY(employee_id) REFERENCES " + TABLE_EMPLOYEES + "(id) ON DELETE CASCADE)";

    private static final String CREATE_TABLE_SALARY = "CREATE TABLE IF NOT EXISTS " + TABLE_SALARY +
            "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            "employee_id INTEGER," +
            "month TEXT," +
            "year TEXT," +
            "basic_salary REAL," +
            "allowances REAL," +
            "deductions REAL," +
            "net_salary REAL," +
            "payment_status TEXT," +
            "payment_date TEXT," +
            "FOREIGN KEY(employee_id) REFERENCES " + TABLE_EMPLOYEES + "(id))";

    private static final String CREATE_LEAVE_APPLICATIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_LEAVE_APPLICATIONS +
            "(" + KEY_LEAVE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            KEY_ID + " INTEGER," +
            KEY_LEAVE_TYPE + " TEXT," +
            KEY_START_DATE + " INTEGER," +
            KEY_END_DATE + " INTEGER," +
            KEY_REASON + " TEXT," +
            KEY_STATUS + " TEXT," +
            KEY_APPLIED_DATE + " INTEGER," +
            "FOREIGN KEY(" + KEY_ID + ") REFERENCES " + TABLE_EMPLOYEES + "(" + KEY_ID + ") ON DELETE CASCADE)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL("PRAGMA foreign_keys=ON");
            db.execSQL(CREATE_TABLE_EMPLOYEES);
            db.execSQL(CREATE_TABLE_ATTENDANCE);
            db.execSQL(CREATE_TABLE_LEAVES);
            db.execSQL(CREATE_TABLE_TASKS);
            db.execSQL(CREATE_TABLE_SALARY);
            db.execSQL(CREATE_LEAVE_APPLICATIONS_TABLE);
            Log.d(TAG, "Database tables created successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error creating tables: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL("PRAGMA foreign_keys=ON");
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SALARY);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_LEAVES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_LEAVE_APPLICATIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMPLOYEES);
            onCreate(db);
            Log.d(TAG, "Database upgraded from " + oldVersion + " to " + newVersion);
        } catch (Exception e) {
            Log.e(TAG, "Error upgrading database: " + e.getMessage());
        }
    }

    public void recreateAttendanceTable(SQLiteDatabase db) {
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
            db.execSQL(CREATE_TABLE_ATTENDANCE);
            Log.d(TAG, "Attendance table recreated successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error recreating attendance table: " + e.getMessage());
        }
    }

    public void ensureAttendanceTable() {
        SQLiteDatabase db = getWritableDatabase();
        try {
            db.execSQL("PRAGMA foreign_keys=ON");
            Cursor cursor = db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                    new String[]{TABLE_ATTENDANCE}
            );

            boolean tableExists = cursor != null && cursor.getCount() > 0;
            if (cursor != null) cursor.close();

            if (!tableExists) {
                db.execSQL(CREATE_TABLE_ATTENDANCE);
                Log.d(TAG, "Attendance table created");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error ensuring attendance table: " + e.getMessage());
            recreateAttendanceTable(db);
        }
    }

    public long insertLeaveApplication(int employeeId, String leaveType, long startDate, long endDate, String reason, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(KEY_ID, employeeId);
        values.put(KEY_LEAVE_TYPE, leaveType);
        values.put(KEY_START_DATE, startDate);
        values.put(KEY_END_DATE, endDate);
        values.put(KEY_REASON, reason);
        values.put(KEY_STATUS, status);
        values.put(KEY_APPLIED_DATE, System.currentTimeMillis());

        try {
            return db.insertOrThrow(TABLE_LEAVE_APPLICATIONS, null, values);
        } catch (Exception e) {
            Log.e(TAG, "Error inserting leave application: " + e.getMessage());
            return -1;
        }
    }

    public Cursor getLeaveApplications(int employeeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_LEAVE_APPLICATIONS, null, KEY_ID + "=?", new String[]{String.valueOf(employeeId)}, null, null, KEY_APPLIED_DATE + " DESC");
    }

    // ✅ Your new method: Get Leave Status for User
    public ArrayList<String> getUserLeaveStatus(int userId) {
        ArrayList<String> leaveList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT leave_type, start_date, end_date, status FROM " + TABLE_LEAVE_APPLICATIONS + " WHERE " + KEY_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        if (cursor.moveToFirst()) {
            do {
                String leaveType = cursor.getString(0);
                long fromMillis = cursor.getLong(1);
                long toMillis = cursor.getLong(2);
                String status = cursor.getString(3);

                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                String fromDate = dateFormat.format(fromMillis);
                String toDate = dateFormat.format(toMillis);

                String info = leaveType + "\nFrom: " + fromDate + " To: " + toDate + "\nStatus: " + status;
                leaveList.add(info);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return leaveList;
    }
}
