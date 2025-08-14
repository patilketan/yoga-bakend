-- Insert initial instructor/admin user (Seema Patil)
-- Note: In production, this password should be properly hashed
INSERT INTO users (email, full_name, phone_number, password, role, is_active, created_at, updated_at) 
VALUES (
    'seema.patil@yogainstitute.com',
    'Seema Patil',
    '9876543210',
    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',  -- password: "yoga123"
    'INSTRUCTOR',
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Insert initial batches with the default schedule
INSERT INTO batches (name, description, start_time, end_time, capacity, status, level, instructor_id, created_at, updated_at)
VALUES 
    (
        'Morning Batch 1 - 7:00 AM',
        'Early morning yoga session perfect for starting your day with energy and mindfulness',
        '07:00:00',
        '08:00:00',
        15,
        'ACTIVE',
        'ALL_LEVELS',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Morning Batch 2 - 10:00 AM',
        'Mid-morning yoga session ideal for those who prefer a later start',
        '10:00:00',
        '11:00:00',
        15,
        'ACTIVE',
        'BEGINNER',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Morning Batch 3 - 11:00 AM',
        'Late morning session focusing on intermediate to advanced practices',
        '11:00:00',
        '12:00:00',
        12,
        'ACTIVE',
        'INTERMEDIATE',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Evening Batch 1 - 4:00 PM',
        'Afternoon session to help you unwind and prepare for the evening',
        '16:00:00',
        '17:00:00',
        15,
        'ACTIVE',
        'ALL_LEVELS',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Evening Batch 2 - 5:00 PM',
        'End-of-day yoga session perfect for relaxation and stress relief',
        '17:00:00',
        '18:00:00',
        15,
        'ACTIVE',
        'BEGINNER',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );
