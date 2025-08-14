-- Create users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    age INTEGER,
    address TEXT,
    emergency_contact_name VARCHAR(100),
    emergency_contact_phone VARCHAR(15),
    medical_conditions TEXT,
    yoga_experience TEXT
);

-- Create indexes for users table
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_is_active ON users(is_active);

-- Create batches table
CREATE TABLE batches (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description VARCHAR(500),
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    capacity INTEGER NOT NULL CHECK (capacity >= 1 AND capacity <= 50),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    level VARCHAR(20) NOT NULL DEFAULT 'BEGINNER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    instructor_id BIGINT NOT NULL,
    FOREIGN KEY (instructor_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create indexes for batches table
CREATE INDEX idx_batches_instructor_id ON batches(instructor_id);
CREATE INDEX idx_batches_status ON batches(status);
CREATE INDEX idx_batches_level ON batches(level);
CREATE INDEX idx_batches_start_time ON batches(start_time);

-- Create enrollment_requests table
CREATE TABLE enrollment_requests (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL,
    batch_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP,
    processed_by_id BIGINT,
    message VARCHAR(500),
    rejection_reason VARCHAR(500),
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (batch_id) REFERENCES batches(id) ON DELETE CASCADE,
    FOREIGN KEY (processed_by_id) REFERENCES users(id) ON DELETE SET NULL,
    UNIQUE(student_id, batch_id)
);

-- Create indexes for enrollment_requests table
CREATE INDEX idx_enrollment_requests_student_id ON enrollment_requests(student_id);
CREATE INDEX idx_enrollment_requests_batch_id ON enrollment_requests(batch_id);
CREATE INDEX idx_enrollment_requests_status ON enrollment_requests(status);
CREATE INDEX idx_enrollment_requests_requested_at ON enrollment_requests(requested_at);

-- Create batch_enrollments junction table for many-to-many relationship
CREATE TABLE batch_enrollments (
    batch_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    enrolled_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (batch_id, student_id),
    FOREIGN KEY (batch_id) REFERENCES batches(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create indexes for batch_enrollments table
CREATE INDEX idx_batch_enrollments_batch_id ON batch_enrollments(batch_id);
CREATE INDEX idx_batch_enrollments_student_id ON batch_enrollments(student_id);
CREATE INDEX idx_batch_enrollments_enrolled_at ON batch_enrollments(enrolled_at);
