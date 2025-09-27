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
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.a1786_coursework.Database.Database;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Type;
import com.example.a1786_coursework.view.adapter.TypeAdapter;
import java.util.ArrayList;
import java.util.List;


public class TypeFragment extends Fragment implements TypeAdapter.OnTypeListener {
    private RecyclerView recyclerView;
    private TypeAdapter typeAdapter;
    private List<Type> types;
    private List<Type> allTypes;
    private EditText searchInput;
    private Database database;
    public TypeFragment() {    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        types = new ArrayList<>();
        allTypes = new ArrayList<>();
        database = new Database(getActivity());
        allTypes.addAll(database.getAllTypes());
        types.addAll(allTypes);
        if (types.isEmpty()) {
            Toast.makeText(getActivity(), "No types available.", Toast.LENGTH_SHORT).show();
        }
        Log.d("TypeFragment", "Number of types: " + types.size());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_type, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        typeAdapter = new TypeAdapter(types, this);
        recyclerView.setAdapter(typeAdapter);
        searchInput = view.findViewById(R.id.searchInput);
        Button addClassButton = view.findViewById(R.id.addClassButton);
        addClassButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddTypeDialog();
            }
        });
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                searchType(query);
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        return view;
    }

    private void showAddTypeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.CustomDialogTheme);
        builder.setTitle("Add Type");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_type, null);
        builder.setView(dialogView);
        EditText desInput = dialogView.findViewById(R.id.des);
        EditText nameInput = dialogView.findViewById(R.id.name);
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
                            String name = nameInput.getText().toString().trim();
                            String des = desInput.getText().toString().trim();
                            if (validateTypeInput(nameInput,desInput)) {
                                String confirmationMessage = "Are you sure you want to add this type?\n\n\t\t"
                                        + "Name: " + name + "\n\t\t"
                                        + "Description: " + des;
                                new AlertDialog.Builder(getContext())
                                        .setTitle("Confirm add type")
                                        .setMessage(confirmationMessage)
                                        .setPositiveButton("Yes", (dialog1, which1) -> {
                                            Type newType = new Type(name,des);
                                            database.addType(newType);
                                            allTypes.add(newType);
                                            types.clear();
                                            types.addAll(allTypes);
                                            typeAdapter.notifyDataSetChanged();
                                            Toast.makeText(getActivity(), "Type added successfully.", Toast.LENGTH_SHORT).show();
                                            dialog.dismiss();
                                        })
                                        .setNegativeButton("No", (dialog12, which12) -> dialog12.dismiss())
                                        .show();
                            }
                        }
                        catch (Exception e) {
                            Toast.makeText(getActivity(), "An error occurred while adding the type. Please try again.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });

        dialog.show();
    }
    private boolean validateTypeInput(EditText nameInput, EditText desInput) {
        String name = nameInput.getText().toString().trim();
        String des = desInput.getText().toString().trim();
        if (name.isEmpty()) {
            nameInput.setError("Name is required.");
            return false;
        }
        if (des.isEmpty()) {
            desInput.setError("Description is required.");
            return false;
        }
        return true;
    }

    private void showEditTypeDialog(int position) {
        Type type = types.get(position);
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.CustomDialogTheme);
        builder.setTitle("Edit Type");
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_type, null);
        builder.setView(dialogView);
        EditText nameInput = dialogView.findViewById(R.id.name);
        EditText desInput = dialogView.findViewById(R.id.des);
        nameInput.setText(type.getName());
        desInput.setText(type.getDescription());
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
                        if (validateTypeInput(nameInput, desInput)) {
                            String confirmationMessage = "Are you sure you want to edit this type?\n\n\t\t"
                                    + "Name: " + nameInput.getText().toString().trim() + "\n\t\t"
                                    + "Description: " + desInput.getText().toString().trim();
                            new AlertDialog.Builder(getContext())
                                    .setTitle("Confirm edit type")
                                    .setMessage(confirmationMessage)
                                    .setPositiveButton("Yes", (dialog1, which1) -> {
                                        type.setName(nameInput.getText().toString().trim());
                                        type.setDescription(desInput.getText().toString().trim());
                                        database.updateType(type);
                                        typeAdapter.notifyDataSetChanged();
                                        Toast.makeText(getActivity(), "Type has been updated", Toast.LENGTH_SHORT).show();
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
    private void searchType(String query) {
        List<Type> filteredType = new ArrayList<>();
        if (query.isEmpty()) {
            filteredType.addAll(allTypes);
        } else {
            for (Type type : allTypes) {
                boolean matchesName = type.getName().toLowerCase().contains(query.toLowerCase());
                boolean matchesDes = type.getDescription().toLowerCase().contains(query.toLowerCase());

                if (matchesName || matchesDes) {
                    filteredType.add(type);
                }
            }
        }
        typeAdapter.updateType(filteredType);
        if (filteredType.isEmpty()) {
            Toast.makeText(getActivity(), "No types found.", Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    public void onEditClick(int position) {
        showEditTypeDialog(position);
    }

    @Override
    public void onDeleteClick(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Delete Type");
        builder.setMessage("Are you sure you want to delete this type?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            Type typeToDelete = types.get(position);
            database.deleteType(typeToDelete.getId());
            allTypes.remove(typeToDelete);
            types.remove(position);
            typeAdapter.notifyItemRemoved(position);
            Toast.makeText(getActivity(), "Type deleted successfully.", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}