package com.meditrack_pro.controller;

import com.meditrack_pro.dto.DoctorRequest;
import com.meditrack_pro.dto.DoctorResponse;
import com.meditrack_pro.service.DoctorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    // Constructor injection
    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // Create a new doctor
    @PostMapping
    public DoctorResponse createDoctor(@RequestBody DoctorRequest request) {
        return doctorService.createDoctor(request);
    }

    // Get all doctors
    @GetMapping
    public List<DoctorResponse> getAllDoctors() {
        return doctorService.getAllDoctors();
    }

    // Get doctor by ID
    @GetMapping("/{id}")
    public DoctorResponse getDoctorById(@PathVariable Long id) {
        return doctorService.getDoctorById(id);
    }

    // Update doctor
    @PutMapping("/{id}")
    public DoctorResponse updateDoctor(
            @PathVariable Long id,
            @RequestBody DoctorRequest request) {
        return doctorService.updateDoctor(id, request);
    }

    // Delete doctor
    @DeleteMapping("/{id}")
    public String deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return "Doctor deleted successfully";
    }

    // Get total doctor count
    @GetMapping("/count")
    public long getDoctorCount() {
        return doctorService.getDoctorCount();
    }
}