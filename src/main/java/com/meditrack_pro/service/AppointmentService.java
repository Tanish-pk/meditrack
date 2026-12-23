
package com.meditrack_pro.service;

import com.meditrack_pro.model.sql.Appointment;
import com.meditrack_pro.repository.sql.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }
    // Create appointment
    public Appointment createAppointment(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }

    // Get all appointments
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // Get appointment by ID
    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id);
    }

    // Update appointment
    public Appointment updateAppointment(
            Long id, Appointment updatedAppointment) {

        Appointment existingAppointment =
                appointmentRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException(
                        "Appointment not found with ID: " + id));

        existingAppointment.setPatientId(
                updatedAppointment.getPatientId());

        existingAppointment.setDoctorId(
                updatedAppointment.getDoctorId());

        existingAppointment.setAppointmentDate(
                updatedAppointment.getAppointmentDate());

        existingAppointment.setAppointmentTime(
                updatedAppointment.getAppointmentTime());

        existingAppointment.setStatus(
                updatedAppointment.getStatus());

        existingAppointment.setReason(
                updatedAppointment.getReason());

        return appointmentRepository.save(existingAppointment);
    }

    // Delete appointment
    public void deleteAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new RuntimeException(
                    "Appointment not found with ID: " + id);
        }

        appointmentRepository.deleteById(id);
    }

    // Get appointments by patient ID
    public List<Appointment> getAppointmentsByPatientId(
            Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    // Get appointments by doctor ID
    public List<Appointment> getAppointmentsByDoctorId(
            Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }
}
