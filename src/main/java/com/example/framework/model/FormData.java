package com.example.framework.model;

public class FormData {
    private final String firstName;
    private final String lastName;
    private final String jobTitle;
    private final String education;
    private final String gender;
    private final String experience;
    private final String date;
    private final int rowIndex;

    public FormData(int rowIndex, String firstName, String lastName, String jobTitle,
                    String education, String gender, String experience, String date) {
        this.rowIndex = rowIndex;
        this.firstName = firstName;
        this.lastName = lastName;
        this.jobTitle = jobTitle;
        this.education = education;
        this.gender = gender;
        this.experience = experience;
        this.date = date;
    }

    public int getRowIndex() {
        return rowIndex;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getEducation() {
        return education;
    }

    public String getGender() {
        return gender;
    }

    public String getExperience() {
        return experience;
    }

    public String getDate() {
        return date;
    }
}
