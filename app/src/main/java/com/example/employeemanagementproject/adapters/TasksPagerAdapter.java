package com.example.employeemanagementproject.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.example.employeemanagementproject.fragments.TaskListFragment;

public class TasksPagerAdapter extends FragmentStateAdapter {
    private static final int NUM_PAGES = 3;

    public TasksPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Create a new fragment based on the position
        switch (position) {
            case 0:
                return TaskListFragment.newInstance("ALL");
            case 1:
                return TaskListFragment.newInstance("MY_TASKS");
            case 2:
                return TaskListFragment.newInstance("COMPLETED");
            default:
                throw new IllegalStateException("Unexpected position: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return NUM_PAGES;
    }
} 