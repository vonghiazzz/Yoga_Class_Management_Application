package com.example.a1786_coursework.view.fragment;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import com.example.a1786_coursework.Database.Database;
import com.example.a1786_coursework.view.adapter.CourseAdapter;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Type;
import com.example.a1786_coursework.model.Course;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


public class CourseFragment extends Fragment implements CourseAdapter.OnYogaClassListener {
    private RecyclerView recyclerView;
    private CourseAdapter adapter;
    private List<Course> courses;
    private List<Course> allCourses;
    private EditText searchInput;
    private List<Type> types;
    private Database database;
    private List<String> selectedDates = new ArrayList<>();
    public CourseFragment() {}
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        courses = new ArrayList<>();
        allCourses = new ArrayList<>();
        types = new ArrayList<>();
        database = new Database(getActivity());
        types.addAll(database.getAllTypes());
        if (types.isEmpty()) {
            Toast.makeText(getActivity(), "No types available. Please add types first.", Toast.LENGTH_SHORT).show();
            return;
        }
        allCourses = database.getAllCourses();
        if (allCourses.isEmpty()) {
            Toast.makeText(getActivity(), "No courses available.", Toast.LENGTH_SHORT).show();
        }
        Log.d("CourseFragment:","Size: "+ allCourses.size());
        courses.addAll(allCourses);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_course, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CourseAdapter(courses, this);
        recyclerView.setAdapter(adapter);
        searchInput = view.findViewById(R.id.searchInput);
        Button addClassButton = view.findViewById(R.id.addClassButton);
        addClassButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddClassDialog();
            }
        });
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                searchCourse(query);
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        return view;
    }
    private void showAddClassDialog() {
        selectedDates.clear();
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.CustomDialogTheme);
        builder.setTitle("Add Yoga Course");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_course, null);
        builder.setView(dialogView);
        Spinner dayOfWeekSpinner = dialogView.findViewById(R.id.dayOfWeekSpinner);
        Spinner typeSpinner = dialogView.findViewById(R.id.typeSpinner);
        EditText startHourInput = dialogView.findViewById(R.id.startHourInput);
        EditText startMinuteInput = dialogView.findViewById(R.id.startMinuteInput);
        EditText durationInput = dialogView.findViewById(R.id.duration);
        EditText desInput = dialogView.findViewById(R.id.des);
        EditText priceInput = dialogView.findViewById(R.id.price);
        EditText ageInput = dialogView.findViewById(R.id.age);
        EditText spotsLeftInput = dialogView.findViewById(R.id.spotsLeftInput);
        ArrayAdapter<String> dayOfWeekAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, getResources().getStringArray(R.array.days_of_week));
        dayOfWeekAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dayOfWeekSpinner.setAdapter(dayOfWeekAdapter);
        ArrayAdapter<Type> typeAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);
        builder.setPositiveButton("Save", null);
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            String startHour = startHourInput.getText().toString().trim();
                            String startMinute = startMinuteInput.getText().toString().trim();
                            String dayOfWeekString = dayOfWeekSpinner.getSelectedItem().toString();
                            String des = desInput.getText().toString();
                            String duration = durationInput.getText().toString();
                            int age = Integer.parseInt(ageInput.getText().toString());
                            float price = Float.parseFloat(priceInput.getText().toString());
                            int spotsLeft = Integer.parseInt(spotsLeftInput.getText().toString());
                            Type selectedType = (Type) typeSpinner.getSelectedItem();
                            String levelString;
                            if (age < 18) {
                                levelString = "BEGINNER";
                            } else if (age >= 18 && age <= 40) {
                                levelString = "INTERMEDIATE";
                            } else {
                                levelString = "ADVANCED";
                            }
                            String title = selectedType.getName() + " " + levelString;
                            Log.d("DEBUG", "Ttitle: "+title);
                            int dayOfWeek = getDayOfWeekInt(dayOfWeekString);
                            String startTime = String.format("%02d:%02d", Integer.parseInt(startHour), Integer.parseInt(startMinute));
                            if (validateInputFields(title, startTime, dayOfWeekString,startHourInput, startMinuteInput, durationInput, desInput, priceInput, ageInput, spotsLeftInput, typeSpinner,"", false)) {
                                    String confirmationMessage = String.format("Are you sure you want to add this course?\n\n" +
                                                    "\t\tDay: %s\n" +
                                                    "\t\tTime: %s\n" +
                                                    "\t\tDuration: %s\n" +
                                                    "\t\tDescription: %s\n" +
                                                    "\t\tPrice: %.2f\n" +
                                                    "\t\tAge: %d\n" +
                                                    "\t\tSpots Left: %d\n" +
                                                    "\t\tType: %s",
                                            dayOfWeekString, startTime, duration, des, price, age, spotsLeft, selectedType.getName());
                                    new AlertDialog.Builder(getContext())
                                            .setTitle("Confirm add course")
                                            .setMessage(confirmationMessage)
                                            .setPositiveButton("Yes", (dialog1, which1) -> {
                                                Course newCourse = new Course(title, dayOfWeek, startTime, duration, selectedType, spotsLeft, price, age, des);
                                                database.addCourse(newCourse, levelString);
                                                allCourses.add(newCourse);
                                                courses.clear();
                                                courses.addAll(allCourses);
                                                adapter.notifyDataSetChanged();
                                                Toast.makeText(getActivity(), "Add course successfully", Toast.LENGTH_SHORT).show();
                                                dialog.dismiss();
                                            })
                                            .setNegativeButton("No", (dialog12, which12) -> dialog12.dismiss())
                                            .show();
                        }
                        } catch (NumberFormatException e) {
                            Log.e("DEBUG CourseFragment", "Exception: ", e);
                            Toast.makeText(getActivity(), "Please enter a valid number for capacity, time, duration, price, age.", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Log.e("DEBUG CourseFragment", "Exception: ", e);
                            Toast.makeText(getActivity(), "An error occurred while adding the course. Please try again.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
        dialog.show();
    }
    private int getDayOfWeekInt(String dayOfWeek) {
        switch (dayOfWeek) {
            case "Monday": return 1;
            case "Tuesday": return 2;
            case "Wednesday": return 3;
            case "Thursday": return 4;
            case "Friday": return 5;
            case "Saturday": return 6;
            case "Sunday": return 7;
            default: return 0;
        }
    }
    private boolean validateInputFields(String title,String startTime,String dayOfWeekString,EditText startHourInput, EditText startMinuteInput, EditText durationInput,
                                        EditText desInput, EditText priceInput, EditText ageInput, EditText spotsLeftInput, Spinner typeSpinner, String courseId,boolean isEditMode) {
        if (!isEditMode) {
            boolean checkCourse = database.checkCourseIdExists(String.valueOf(courseId));
            if (checkCourse) {
                Toast.makeText(getActivity(), "Course already exists .", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        if (database.checkCourseUniqueFieldsExist(title, dayOfWeekString, startTime, courseId)) {
            Toast.makeText(getActivity(), "Course already exists .", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (desInput.getText().toString().trim().isEmpty()) {
            desInput.setError("Description is required.");
            return false;
        }
        String startHourStr = startHourInput.getText().toString().trim();
        if (startHourStr.isEmpty()) {
            startHourInput.setError("Start hour is required.");
            return false;
        }
        String startMinuteStr = startMinuteInput.getText().toString().trim();
        if (startMinuteStr.isEmpty()) {
            startMinuteInput.setError("Start minute is required.");
            return false;
        }
        String durationStr = durationInput.getText().toString().trim();
        if (durationStr.isEmpty()) {
            durationInput.setError("Duration is required.");
            return false;
        }
        String priceStr = priceInput.getText().toString().trim();
        if (priceStr.isEmpty()) {
            priceInput.setError("Price is required.");
            return false;
        }
        String ageStr = ageInput.getText().toString().trim();
        if (ageStr.isEmpty()) {
            ageInput.setError("Age is required.");
            return false;
        }
        String spotsLeftStr = spotsLeftInput.getText().toString().trim();
        if (spotsLeftStr.isEmpty()) {
            spotsLeftInput.setError("Spots left is required.");
            return false;
        }
        if (typeSpinner.getSelectedItem() == null) {
            Toast.makeText(getActivity(), "Please select a type.", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            int spotsLeft = Integer.parseInt(spotsLeftStr);
            if (spotsLeft < 10 || spotsLeft > 50) {
                spotsLeftInput.setError("Capacity must be a positive number less than or equal from 10 to 50.");
                return false;
            }
            int age = Integer.parseInt(ageStr);
            if (age <= 0 || age > 100) {
                ageInput.setError("Age must be a positive number less than or equal to 100.");
                return false;
            }
            float price = Float.parseFloat(priceStr);
            if (price <= 0) {
                priceInput.setError("Price must be a positive number.");
                return false;
            }
            int startHour = Integer.parseInt(startHourStr);
            int startMinute = Integer.parseInt(startMinuteStr);

            // Kiểm tra tính hợp lệ của giờ phút
            if (startHour < 0 || startHour > 23) {
                startHourInput.setError("Start hour must be between 0 and 23.");
                return false;
            }
            if (startMinute < 0 || startMinute > 59) {
                startMinuteInput.setError("Start minute must be between 0 and 59.");
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getActivity(), "Please enter valid numeric values.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
    private void searchCourse(String query) {
        List<Course> filteredCourse = new ArrayList<>();
        if (query.isEmpty()) {
            filteredCourse.addAll(allCourses);
        } else {
            for (Course course : allCourses) {
                if (course.getTitle().toLowerCase().contains(query.toLowerCase())) {
                    filteredCourse.add(course);
                }
                boolean matchesId = (String.valueOf(course.getId())).toLowerCase().contains(query.toLowerCase());
                boolean matchesTitle = course.getTitle().toLowerCase().contains(query.toLowerCase());
                if ((matchesTitle || matchesId)) {
                    filteredCourse.add(course);
                }
            }
        }
        adapter.updateClasses(filteredCourse);
        if (filteredCourse.isEmpty()) {
            Toast.makeText(getActivity(), "No courses found.", Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    public void onYogaClassClicked(Course course) {
        ClassFragment classFragment = new ClassFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("selected_course", (Serializable) course);
        classFragment.setArguments(bundle);
        getFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, classFragment)
                .addToBackStack(null)
                .commit();
    }
    @Override
    public void onEditClick(int position) {
        showEditClassDialog(position);
    }
    @Override
    public void onDeleteClick(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.CustomDialogTheme);
        builder.setTitle("Delete Course");
        builder.setMessage("Are you sure you want to delete this course?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            Course courseToDelete = courses.get(position);
            int courseId = courseToDelete.getId();
            database.deleteClassesByCourseId(courseId);
            database.deleteCourse(String.valueOf(courseId));
            allCourses.remove(courseToDelete);
            courses.remove(position);
            adapter.notifyItemRemoved(position);
            Toast.makeText(getActivity(), "Course has been deleted", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    private void showEditClassDialog(int position) {
        selectedDates.clear();
        Course courseToEdit = courses.get(position);
        Course course = courseToEdit;
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.CustomDialogTheme);
        builder.setTitle("Edit Yoga Course");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_course, null);
        builder.setView(dialogView);
        EditText startHourInput = dialogView.findViewById(R.id.startHourInput);
        EditText startMinuteInput = dialogView.findViewById(R.id.startMinuteInput);
        Spinner dayOfWeekSpinner = dialogView.findViewById(R.id.dayOfWeekSpinner);
        EditText durationInput = dialogView.findViewById(R.id.duration);
        EditText desInput = dialogView.findViewById(R.id.des);
        EditText priceInput = dialogView.findViewById(R.id.price);
        EditText ageInput = dialogView.findViewById(R.id.age);
        Spinner typeSpinner = dialogView.findViewById(R.id.typeSpinner);
        EditText spotsLeftInput = dialogView.findViewById(R.id.spotsLeftInput);
        ArrayAdapter<Type> typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);
        String[] startTimeParts = course.getStartTime().split(":");
        startHourInput.setText(startTimeParts[0]);
        startMinuteInput.setText(startTimeParts[1]);
        durationInput.setText(course.getDuration());
        desInput.setText(course.getDescription());
        priceInput.setText(String.valueOf(course.getPrice()));
        ageInput.setText(String.valueOf(course.getAge()));
        spotsLeftInput.setText(String.valueOf(course.getCapacity()));
        ArrayAdapter<String> dayOfWeekAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, getResources().getStringArray(R.array.days_of_week));
        dayOfWeekAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dayOfWeekSpinner.setAdapter(dayOfWeekAdapter);
        dayOfWeekSpinner.setSelection(course.getDayOfWeek() - 1);

        for (int i = 0; i < types.size(); i++) {
            if (types.get(i).getName().equals(course.getType().getName())) {
                typeSpinner.setSelection(i);
                break;
            }
        }
        String title = course.getTitle();
        String startTime = String.format("%02d:%02d", Integer.parseInt(startTimeParts[0]), Integer.parseInt(startTimeParts[1]));
        String dayOfWeekString = dayOfWeekSpinner.toString();

        builder.setPositiveButton("Save", null);
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(v -> {
                    if (validateInputFields(title, startTime, dayOfWeekString,startHourInput, startMinuteInput, durationInput, desInput, priceInput, ageInput, spotsLeftInput, typeSpinner, String.valueOf(courseToEdit.getId()),true)) {
                        String startHour = startHourInput.getText().toString().trim();
                        String startMinute = startMinuteInput.getText().toString().trim();
                        String startTime = String.format("%02d:%02d", Integer.parseInt(startHour), Integer.parseInt(startMinute));
                        int dayOfWeekIndex = dayOfWeekSpinner.getSelectedItemPosition();
                        String description = desInput.getText().toString();
                        String duration = durationInput.getText().toString();
                        int age = Integer.parseInt(ageInput.getText().toString());
                        float price = Float.parseFloat(priceInput.getText().toString());
                        int spotsLeft = Integer.parseInt(spotsLeftInput.getText().toString());
                        Type selectedType = (Type) typeSpinner.getSelectedItem();
                        String levelString;
                        if (age < 18) {
                            levelString = "BEGINNER";
                        } else if (age >= 18 && age <= 40) {
                            levelString = "INTERMEDIATE";
                        } else {
                            levelString = "ADVANCED";
                        }
                        String title = selectedType.getName() + " " + levelString;
                        String dayOfWeekString = dayOfWeekSpinner.getSelectedItem().toString();
                        int dayOfWeek = getDayOfWeekInt(dayOfWeekString);
                        if (course.getTitle() == null || course.getTitle().isEmpty()) {
                            Log.e("Database", "Title is missing");
                            return;
                        }
                        new AlertDialog.Builder(getContext())
                                .setTitle("Confirm edit course")
                                .setMessage(String.format("Are you sure you want to add this course?\n\n\t\tStart Time: %s\n\t\tDay of Week: %s\n\t\tDuration: %s\n\t\tDescription: %s\n\t\tPrice: %.2f\n\t\tAge: %d\n\t\tCapacity: %d\n\t\tType: %s",
                                        startTime,
                                        getResources().getStringArray(R.array.days_of_week)[dayOfWeekIndex],
                                        duration,
                                        description,
                                        price,
                                        age,
                                        spotsLeft,
                                        selectedType.getName()))
                                .setPositiveButton("Yes", (dialog1, which1) -> {
                                    course.setStartTime(startTime);
                                    course.setDayOfWeek(dayOfWeekIndex + 1);
                                    course.setDescription(description);
                                    course.setDuration(duration);
                                    course.setAge(age);
                                    course.setPrice(price);
                                    course.setCapacity(spotsLeft);
                                    course.setType(selectedType);
                                    database.updateCourse(course, levelString);
                                    adapter.notifyDataSetChanged();
                                    Toast.makeText(getActivity(), "Course has been updated", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                })
                                .setNegativeButton("No", (dialog12, which12) -> dialog12.dismiss())
                                .show();
                    }
                });
            }
        });
        dialog.show();
    }

}
