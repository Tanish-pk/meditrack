package com.meditrack_pro;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MeditrackProApplicationTests {

	private static Path testDatabase;

	@Autowired
	private MockMvc mockMvc;

	@DynamicPropertySource
	static void configureTestDatabase(DynamicPropertyRegistry registry) {
		try {
			testDatabase = Files.createTempFile("meditrack-api-tests-", ".db");
			try (Connection connection = DriverManager.getConnection(
					"jdbc:sqlite:" + testDatabase.toAbsolutePath());
				 Statement statement = connection.createStatement()) {
				statement.executeUpdate("""
						CREATE TABLE patients (
							id INTEGER PRIMARY KEY,
							full_name TEXT NOT NULL,
							date_of_birth TEXT NOT NULL,
							gender TEXT,
							phone TEXT,
							email TEXT
						)
						""");
				statement.executeUpdate("""
						INSERT INTO patients (id, full_name, date_of_birth)
						VALUES (1, 'Demo Patient 001', '1945-07-17')
						""");
				statement.executeUpdate("""
						CREATE TABLE doctors (
							id INTEGER PRIMARY KEY,
							full_name TEXT NOT NULL,
							specialty TEXT NOT NULL
						)
						""");
				statement.executeUpdate("""
						INSERT INTO doctors (id, full_name, specialty)
						VALUES (2, 'Dr. Demo 02', 'Cardiology')
						""");
			}
		} catch (IOException | SQLException exception) {
			throw new IllegalStateException("Unable to initialize API test database", exception);
		}

		registry.add("spring.datasource.url",
				() -> "jdbc:sqlite:" + testDatabase.toAbsolutePath());
	}

	@AfterAll
	static void deleteTestDatabase() throws IOException {
		if (testDatabase != null) {
			Files.deleteIfExists(testDatabase);
		}
	}

	@Test
	void contextLoads() {
	}

	@Test
	void doctorApiReturnsCreatedDoctorFields() throws Exception {
		mockMvc.perform(post("/api/doctors")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "fullName": "Dr. Test",
								  "specialization": "Cardiology",
								  "qualification": "MD",
								  "phone": "555-0100",
								  "email": "doctor@example.test",
								  "experience": 8,
								  "consultationFee": 125.5,
								  "availability": "Weekdays"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.specialization").value("Cardiology"))
				.andExpect(jsonPath("$.consultationFee").value(125.5));

		mockMvc.perform(get("/api/doctors"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].specialization", hasItem("Cardiology")));

		mockMvc.perform(get("/api/doctors/2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Dr. Demo 02"))
				.andExpect(jsonPath("$.specialization").value("Cardiology"));
	}

	@Test
	void patientApiReturnsSeededRecordsAtStandardAndLegacyRoutes() throws Exception {
		mockMvc.perform(get("/api/patients"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].fullName").value("Demo Patient 001"));

		mockMvc.perform(get("/api/patients/getPatientList"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].fullName").value("Demo Patient 001"));

		mockMvc.perform(get("/api/patients/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Demo Patient 001"));
	}

	@Test
	void appointmentApiPersistsAndReturnsFields() throws Exception {
		mockMvc.perform(post("/api/appointments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "patientId": 10,
								  "doctorId": 20,
								  "appointmentDate": "2026-12-24",
								  "appointmentTime": "10:30",
								  "status": "SCHEDULED",
								  "reason": "Consultation"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.patientId").value(10))
				.andExpect(jsonPath("$.doctorId").value(20))
				.andExpect(jsonPath("$.reason").value("Consultation"));

		mockMvc.perform(get("/api/appointments"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].reason").value("Consultation"));
	}

	@Test
	void billingApiPersistsAndReturnsFields() throws Exception {
		mockMvc.perform(post("/api/billings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "patientId": 10,
								  "appointmentId": 20,
								  "amount": 125.50,
								  "paymentStatus": "PENDING",
								  "paymentMethod": "CASH",
								  "billingDate": "2026-12-23",
								  "dueDate": "2026-12-30",
								  "description": "Consultation fee"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.patientId").value(10))
				.andExpect(jsonPath("$.amount").value(125.50))
				.andExpect(jsonPath("$.paymentStatus").value("PENDING"));

		mockMvc.perform(get("/api/billings"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].description").value("Consultation fee"));
	}

}
