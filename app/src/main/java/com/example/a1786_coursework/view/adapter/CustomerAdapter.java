package com.example.a1786_coursework.view.adapter;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Customer;
import java.util.List;
public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder> {
    private List<Customer> customers;
    private OnCustomerListener onCustomerListener;
    public CustomerAdapter(List<Customer> customers, OnCustomerListener listener) {
        this.customers = customers;
        this.onCustomerListener = listener;
    }
    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_customer, parent, false);
        return new CustomerViewHolder(view, onCustomerListener);
    }
    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        Customer customer = customers.get(position);
        holder.title.setText(customer.getID()+" "+customer.getFullName());
        holder.userName.setText("User Name: " + customer.getUserName());
        holder.date.setText("Birthday: " + customer.getBirthday());
        holder.email.setText("Email: " + customer.getEmail());
        holder.phone.setText("Phone:" + customer.getPhoneNumber());
        holder.address.setText("Address: " + customer.getAddress());
        holder.point.setText("Total point: " + customer.getPoint());
        holder.member.setText("Member: " + customer.getMember());
    }
    public void updateCustomers(List<Customer> newCustomers) {
        customers.clear();
        customers.addAll(newCustomers);
        notifyDataSetChanged();
    }
    @Override
    public int getItemCount() {
        return customers.size();
    }
    public static class  CustomerViewHolder extends RecyclerView.ViewHolder {
        TextView title, userName, email, phone, address, point,date, member;
        Button  deleteButton;

        public CustomerViewHolder(@NonNull View itemView, CustomerAdapter.OnCustomerListener listener) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            date = itemView.findViewById(R.id.birthday);
            point = itemView.findViewById(R.id.point);
            userName = itemView.findViewById(R.id.userName);
            email = itemView.findViewById(R.id.email);
            phone = itemView.findViewById(R.id.phone);
            address = itemView.findViewById(R.id.address);
            member = itemView.findViewById(R.id.member);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(position);
                    }
                }
            });
        }
    }
    public interface OnCustomerListener {
        void onDeleteClick(int position);
    }
}