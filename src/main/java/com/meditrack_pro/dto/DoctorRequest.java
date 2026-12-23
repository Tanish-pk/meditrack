package com.meditrack_pro.dto;

public class DoctorRequest {

    private String fullName;
    private String specialization;
    private String qualification;
    private String phone;
    private String email;
    private Integer experience;
    private Double consultationFee;
    private String availability;

    // Default constructor
    public DoctorRequest() {
    }

    // Parameterized constructor
    public DoctorRequest(String fullName, String specialization,
                         String qualification, String phone,
                         String email, Integer experience,
                         Double consultationFee, String availability) {
        this.fullName = fullName;
        this.specialization = specialization;
        this.qualification = qualification;
        this.phone = phone;
        this.email = email;
        this.experience = experience;
        this.consultationFee = consultationFee;
        this.availability = availability;
    }

    // Getters and Setters

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getExperience() {
        return experience;
    }

    public void setExperience(Integer experience) {
        this.experience = experience;
    }

    public Double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(Double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }
}