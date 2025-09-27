package com.example.a1786_coursework.model;

public class Type {
    private int id;
    private static int idCounter = 1001;
    private String name;
    private String description;

    public Type(String name, String description) {
        this.id = idCounter++;
        this.name = name;
        this.description = description;
    }
    public Type(){}
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public static int getIdCounter() {
        return idCounter;
    }
    public static void setIdCounter(int idCounter) {
        Type.idCounter = idCounter;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    @Override
    public String toString() {
        return name;
    }
}
