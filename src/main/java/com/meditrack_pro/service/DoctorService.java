package com.meditrack_pro.service;

import com.meditrack_pro.dto.DoctorRequest;
import com.meditrack_pro.dto.DoctorResponse;
import com.meditrack_pro.model.sql.Doctor;
import com.meditrack_pro.repository.sql.DoctorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    // Constructor injection
    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    // Convert Doctor entity to DoctorResponse
    private DoctorResponse convertToResponse(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getFullName(),
                doctor.getSpecialization(),
                doctor.getQualification(),
                doctor.getPhone(),
                doctor.getEmail(),
                doctor.getExperience(),
                doctor.getConsultationFee(),
                doctor.getAvailability()
        );
    }

    // Register a new doctor
    public DoctorResponse createDoctor(DoctorRequest request) {

        Doctor doctor = new Doctor(
                request.getFullName(),
                request.getSpecialization(),
                request.getQualification(),
                request.getPhone(),
                request.getEmail(),
                request.getExperience(),
                request.getConsultationFee(),
                request.getAvailability()
        );

        Doctor savedDoctor = doctorRepository.save(doctor);

        return convertToResponse(savedDoctor);
    }

    // Get all doctors
    public List<DoctorResponse> getAllDoctors() {

        return doctorRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get doctor by ID
    public DoctorResponse getDoctorById(Long id) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found with ID: " + id));

        return convertToResponse(doctor);
    }

    // Update doctor
    public DoctorResponse updateDoctor(Long id, DoctorRequest request) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found with ID: " + id));

        doctor.setFullName(request.getFullName());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setQualification(request.getQualification());
        doctor.setPhone(request.getPhone());
        doctor.setEmail(request.getEmail());
        doctor.setExperience(request.getExperience());
        doctor.setConsultationFee(request.getConsultationFee());
        doctor.setAvailability(request.getAvailability());

        Doctor updatedDoctor = doctorRepository.save(doctor);

        return convertToResponse(updatedDoctor);
    }

    // Delete doctor
    public void deleteDoctor(Long id) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found with ID: " + id));

        doctorRepository.delete(doctor);
    }

    // Count doctors
    public long getDoctorCount() {

        return doctorRepository.count();
    }
}