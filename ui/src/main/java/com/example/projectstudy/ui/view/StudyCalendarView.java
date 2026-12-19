package com.example.projectstudy.ui.view;

import com.example.projectstudy.ui.R;
import com.example.projectstudy.ui.util.DayDetailBinder;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.example.projectstudy.core.util.ActivityLevel;
import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.core.util.StudyDates;
import com.google.android.material.color.MaterialColors;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StudyCalendarView extends LinearLayout {

    public enum Mode {
        WEEK,
        MONTH
    }

    public interface OnDateSelectedListener {
        void onDateSelected(String dateKey);
    }

    public interface OnMonthChangedListener {
        void onMonthChanged(int year, int month);
    }

    private static final String STATE_SUPER = "super_state";
    private static final String STATE_MODE = "mode";
    private static final String STATE_SELECTED_DATE = "selected_date";
    private static final String STATE_DISPLAY_YEAR = "display_year";
    private static final String STATE_DISPLAY_MONTH = "display_month";

    private Mode mode = Mode.WEEK;
    private String selectedDateKey;
    private int displayYear;
    private int displayMonth; // 1..12
    private int dailyGoalMinutes = 60;
    private final Map<String, DayStudy> studyMap = new HashMap<>();

    private OnDateSelectedListener dateSelectedListener;
    private OnMonthChangedListener monthChangedListener;

    private LinearLayout monthHeader;
    private TextView monthTitleView;
    private ImageButton prevMonthButton;
    private ImageButton nextMonthButton;
    private LinearLayout weekdayHeaderRow;
    private LinearLayout gridContainer;

    public StudyCalendarView(Context context) {
        this(context, null);
    }

    public StudyCalendarView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public StudyCalendarView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(VERTICAL);
        String today = StudyDates.todayKey();
        selectedDateKey = today;
        displayYear = StudyDates.getYear(today);
        displayMonth = StudyDates.getMonth(today);
        initViews(context);
        render();
    }

    private void initViews(Context context) {
        monthHeader = new LinearLayout(context);
        monthHeader.setOrientation(HORIZONTAL);
        monthHeader.setGravity(Gravity.CENTER_VERTICAL);
        int headerBottomMargin = getResources().getDimensionPixelSize(R.dimen.ui_space_md);
        LayoutParams headerParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headerParams.bottomMargin = headerBottomMargin;
        monthHeader.setLayoutParams(headerParams);

        prevMonthButton = createNavButton(context, R.drawable.ui_ic_chevron_left, R.string.ui_cd_prev_month);
        prevMonthButton.setOnClickListener(v -> shiftMonth(-1));

        monthTitleView = new TextView(context);
        LayoutParams titleParams = new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        monthTitleView.setLayoutParams(titleParams);
        monthTitleView.setGravity(Gravity.CENTER);
        monthTitleView.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium);
        Typeface font = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_bold);
        if (font != null) {
            monthTitleView.setTypeface(font);
        }
        monthTitleView.setTextColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface));

        nextMonthButton = createNavButton(context, R.drawable.ui_ic_chevron_right, R.string.ui_cd_next_month);
        nextMonthButton.setOnClickListener(v -> shiftMonth(1));

        monthHeader.addView(prevMonthButton);
        monthHeader.addView(monthTitleView);
        monthHeader.addView(nextMonthButton);
        addView(monthHeader);

        weekdayHeaderRow = new LinearLayout(context);
        weekdayHeaderRow.setOrientation(HORIZONTAL);
        LayoutParams weekdayParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        weekdayParams.bottomMargin = getResources().getDimensionPixelSize(R.dimen.ui_space_xs);
        weekdayHeaderRow.setLayoutParams(weekdayParams);
        addView(weekdayHeaderRow);

        gridContainer = new LinearLayout(context);
        gridContainer.setOrientation(VERTICAL);
        gridContainer.setLayoutParams(new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addView(gridContainer);
    }

    private ImageButton createNavButton(Context context, int iconRes, int contentDescRes) {
        ImageButton btn = new ImageButton(context);
        int size = getResources().getDimensionPixelSize(R.dimen.ui_icon_button_size);
        LayoutParams params = new LayoutParams(size, size);
        btn.setLayoutParams(params);
        btn.setBackgroundResource(R.drawable.ui_bg_circle_button_outlined);
        btn.setImageResource(iconRes);
        btn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int pad = getResources().getDimensionPixelSize(R.dimen.ui_space_sm);
        btn.setPadding(pad, pad, pad, pad);
        btn.setImageTintList(ColorStateList.valueOf(
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface)));
        btn.setContentDescription(context.getString(contentDescRes));
        return btn;
    }

    public void setMode(Mode mode) {
        if (mode != null && this.mode != mode) {
            this.mode = mode;
            render();
        }
    }

    public Mode getMode() {
        return mode;
    }

    public void setMonth(int year, int month) {
        if (month < 1 || month > 12) {
            return;
        }
        this.displayYear = year;
        this.displayMonth = month;
        render();
    }

    public int getDisplayYear() {
        return displayYear;
    }

    public int getDisplayMonth() {
        return displayMonth;
    }

    public void setData(List<DayStudy> days, int dailyGoalMinutes) {
        this.dailyGoalMinutes = Math.max(0, dailyGoalMinutes);
        this.studyMap.clear();
        if (days != null) {
            for (DayStudy day : days) {
                if (day != null && day.getDateKey() != null) {
                    studyMap.put(day.getDateKey(), day);
                }
            }
        }
        render();
    }

    public void setSelectedDateKey(String dateKey) {
        if (dateKey != null && StudyDates.isValidKey(dateKey)) {
            this.selectedDateKey = dateKey;
            render();
        }
    }

    public String getSelectedDateKey() {
        return selectedDateKey;
    }

    public void setOnDateSelectedListener(OnDateSelectedListener listener) {
        this.dateSelectedListener = listener;
    }

    public void setOnMonthChangedListener(OnMonthChangedListener listener) {
        this.monthChangedListener = listener;
    }

    private void shiftMonth(int delta) {
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.clear();
        cal.set(displayYear, displayMonth - 1, 1, 12, 0, 0);
        cal.add(Calendar.MONTH, delta);
        int newYear = cal.get(Calendar.YEAR);
        int newMonth = cal.get(Calendar.MONTH) + 1;

        String today = StudyDates.todayKey();
        int todayYear = StudyDates.getYear(today);
        int todayMonth = StudyDates.getMonth(today);
        if (newYear > todayYear || (newYear == todayYear && newMonth > todayMonth)) {
            return;
        }

        displayYear = newYear;
        displayMonth = newMonth;
        render();
        if (monthChangedListener != null) {
            monthChangedListener.onMonthChanged(displayYear, displayMonth);
        }
    }

    private void render() {
        gridContainer.removeAllViews();
        weekdayHeaderRow.removeAllViews();

        if (mode == Mode.WEEK) {
            monthHeader.setVisibility(GONE);
            weekdayHeaderRow.setVisibility(GONE);
            renderWeek();
        } else {
            monthHeader.setVisibility(VISIBLE);
            weekdayHeaderRow.setVisibility(VISIBLE);
            renderMonth();
        }
    }

    private void renderWeek() {
        Context context = getContext();
        Locale locale = Locale.getDefault();
        String todayKey = StudyDates.todayKey();
        String weekStart = StudyDates.weekStartKey(todayKey, locale);
        if (weekStart == null) {
            return;
        }

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(HORIZONTAL);
        row.setLayoutParams(new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        SimpleDateFormat shortWeekdayFormat = new SimpleDateFormat("EEE", locale);
        LayoutInflater inflater = LayoutInflater.from(context);
        int gap = getResources().getDimensionPixelSize(R.dimen.ui_space_xs);

        for (int i = 0; i < 7; i++) {
            String dateKey = StudyDates.addDays(weekStart, i);
            View cell = inflater.inflate(R.layout.ui_item_calendar_day, row, false);
            cell.setMinimumHeight(getResources().getDimensionPixelSize(R.dimen.ui_calendar_week_day_height));
            LayoutParams cellParams = new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) {
                cellParams.setMarginStart(gap / 2);
            }
            if (i < 6) {
                cellParams.setMarginEnd(gap / 2);
            }
            cell.setLayoutParams(cellParams);

            Date date = StudyDates.toDate(dateKey);
            String shortDay = date != null ? shortWeekdayFormat.format(date) : "";
            bindDayCell(cell, dateKey, shortDay, todayKey, true);
            row.addView(cell);
        }
        gridContainer.addView(row);
    }

    private void renderMonth() {
        Context context = getContext();
        Locale locale = Locale.getDefault();
        String todayKey = StudyDates.todayKey();
        int todayYear = StudyDates.getYear(todayKey);
        int todayMonth = StudyDates.getMonth(todayKey);

        Calendar titleCal = Calendar.getInstance(locale);
        titleCal.clear();
        titleCal.set(displayYear, displayMonth - 1, 1, 12, 0, 0);
        SimpleDateFormat titleFormat = new SimpleDateFormat("LLLL yyyy", locale);
        String titleText = titleFormat.format(titleCal.getTime());
        if (!titleText.isEmpty()) {
            titleText = titleText.substring(0, 1).toUpperCase(locale) + titleText.substring(1);
        }
        monthTitleView.setText(titleText);

        boolean isCurrentOrFutureMonth = displayYear > todayYear
                || (displayYear == todayYear && displayMonth >= todayMonth);
        nextMonthButton.setEnabled(!isCurrentOrFutureMonth);
        nextMonthButton.setAlpha(isCurrentOrFutureMonth ? 0.35f : 1f);

        // Weekday header row
        Calendar weekdayCal = Calendar.getInstance(locale);
        int firstDayOfWeek = weekdayCal.getFirstDayOfWeek();
        SimpleDateFormat initialFormat = new SimpleDateFormat("EEEEE", locale);
        int mutedColor = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant);
        for (int i = 0; i < 7; i++) {
            int dayOfWeek = ((firstDayOfWeek - 1 + i) % 7) + 1;
            weekdayCal.set(Calendar.DAY_OF_WEEK, dayOfWeek);
            TextView tv = new TextView(context);
            tv.setLayoutParams(new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            tv.setGravity(Gravity.CENTER);
            tv.setText(initialFormat.format(weekdayCal.getTime()).toUpperCase(locale));
            tv.setTextAppearance(R.style.TextAppearance_StudyHub_Caption);
            tv.setTextColor(mutedColor);
            Typeface medium = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_semibold);
            if (medium != null) {
                tv.setTypeface(medium);
            }
            weekdayHeaderRow.addView(tv);
        }

        // Compute leading empty offset
        Calendar firstOfMonth = Calendar.getInstance(locale);
        firstOfMonth.clear();
        firstOfMonth.set(displayYear, displayMonth - 1, 1, 12, 0, 0);
        int startDayOfWeek = firstOfMonth.get(Calendar.DAY_OF_WEEK);
        int offset = (startDayOfWeek - firstDayOfWeek + 7) % 7;
        int daysInMonth = StudyDates.daysInMonth(displayYear, displayMonth);
        String monthStartKey = StudyDates.monthStartKey(displayYear, displayMonth);

        LayoutInflater inflater = LayoutInflater.from(context);
        int rowSpacing = getResources().getDimensionPixelSize(R.dimen.ui_space_xs);

        for (int r = 0; r < 6; r++) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(HORIZONTAL);
            LayoutParams rowParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) {
                rowParams.topMargin = rowSpacing;
            }
            row.setLayoutParams(rowParams);

            for (int c = 0; c < 7; c++) {
                int index = r * 7 + c - offset;
                View cell = inflater.inflate(R.layout.ui_item_calendar_day, row, false);
                if (index < 0 || index >= daysInMonth) {
                    cell.setVisibility(INVISIBLE);
                    cell.setClickable(false);
                    cell.setFocusable(false);
                } else {
                    String dateKey = StudyDates.addDays(monthStartKey, index);
                    bindDayCell(cell, dateKey, null, todayKey, false);
                }
                row.addView(cell);
            }
            gridContainer.addView(row);
        }
    }

    private void bindDayCell(View cell,
                             String dateKey,
                             @Nullable String shortWeekday,
                             String todayKey,
                             boolean weekMode) {
        TextView weekdayView = cell.findViewById(R.id.ui_day_weekday);
        TextView numberView = cell.findViewById(R.id.ui_day_number);
        View dotView = cell.findViewById(R.id.ui_day_dot);

        DayStudy study = studyMap.get(dateKey);
        int minutes = study != null ? study.getMinutes() : 0;
        int sessions = study != null ? study.getSessions() : 0;
        int level = ActivityLevel.of(minutes, dailyGoalMinutes);
        boolean isSelected = dateKey.equals(selectedDateKey);
        boolean isToday = dateKey.equals(todayKey);
        boolean isFuture = StudyDates.isFuture(dateKey);

        int colorPrimary = MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary);
        int colorOnPrimary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnPrimary);
        int colorOnSurface = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface);
        int colorOnSurfaceVariant = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant);

        int fillColor = Color.TRANSPARENT;
        int textColor = colorOnSurface;
        int weekdayColor = colorOnSurfaceVariant;
        int dotColor = colorPrimary;

        if (isSelected) {
            fillColor = colorPrimary;
            textColor = colorOnPrimary;
            weekdayColor = colorOnPrimary;
            dotColor = colorOnPrimary;
        } else if (level == 1) {
            fillColor = MaterialColors.getColor(this, R.attr.uiActivityLevel1);
        } else if (level == 2) {
            fillColor = MaterialColors.getColor(this, R.attr.uiActivityLevel2);
        } else if (level == 3) {
            fillColor = MaterialColors.getColor(this, R.attr.uiActivityLevel3);
        } else if (level == 4) {
            fillColor = MaterialColors.getColor(this, R.attr.uiActivityLevel4);
            textColor = MaterialColors.getColor(this, R.attr.uiOnActivityHigh);
            weekdayColor = textColor;
            dotColor = textColor;
        }

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(weekMode
                ? getResources().getDimension(R.dimen.ui_radius_input)
                : getResources().getDimension(R.dimen.ui_radius_pill));
        bg.setColor(fillColor);
        if (isToday && !isSelected) {
            bg.setStroke(Math.max(1, Math.round(getResources().getDimension(R.dimen.ui_stroke_today))), colorPrimary);
        }
        cell.setBackground(bg);

        if (weekMode && shortWeekday != null) {
            weekdayView.setVisibility(VISIBLE);
            weekdayView.setText(shortWeekday);
            weekdayView.setTextColor(weekdayColor);
        } else {
            weekdayView.setVisibility(GONE);
        }

        numberView.setText(String.valueOf(StudyDates.getDayOfMonth(dateKey)));
        numberView.setTextColor(textColor);
        Typeface numberFont = ResourcesCompat.getFont(getContext(),
                (isSelected || isToday || level >= 3) ? R.font.plus_jakarta_sans_bold : R.font.plus_jakarta_sans_medium);
        if (numberFont != null) {
            numberView.setTypeface(numberFont);
        }

        if (sessions > 0) {
            dotView.setVisibility(VISIBLE);
            dotView.setBackgroundTintList(ColorStateList.valueOf(dotColor));
        } else {
            dotView.setVisibility(INVISIBLE);
        }

        cell.setSelected(isSelected);
        cell.setAlpha(isFuture ? 0.35f : 1f);
        cell.setClickable(!isFuture);
        cell.setFocusable(!isFuture);

        String longDate = DayDetailBinder.formatLongDate(dateKey);
        String desc = minutes > 0
                ? getContext().getString(R.string.ui_cd_calendar_day_minutes, longDate, minutes)
                : getContext().getString(R.string.ui_cd_calendar_day_empty, longDate);
        if (isSelected) {
            desc = getContext().getString(R.string.ui_cd_calendar_day_selected, desc);
        }
        cell.setContentDescription(desc);

        if (!isFuture) {
            cell.setOnClickListener(v -> {
                selectedDateKey = dateKey;
                render();
                if (dateSelectedListener != null) {
                    dateSelectedListener.onDateSelected(dateKey);
                }
            });
        } else {
            cell.setOnClickListener(null);
        }
    }

    @Nullable
    @Override
    protected Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable(STATE_SUPER, super.onSaveInstanceState());
        bundle.putString(STATE_MODE, mode.name());
        bundle.putString(STATE_SELECTED_DATE, selectedDateKey);
        bundle.putInt(STATE_DISPLAY_YEAR, displayYear);
        bundle.putInt(STATE_DISPLAY_MONTH, displayMonth);
        return bundle;
    }

    @Override
    protected void onRestoreInstanceState(Parcelable state) {
        if (state instanceof Bundle) {
            Bundle bundle = (Bundle) state;
            String modeName = bundle.getString(STATE_MODE);
            if (modeName != null) {
                try {
                    mode = Mode.valueOf(modeName);
                } catch (IllegalArgumentException ignored) {
                    mode = Mode.WEEK;
                }
            }
            String savedDate = bundle.getString(STATE_SELECTED_DATE);
            if (savedDate != null && StudyDates.isValidKey(savedDate)) {
                selectedDateKey = savedDate;
            }
            displayYear = bundle.getInt(STATE_DISPLAY_YEAR, displayYear);
            displayMonth = bundle.getInt(STATE_DISPLAY_MONTH, displayMonth);
            super.onRestoreInstanceState(bundle.getParcelable(STATE_SUPER));
            render();
        } else {
            super.onRestoreInstanceState(state);
        }
    }
}
