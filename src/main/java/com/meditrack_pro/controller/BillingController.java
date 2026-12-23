
package com.meditrack_pro.controller;

import com.meditrack_pro.model.sql.Billing;
import com.meditrack_pro.service.BillingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/billings")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    // Create billing
    @PostMapping
    public ResponseEntity<Billing> createBilling(@RequestBody Billing billing) {
        return ResponseEntity.ok(billingService.createBilling(billing));
    }

    // Get all billings
    @GetMapping
    public ResponseEntity<List<Billing>> getAllBillings() {
        return ResponseEntity.ok(billingService.getAllBillings());
    }

    // Get billing by ID
    @GetMapping("/{id}")
    public ResponseEntity<Billing> getBillingById(@PathVariable Long id) {
        return billingService.getBillingById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update billing
    @PutMapping("/{id}")
    public ResponseEntity<Billing> updateBilling(
            @PathVariable Long id,
            @RequestBody Billing billing) {
        return ResponseEntity.ok(billingService.updateBilling(id, billing));
    }

    // Delete billing
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBilling(@PathVariable Long id) {
        billingService.deleteBilling(id);
        return ResponseEntity.noContent().build();
    }

    // Get billings by patient ID
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Billing>> getBillingsByPatientId(
            @PathVariable Long patientId) {
        return ResponseEntity.ok(
                billingService.getBillingsByPatientId(patientId));
    }

    // Get billings by appointment ID
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<List<Billing>> getBillingsByAppointmentId(
            @PathVariable Long appointmentId) {
        return ResponseEntity.ok(
                billingService.getBillingsByAppointmentId(appointmentId));
    }

    // Get billings by payment status
    @GetMapping("/status/{paymentStatus}")
    public ResponseEntity<List<Billing>> getBillingsByPaymentStatus(
            @PathVariable String paymentStatus) {
        return ResponseEntity.ok(
                billingService.getBillingsByPaymentStatus(paymentStatus));
    }
}
