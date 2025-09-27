package com.example.a1786_coursework.view.fragment;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.example.a1786_coursework.Database.Database;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Course;
import com.example.a1786_coursework.model.Teacher;
import com.example.a1786_coursework.model.Type;
import com.example.a1786_coursework.model.YogaClass;
import com.example.a1786_coursework.view.adapter.ClassAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
public class ClassFragment extends Fragment implements ClassAdapter.OnClassClickListener {
    private RecyclerView recyclerView;
    private ClassAdapter classAdapter;
    private List<YogaClass> classList;
    private List<YogaClass> allClasses;
    private EditText searchInput;
    private List<Teacher> teachers;
    private List<Course> courses;
    private List<Type> types;
    private List<String> selectedDates;
    private Database database;
    private Course selectedCourse;
    private boolean isAllSelected = false;
    public ClassFragment() {    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        classList = new ArrayList<>();
        allClasses = new ArrayList<>();
        selectedDates = new ArrayList<>();
        teachers = new ArrayList<>();
        courses = new ArrayList<>();
        types = new ArrayList<>();
        database = new Database(getActivity());
        types.addAll(database.getAllTypes());
        if (types.isEmpty()) {
            Toast.makeText(getActivity(), "No types available. Please add types first.", Toast.LENGTH_SHORT).show();
            return;
        }
        teachers = database.getAllTeachers();
        if (teachers.isEmpty()) {
            Toast.makeText(getActivity(), "No teachers available.", Toast.LENGTH_SHORT).show();
        }
        courses.addAll(database.getAllCourses());
        if (courses.isEmpty()) {
            Toast.makeText(getActivity(), "No courses available.", Toast.LENGTH_SHORT).show();
        }
        if (getArguments() != null) {
            selectedCourse = (Course) getArguments().getSerializable("selected_course");
            allClasses=database.getYogaClassesByCourseId(selectedCourse.getId());
        }
        else{
            allClasses = database.getAllClasses();
        }
        if (allClasses.isEmpty()) {
            Toast.makeText(getActivity(), "No classes available.", Toast.LENGTH_SHORT).show();
        }
        classList.addAll(allClasses);
    }
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_class, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        classAdapter = new ClassAdapter(classList, this);
        recyclerView.setAdapter(classAdapter);
        searchInput = view.findViewById(R.id.searchInput);
        Spinner dayOfWeekSpinner = view.findViewById(R.id.dayOfWeekSpinner);
        String[] daysOfWeek = new String[] {
                "Filter","Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, daysOfWeek);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dayOfWeekSpinner.setAdapter(adapter);
        dayOfWeekSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                String selectedDay = parentView.getItemAtPosition(position).toString();
                filterClasses(searchInput.getText().toString(), selectedDay);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
            }
        });
        Button uploadClassButton = view.findViewById(R.id.uploadButton);
        uploadClassButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                uploadSelectedClasses();
            }
        });

        Button addClassButton = view.findViewById(R.id.addClassButton);
        addClassButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddClassDialog();
            }
        });

        Button selectAllButton = view.findViewById(R.id.selectAll);
        selectAllButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isAllSelected = !isAllSelected;
                classAdapter.selectAllClasses(isAllSelected);
                if (isAllSelected) {
                    selectAllButton.setText("Deselect All");
                } else {
                    selectAllButton.setText("Select All");
                }
            }
        });
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                filterClasses(query, (String) dayOfWeekSpinner.getSelectedItem());
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        return view;
    }
    private boolean isWifiConnected() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            NetworkInfo networkInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            return networkInfo != null && networkInfo.isConnected();
        }
        return false;
    }
    private void uploadSelectedClasses() {
        if (!isWifiConnected()) {
            Toast.makeText(getContext(), "No Wi-Fi connection. Please connect to Wi-Fi to upload.", Toast.LENGTH_SHORT).show();
            return;
        }
        List<YogaClass> selectedClasses = classAdapter.getSelectedClasses();
        if (selectedClasses.isEmpty()) {
            Toast.makeText(getContext(), "No classes selected", Toast.LENGTH_SHORT).show();
            return;
        }
        ProgressBar progressBar = getView().findViewById(R.id.progressBar);
        TextView progressText = getView().findViewById(R.id.progressText);
        progressBar.setVisibility(View.VISIBLE);
        progressText.setVisibility(View.VISIBLE);
        progressBar.setProgress(0);
        progressText.setText("0%");
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance("https://coursework-3f631-default-rtdb.firebaseio.com/");
        DatabaseReference databaseReference = firebaseDatabase.getReference("YogaClasses");
        int totalClasses = selectedClasses.size();
        AtomicInteger currentIndex = new AtomicInteger(0);
        AtomicInteger successfulUploads = new AtomicInteger(0);
        AtomicInteger failedUploads = new AtomicInteger(0);
        AtomicBoolean allClassesExist = new AtomicBoolean(true);
        CountDownLatch latch = new CountDownLatch(selectedClasses.size());
        for (YogaClass yogaClass : selectedClasses) {
            String IdClass = yogaClass.getIdClass();
            databaseReference.child(IdClass).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        Log.d("Upload", "Class with ID " + IdClass + " already exists.");
                    } else {
                        allClassesExist.set(false);
                    }
                    latch.countDown();
                }
                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.e("Upload", "Database error: " + databaseError.getMessage());
                    progressBar.setVisibility(View.GONE);
                    latch.countDown();
                }
            });
        }
        new Handler().postDelayed(() -> {
            try {
                latch.await();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            if (allClassesExist.get()) {
                Toast.makeText(getContext(), "Classes already exist, no upload performed.", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                progressText.setVisibility(View.GONE);
            } else {
                for (YogaClass yogaClass : selectedClasses) {
                    String IdClass = yogaClass.getIdClass();
                    databaseReference.child(IdClass)
                            .setValue(yogaClass)
                            .addOnSuccessListener(aVoid -> {
                                int index = currentIndex.incrementAndGet();
                                int progress = (int) ((index / (float) totalClasses) * 100);
                                progressBar.setProgress(progress);
                                progressText.setText(progress + "%");
                                successfulUploads.incrementAndGet();
                                Log.d("Upload", "Uploaded: " + IdClass);
                            })
                            .addOnFailureListener(e -> {
                                Log.e("Upload", "Error uploading class " + IdClass, e);
                                failedUploads.incrementAndGet();
                            });
                }
            }
        }, 3000);
        new Handler().postDelayed(() -> {
            if (successfulUploads.get() == totalClasses) {
                Toast.makeText(getContext(), "All classes uploaded successfully!", Toast.LENGTH_SHORT).show();
            } else if (failedUploads.get() > 0) {
                Toast.makeText(getContext(), failedUploads.get() + " class(es) failed to upload.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Upload failed. No valid classes to upload.", Toast.LENGTH_SHORT).show();
            }
            progressBar.setVisibility(View.GONE);
            progressText.setVisibility(View.GONE);
        }, 3000 + 3000);
    }
    private void filterClasses(String query, String selectedDay) {
        List<YogaClass> filteredClasses = new ArrayList<>();
        if (query.isEmpty() && selectedDay.equals("Filter")) {
            filteredClasses.addAll(allClasses);
        } else {
            for (YogaClass yogaClass : allClasses) {
                boolean matchesTeacher = yogaClass.getTeacher().getUserName().toLowerCase().contains(query.toLowerCase());
                boolean matchesId = yogaClass.getIdClass().toLowerCase().contains(query.toLowerCase());
                boolean matchesDate = yogaClass.getDate().toLowerCase().contains(query.toLowerCase());
                boolean matchesCourse = String.valueOf(yogaClass.getCourse().getId()).toLowerCase().contains(query.toLowerCase());
                boolean matchesCourseTitle = String.valueOf(yogaClass.getCourse().getTitle()).toLowerCase().contains(query.toLowerCase());
                String[] daysOfWeek = {
                        "Sunday", // 1
                        "Monday",  // 2
                        "Tuesday",   // 3
                        "Wednesday",   // 4
                        "Thursday",  // 5
                        "Friday",  // 6
                        "Saturday"   // 7
                };
                boolean matchesDay = selectedDay.equals("Filter") || daysOfWeek[yogaClass.getCourse().getDayOfWeek()].equalsIgnoreCase(selectedDay);
                if ((matchesTeacher || matchesId || matchesDate || matchesCourse||matchesCourseTitle) && matchesDay) {
                    filteredClasses.add(yogaClass);
                }
            }
        }
        if (filteredClasses.isEmpty()) {
            Toast.makeText(getContext(), "No classes found matching the criteria.", Toast.LENGTH_SHORT).show();
        }
        classAdapter.updateClasses(filteredClasses);
    }
    @Override
    public void onEditClick(int position) {
        showEditClassDialog(position);
    }
    private void showEditClassDialog(int position) {
        if (!isWifiConnected()) {
            Toast.makeText(getContext(), "No Wi-Fi connection. Please connect to Wi-Fi to upload.", Toast.LENGTH_SHORT).show();
            return;
        }
        selectedDates.clear();
        YogaClass currentClass = classList.get(position);
        YogaClass yogaClass = currentClass;
        if (yogaClass == null || yogaClass.getCourse() == null) {
            Toast.makeText(getActivity(), "Class or course information is missing.", Toast.LENGTH_SHORT).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Edit Yoga Class");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_class, null);
        builder.setView(dialogView);
        EditText idClassInput = dialogView.findViewById(R.id.idClass);
        idClassInput.setText(yogaClass.getIdClass());
        idClassInput.setEnabled(false);
        idClassInput.setKeyListener(null);
        EditText dateInput = dialogView.findViewById(R.id.dateInput);
        Spinner teacherSpinner = dialogView.findViewById(R.id.teacherSpinner);
        Spinner courseSpinner = dialogView.findViewById(R.id.courseSpinner);
        dateInput.setText(yogaClass.getDate());
        dateInput.setOnClickListener(v -> showDatePicker(dateInput, false, selectedDates));
        ArrayAdapter<Teacher> teacherAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, teachers);
        teacherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        teacherSpinner.setAdapter(teacherAdapter);
        ArrayAdapter<Course> courseAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, courses);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        courseSpinner.setAdapter(courseAdapter);
        for (int i = 0; i < teachers.size(); i++) {
            if (teachers.get(i).getID().equals(yogaClass.getTeacher().getID())) {
                teacherSpinner.setSelection(i);
                break;
            }
        }
            for (int i = 0; i < courses.size(); i++) {
                if (courses.get(i).getId()==(yogaClass.getCourse().getId())) {
                    courseSpinner.setSelection(i);
                    break;
                }
            }
        AlertDialog dialog = builder.create();
        dialog.setButton(AlertDialog.BUTTON_POSITIVE, "Save", (DialogInterface.OnClickListener) null);
        dialog.setButton(AlertDialog.BUTTON_NEGATIVE, "Cancel", (dialogInterface, i) -> dialog.dismiss());
        dialog.show();
        Button saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        saveButton.setOnClickListener(v -> {
            try {
                String id_Class = idClassInput.getText().toString();
                String date = dateInput.getText().toString();
                Teacher selectedTeacher = (Teacher) teacherSpinner.getSelectedItem();
                Course selectedCourse = (Course) courseSpinner.getSelectedItem();
                if (!validateClassInputs(idClassInput, dateInput, selectedTeacher, selectedCourse, currentClass)) {
                    Toast.makeText(getActivity(), "Validation failed. Please check your input.", Toast.LENGTH_SHORT).show();
                    return;
                }
                String message = String.format("Are you sure you want to edit this class?\n\n\t\tClass ID: %s\n\t\tDate: %s\n\t\tTeacher: %s\n\t\tCourse: %s",
                        id_Class, date, selectedTeacher.getUserName(), selectedCourse != null ? selectedCourse.getTitle() : "Unknown");
                new AlertDialog.Builder(getContext())
                        .setTitle("Confirm edit class")
                        .setMessage(message)
                        .setPositiveButton("Yes", (dialog1, which1) -> {
                            yogaClass.setIdClass(id_Class);
                            yogaClass.setDate(date);
                            yogaClass.setTeacher(selectedTeacher);
                            yogaClass.setCourse(selectedCourse);
                            yogaClass.setTotal(selectedCourse != null ? selectedCourse.getCapacity() : 0);
                            handleClassUpdate(yogaClass);
                            dialog.dismiss();
                        })
                        .setNegativeButton("No", (dialog12, which12) -> dialog12.dismiss())
                        .show();
            } catch (Exception e) {
                Toast.makeText(getActivity(), "An error occurred. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void handleClassUpdate(YogaClass yogaClass) {
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance("https://coursework-3f631-default-rtdb.firebaseio.com/");
        DatabaseReference databaseReference = firebaseDatabase.getReference("YogaClasses");
        String IdClass = yogaClass.getIdClass();
        DatabaseReference classReference = databaseReference.child(IdClass);
        classReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    updateClassOnFirebase(yogaClass);
                    updateClassLocally(yogaClass);
                } else {
                    updateClassLocally(yogaClass);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Error checking class existence: " + databaseError.getMessage());
            }
        });
    }
    private void updateClassOnFirebase(YogaClass yogaClass) {
        ProgressBar progressBar = getView().findViewById(R.id.progressBar);
        TextView progressText = getView().findViewById(R.id.progressText);
        progressBar.setVisibility(View.VISIBLE);
        progressText.setVisibility(View.VISIBLE);
        progressBar.setProgress(0);
        progressText.setText("0%");
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance("https://coursework-3f631-default-rtdb.firebaseio.com/");
        DatabaseReference databaseReference = firebaseDatabase.getReference("YogaClasses");
        String IdClass = yogaClass.getIdClass();
        databaseReference.child(IdClass).setValue(yogaClass)
                .addOnSuccessListener(aVoid -> {
                    AtomicInteger currentProgress = new AtomicInteger(0);
                    int totalProgress = 100;
                    updateProgress(progressBar, progressText, currentProgress, totalProgress);
                })
                .addOnFailureListener(e -> {
                    Log.e("Firebase", "Error uploading class data: " + e.getMessage());
                    Toast.makeText(getContext(), "Error uploading class to Firebase.", Toast.LENGTH_SHORT).show();
                });
    }
    private void updateProgress(ProgressBar progressBar, TextView progressText, AtomicInteger currentProgress, int totalProgress) {
        progressBar.setProgress(currentProgress.get());
        progressText.setText(currentProgress.get() + "%");
        if (currentProgress.get() >= totalProgress) {
            Toast.makeText(getContext(), "Class updated on Firebase successfully!", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            progressText.setVisibility(View.GONE);
            return;
        }
        new Handler().postDelayed(() -> {
            currentProgress.incrementAndGet();
            updateProgress(progressBar, progressText, currentProgress, totalProgress);
        }, 50);
    }
    private void updateClassLocally(YogaClass yogaClass) {
        database.updateClass(yogaClass);
        classAdapter.notifyDataSetChanged();
        Toast.makeText(getContext(), "Class updated locally.", Toast.LENGTH_SHORT).show();
    }
    private void showAddClassDialog() {
        selectedDates.clear();
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Add Yoga Class");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_class, null);
        builder.setView(dialogView);
        EditText idClass = dialogView.findViewById(R.id.idClass);
        EditText dateInput = dialogView.findViewById(R.id.dateInput);
        Spinner teacherSpinner = dialogView.findViewById(R.id.teacherSpinner);
        Spinner courseSpinner = dialogView.findViewById(R.id.courseSpinner);
        ArrayAdapter<Teacher> teacherAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, teachers);
        teacherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        teacherSpinner.setAdapter(teacherAdapter);
        dateInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(dateInput,false, selectedDates);
            }
        });
        ArrayAdapter<Course> courseAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, courses);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        courseSpinner.setAdapter(courseAdapter);

        builder.setPositiveButton("Save", null);
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String id_Class = idClass.getText().toString();
                    String date = dateInput.getText().toString();
                    Teacher selectedTeacher = (Teacher) teacherSpinner.getSelectedItem();
                    Course selectedCourse = (Course) courseSpinner.getSelectedItem();
                    if (!validateClassInputs(idClass, dateInput, selectedTeacher, selectedCourse,null)) {
                        Toast.makeText(getActivity(), "Validation failed. Please check your input.", Toast.LENGTH_SHORT).show();
                        return; // Stop if invalid
                    }
                    // Check for duplicate classes with the same teacher and date
                    boolean isDuplicate = false;
                    for (YogaClass existingClass : allClasses) {
                        if (existingClass.getTeacher().equals(selectedTeacher) && existingClass.getDate().equals(date)) {
                            isDuplicate = true;
                            break;
                        }
                    }
                    if (isDuplicate) {
                        Toast.makeText(getActivity(), "This teacher already has a class on this date. Please select a different date or teacher.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String message = String.format("Are you sure add this class?\n\n\t\tClass ID: %s\n\t\tDate: %s\n\t\tTeacher: %s\n\t\tCourse: %s",
                            id_Class, date, selectedTeacher.getUserName(), selectedCourse.getTitle());
                    new AlertDialog.Builder(getContext())
                            .setTitle("Confirm add class")
                            .setMessage(message)
                            .setPositiveButton("Yes", (dialog1, which1) -> {
                    YogaClass newClass = new YogaClass(id_Class, date,selectedCourse.getCapacity(), selectedCourse.getCapacity(), selectedTeacher, selectedCourse);
                    database.addClass(newClass);
                    allClasses.add(newClass);
                    classList.clear();
                    classList.addAll(allClasses);
                    classAdapter.notifyDataSetChanged();
                    Toast.makeText(getActivity(), "Class added successfully.", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                            })
                            .setNegativeButton("No", (dialog12, which12) -> dialog12.dismiss())
                            .show();
                } catch (NumberFormatException e) {
                    Toast.makeText(getActivity(), "Please enter a valid number for spots left.", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(getActivity(), "An error occurred while adding the class. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean validateClassInputs(EditText idClassInput, EditText dateInput,
                                        Teacher selectedTeacher, Course selectedCourse,
                                        YogaClass currentClass) {
        boolean isValid = true;
        String idClassText = idClassInput.getText().toString();
        if (idClassText.isEmpty()) {
            idClassInput.setError("ID is required");
            isValid = false;
        }
        String dateText = dateInput.getText().toString();
        if (dateText.isEmpty()) {
            dateInput.setError("Date is required");
            isValid = false;
        } else {
            String[] dateStrings = dateText.split(",");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            List<LocalDate> classDates = new ArrayList<>();

            for (String dateString : dateStrings) {
                dateString = dateString.trim();
                try {
                    LocalDate classDate = LocalDate.parse(dateString, formatter);
                    classDates.add(classDate);
                } catch (DateTimeParseException e) {
                    dateInput.setError("Invalid date format. Use dd/MM/yyyy.");
                    isValid = false;
                    break;
                }
            }
            if (isValid && selectedCourse != null) {
                int courseDayOfWeek = selectedCourse.getDayOfWeek();
                for (LocalDate classDate : classDates) {
                    int classDateDayOfWeek = classDate.getDayOfWeek().getValue();
                    if (classDateDayOfWeek != courseDayOfWeek) {
                        dateInput.setError("Class dates must match the course's day of week.");
                        isValid = false;
                        break;
                    }
                }
            }
            if (isValid && selectedTeacher != null) {
                for (YogaClass existingClass : allClasses) {
                    if (!existingClass.equals(currentClass) &&
                            existingClass.getTeacher().equals(selectedTeacher) &&
                            classDates.contains(LocalDate.parse(existingClass.getDate(), formatter))) {
                        dateInput.setError("This teacher already has a class on one of the selected dates.");
                        isValid = false;
                        break;
                    }
                }
            }
            if (isValid) {
                dateInput.setError(null);
            }
        }
        if (selectedTeacher == null) {
            Toast.makeText(getActivity(), "Please select a teacher", Toast.LENGTH_SHORT).show();
            isValid = false;
        }
        return isValid;
    }

    @Override
    public void onDeleteClick(int position) {
        if (!isWifiConnected()) {
            Toast.makeText(getContext(), "No Wi-Fi connection. Please connect to Wi-Fi to delete the class.", Toast.LENGTH_SHORT).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Delete Class");
        builder.setMessage("Are you sure you want to delete this class?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            YogaClass classToDelete = classList.get(position);
            FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance("https://coursework-3f631-default-rtdb.firebaseio.com/");
            DatabaseReference databaseReference = firebaseDatabase.getReference("YogaClasses");
            String IdClass = classToDelete.getIdClass();
            databaseReference.child(IdClass).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        showDeleteProgress(classToDelete, position, databaseReference);

                    } else {
                        database.deleteClass(classToDelete.getIdClass());
                        allClasses.remove(classToDelete);
                        classList.remove(position);
                        classAdapter.notifyDataSetChanged();
                        Toast.makeText(getContext(), "Class has been deleted in local.", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.e("Firebase", "Error checking class existence: " + databaseError.getMessage());
                    Toast.makeText(getContext(), "Error checking class existence.", Toast.LENGTH_SHORT).show();
                }
            });
        });
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showDeleteProgress(YogaClass classToDelete, int position, DatabaseReference databaseReference) {
        ProgressBar progressBar = getView().findViewById(R.id.progressBar);
        TextView progressText = getView().findViewById(R.id.progressText);
        progressBar.setVisibility(View.VISIBLE);
        progressText.setVisibility(View.VISIBLE);
        progressBar.setProgress(0);
        progressText.setText("0%");
        String IdClass = classToDelete.getIdClass();
        databaseReference.child(IdClass).removeValue()
                .addOnSuccessListener(aVoid -> {
                    AtomicInteger currentProgress = new AtomicInteger(0);
                    int totalProgress = 100;
                    updateDeleteProgress(progressBar, progressText, currentProgress, totalProgress, position, classToDelete);
                })
                .addOnFailureListener(e -> {
                    Log.e("Firebase", "Error deleting class data: " + e.getMessage());
                    Toast.makeText(getContext(), "Error deleting class from Firebase.", Toast.LENGTH_SHORT).show();
                });
    }
    private void updateDeleteProgress(ProgressBar progressBar, TextView progressText, AtomicInteger currentProgress, int totalProgress, int position, YogaClass classToDelete) {
        progressBar.setProgress(currentProgress.get());
        progressText.setText(currentProgress.get() + "%");
        if (currentProgress.get() >= totalProgress) {
            Toast.makeText(getContext(), "Class deleted successfully from Firebase and local!", Toast.LENGTH_SHORT).show();
            database.deleteClass(classToDelete.getIdClass());
            allClasses.remove(classToDelete);
            classList.remove(position);
            classAdapter.notifyItemRemoved(position);
            progressBar.setVisibility(View.GONE);
            progressText.setVisibility(View.GONE);
            return;
        }
        new Handler().postDelayed(() -> {
            currentProgress.incrementAndGet();
            updateDeleteProgress(progressBar, progressText, currentProgress, totalProgress, position, classToDelete);  // Gọi lại để cập nhật
        }, 50);
    }
    private void showDatePicker(EditText dateInput, boolean isSingleDate, List<String> selectedDates) {
        DatePickerFragment datePickerFragment = new DatePickerFragment(dateInput, "dd/MM/yyyy", selectedDates, isSingleDate);
        datePickerFragment.show(requireActivity().getSupportFragmentManager(), "datePicker");
    }

}
