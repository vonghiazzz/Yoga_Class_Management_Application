package com.example.a1786_coursework.model;

public class Teacher extends User {
    private float yearsOfExperience;
    private Float salary;
    private Type type;

    public Teacher(String ID, String userName, String fullName, String birthday, String email, String address, String pass, String phoneNumber, float yearsOfExperience, Float salary, Type type) {
        super(ID, userName, fullName, birthday, address, pass,email, phoneNumber);
        this.yearsOfExperience = yearsOfExperience;
        this.salary = salary;
        this.type = type;
    }
    public Teacher(){}
    public float getYearsOfExperience() {
        return yearsOfExperience;
    }
    public void setYearsOfExperience(float yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }
    public int setTypeId (int typeId){
        return type.getId();
    }
    public Float getSalary() {
        return salary;
    }
    public void setSalary(Float salary) {
        this.salary = salary;
    }
    public Type getType() {
        return type;
    }
    public void setType(Type type) {
        this.type = type;
    }
    @Override
    public String toString() {
        return super.toString();
    }
}
