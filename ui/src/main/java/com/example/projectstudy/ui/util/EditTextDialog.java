package com.example.projectstudy.ui.util;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.example.projectstudy.core.model.TitleRules;
import com.example.projectstudy.ui.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public final class EditTextDialog {

    public interface OnSaveListener {
        void onSave(long id, @NonNull String newTitle);
    }

    private EditTextDialog() {
    }

    public static AlertDialog show(
            @NonNull Context context,
            @StringRes int titleResId,
            long id,
            @Nullable String initialText,
            @StringRes int hintResId,
            @StringRes int errorResId,
            @NonNull OnSaveListener listener
    ) {
        if (id <= 0) {
            return null;
        }

        View dialogView = LayoutInflater.from(context).inflate(R.layout.ui_dialog_edit_text, null);
        TextInputLayout textInputLayout = dialogView.findViewById(R.id.ui_text_input_layout);
        TextInputEditText editText = dialogView.findViewById(R.id.ui_edit_text_input);

        if (hintResId != 0 && textInputLayout != null) {
            textInputLayout.setHint(context.getString(hintResId));
        }

        String startText = initialText != null ? initialText : "";
        if (editText != null) {
            editText.setText(startText);
            editText.setSelection(editText.getText().length());
            editText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (textInputLayout != null) {
                        textInputLayout.setError(null);
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(titleResId)
                .setView(dialogView)
                .setPositiveButton(context.getString(android.R.string.ok), null)
                .setNegativeButton(context.getString(android.R.string.cancel), null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String text = editText != null && editText.getText() != null ? editText.getText().toString() : "";
            String normalized = TitleRules.normalize(text);
            if (normalized == null) {
                if (textInputLayout != null) {
                    textInputLayout.setError(context.getString(errorResId));
                }
            } else {
                if (textInputLayout != null) {
                    textInputLayout.setError(null);
                }
                listener.onSave(id, normalized);
                dialog.dismiss();
            }
        });

        return dialog;
    }
}
