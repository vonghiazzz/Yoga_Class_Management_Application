package com.example.a1786_coursework.model;
import java.io.Serializable;
public class Course implements Serializable {
    private int id;
    private static int idCounter = 1001;
    private String title;
    private int dayOfWeek;
    private String description;
    private String startTime;
    private String duration;
    private float price;
    private Level level;
    private int age;
    private int capacity;
    private Type type;
    private enum Level {
        BEGINNER, INTERMEDIATE, ADVANCED
    }
    public Course(String title, int dayOfWeek, String startTime, String duration, Type type, int capacity,float price, int age, String description) {
        this.id = idCounter++;
        this.title = title;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.duration = duration;
        this.type = type;
        this.price = price;
        this.capacity = capacity;
        this.age = age;
        this.description = description;
        this.level = determineLevelByAge(age);
    }
    public static int getIdCounter() {
        return idCounter;
    }
    public static void setIdCounter(int idCounter) {
        Course.idCounter = idCounter;
    }
    public Course(){    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getAge() {
        return age;
    }
    public void setAge(int age) {
        this.age = age;
        this.level = determineLevelByAge(age);
    }
    public Level getLevel() {
        return level;
    }
    public void setLevel(Level level) {
        this.level = level;
    }
    public Level determineLevelByAge(int age) {
        if (age < 18) {
            return Level.BEGINNER;
        } else if (age >= 18 && age <= 40) {
            return Level.INTERMEDIATE;
        } else {
            return Level.ADVANCED;
        }
    }
    public int getDayOfWeek() {
        return dayOfWeek;
    }
    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }


    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return id+" "+ title;
    }
}
