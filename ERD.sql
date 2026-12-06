-- ERD konseptual untuk dokumentasi UAS. Aplikasi saat ini menggunakan in-memory repository.
CREATE TABLE users (
  username VARCHAR(50) PRIMARY KEY,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL
);
CREATE TABLE doctors (
  doctor_id VARCHAR(20) PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  specialty VARCHAR(100) NOT NULL
);
CREATE TABLE nurses (
  nurse_id VARCHAR(20) PRIMARY KEY,
  name VARCHAR(100) NOT NULL
);
CREATE TABLE rooms (
  room_number VARCHAR(20) PRIMARY KEY,
  room_class VARCHAR(20) NOT NULL,
  nightly_rate DECIMAL(14,2) NOT NULL,
  occupied BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE patients (
  medical_record_number VARCHAR(20) PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  age INT NOT NULL,
  doctor_id VARCHAR(20),
  admission_date DATE,
  discharge_date DATE,
  FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
);
CREATE TABLE room_stays (
  stay_id BIGINT PRIMARY KEY,
  medical_record_number VARCHAR(20) NOT NULL,
  room_number VARCHAR(20) NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE,
  FOREIGN KEY (medical_record_number) REFERENCES patients(medical_record_number),
  FOREIGN KEY (room_number) REFERENCES rooms(room_number)
);
CREATE TABLE daily_records (
  record_id BIGINT PRIMARY KEY,
  medical_record_number VARCHAR(20) NOT NULL,
  record_date DATE NOT NULL,
  systolic DECIMAL(6,2), diastolic DECIMAL(6,2), temperature DECIMAL(4,1), heart_rate DECIMAL(6,2), notes VARCHAR(500),
  FOREIGN KEY (medical_record_number) REFERENCES patients(medical_record_number)
);
CREATE TABLE medical_actions (
  action_id BIGINT PRIMARY KEY,
  medical_record_number VARCHAR(20) NOT NULL,
  action_name VARCHAR(150) NOT NULL,
  cost DECIMAL(14,2) NOT NULL,
  FOREIGN KEY (medical_record_number) REFERENCES patients(medical_record_number)
);
CREATE TABLE medications (
  medication_id BIGINT PRIMARY KEY,
  medical_record_number VARCHAR(20) NOT NULL,
  medication_name VARCHAR(150) NOT NULL,
  daily_cost DECIMAL(14,2) NOT NULL,
  FOREIGN KEY (medical_record_number) REFERENCES patients(medical_record_number)
);
CREATE TABLE laboratory_requests (
  request_id BIGINT PRIMARY KEY,
  medical_record_number VARCHAR(20) NOT NULL,
  test_name VARCHAR(150) NOT NULL,
  result TEXT,
  status VARCHAR(20) NOT NULL,
  requested_at TIMESTAMP NOT NULL,
  FOREIGN KEY (medical_record_number) REFERENCES patients(medical_record_number)
);
CREATE TABLE bills (
  bill_id BIGINT PRIMARY KEY,
  medical_record_number VARCHAR(20) NOT NULL,
  issued_date DATE NOT NULL,
  total DECIMAL(14,2) NOT NULL,
  insurance_covered DECIMAL(14,2) NOT NULL,
  remaining DECIMAL(14,2) NOT NULL,
  FOREIGN KEY (medical_record_number) REFERENCES patients(medical_record_number)
);
CREATE TABLE bill_items (
  bill_item_id BIGINT PRIMARY KEY,
  bill_id BIGINT NOT NULL,
  category VARCHAR(30) NOT NULL,
  description VARCHAR(200) NOT NULL,
  amount DECIMAL(14,2) NOT NULL,
  FOREIGN KEY (bill_id) REFERENCES bills(bill_id)
);
CREATE TABLE insurance_claims (
  claim_id BIGINT PRIMARY KEY,
  bill_id BIGINT NOT NULL,
  insurance_name VARCHAR(100) NOT NULL,
  coverage_percent DECIMAL(5,2) NOT NULL,
  covered_amount DECIMAL(14,2) NOT NULL,
  remaining_amount DECIMAL(14,2) NOT NULL,
  FOREIGN KEY (bill_id) REFERENCES bills(bill_id)
);
