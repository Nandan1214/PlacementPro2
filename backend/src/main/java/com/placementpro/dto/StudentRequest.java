package com.placementpro.dto;

import jakarta.validation.constraints.*;

public class StudentRequest {

    @NotBlank
    @Size(max = 30)
    private String branch;

    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private double cgpa;

    @Min(0)
    private int backlogs;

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