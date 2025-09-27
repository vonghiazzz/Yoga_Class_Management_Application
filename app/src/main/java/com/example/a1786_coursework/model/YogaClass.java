package com.example.a1786_coursework.model;

public class YogaClass {
    private String idClass;
    private String date;
    private int total;
    private int available;
    private Teacher teacher;
    private  Course course;
    private boolean isSelected;
    public YogaClass(String idClass, String date, int total, int available, Teacher teacher, Course course) {
        this.idClass = idClass;
        this.date = date;
        this.total = total;
        this.available = available;
        this.teacher = teacher;
        this.course = course;
    }
    public YogaClass(){}
    public boolean isSelected() {
        return isSelected;
    }
    public void setSelected(boolean selected) {
        isSelected = selected;
    }
    public Teacher getTeacher() {
        return teacher;
    }
    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }
    public Course getCourse() {
        return course;
    }
    public void setCourse(Course course) {
        this.course = course;
    }
    public String getIdClass() {
        return idClass;
    }
    public void setIdClass(String idClass) {
        this.idClass = idClass;
    }
    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }
    public int getTotal() {
        return total;
    }
    public void setTotal(int total) {
        this.total = total;
    }
    public int getAvailable() {
        return available;
    }
    public void setAvailable(int available) {
        this.available = available;
    }
    @Override
    public String toString() {
        return "ID Class: "+ idClass + " Course Title: " + course.getTitle();
    }
}
