package com.example.a1786_coursework.view.fragment;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import com.example.a1786_coursework.Database.Database;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Teacher;
import com.example.a1786_coursework.model.Type;
import com.example.a1786_coursework.view.adapter.TeacherAdapter;
import java.util.ArrayList;
import java.util.List;
public class TeacherFragment extends Fragment implements TeacherAdapter.OnTeacherListener {
    private RecyclerView recyclerView;
    private TeacherAdapter teacherAdapter;
    private List<Teacher> teachers;
    private List<Teacher> allTeachers;
    private EditText searchInput;
    private List<Type> types;
    private Database database;
    public TeacherFragment() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        teachers = new ArrayList<>();
        types = new ArrayList<>();
        allTeachers = new ArrayList<>();
        database = new Database(getActivity());
        types.addAll(database.getAllTypes());
        if (types.isEmpty()) {
            Toast.makeText(getActivity(), "No types available. Please add types first.", Toast.LENGTH_SHORT).show();
            return;
        }
        allTeachers = database.getAllTeachers();
        if (allTeachers.isEmpty()) {
            Toast.makeText(getActivity(), "No teachers available.", Toast.LENGTH_SHORT).show();
        }
        teachers.addAll(allTeachers);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_teacher, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        teacherAdapter = new TeacherAdapter(teachers, this);
        recyclerView.setAdapter(teacherAdapter);
        searchInput = view.findViewById(R.id.searchInput);
        Button addClassButton = view.findViewById(R.id.addClassButton);
        addClassButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddTeacherDialog();
            }
        });
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                searchTeacher(query);
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        return view;    }

