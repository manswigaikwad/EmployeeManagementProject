package com.example.employeemanagementproject.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.database.DatabaseHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class LeaveStatusActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private ListView leaveListView;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Set the layout file that now contains the ListView with id leaveListView
        setContentView(R.layout.activity_leave_status);

        // Setup toolbar if needed (optional if your layout includes a Toolbar)

        // Initialize views
        leaveListView = findViewById(R.id.leaveListView);
        databaseHelper = new DatabaseHelper(this);
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

        loadLeaveStatus();
    }

    private void loadLeaveStatus() {
        int userId = getSharedPreferences("EMS", MODE_PRIVATE)
                .getInt("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ArrayList<String> leaveStatusList = databaseHelper.getUserLeaveStatus(userId);

        if (leaveStatusList.isEmpty()) {
            Toast.makeText(this, "No leave records found", Toast.LENGTH_SHORT).show();
        } else {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_list_item_1, leaveStatusList);
            leaveListView.setAdapter(adapter);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
