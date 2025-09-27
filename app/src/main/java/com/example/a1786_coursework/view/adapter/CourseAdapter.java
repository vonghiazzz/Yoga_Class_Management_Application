package com.example.a1786_coursework.view.adapter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.a1786_coursework.R;
import com.example.a1786_coursework.model.Course;
import java.util.List;
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.YogaClassViewHolder> {
    private List<Course> courses;
    private OnYogaClassListener onYogaClassListener;
    public CourseAdapter(List<Course> courses, OnYogaClassListener listener) {
        this.courses = courses;
        this.onYogaClassListener = listener;
    }
    public interface OnYogaClassListener {
        void onYogaClassClicked(Course course);
        void onEditClick(int position);
        void onDeleteClick(int position);
    }
    @NonNull
    @Override
    public YogaClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
        return new YogaClassViewHolder(view, onYogaClassListener);
    }
    @Override
    public void onBindViewHolder(@NonNull YogaClassViewHolder holder, int position) {
        Course course = courses.get(position);
        holder.title.setText(course.getId() + " " + course.getType().getName() + " " + course.getLevel());
        holder.date.setText("Day: " + getDayOfWeekString(course.getDayOfWeek()));
        holder.duration.setText("Duration: " + course.getDuration());
        holder.price.setText(String.format("$%.2f", course.getPrice()));
        holder.age.setText("Age: " + course.getAge());
        holder.time.setText("Start Time: " + course.getStartTime());
        holder.type.setText("Type: " + course.getType());
        holder.spots.setText("Available: " + course.getCapacity());
        holder.des.setText("Descriptions: " + course.getDescription());
        holder.itemView.setOnClickListener(v -> {
            onYogaClassListener.onYogaClassClicked(course);
        });
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }
    public void updateClasses(List<Course> newClasses) {
        courses.clear();
        courses.addAll(newClasses);
        notifyDataSetChanged();
    }

    private String getDayOfWeekString(int dayOfWeek) {
        switch (dayOfWeek) {
            case 1:
                return "Monday";
            case 2:
                return "Tuesday";
            case 3:
                return "Wednesday";
            case 4:
                return "Thursday";
            case 5:
                return "Friday";
            case 6:
                return "Saturday";
            case 7:
                return "Sunday";
            default:
                return "Invalid Day";
        }
    }

    public static class YogaClassViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, time, type, spots, price, duration, age, des;
        Button editButton, deleteButton;

        public YogaClassViewHolder(@NonNull View itemView, OnYogaClassListener listener) {
            super(itemView);
            title = itemView.findViewById(R.id.yogaClassTitle);
            price = itemView.findViewById(R.id.price);
            duration = itemView.findViewById(R.id.duration);
            des = itemView.findViewById(R.id.courseDescription);
            age = itemView.findViewById(R.id.age);
            date = itemView.findViewById(R.id.courseDayOfWeek);
            time = itemView.findViewById(R.id.yogaClassTime);
            type = itemView.findViewById(R.id.yogaClassType);
            spots = itemView.findViewById(R.id.yogaClassSpots);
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
}