private void showAddTeacherDialog() {
    AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
    builder.setTitle("Add Teacher");

    View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_teacher, null);
    builder.setView(dialogView);

    EditText idInput = dialogView.findViewById(R.id.id);
    EditText dateInput = dialogView.findViewById(R.id.dateInput);
    EditText userNameInput = dialogView.findViewById(R.id.userName);
    EditText fullNameInput = dialogView.findViewById(R.id.fullName);
    EditText phoneInput = dialogView.findViewById(R.id.phone);
    EditText addressInput = dialogView.findViewById(R.id.address);
    EditText emailInput = dialogView.findViewById(R.id.email);
    EditText yearsOfExperienceInput = dialogView.findViewById(R.id.yearsOfExperience);
    Spinner typeSpinner = dialogView.findViewById(R.id.typeSpinner);
    EditText passInput = dialogView.findViewById(R.id.pass);
    EditText salaryInput = dialogView.findViewById(R.id.salary);

    dateInput.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            showDatePicker(dateInput,true);
        }
    });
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
                        String id = idInput.getText().toString().trim();
                        String userName = userNameInput.getText().toString().trim();
                        String fullName = fullNameInput.getText().toString().trim();
                        String date = dateInput.getText().toString().trim();
                        String phone = phoneInput.getText().toString().trim();
                        String address = addressInput.getText().toString().trim();
                        String email = emailInput.getText().toString().trim();
                        String pass = passInput.getText().toString().trim();
                        Type selectedType = (Type) typeSpinner.getSelectedItem();
                        int yearsOfExperience = Integer.parseInt(yearsOfExperienceInput.getText().toString().trim());
                        float salary = Float.parseFloat(salaryInput.getText().toString().trim());
                        if (validateTeacherInput(idInput, dateInput, userNameInput, fullNameInput, phoneInput, addressInput,
                                emailInput, yearsOfExperienceInput, passInput, salaryInput, typeSpinner, "", false)) {
                            String message = String.format("Are you sure add this teacher?\n\n\t\tID: %s\n\t\tUsername: %s\n\t\tFull Name: %s\n\t\tDate of Birth: %s\n\t\tPhone: %s\n\t\tAddress: %s\n\t\tEmail: %s\n\t\tYears of Experience: %d\n\t\tSalary: %.2f\n\t\tType: %s",
                                    id, userName, fullName, date, phone, address, email, yearsOfExperience, salary, selectedType.getName());

                            new AlertDialog.Builder(getContext())
                                    .setTitle("Confirm add teacher")
                                    .setMessage(message)
                                    .setPositiveButton("Yes", (dialog1, which1) -> {
                                        Teacher newTeacher = new Teacher();
                                        newTeacher.setID(id);
                                        newTeacher.setUserName(userName);
                                        newTeacher.setFullName(fullName);
                                        newTeacher.setBirthday(date);
                                        newTeacher.setEmail(email);
                                        newTeacher.setAddress(address);
                                        newTeacher.setPass(pass);
                                        newTeacher.setPhoneNumber(phone);
                                        newTeacher.setYearsOfExperience(yearsOfExperience);
                                        newTeacher.setSalary(salary);
                                        newTeacher.setType(selectedType);
                                        database.addTeacher(newTeacher);
                                        allTeachers.add(newTeacher);
                                        teachers.add(newTeacher);
                                        teacherAdapter.notifyDataSetChanged();
                                        Toast.makeText(getActivity(), "Teacher added successfully.", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                    })
                                    .setNegativeButton("No", (dialog12, which12) -> dialog12.dismiss())
                                    .show();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(getActivity(), "Please enter a valid number for years of experience and salary.", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(getActivity(), "An error occurred while adding the teacher. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                }
            });

        }
    });

    dialog.show();
}

    private boolean validateTeacherInput(EditText idInput, EditText dateInput, EditText userNameInput, EditText fullNameInput,
                                         EditText phoneInput, EditText addressInput, EditText emailInput, EditText yearsOfExperienceInput,
                                         EditText passInput, EditText salaryInput, Spinner typeSpinner, String currentTeacherID, boolean isEditMode) {
        // Lấy dữ liệu từ các trường nhập liệu
        String id = idInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String userName = userNameInput.getText().toString().trim();
        String fullName = fullNameInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String pass = passInput.getText().toString().trim();
        String salaryStr = salaryInput.getText().toString().trim();
        String yearStr = yearsOfExperienceInput.getText().toString().trim();
        if (!isEditMode && database.isUserExists(id)) {
            Toast.makeText(getActivity(), "User ID already exists. This ID is already taken.", Toast.LENGTH_SHORT).show();
            idInput.setError("User ID already exists.");
            return false;
        }
        if (isEditMode && database.isUserExists(id) && !id.equals(currentTeacherID)) {
            Toast.makeText(getActivity(), "User ID already exists. This ID is already taken.", Toast.LENGTH_SHORT).show();
            idInput.setError("User ID already exists.");
            return false;
        }
        if (id.isEmpty()) {
            idInput.setError("ID is required.");
            return false;
        }
        if (userName.isEmpty()) {
            userNameInput.setError("Username is required.");
            return false;
        }
        if (fullName.isEmpty()) {
            fullNameInput.setError("Full name is required.");
            return false;
        }
        if (date.isEmpty()) {
            dateInput.setError("Date of birth is required.");
            return false;
        }
        if (phone.isEmpty()) {
            phoneInput.setError("Phone number is required.");
            return false;
        }
        if (phone.length() != 10) {
            phoneInput.setError("Phone number must be at least 10 digits.");
            return false;
        }
        if (address.isEmpty()) {
            addressInput.setError("Address is required.");
            return false;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Valid email is required.");
            return false;
        }
        if (pass.isEmpty()) {
            passInput.setError("Password is required.");
            return false;
        }
        if (typeSpinner == null) {
            Toast.makeText(getActivity(), "Please select a valid type.", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (salaryStr.isEmpty() || Float.parseFloat(salaryStr) < 0) {
            salaryInput.setError("Salary must be a positive number.");
            return false;
        }
        if (yearStr.isEmpty() || Float.parseFloat(yearStr) <= 0 || Float.parseFloat(yearStr) > 50) {
            yearsOfExperienceInput.setError("Experience must be a positive number less than 50.");
            return false;
        }
        if (typeSpinner.getSelectedItemPosition() < 0) {
            Toast.makeText(getContext(), "Please select a type.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
    private void showEditClassDialog(int position) {
        Teacher teacher =teachers.get(position);
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Edit Teacher");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_teacher, null);
        builder.setView(dialogView);
        EditText idInput = dialogView.findViewById(R.id.id);
        idInput.setText(teacher.getID());
        idInput.setEnabled(false);
        idInput.setKeyListener(null);
        EditText dateInput = dialogView.findViewById(R.id.dateInput);
        EditText userNameInput = dialogView.findViewById(R.id.userName);
        EditText fullNameInput = dialogView.findViewById(R.id.fullName);
        EditText phoneInput = dialogView.findViewById(R.id.phone);
        EditText addressInput = dialogView.findViewById(R.id.address);
        EditText emailInput = dialogView.findViewById(R.id.email);
        EditText yearsOfExperienceInput = dialogView.findViewById(R.id.yearsOfExperience);
        Spinner typeSpinner = dialogView.findViewById(R.id.typeSpinner);
        EditText passInput = dialogView.findViewById(R.id.pass);
        EditText salaryInput = dialogView.findViewById(R.id.salary);

        idInput.setText(teacher.getID());
        dateInput.setText(teacher.getBirthday());
        userNameInput.setText(teacher.getUserName());
        fullNameInput.setText(teacher.getFullName());
        phoneInput.setText(teacher.getPhoneNumber());
        addressInput.setText(teacher.getAddress());
        emailInput.setText(teacher.getEmail());
        passInput.setText(teacher.getPass());
        salaryInput.setText(String.valueOf(teacher.getSalary()));
        yearsOfExperienceInput.setText(String.valueOf(teacher.getYearsOfExperience()));

        ArrayAdapter<Type> typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);
        if (teacher.getType() != null && teacher.getType().getName() != null) {
            for (int i = 0; i < types.size(); i++) {
                if (types.get(i).getName().equals(teacher.getType().getName())) {
                    typeSpinner.setSelection(i);
                    break;
                }
            }
        } else {
            typeSpinner.setSelection(0);
        }
        dateInput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(dateInput,true);
            }
        });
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
                        if (validateTeacherInput(idInput, dateInput, userNameInput, fullNameInput, phoneInput, addressInput,
                                emailInput, yearsOfExperienceInput, passInput, salaryInput, typeSpinner, teacher.getID(), true)) {
                            String message = String.format(
                                    "Are you sure edit this teacher?\n\n\t\tID: %s\n\t\tUsername: %s\n\t\tFull Name: %s\n\t\tBirthday: %s\n\t\tPhone: %s\n\t\t" +
                                            "Address: %s\n\t\tEmail: %s\n\t\tYears of Experience: %s\n\t\tSalary: %s\n\t\tType: %s",
                                    idInput.getText().toString().trim(),
                                    userNameInput.getText().toString().trim(),
                                    fullNameInput.getText().toString().trim(),
                                    dateInput.getText().toString().trim(),
                                    phoneInput.getText().toString().trim(),
                                    addressInput.getText().toString().trim(),
                                    emailInput.getText().toString().trim(),
                                    yearsOfExperienceInput.getText().toString().trim(),
                                    salaryInput.getText().toString().trim(),
                                    ((Type) typeSpinner.getSelectedItem()).getName()
                            );
                            new AlertDialog.Builder(getContext())
                                    .setTitle("Confirm edit teacher")
                                    .setMessage(message)
                                    .setPositiveButton("Yes", (dialog1, which1) -> {
                                        teacher.setID(idInput.getText().toString().trim());
                                        teacher.setBirthday(dateInput.getText().toString().trim());
                                        teacher.setUserName(userNameInput.getText().toString().trim());
                                        teacher.setFullName(fullNameInput.getText().toString().trim());
                                        teacher.setPhoneNumber(phoneInput.getText().toString().trim());
                                        teacher.setAddress(addressInput.getText().toString().trim());
                                        teacher.setEmail(emailInput.getText().toString().trim());
                                        teacher.setPass(passInput.getText().toString().trim());
                                        teacher.setSalary(Float.parseFloat(salaryInput.getText().toString().trim()));
                                        teacher.setYearsOfExperience(Float.parseFloat(yearsOfExperienceInput.getText().toString().trim()));
                                        teacher.setType((Type) typeSpinner.getSelectedItem()); // Lưu loại giáo viên

                                        database.updateTeacher(teacher);
                            teacherAdapter.notifyDataSetChanged();
                            Toast.makeText(getActivity(), "Teacher has been updated", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                                    })
                                    .setNegativeButton("No", (dialog12, which12) -> dialog12.dismiss())
                                    .show();
                        }
                    }
                });
            }
        });

        dialog.show();
    }

    private void searchTeacher(String query) {
        List<Teacher> filteredTeacher = new ArrayList<>();
        if (query.isEmpty()) {
            filteredTeacher.addAll(allTeachers);
        } else {
            for (Teacher teacher : allTeachers) {
                boolean matchesTeacher = teacher.getUserName().toLowerCase().contains(query.toLowerCase());
                boolean matchesId = teacher.getID().toLowerCase().contains(query.toLowerCase());
                boolean matchesFullName = teacher.getFullName().toLowerCase().contains(query.toLowerCase());

                if (matchesTeacher || matchesId||matchesFullName) {
                    filteredTeacher.add(teacher);
                }
            }
        }
        teacherAdapter.updateTeachers(filteredTeacher);
        if (filteredTeacher.isEmpty()) {
            Toast.makeText(getActivity(), "No teachers found.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEditClick(int position) {
        showEditClassDialog(position);
    }
    @Override
    public void onDeleteClick(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Delete Teacher");
        builder.setMessage("Are you sure you want to delete this teacher?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            Teacher teacherToDelete = teachers.get(position);
            database.deleteTeacher(teacherToDelete.getID());
            allTeachers.remove(teacherToDelete);
            teachers.remove(position);
            teacherAdapter.notifyItemRemoved(position);
            Toast.makeText(getActivity(), "Teacher deleted successfully.", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showDatePicker(EditText dateInput, boolean isSingleDate) {
        List<String> selectedDates = isSingleDate ? null : new ArrayList<>();
        DatePickerFragment datePickerFragment = new DatePickerFragment(dateInput, "dd/MM/yyyy", selectedDates, isSingleDate);
        datePickerFragment.show(requireActivity().getSupportFragmentManager(), "datePicker");
    }
}