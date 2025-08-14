# Yoga Institute Backend

A comprehensive Spring Boot backend application for managing a yoga institute, built with Kotlin and PostgreSQL.

## Overview

This backend supports a yoga institute that serves female students exclusively, with features for batch management, student enrollment, and instructor administration.

### Institute Details
- **Established**: 2000
- **Location**: Pradhikaran, Nigdi, Pune
- **Instructor**: Seema Patil (20+ years experience)
- **Target Audience**: Female students of all ages
- **Daily Batches**: 5 sessions (7:00 AM, 10:00 AM, 11:00 AM, 4:00 PM, 5:00 PM)

## Features

### Batch Management (Instructor)
- ✅ Create and remove batches
- ✅ Set capacity limits for optimal class sizes
- ✅ Manage batch schedules and details
- ✅ View batch enrollment summaries

### Student Enrollment Management (Instructor)
- ✅ Review incoming enrollment requests
- ✅ Approve or decline batch join requests
- ✅ Manually enroll students directly
- ✅ Remove students from batches

### Student Experience
- ✅ Browse available batches with real-time availability
- ✅ Complete user registration
- ✅ Submit batch enrollment requests
- ✅ View enrollment status and remaining spots

### Administrative Views
- ✅ Batch roster management with detailed enrollment information
- ✅ Centralized pending requests queue
- ✅ Comprehensive user management

## Technology Stack

- **Framework**: Spring Boot 3.5.4
- **Language**: Kotlin 1.9.25
- **Database**: PostgreSQL
- **Build Tool**: Maven
- **Security**: Spring Security with BCrypt
- **Migration**: Flyway
- **Validation**: Bean Validation (Jakarta)

## API Endpoints

### User Management
- `POST /api/users/register` - Register new user
- `POST /api/users/login` - User login
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/students` - Get active students
- `GET /api/users/instructors` - Get active instructors
- `PUT /api/users/{id}` - Update user
- `POST /api/users/{id}/activate` - Activate user
- `POST /api/users/{id}/deactivate` - Deactivate user

### Batch Management
- `GET /api/batches` - Get all batches
- `GET /api/batches/active` - Get active batches
- `GET /api/batches/available` - Get available batches
- `POST /api/batches` - Create new batch
- `PUT /api/batches/{id}` - Update batch
- `DELETE /api/batches/{id}` - Delete batch
- `GET /api/batches/{id}/details` - Get batch with full details
- `GET /api/batches/{id}/enrollment-summary` - Get enrollment summary

### Enrollment Management
- `POST /api/enrollments/student/{studentId}/request` - Create enrollment request
- `GET /api/enrollments/requests/pending` - Get pending requests
- `GET /api/enrollments/requests/instructor/{instructorId}/pending` - Get instructor's pending requests
- `POST /api/enrollments/requests/{requestId}/process` - Process enrollment request
- `POST /api/enrollments/direct-enroll` - Direct student enrollment
- `DELETE /api/enrollments/batch/{batchId}/student/{studentId}` - Remove student from batch
- `GET /api/enrollments/student/{studentId}/summary` - Get student enrollment summary

## Database Schema

### Users Table
- User information including contact details, emergency contacts, medical conditions
- Role-based access (STUDENT, INSTRUCTOR, ADMIN)
- Password encryption with BCrypt

### Batches Table
- Batch scheduling, capacity management
- Yoga level classification (BEGINNER, INTERMEDIATE, ADVANCED, ALL_LEVELS)
- Status tracking (ACTIVE, INACTIVE, FULL, CANCELLED)

### Enrollment Requests Table
- Student enrollment request tracking
- Approval workflow with instructor processing
- Request status management (PENDING, APPROVED, REJECTED)

### Batch Enrollments Table
- Many-to-many relationship between students and batches
- Enrollment timestamp tracking

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL 12 or higher

### Database Setup
1. Create a PostgreSQL database named `yoga`
2. Create a user `yoga` with password `yoga`
3. Grant all privileges on the database to the user

```sql
CREATE DATABASE yoga;
CREATE USER yoga WITH PASSWORD 'yoga';
GRANT ALL PRIVILEGES ON DATABASE yoga TO yoga;
```

### Environment Variables (Optional)
- `DB_URL`: Database URL (default: `jdbc:postgresql://localhost:5432/yoga`)
- `DB_USERNAME`: Database username (default: `yoga`)
- `DB_PASSWORD`: Database password (default: `yoga`)

### Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Run the application:

```bash
./mvnw spring-boot:run
```

The application will start on port 8080.

### Initial Data
The application comes with pre-configured data:
- Default instructor account: `seema.patil@yogainstitute.com` (password: `yoga123`)
- 5 pre-configured batches matching the institute's schedule

## API Documentation

### Response Format
All API responses follow a consistent format:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": "2024-01-01T10:00:00"
}
```

### Error Handling
Comprehensive error handling with appropriate HTTP status codes:
- `400 Bad Request` - Validation errors, business logic violations
- `404 Not Found` - Resource not found
- `409 Conflict` - Duplicate resources, capacity issues
- `500 Internal Server Error` - Unexpected errors

## Development

### Project Structure
```
src/
├── main/
│   ├── kotlin/com/seemapilatyoga/backend/
│   │   ├── config/         # Configuration classes
│   │   ├── controller/     # REST controllers
│   │   ├── domain/         # Entity classes
│   │   ├── dto/           # Data Transfer Objects
│   │   ├── repository/    # Repository interfaces
│   │   └── service/       # Business logic
│   └── resources/
│       ├── db/migration/  # Flyway migrations
│       └── application.yml # Configuration
└── test/                  # Test classes
```

### Key Design Decisions
1. **Kotlin Data Classes**: Used for immutable entities with copy functionality
2. **Repository Pattern**: Clean separation of data access logic
3. **Service Layer**: Centralized business logic with transaction management
4. **DTO Pattern**: Separation of internal domain models from API contracts
5. **Global Exception Handling**: Consistent error responses across all endpoints

## Security Considerations

- Password encryption using BCrypt
- CORS configuration for cross-origin requests
- Input validation on all endpoints
- SQL injection prevention through JPA/Hibernate

## Future Enhancements

1. **JWT Authentication**: Implement stateless authentication
2. **Role-based Authorization**: Fine-grained access control
3. **Email Notifications**: Automated enrollment confirmations
4. **Payment Integration**: Fee management system
5. **Attendance Tracking**: Class attendance monitoring
6. **Reports and Analytics**: Enrollment trends and insights

## Contributing

1. Follow Kotlin coding conventions
2. Write comprehensive tests for new features
3. Update documentation for API changes
4. Ensure database migrations are reversible

## Support

For technical support or questions about the yoga institute management system, please contact the development team.
