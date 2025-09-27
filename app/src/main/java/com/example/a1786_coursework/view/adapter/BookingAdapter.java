package com.example.a1786_coursework.view.adapter;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Booking;
import java.util.List;
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder>  {
    private List<Booking> bookings;
    public BookingAdapter(List<Booking> bookings) {
        this.bookings = bookings;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        holder.id.setText("ID: " + booking.getId());
        holder.name.setText("Name: " + booking.getName());
        holder.phone.setText("Phone: " + booking.getPhone());
        holder.price.setText("Price: " + booking.getDiscountedPrice());
        if (booking.getCustomerId() == null || booking.getCustomerId().isEmpty()) {
            holder.customer.setText("Guest Booking (No Login)");
        } else {
            holder.customer.setText("Customer ID: " + booking.getCustomerId());
        }
        holder.yogaClass.setText("Class ID: " + booking.getYogaClassId());
        holder.bookingDate.setText("Date: " + booking.getBookingDate());
        holder.status.setText("Status: " + booking.isStatus());
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView id, customer, yogaClass, bookingDate, status, name, phone, price;
        Button editButton, deleteButton;
        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            id = itemView.findViewById(R.id.id);
            name = itemView.findViewById(R.id.name);
            phone = itemView.findViewById(R.id.phone);
            price = itemView.findViewById(R.id.price);
            customer = itemView.findViewById(R.id.customer);
            yogaClass = itemView.findViewById(R.id.yogaClass);
            bookingDate = itemView.findViewById(R.id.bookingDate);
            status = itemView.findViewById(R.id.status);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);

        }
    }
}