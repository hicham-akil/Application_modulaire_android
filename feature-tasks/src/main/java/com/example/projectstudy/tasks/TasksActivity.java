package com.example.projectstudy.tasks;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectstudy.core.Task;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import javax.inject.Inject;
import javax.inject.Provider;

public class TasksActivity extends AppCompatActivity {

    @Inject
    Provider<TasksViewModel> viewModelProvider;

    private TasksViewModel viewModel;
    private TasksAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tasks);

        View mainView = findViewById(R.id.main_tasks_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.tasks_title);
        }

        TasksComponentProvider provider = (TasksComponentProvider) getApplicationContext();
        provider.tasksComponentFactory().create().inject(this);

        ViewModelProvider.Factory factory = new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                if (modelClass.isAssignableFrom(TasksViewModel.class)) {
                    return (T) viewModelProvider.get();
                }
                throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
            }
        };

        viewModel = new ViewModelProvider(this, factory).get(TasksViewModel.class);

        TextView textTaskCounter = findViewById(R.id.text_task_counter);
        Button buttonClearCompleted = findViewById(R.id.button_clear_completed);
        ChipGroup chipGroupFilter = findViewById(R.id.chip_group_filter);
        EditText editTaskTitle = findViewById(R.id.edit_task_title);
        Button buttonAdd = findViewById(R.id.button_add_task);
        RecyclerView recyclerTasks = findViewById(R.id.recycler_tasks);
        TextView textEmptyTasks = findViewById(R.id.text_empty_tasks);

        if (chipGroupFilter != null) {
            chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.contains(R.id.chip_todo)) {
                    viewModel.setFilter(TasksViewModel.FilterMode.TODO);
                } else if (checkedIds.contains(R.id.chip_done)) {
                    viewModel.setFilter(TasksViewModel.FilterMode.DONE);
                } else {
                    viewModel.setFilter(TasksViewModel.FilterMode.ALL);
                }
            });
        }

        adapter = new TasksAdapter(new TasksAdapter.OnTaskActionListener() {
            @Override
            public void onToggle(Task task) {
                viewModel.toggle(task);
            }

            @Override
            public void onDelete(Task task) {
                viewModel.delete(task.getId());
                if (mainView != null) {
                    Snackbar.make(mainView, R.string.snackbar_task_deleted, Snackbar.LENGTH_LONG)
                            .setAction(R.string.action_undo, v -> viewModel.undo())
                            .show();
                }
            }
        });

        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerTasks.setAdapter(adapter);

        viewModel.getTasks().observe(this, tasks -> {
            adapter.setTasks(tasks);
            if (tasks == null || tasks.isEmpty()) {
                if (textEmptyTasks != null) textEmptyTasks.setVisibility(View.VISIBLE);
                recyclerTasks.setVisibility(View.GONE);
            } else {
                if (textEmptyTasks != null) textEmptyTasks.setVisibility(View.GONE);
                recyclerTasks.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getCounter().observe(this, counterText -> {
            if (textTaskCounter != null) {
                textTaskCounter.setText(counterText);
            }
        });

        viewModel.getHasCompleted().observe(this, hasCompleted -> {
            if (buttonClearCompleted != null) {
                buttonClearCompleted.setVisibility(hasCompleted ? View.VISIBLE : View.GONE);
            }
        });

        if (buttonClearCompleted != null) {
            buttonClearCompleted.setOnClickListener(v -> {
                int count = viewModel.clearCompleted();
                if (mainView != null && count > 0) {
                    Snackbar.make(mainView, getString(R.string.snackbar_tasks_cleared, count), Snackbar.LENGTH_LONG)
                            .show();
                }
            });
        }

        buttonAdd.setOnClickListener(v -> {
            String title = editTaskTitle.getText().toString();
            boolean success = viewModel.add(title);
            if (success) {
                editTaskTitle.setText("");
            } else {
                Toast.makeText(TasksActivity.this, R.string.error_invalid_task, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.reload();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
