package com.example.a1786_coursework.view.fragment;
import android.app.AlertDialog;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.example.a1786_coursework.Database.Database;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Customer;
import com.example.a1786_coursework.view.adapter.CustomerAdapter;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class CustomerFragment extends Fragment implements CustomerAdapter.OnCustomerListener {
    private RecyclerView recyclerView;
    private CustomerAdapter customerAdapter;
    private List<Customer> customers;
    private List<Customer> allCustomers;
    private EditText searchInput;
    private Database database;
    FirebaseDatabase firebaseDatabase;
    DatabaseReference customersRef;

    public CustomerFragment() { }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        customers = new ArrayList<>();
        firebaseDatabase = FirebaseDatabase.getInstance("https://coursework-3f631-default-rtdb.firebaseio.com/");
        customersRef = firebaseDatabase.getReference("Customers");
        syncCustomersFromFirebaseToSQLite();
        allCustomers = new ArrayList<>();
        database = new Database(getActivity());
        allCustomers = database.getAllCustomers();
        if (allCustomers.isEmpty()) {
            Toast.makeText(getActivity(), "No customers available.", Toast.LENGTH_SHORT).show();
            return;
        }
        customers.addAll(allCustomers);
    }

    public void syncCustomersFromFirebaseToSQLite() {
        customersRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String previousChildName) {
                Customer customer = dataSnapshot.getValue(Customer.class);
                if(customer==null){
                    Log.e("CustomerSync", "Received null customer object");
                }
                else{
                    customer.setID(dataSnapshot.getKey());
                    Log.d("FirebaseData", "Customer data: " + customer.toString());
                    addCustomerToSQLite(customer);
                }
            }
            @Override
            public void onChildChanged(DataSnapshot dataSnapshot, String previousChildName) {
                Customer updatedCustomer = dataSnapshot.getValue(Customer.class);
                updatedCustomer.setID(dataSnapshot.getKey());
                updateCustomerInSQLite(updatedCustomer);
            }

            @Override
            public void onChildRemoved(DataSnapshot dataSnapshot) {
                String customerId = dataSnapshot.getKey();
                deleteCustomerFromSQLite(customerId);
            }
            @Override
            public void onChildMoved(DataSnapshot dataSnapshot, String previousChildName) { /* Bỏ qua */ }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("FirebaseSync", "Error syncing data: " + databaseError.getMessage());
            }
        });
    }
    public void addCustomerToSQLite(Customer customer) {
        if (customer.getMember() != null) {
            customer.setMember(Customer.MemberLevel.getLevelByPoints(customer.getPoint()));
        } else {
            customer.setMember(Customer.MemberLevel.getLevelByPoints(0));
        }
        database.addCustomer(customer);
    }

    public void updateCustomerInSQLite(Customer customer) {
        database.updateCustomer(customer);
    }

    public void deleteCustomerFromSQLite(String customerId) {
        database.deleteCustomer(customerId);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_customer, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        customerAdapter = new CustomerAdapter(customers, this);
        recyclerView.setAdapter(customerAdapter);
        searchInput = view.findViewById(R.id.searchInput);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                searchCustomer(query);
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        return view;      }
    private void searchCustomer(String query) {
        List<Customer> filteredCustomer = new ArrayList<>();
        if (query.isEmpty()) {
            filteredCustomer.addAll(allCustomers);
        } else {
            for (Customer customer : allCustomers) {
                boolean matchesCustomer = customer.getUserName().toLowerCase().contains(query.toLowerCase());
                boolean matchesId = customer.getID().toLowerCase().contains(query.toLowerCase());
                boolean matchesFullName = customer.getFullName().toLowerCase().contains(query.toLowerCase());
                if (matchesCustomer || matchesId||matchesFullName) {
                    filteredCustomer.add(customer);
                }
            }
        }
        customerAdapter.updateCustomers(filteredCustomer);
        if (filteredCustomer.isEmpty()) {
            Toast.makeText(getActivity(), "No customers found.", Toast.LENGTH_SHORT).show();
        }
    }
    private boolean isWifiConnected() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            NetworkInfo networkInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            return networkInfo != null && networkInfo.isConnected();
        }
        return false;
    }
    @Override
    public void onDeleteClick(int position) {
        if (!isWifiConnected()) {
            Toast.makeText(getContext(), "No Wi-Fi connection. Please connect to Wi-Fi to delete the customer.", Toast.LENGTH_SHORT).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Delete Customer");
        builder.setMessage("Are you sure you want to delete this customer?");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            Customer customerToDelete = customers.get(position);
            FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance("https://coursework-3f631-default-rtdb.firebaseio.com/");
            DatabaseReference databaseReference = firebaseDatabase.getReference("Customers");
            String customerId = customerToDelete.getID();
            databaseReference.child(customerId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        showDeleteProgress(customerToDelete, position, databaseReference);
                    } else {
                        database.deleteCustomer(customerToDelete.getID());
                        allCustomers.remove(customerToDelete);
                        customers.remove(position);
                        customerAdapter.notifyDataSetChanged();
                        Toast.makeText(getContext(), "Customer has been deleted locally.", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.e("Firebase", "Error checking customer existence: " + databaseError.getMessage());
                    Toast.makeText(getContext(), "Error checking customer existence.", Toast.LENGTH_SHORT).show();
                }
            });
        });
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    private void showDeleteProgress(Customer customerToDelete, int position, DatabaseReference databaseReference) {
        ProgressBar progressBar = getView().findViewById(R.id.progressBar);
        TextView progressText = getView().findViewById(R.id.progressText); // TextView để hiển thị phần trăm
        progressBar.setVisibility(View.VISIBLE);
        progressText.setVisibility(View.VISIBLE);
        progressBar.setProgress(0);
        progressText.setText("0%");
        String customerId = customerToDelete.getID();
        databaseReference.child(customerId).removeValue()
                .addOnSuccessListener(aVoid -> {
                    AtomicInteger currentProgress = new AtomicInteger(0);
                    int totalProgress = 100;
                    updateDeleteProgress(progressBar, progressText, currentProgress, totalProgress, position, customerToDelete);
                })
                .addOnFailureListener(e -> {
                    Log.e("Firebase", "Error deleting customer data: " + e.getMessage());
                    Toast.makeText(getContext(), "Error deleting customer from Firebase.", Toast.LENGTH_SHORT).show();
                });
    }
    private void updateDeleteProgress(ProgressBar progressBar, TextView progressText,
                                      AtomicInteger currentProgress, int totalProgress,
                                      int position, Customer customerToDelete) {
        new Thread(() -> {
            while (currentProgress.get() < totalProgress) {
                try {
                    Thread.sleep(50);
                    currentProgress.getAndIncrement();
                    requireActivity().runOnUiThread(() -> {
                        progressBar.setProgress(currentProgress.get());
                        progressText.setText(currentProgress.get() + "%");
                        if (currentProgress.get() == totalProgress) {
                            database.deleteCustomer(customerToDelete.getID());
                            allCustomers.remove(customerToDelete);
                            customers.remove(position);
                            customerAdapter.notifyDataSetChanged();
                            progressBar.setVisibility(View.GONE);
                            progressText.setVisibility(View.GONE);

                            Toast.makeText(getContext(), "Customer deleted successfully.", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}