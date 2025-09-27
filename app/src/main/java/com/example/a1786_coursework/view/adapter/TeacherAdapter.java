package com.example.a1786_coursework.view.adapter;
import com.example.a1786_coursework.model.Teacher;
import androidx.annotation.NonNull;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.a1786_coursework.R;
import java.util.List;
public class TeacherAdapter extends RecyclerView.Adapter<TeacherAdapter.TeacherViewHolder> {
    private List<Teacher> teachers;
    private OnTeacherListener onTeacherListener;
    public TeacherAdapter(List<Teacher> teachers, OnTeacherListener listener) {
        this.teachers = teachers;
        this.onTeacherListener = listener;
    }
    @NonNull
    @Override
    public TeacherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_teacher, parent, false);
        return new TeacherViewHolder(view, onTeacherListener);
    }
    @Override
    public void onBindViewHolder(@NonNull TeacherViewHolder holder, int position) {
        Teacher teacher = teachers.get(position);
        holder.title.setText(teacher.getID()+" "+teacher.getFullName());
        holder.userName.setText("User Name: " + teacher.getUserName());
        holder.date.setText("Birthday: " + teacher.getBirthday());
        holder.email.setText("Email: " + teacher.getEmail());
        holder.phone.setText("Phone:" + teacher.getPhoneNumber());
        holder.address.setText("Address: " + teacher.getAddress());
        holder.salary.setText("Salary: " + teacher.getSalary());
        if (teacher.getType() != null) {
            holder.type.setText("Major: "+teacher.getType().getName());
        } else {
            holder.type.setText("Unknown");
        }
        holder.yearsOfExperience.setText("Years of Experience: " + teacher.getYearsOfExperience());
    }
    public void updateTeachers(List<Teacher> newTeachers) {
        teachers.clear();
        teachers.addAll(newTeachers);
        notifyDataSetChanged();
    }
    @Override
    public int getItemCount() {
        return teachers.size();
    }
    public static class  TeacherViewHolder extends RecyclerView.ViewHolder {
        TextView title, userName, email, phone, address, yearsOfExperience,date, type, salary;
        Button editButton, deleteButton;

        public TeacherViewHolder(@NonNull View itemView, TeacherAdapter.OnTeacherListener listener) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            date = itemView.findViewById(R.id.birthday);
            type = itemView.findViewById(R.id.type);
            salary = itemView.findViewById(R.id.salary);
            userName = itemView.findViewById(R.id.userName);
            email = itemView.findViewById(R.id.email);
            phone = itemView.findViewById(R.id.phone);
            address = itemView.findViewById(R.id.address);
            yearsOfExperience = itemView.findViewById(R.id.yearsOfExperience);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);

            editButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onEditClick(position);
                    }
                }
            });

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
    public interface OnTeacherListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
    }
}