package com.example.employeemanagementproject.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.employeemanagementproject.data.dao.TaskDao;
import com.example.employeemanagementproject.models.Task;
import com.example.employeemanagementproject.models.Employee;
import com.example.employeemanagementproject.models.Payslip;
import com.example.employeemanagementproject.viewmodels.PayslipViewModel.Attendance;
import com.example.employeemanagementproject.utils.DateConverter;

@Database(
    entities = {
        Task.class,
        Employee.class,
        Payslip.class,
        Attendance.class
    },
    version = 3,
    exportSchema = true
)
@TypeConverters({DateConverter.class})
public abstract class AppDatabase extends RoomDatabase {
    private static final String DATABASE_NAME = "employee_management_db";
    private static volatile AppDatabase instance;

    // DAOs
    public abstract TaskDao taskDao();
    public abstract EmployeeDao employeeDao();
    public abstract PayslipDao payslipDao();
    public abstract AttendanceDao attendanceDao();

    // Database migration from version 1 to 2
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE tasks ADD COLUMN previousEmployeeId TEXT");
        }
    };

    // Database migration from version 2 to 3
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Create temporary table with correct column types
            database.execSQL(
                "CREATE TABLE tasks_temp (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "employee_id INTEGER NOT NULL, " +
                "previous_employee_id INTEGER, " +
                "title TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "status TEXT NOT NULL, " +
                "priority TEXT NOT NULL, " +
                "due_date INTEGER, " +
                "assigned_date INTEGER, " +
                "completed_date INTEGER)"
            );

            // Copy data from old table to new table
            database.execSQL(
                "INSERT INTO tasks_temp (id, employee_id, previous_employee_id, title, description, " +
                "status, priority, due_date, assigned_date, completed_date) " +
                "SELECT id, CAST(employee_id AS INTEGER), CAST(previous_employee_id AS INTEGER), " +
                "title, description, status, priority, due_date, assigned_date, completed_date " +
                "FROM tasks"
            );

            // Drop old table
            database.execSQL("DROP TABLE tasks");

            // Rename temp table to original name
            database.execSQL("ALTER TABLE tasks_temp RENAME TO tasks");

            // Create necessary indices
            database.execSQL("CREATE INDEX index_tasks_employee_id ON tasks(employee_id)");
            database.execSQL("CREATE INDEX index_tasks_status ON tasks(status)");
        }
    };

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                context.getApplicationContext(),
                AppDatabase.class,
                DATABASE_NAME
            )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration()
            .build();
        }
        return instance;
    }
} 