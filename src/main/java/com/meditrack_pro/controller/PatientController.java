
package com.meditrack_pro.controller;

import com.meditrack_pro.dto.PatientRequest;
import com.meditrack_pro.dto.PatientResponse;
import com.meditrack_pro.model.sql.Patient;
import com.meditrack_pro.service.PatientService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // Register a new patient
    @PostMapping
    public PatientResponse savePatient(@RequestBody PatientRequest request) {

        Patient patient = new Patient(
                request.getFullName(),
                request.getDateOfBirth(),
                request.getGender(),
                request.getPhone(),
                request.getEmail()
        );

        Patient savedPatient = patientService.savePatient(patient);

        return convertToResponse(savedPatient);
    }

    // Retrieve all patients
    @GetMapping({"", "/getPatientList"})
    public List<PatientResponse> getAllPatients() {

        return patientService.getAllPatients()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Retrieve patient by ID
    @GetMapping("/{id}")
    public PatientResponse getPatientById(@PathVariable Long id) {

        Patient patient = patientService.getPatientById(id);

        return convertToResponse(patient);
    }

    // Update patient details
    @PutMapping("/{id}")
    public PatientResponse updatePatient(
            @PathVariable Long id,
            @RequestBody PatientRequest request) {

        Patient updatedPatient = new Patient(
                request.getFullName(),
                request.getDateOfBirth(),
                request.getGender(),
                request.getPhone(),
                request.getEmail()
        );

        Patient savedPatient =
                patientService.updatePatient(id, updatedPatient);

        return convertToResponse(savedPatient);
    }

    // Delete patient
    @DeleteMapping("/{id}")
    public void deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
    }

    // Count patients
    @GetMapping("/count")
    public long countPatients() {
        return patientService.countPatients();
    }

    // Convert Patient entity to PatientResponse DTO
    private PatientResponse convertToResponse(Patient patient) {

        return new PatientResponse(
                patient.getId(),
                patient.getFullName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getPhone(),
                patient.getEmail()
        );
    }
}
