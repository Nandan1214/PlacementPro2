package com.placementpro.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "profiles")
public class Student {

    @Id
    @Column(length = 80)
    private String username;

    @Column(nullable = false, length = 30)
    private String branch;

    @Column(nullable = false)
    private double cgpa;

    @Column(nullable = false)
    private int backlogs;

    public Student() {
    }

    public Student(String username, String branch,
                   double cgpa, int backlogs) {
        this.username = username;
        this.branch = branch;
        this.cgpa = cgpa;
        this.backlogs = backlogs;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    public int getBacklogs() {
        return backlogs;
    }

    public void setBacklogs(int backlogs) {
        this.backlogs = backlogs;
    }
}