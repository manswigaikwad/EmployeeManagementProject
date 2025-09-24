package com.example.employeemanagementproject.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.activities.TaskDetailActivity;
import com.example.employeemanagementproject.adapters.TaskAdapter;
import com.example.employeemanagementproject.models.Task;
import com.example.employeemanagementproject.viewmodels.TaskViewModel;
import com.example.employeemanagementproject.utils.SharedPreferencesManager;
import java.util.ArrayList;
import java.util.List;

public class TaskListFragment extends Fragment implements TaskAdapter.OnTaskClickListener {
    private static final String ARG_FILTER_TYPE = "filter_type";
    private String filterType;
    private TaskViewModel taskViewModel;
    private TaskAdapter taskAdapter;
    private RecyclerView recyclerView;
    private SharedPreferencesManager prefsManager;

    public static TaskListFragment newInstance(String filterType) {
        TaskListFragment fragment = new TaskListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_FILTER_TYPE, filterType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            filterType = getArguments().getString(ARG_FILTER_TYPE);
        }
        taskViewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);
        prefsManager = new SharedPreferencesManager(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_task_list, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerView();
        observeTasks();
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(requireContext(), new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(taskAdapter);
    }

    private void observeTasks() {
        switch (filterType) {
            case "ALL":
                taskViewModel.getAllActiveTasks().observe(getViewLifecycleOwner(),
                    tasks -> taskAdapter.updateTasks(tasks));
                break;
            case "MY_TASKS":
                int currentUserId = prefsManager.getCurrentUserId();
                taskViewModel.getTasksForEmployee(currentUserId).observe(getViewLifecycleOwner(),
                    tasks -> taskAdapter.updateTasks(tasks));
                break;
            case "COMPLETED":
                taskViewModel.getTasksByStatus(Task.STATUS_COMPLETED).observe(getViewLifecycleOwner(),
                    tasks -> taskAdapter.updateTasks(tasks));
                break;
        }
    }

    @Override
    public void onTaskClick(Task task) {
        Intent intent = new Intent(requireContext(), TaskDetailActivity.class);
        intent.putExtra("taskId", task.getId());
        startActivity(intent);
    }
} 