package com.example.employeemanagementproject.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.models.Task;
import com.google.android.material.card.MaterialCardView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private List<Task> taskList;
    private Context context;
    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public TaskAdapter(Context context, List<Task> taskList, OnTaskClickListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        
        holder.tvTaskTitle.setText(task.getTitle());
        holder.tvTaskDescription.setText(task.getDescription());
        holder.tvTaskStatus.setText(task.getStatus());
        holder.tvTaskPriority.setText(task.getPriority());
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        holder.tvDueDate.setText("Due: " + dateFormat.format(task.getDueDate()));

        // Set priority color
        int priorityColor;
        switch (task.getPriority()) {
            case Task.PRIORITY_HIGH:
                priorityColor = context.getColor(R.color.priority_high);
                break;
            case Task.PRIORITY_MEDIUM:
                priorityColor = context.getColor(R.color.priority_medium);
                break;
            default:
                priorityColor = context.getColor(R.color.priority_low);
        }
        holder.tvTaskPriority.setTextColor(priorityColor);

        // Set status background
        int statusBackground;
        switch (task.getStatus()) {
            case Task.STATUS_COMPLETED:
                statusBackground = R.drawable.bg_status_completed;
                break;
            case Task.STATUS_IN_PROGRESS:
                statusBackground = R.drawable.bg_status_in_progress;
                break;
            case Task.STATUS_REASSIGNED:
                statusBackground = R.drawable.bg_status_reassigned;
                break;
            default:
                statusBackground = R.drawable.bg_status_pending;
        }
        holder.tvTaskStatus.setBackgroundResource(statusBackground);

        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList != null ? taskList.size() : 0;
    }

    public void updateTasks(List<Task> newTasks) {
        this.taskList = newTasks;
        notifyDataSetChanged();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvTaskTitle;
        TextView tvTaskDescription;
        TextView tvTaskStatus;
        TextView tvTaskPriority;
        TextView tvDueDate;

        TaskViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvTaskDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvTaskStatus = itemView.findViewById(R.id.tvTaskStatus);
            tvTaskPriority = itemView.findViewById(R.id.tvTaskPriority);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
        }
    }
} 