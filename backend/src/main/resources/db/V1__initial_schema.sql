CREATE TABLE user_account (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(50) NOT NULL,
    email VARCHAR(50) NOT NULL UNIQUE,
    document_number VARCHAR(9) NOT NULL UNIQUE,
    phone_number VARCHAR(12),
    role VARCHAR(16) NOT NULL,
    enabled BOOLEAN NOT NULL
);

CREATE TABLE patient (
    id BIGSERIAL PRIMARY KEY,
    user_account_id BIGINT NOT NULL UNIQUE,
    date_of_birth DATE,
    insurance_number VARCHAR(20),
    blood_type VARCHAR(3),
    allergies VARCHAR(50),
    address VARCHAR(120),
    CONSTRAINT fk_patient_user_account
        FOREIGN KEY (user_account_id) REFERENCES user_account(id)
);

CREATE TABLE professional (
    id BIGSERIAL PRIMARY KEY,
    user_account_id BIGINT NOT NULL UNIQUE,
    speciality VARCHAR(50) NOT NULL,
    license_number VARCHAR(20) NOT NULL,
    CONSTRAINT fk_professional_user_account
        FOREIGN KEY (user_account_id) REFERENCES user_account(id)
);

CREATE TABLE appointment (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    professional_id BIGINT NOT NULL,
    scheduled_at TIMESTAMP(6) NOT NULL,
    status VARCHAR(32) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    notes VARCHAR(2000),
    CONSTRAINT fk_appointment_patient
        FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_appointment_professional
        FOREIGN KEY (professional_id) REFERENCES professional(id)
);

CREATE TABLE prescription (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    professional_id BIGINT NOT NULL,
    medication VARCHAR(120) NOT NULL,
    dosage VARCHAR(120) NOT NULL,
    instructions VARCHAR(1000) NOT NULL,
    issued_at DATE NOT NULL,
    expires_at DATE,
    active BOOLEAN NOT NULL,
    CONSTRAINT fk_prescription_patient
        FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_prescription_professional
        FOREIGN KEY (professional_id) REFERENCES professional(id)
);

CREATE TABLE medical_test (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    professional_id BIGINT NOT NULL,
    test_name VARCHAR(160) NOT NULL,
    result VARCHAR(1200) NOT NULL,
    performed_at TIMESTAMP(6) NOT NULL,
    notes VARCHAR(1200),
    CONSTRAINT fk_medical_test_patient
        FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_medical_test_professional
        FOREIGN KEY (professional_id) REFERENCES professional(id)
);

CREATE TABLE medical_report (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    professional_id BIGINT NOT NULL,
    summary VARCHAR(1000) NOT NULL,
    diagnosis VARCHAR(500) NOT NULL,
    treatment_plan VARCHAR(1200),
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_medical_report_patient
        FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_medical_report_professional
        FOREIGN KEY (professional_id) REFERENCES professional(id)
);

CREATE TABLE vaccine (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    professional_id BIGINT NOT NULL,
    name VARCHAR(160) NOT NULL,
    dose VARCHAR(120),
    administered_at DATE NOT NULL,
    next_dose_at DATE,
    notes VARCHAR(1200),
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_vaccine_patient
        FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_vaccine_professional
        FOREIGN KEY (professional_id) REFERENCES professional(id)
);

CREATE TABLE message (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    professional_id BIGINT NOT NULL,
    sender_user_id BIGINT NOT NULL,
    recipient_user_id BIGINT NOT NULL,
    content VARCHAR(2000) NOT NULL,
    sent_at TIMESTAMP(6) NOT NULL,
    read_at TIMESTAMP(6),
    CONSTRAINT fk_message_patient
        FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_message_professional
        FOREIGN KEY (professional_id) REFERENCES professional(id),
    CONSTRAINT fk_message_sender_user
        FOREIGN KEY (sender_user_id) REFERENCES user_account(id),
    CONSTRAINT fk_message_recipient_user
        FOREIGN KEY (recipient_user_id) REFERENCES user_account(id)
);

CREATE TABLE quick_note (
    id BIGSERIAL PRIMARY KEY,
    professional_id BIGINT NOT NULL,
    content VARCHAR(280) NOT NULL,
    done BOOLEAN NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_quick_note_professional
        FOREIGN KEY (professional_id) REFERENCES professional(id)
);

CREATE TABLE clinical_document (
    id BIGSERIAL PRIMARY KEY,
    medical_report_id BIGINT UNIQUE,
    medical_test_id BIGINT UNIQUE,
    uploaded_by_user_id BIGINT NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    content_type VARCHAR(80) NOT NULL,
    size_bytes BIGINT NOT NULL,
    content BYTEA NOT NULL,
    uploaded_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_clinical_document_medical_report
        FOREIGN KEY (medical_report_id) REFERENCES medical_report(id),
    CONSTRAINT fk_clinical_document_medical_test
        FOREIGN KEY (medical_test_id) REFERENCES medical_test(id),
    CONSTRAINT fk_clinical_document_uploaded_by
        FOREIGN KEY (uploaded_by_user_id) REFERENCES user_account(id)
);

CREATE TABLE user_profile_image (
    id BIGSERIAL PRIMARY KEY,
    user_account_id BIGINT NOT NULL UNIQUE,
    original_filename VARCHAR(255) NOT NULL,
    content_type VARCHAR(80) NOT NULL,
    size_bytes BIGINT NOT NULL,
    content BYTEA NOT NULL,
    uploaded_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_user_profile_image_user_account
        FOREIGN KEY (user_account_id) REFERENCES user_account(id)
);

CREATE TABLE email_reminder_log (
    id BIGSERIAL PRIMARY KEY,
    reminder_key VARCHAR(160) NOT NULL UNIQUE,
    type VARCHAR(60) NOT NULL,
    recipient_email VARCHAR(120) NOT NULL,
    subject VARCHAR(180) NOT NULL,
    sent_at TIMESTAMP(6) NOT NULL
);

CREATE INDEX idx_appointment_patient ON appointment(patient_id);
CREATE INDEX idx_appointment_professional ON appointment(professional_id);
CREATE INDEX idx_prescription_patient ON prescription(patient_id);
CREATE INDEX idx_prescription_professional ON prescription(professional_id);
CREATE INDEX idx_medical_test_patient ON medical_test(patient_id);
CREATE INDEX idx_medical_report_patient ON medical_report(patient_id);
CREATE INDEX idx_vaccine_patient ON vaccine(patient_id);
CREATE INDEX idx_message_patient ON message(patient_id);
CREATE INDEX idx_message_professional ON message(professional_id);
CREATE INDEX idx_quick_note_professional ON quick_note(professional_id);
