package com.example.a1786_coursework.view.adapter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.YogaClass;
import java.util.ArrayList;
import java.util.List;
public class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.ClassViewHolder> {
    private List<YogaClass> classList;
    private OnClassClickListener listener;
    public interface OnClassClickListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
    }
    public ClassAdapter(List<YogaClass> classList, OnClassClickListener listener) {
        this.classList = classList;
        this.listener = listener;
    }
    @NonNull
    @Override
    public ClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_class, parent, false);
        return new ClassViewHolder(view, listener);
    }
    public void selectAllClasses(boolean isSelected) {
        for (YogaClass yogaClass : classList) {
            yogaClass.setSelected(isSelected);
        }
        notifyDataSetChanged();
    }

    @Override
    public void onBindViewHolder(@NonNull ClassViewHolder holder, int position) {
        YogaClass yogaClass = classList.get(position);
        if (yogaClass != null) {
            holder.idClass.setText(yogaClass.getIdClass() != null ? yogaClass.getIdClass() : "No ID");
            holder.classDate.setText("Date: " + (yogaClass.getDate() != null ? yogaClass.getDate() : "No date"));
            holder.available.setText("Available: " + yogaClass.getAvailable());
            holder.total.setText("Total: " + yogaClass.getTotal());
            holder.selectCheckbox.setChecked(yogaClass.isSelected());
            holder.selectCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                yogaClass.setSelected(isChecked);
            });
            if (yogaClass.getTeacher() != null) {
                holder.teacher.setText("Teacher: " + (yogaClass.getTeacher().getUserName() != null ? yogaClass.getTeacher().getUserName() : "No teacher"));
            } else {
                holder.teacher.setText("Teacher: No teacher");
            }
            if (yogaClass.getCourse() != null) {
                holder.course.setText("Course: " + yogaClass.getCourse().getTitle());
            } else {
                holder.course.setText("Course: No course");
            }
        } else {
            holder.idClass.setText("No ID");
            holder.classDate.setText("No date");
            holder.available.setText("Available: N/A");
            holder.total.setText("Total: N/A");
            holder.teacher.setText("Teacher: N/A");
            holder.course.setText("Course: N/A");
        }
    }
    @Override
    public int getItemCount() {
        return classList.size();
    }
    public List<YogaClass> getSelectedClasses() {
        List<YogaClass> selectedClasses = new ArrayList<>();
        for (YogaClass yogaClass : classList) {
            if (yogaClass.isSelected()) {
                selectedClasses.add(yogaClass);
            }
        }
        return selectedClasses;
    }
    public void updateClasses(List<YogaClass> newClasses) {
        classList.clear();
        classList.addAll(newClasses);
        notifyDataSetChanged();
    }
    public static class ClassViewHolder extends RecyclerView.ViewHolder {
        TextView idClass, classDate, available, total, teacher, course;
        Button editButton, deleteButton;
        CheckBox selectCheckbox;

        public ClassViewHolder(@NonNull View itemView, OnClassClickListener listener) {
            super(itemView);
            idClass = itemView.findViewById(R.id.idClass);
            classDate = itemView.findViewById(R.id.classDate);
            available = itemView.findViewById(R.id.available);
            total = itemView.findViewById(R.id.total);
            teacher = itemView.findViewById(R.id.teacher);
            course = itemView.findViewById(R.id.course);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            selectCheckbox = itemView.findViewById(R.id.selectCheckbox);
            // Set up edit button click
            editButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onEditClick(position);
                }
            });
            deleteButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(position);
                }
            });
        }
    }
}
