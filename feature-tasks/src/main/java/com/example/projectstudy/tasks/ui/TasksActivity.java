package com.example.projectstudy.tasks.ui;

import com.example.projectstudy.tasks.R;
import com.example.projectstudy.tasks.di.TasksComponentProvider;
import com.example.projectstudy.tasks.viewmodel.TasksViewModel;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectstudy.core.model.Destination;
import com.example.projectstudy.core.model.Task;
import com.example.projectstudy.core.navigation.Navigator;
import com.example.projectstudy.ui.nav.BottomNavBinder;
import com.example.projectstudy.ui.util.EditTextDialog;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import javax.inject.Inject;
import javax.inject.Provider;

public class TasksActivity extends AppCompatActivity {

    private static final String KEY_EDITING_ID = "key_editing_task_id";
    private static final String KEY_EDITING_DRAFT = "key_editing_task_draft";

    @Inject
    Provider<TasksViewModel> viewModelProvider;

    @Inject
    Navigator navigator;

    private TasksViewModel viewModel;
    private TasksAdapter adapter;
    private AlertDialog activeDialog;

    private long editingTaskId = -1L;
    private String editingTaskDraft = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tasks);

        View mainView = findViewById(R.id.main_tasks_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_screen_padding) + systemBars.left,
                        getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_space_lg) + systemBars.top,
                        getResources().getDimensionPixelSize(com.example.projectstudy.ui.R.dimen.ui_screen_padding) + systemBars.right,
                        0
                );
                return insets;
            });
        }

        TasksComponentProvider provider = (TasksComponentProvider) getApplicationContext();
        provider.tasksComponentFactory().create().inject(this);

        BottomNavBinder.bind(this, Destination.TASKS, navigator);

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
        View buttonAdd = findViewById(R.id.button_add_task);
        RecyclerView recyclerTasks = findViewById(R.id.recycler_tasks);
        View emptyState = findViewById(R.id.text_empty_tasks);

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
            public void onEdit(Task task) {
                showEditDialog(task.getId(), task.getTitle());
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
                if (emptyState != null) emptyState.setVisibility(View.VISIBLE);
                recyclerTasks.setVisibility(View.GONE);
            } else {
                if (emptyState != null) emptyState.setVisibility(View.GONE);
                recyclerTasks.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getCounter().observe(this, counter -> {
            if (textTaskCounter != null && counter != null) {
                textTaskCounter.setText(getString(R.string.tasks_counter_format, counter.done, counter.total));
            }
        });

        viewModel.getHasCompleted().observe(this, hasCompleted -> {
            if (buttonClearCompleted != null) {
                buttonClearCompleted.setVisibility(hasCompleted ? View.VISIBLE : View.GONE);
            }
        });

        viewModel.getClearedCompletedEvent().observe(this, count -> {
            if (count == null || count <= 0) return;
            if (mainView != null) {
                String message = getResources().getQuantityString(R.plurals.snackbar_tasks_cleared, count, count);
                Snackbar.make(mainView, message, Snackbar.LENGTH_LONG).show();
            }
            viewModel.clearCompletedEvent();
        });

        viewModel.getErrorEvent().observe(this, errorResId -> {
            if (errorResId != null && errorResId != 0) {
                if (mainView != null) {
                    Snackbar.make(mainView, errorResId, Snackbar.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, errorResId, Toast.LENGTH_SHORT).show();
                }
                viewModel.clearErrorEvent();
            }
        });

        if (buttonClearCompleted != null) {
            buttonClearCompleted.setOnClickListener(v -> showClearCompletedDialog());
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

        if (savedInstanceState != null) {
            editingTaskId = savedInstanceState.getLong(KEY_EDITING_ID, -1L);
            editingTaskDraft = savedInstanceState.getString(KEY_EDITING_DRAFT, null);
            if (editingTaskId > 0) {
                showEditDialog(editingTaskId, editingTaskDraft);
            }
        }
    }

    private void showEditDialog(long id, String initialText) {
        if (id <= 0) {
            return;
        }
        editingTaskId = id;
        editingTaskDraft = initialText;

        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }

        activeDialog = EditTextDialog.show(
                this,
                R.string.dialog_edit_task_title,
                id,
                initialText,
                R.string.hint_enter_task,
                R.string.error_invalid_task,
                (taskId, newTitle) -> {
                    editingTaskId = -1L;
                    editingTaskDraft = null;
                    viewModel.update(taskId, newTitle);
                }
        );
    }

    private void showClearCompletedDialog() {
        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }
        activeDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_clear_completed_title)
                .setMessage(R.string.dialog_clear_completed_message)
                .setPositiveButton(R.string.dialog_confirm_delete, (dialog, which) -> viewModel.clearCompleted())
                .setNegativeButton(R.string.dialog_cancel, null)
                .create();
        activeDialog.show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (activeDialog != null && activeDialog.isShowing() && editingTaskId > 0) {
            TextInputEditText input = activeDialog.findViewById(com.example.projectstudy.ui.R.id.ui_edit_text_input);
            String currentDraft = input != null && input.getText() != null ? input.getText().toString() : editingTaskDraft;
            outState.putLong(KEY_EDITING_ID, editingTaskId);
            outState.putString(KEY_EDITING_DRAFT, currentDraft);
        }
    }

    @Override
    protected void onDestroy() {
        if (activeDialog != null && activeDialog.isShowing()) {
            activeDialog.dismiss();
        }
        activeDialog = null;
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
