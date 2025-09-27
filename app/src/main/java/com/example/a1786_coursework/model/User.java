package com.example.a1786_coursework.model;
public class User {
    private String ID;
    private String userName;
    private String fullName;
    private String birthday;
    private String email;
    private String address;
    private String pass;
    private String phoneNumber;

    public User(String ID, String userName, String fullName, String birthday, String address, String pass, String email, String phoneNumber) {
        this.ID = ID;
        this.userName = userName;
        this.fullName = fullName;
        this.birthday = birthday;
        this.address = address;
        this.pass = pass;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public User() {
    }

    public String getID() {
        return ID;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }


    @Override
    public String toString() {
        return "Username: "+userName + " (ID: " + ID + ")";
    }
}
