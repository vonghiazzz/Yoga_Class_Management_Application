package com.example.a1786_coursework.view.fragment;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import com.example.a1786_coursework.Database.Database;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Booking;
import com.example.a1786_coursework.model.Customer;
import com.example.a1786_coursework.model.YogaClass;
import com.example.a1786_coursework.view.adapter.BookingAdapter;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.List;

public class BookingFragment extends Fragment{
    private RecyclerView recyclerView;
    private BookingAdapter bookingAdapter;
    private List<Booking> bookings;
    private List<Booking> allBookings;
    private List<Customer> customers;
    private List<YogaClass> yogaClasses;
    private Database database;
    FirebaseDatabase firebaseDatabase;
    DatabaseReference bookingsRef;

    public BookingFragment() {    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bookings = new ArrayList<>();
        allBookings = new ArrayList<>();
        customers = new ArrayList<>();
        yogaClasses = new ArrayList<>();
        database = new Database(getActivity());
        firebaseDatabase = FirebaseDatabase.getInstance("https://coursework-3f631-default-rtdb.firebaseio.com/");
        bookingsRef = firebaseDatabase.getReference("Bookings");
        syncBookingsFromFirebaseToSQLite();
        customers = database.getAllCustomers();
        if (customers.isEmpty()) {
            Toast.makeText(getActivity(), "No customers available.", Toast.LENGTH_SHORT).show();
        }
        yogaClasses = database.getAllClasses();
        if (yogaClasses.isEmpty()) {
            Toast.makeText(getActivity(), "No classes available.", Toast.LENGTH_SHORT).show();
        }
    }
    public void addBookingToSQLite(Booking booking) {
        if (booking == null || booking.getId() == null || booking.getId().isEmpty()) {
            Log.e("BookingFragment", "Booking ID is null or empty, skipping insertion.");
            return;
        }
        if (!isBookingExists(booking.getId())) {
            database.addBooking(booking);
            Log.d("SQLiteSync", "Booking added to SQLite: " + booking.toString());
        } else {
            updateBookingInSQLite(booking);
            Log.d("SQLiteSync", "Booking updated in SQLite: " + booking.toString());
        }
    }
    public void updateBookingInSQLite(Booking booking) {
        if (booking != null) {
            database.updateBooking(booking);
        }
    }
    public void deleteBookingFromSQLite(String bookingId) {
        if (bookingId != null) {
            database.deleteBooking(bookingId);
        }
    }

    public void syncBookingsFromFirebaseToSQLite() {
        bookingsRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String previousChildName) {
                Booking booking = dataSnapshot.getValue(Booking.class);
                if (booking == null) {
                    Log.e("BookingFragment", "Received null booking, skipping.");
                    return;
                }

                String bookingKey = dataSnapshot.getKey();
                if (bookingKey != null) {
                    booking.setId(bookingKey);
                } else {
                    Log.e("BookingFragment", "Received null booking key, skipping.");
                    return;
                }
                if (booking.getCustomerId() == null || booking.getCustomerId().isEmpty()) {
                    Log.d("BookingFragment", "Booking without customerId: " + booking.getId());
                    booking.setCustomerId("");
                } else {
                    Log.d("BookingFragment", "Booking with customerId: " + booking.getCustomerId());
                }
                if (!isBookingExists(booking.getId())) {
                    addBookingToSQLite(booking);
                    bookings.add(booking);
                } else {
                    updateBookingInSQLite(booking);
                    int index = findBookingIndexById(booking.getId());
                    if (index != -1) {
                        bookings.set(index, booking);
                    } else {
                        bookings.add(booking);
                    }
                }
                bookingAdapter.notifyDataSetChanged();
            }
            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String previousChildName) {
                Booking booking = dataSnapshot.getValue(Booking.class);
                if (booking != null) {
                    String bookingKey = dataSnapshot.getKey();
                    if (bookingKey != null) {
                        booking.setId(bookingKey);
                    }
                    if (!isBookingExists(booking.getId())) {
                        addBookingToSQLite(booking);
                    } else {
                        updateBookingInSQLite(booking);
                    }
                    int index = findBookingIndexById(booking.getId());
                    if (index != -1) {
                        bookings.set(index, booking);
                    } else {
                        bookings.add(booking);
                    }
                    allBookings = database.getAllBooking();
                    bookings.clear();
                    bookings.addAll(allBookings);
                    bookingAdapter.notifyDataSetChanged();
                    if (allBookings.isEmpty()) {
                        Toast.makeText(getActivity(), "No bookings available.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {
                String bookingId = dataSnapshot.getKey();
                if (bookingId != null) {
                    deleteBookingFromSQLite(bookingId);
                    bookings.removeIf(b -> b.getId().equals(bookingId));
                    bookingAdapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String previousChildName) {
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("Firebase", "Error syncing bookings: " + databaseError.getMessage());
            }
        });
    }
    private int findBookingIndexById(String bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).getId().equals(bookingId)) {
                return i;
            }
        }
        return -1;
    }
    private boolean isBookingExists(String bookingId) {
        if (bookingId == null) {
            Log.e("BookingFragment", "Booking ID is null, skipping check.");
            return false;
        }

        SQLiteDatabase db = database.getReadableDatabase();
        Cursor cursor = db.query(
                "Booking",
                new String[]{"id"},
                "id = ?",
                new String[]{bookingId},
                null, null, null
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_booking, container, false);

        // Khởi tạo RecyclerView và adapter
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        bookingAdapter = new BookingAdapter(bookings);
        recyclerView.setAdapter(bookingAdapter);
        bookingAdapter.notifyDataSetChanged();


        return view;
    }
}