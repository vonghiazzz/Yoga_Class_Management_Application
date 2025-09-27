package com.example.a1786_coursework.view.fragment;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DatePickerFragment extends DialogFragment {
    private EditText dateInput;
    private String dateFormat;
    private List<String> selectedDates;
    private boolean isSingleDate;

    public DatePickerFragment(EditText dateInput, String dateFormat, List<String> selectedDates, boolean isSingleDate) {
        this.dateInput = dateInput;
        this.dateFormat = dateFormat;
        this.selectedDates = selectedDates != null ? selectedDates : new ArrayList<>();
        this.isSingleDate = isSingleDate;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(getActivity(), null, year, month, day);

        // Nút "Add Date" để thêm ngày mà không đóng dialog
        dialog.setButton(DatePickerDialog.BUTTON_POSITIVE, "Add Date", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                addDate(dialog.getDatePicker().getYear(), dialog.getDatePicker().getMonth(), dialog.getDatePicker().getDayOfMonth());
                dateInput.setText(TextUtils.join(", ", selectedDates));

            }
        });

        return dialog;
    }

    // Hàm để thêm ngày vào danh sách `selectedDates`
    private void addDate(int year, int month, int day) {
        Calendar selectedDate = Calendar.getInstance();
        selectedDate.set(year, month, day);
        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat, Locale.getDefault());
        String formattedDate = sdf.format(selectedDate.getTime());

        // Thêm ngày vào danh sách nếu chưa có
        if (!selectedDates.contains(formattedDate)) {
            selectedDates.add(formattedDate);
        }
    }
}
