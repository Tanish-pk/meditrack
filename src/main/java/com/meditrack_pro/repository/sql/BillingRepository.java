
package com.meditrack_pro.repository.sql;

import com.meditrack_pro.model.sql.Billing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BillingRepository extends JpaRepository<Billing, Long> {

    List<Billing> findByPatientId(Long patientId);

    List<Billing> findByAppointmentId(Long appointmentId);

    List<Billing> findByPaymentStatus(String paymentStatus);

}
