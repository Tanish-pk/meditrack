-- MediTrack Pro synthetic demo. Run against a new, empty database:
-- sqlite3 -bail meditrack.db < meditrack_sqlite_demo.sql
-- Amounts are integer cents. Corporate demo pricing is 80% of base price.
-- Lab reports and audit logs are MongoDB data and are not seeded here.
PRAGMA foreign_keys = ON;
BEGIN;

CREATE TABLE patients (
    id INTEGER PRIMARY KEY,
    full_name TEXT NOT NULL,
    date_of_birth TEXT NOT NULL,
    gender TEXT,
    phone TEXT,
    email TEXT
);

CREATE TABLE doctors (
    id INTEGER PRIMARY KEY,
    full_name TEXT NOT NULL,
    specialty TEXT NOT NULL
);

CREATE TABLE prescriptions (
    id INTEGER PRIMARY KEY,
    patient_id INTEGER NOT NULL REFERENCES patients(id),
    doctor_id INTEGER NOT NULL REFERENCES doctors(id),
    patient_name TEXT NOT NULL,
    doctor_name TEXT NOT NULL,
    base_amount_cents INTEGER NOT NULL CHECK (base_amount_cents > 0),
    final_payable_amount_cents INTEGER NOT NULL
        CHECK (final_payable_amount_cents BETWEEN 0 AND base_amount_cents),
    payment_mode TEXT NOT NULL CHECK (payment_mode IN ('CASH', 'INSURANCE', 'CORPORATE')),
    created_at TEXT NOT NULL
);

CREATE TABLE bills (
    id INTEGER PRIMARY KEY,
    prescription_id INTEGER NOT NULL UNIQUE REFERENCES prescriptions(id),
    amount_due_cents INTEGER NOT NULL CHECK (amount_due_cents >= 0),
    paid_at TEXT,
    created_at TEXT NOT NULL,
    CHECK (paid_at IS NULL OR paid_at >= created_at)
);

CREATE INDEX idx_prescriptions_patient ON prescriptions(patient_id, created_at);
CREATE INDEX idx_prescriptions_doctor ON prescriptions(doctor_id, created_at);

WITH RECURSIVE seq(n) AS (
    VALUES (1)
    UNION ALL SELECT n + 1 FROM seq WHERE n < 600
)
INSERT INTO patients (id, full_name, date_of_birth, gender, phone, email)
SELECT n, printf('Demo Patient %03d', n),
       date('1945-01-01', printf('+%d days', (n * 197) % 24472)),
       CASE (n - 1) % 3
           WHEN 0 THEN 'Female'
           WHEN 1 THEN 'Male'
           ELSE 'Non-binary'
       END,
       printf('%s-555-%04d', substr('202212213312415617', ((n - 1) / 100) * 3 + 1, 3),
              100 + (n - 1) % 100),
       printf('patient%03d@example.invalid', n)
FROM seq;

WITH RECURSIVE seq(n) AS (
    VALUES (1)
    UNION ALL SELECT n + 1 FROM seq WHERE n < 20
)
INSERT INTO doctors (id, full_name, specialty)
SELECT n, printf('Dr. Demo %02d', n),
       CASE (n - 1) % 5
           WHEN 0 THEN 'General Medicine'
           WHEN 1 THEN 'Cardiology'
           WHEN 2 THEN 'Radiology'
           WHEN 3 THEN 'Internal Medicine'
           ELSE 'Orthopedics'
       END
FROM seq;

WITH RECURSIVE seq(n) AS (
    VALUES (1)
    UNION ALL SELECT n + 1 FROM seq WHERE n < 900
), seed AS (
    SELECT n, (n - 1) % 600 + 1 AS patient_id,
           (n * 7 + n / 20) % 20 + 1 AS doctor_id,
           2500 + ((n * 37) % 151) * 500 AS base_amount_cents,
           CASE n % 10
               WHEN 0 THEN 'CORPORATE'
               WHEN 1 THEN 'CORPORATE'
               WHEN 2 THEN 'INSURANCE'
               WHEN 3 THEN 'INSURANCE'
               WHEN 4 THEN 'INSURANCE'
               ELSE 'CASH'
           END AS payment_mode,
           datetime('2026-01-01 09:00:00', printf('+%d minutes', (n - 1) * 480)) AS created_at
    FROM seq
)
INSERT INTO prescriptions (
    id, patient_id, doctor_id, patient_name, doctor_name,
    base_amount_cents, final_payable_amount_cents, payment_mode, created_at
)
SELECT s.n, p.id, d.id, p.full_name, d.full_name, s.base_amount_cents,
       CASE s.payment_mode
           WHEN 'INSURANCE' THEN s.base_amount_cents / 5
           WHEN 'CORPORATE' THEN s.base_amount_cents * 4 / 5
           ELSE s.base_amount_cents
       END,
       s.payment_mode, s.created_at
FROM seed AS s
JOIN patients AS p ON p.id = s.patient_id
JOIN doctors AS d ON d.id = s.doctor_id;

INSERT INTO bills (id, prescription_id, amount_due_cents, paid_at, created_at)
SELECT id, id, final_payable_amount_cents,
       CASE WHEN id % 4 <> 0 THEN datetime(created_at, '+30 minutes') END,
       datetime(created_at, '+15 minutes')
FROM prescriptions
WHERE id <= 800;

COMMIT;

-- Checkout queue: prescriptions that do not yet have a bill.
-- SELECT p.id, p.patient_name, p.final_payable_amount_cents
-- FROM prescriptions AS p LEFT JOIN bills AS b ON b.prescription_id = p.id
-- WHERE b.id IS NULL ORDER BY p.created_at DESC LIMIT 10;
