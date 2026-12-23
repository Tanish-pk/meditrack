
package com.meditrack_pro.service;

import com.meditrack_pro.model.sql.Billing;
import com.meditrack_pro.repository.sql.BillingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BillingService {

    private final BillingRepository billingRepository;

    public BillingService(BillingRepository billingRepository) {
        this.billingRepository = billingRepository;
    }

    // Create billing
    public Billing createBilling(Billing billing) {
        return billingRepository.save(billing);
    }

    // Get all billings
    public List<Billing> getAllBillings() {
        return billingRepository.findAll();
    }

    // Get billing by ID
    public Optional<Billing> getBillingById(Long id) {
        return billingRepository.findById(id);
    }

    // Update billing
    public Billing updateBilling(Long id, Billing updatedBilling) {
        Billing existingBilling = billingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Billing not found with ID: " + id));

        existingBilling.setPatientId(updatedBilling.getPatientId());
        existingBilling.setAppointmentId(updatedBilling.getAppointmentId());
        existingBilling.setAmount(updatedBilling.getAmount());
        existingBilling.setPaymentStatus(updatedBilling.getPaymentStatus());
        existingBilling.setPaymentMethod(updatedBilling.getPaymentMethod());
        existingBilling.setBillingDate(updatedBilling.getBillingDate());
        existingBilling.setDueDate(updatedBilling.getDueDate());
        existingBilling.setDescription(updatedBilling.getDescription());

        return billingRepository.save(existingBilling);
    }

    // Delete billing
    public void deleteBilling(Long id) {
        if (!billingRepository.existsById(id)) {
            throw new RuntimeException("Billing not found with ID: " + id);
        }

        billingRepository.deleteById(id);
    }

    // Find billings by patient
    public List<Billing> getBillingsByPatientId(Long patientId) {
        return billingRepository.findByPatientId(patientId);
    }

    // Find billings by appointment
    public List<Billing> getBillingsByAppointmentId(Long appointmentId) {
        return billingRepository.findByAppointmentId(appointmentId);
    }

    // Find billings by payment status
    public List<Billing> getBillingsByPaymentStatus(String paymentStatus) {
        return billingRepository.findByPaymentStatus(paymentStatus);
    }
}
