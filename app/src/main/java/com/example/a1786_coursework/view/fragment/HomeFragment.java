package com.example.a1786_coursework.view.fragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.example.a1786_coursework.R;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate layout cho HomeFragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Khởi tạo các ImageView
        ImageView imgManageClasses = view.findViewById(R.id.img_manage_classes);
        ImageView imgManageCourses = view.findViewById(R.id.img_manage_courses);
        ImageView imgManageTeachers = view.findViewById(R.id.img_manage_teachers);
        ImageView imgManageCustomers = view.findViewById(R.id.img_manage_customers);

        // Xử lý sự kiện nhấn hình ảnh "Manage Classes"
        imgManageClasses.setOnClickListener(v -> {
            // Thay đổi fragment sang ClassFragment
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new ClassFragment()) // Thay R.id.fragment_container bằng ID của container chứa các fragment
                    .commit();
        });

        // Xử lý sự kiện nhấn hình ảnh "Manage Courses"
        imgManageCourses.setOnClickListener(v -> {
            // Thay đổi fragment sang CourseFragment
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new CourseFragment())
                    .commit();
        });

        // Xử lý sự kiện nhấn hình ảnh "Manage Teachers"
        imgManageTeachers.setOnClickListener(v -> {
            // Thay đổi fragment sang TeacherFragment
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new TeacherFragment())
                    .commit();
        });

        // Xử lý sự kiện nhấn hình ảnh "Manage Customers"
        imgManageCustomers.setOnClickListener(v -> {
            // Thay đổi fragment sang CustomerFragment
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new CustomerFragment())
                    .commit();
        });

        return view;
    }
}
