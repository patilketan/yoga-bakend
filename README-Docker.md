# Docker Setup for Yoga Institute Backend

## Quick Start

### 1. Start PostgreSQL Database
```bash
# Start only PostgreSQL
docker-compose up -d postgres

# Or start with pgAdmin (database management tool)
docker-compose --profile tools up -d
```

### 2. Verify Database is Running
```bash
# Check if containers are running
docker-compose ps

# Check PostgreSQL health
docker-compose exec postgres pg_isready -U yoga -d yoga
```

### 3. Run the Spring Boot Application
```bash
# Run the application (it will connect to the containerized PostgreSQL)
./mvnw spring-boot:run
```

## Docker Commands

### Start Services
```bash
# Start only PostgreSQL
docker-compose up -d postgres

# Start PostgreSQL + pgAdmin
docker-compose --profile tools up -d

# View logs
docker-compose logs -f postgres
```

### Stop Services
```bash
# Stop all services
docker-compose down

# Stop and remove volumes (WARNING: This will delete all data!)
docker-compose down -v
```

### Database Management

#### Using Command Line
```bash
# Connect to PostgreSQL
docker-compose exec postgres psql -U yoga -d yoga

# Run SQL commands
docker-compose exec postgres psql -U yoga -d yoga -c "SELECT * FROM users;"
```

#### Using pgAdmin (Web UI)
1. Start with tools profile: `docker-compose --profile tools up -d`
2. Open browser: http://localhost:5050
3. Login with:
   - Email: admin@yoga.com
   - Password: admin123
4. Add server connection:
   - Host: postgres
   - Port: 5432
   - Database: yoga
   - Username: yoga
   - Password: yoga

## Database Configuration

The application is configured to connect to:
- Host: localhost
- Port: 5432
- Database: yoga
- Username: yoga
- Password: yoga

## Troubleshooting

### Database Connection Issues
```bash
# Check if PostgreSQL is running
docker-compose ps postgres

# View PostgreSQL logs
docker-compose logs postgres

# Restart PostgreSQL
docker-compose restart postgres
```

### Reset Database
```bash
# Stop and remove everything including data
docker-compose down -v

# Start fresh
docker-compose up -d postgres
```

### Application Issues
```bash
# Check application logs
./mvnw spring-boot:run

# Or run with debug logging
./mvnw spring-boot:run -Dspring.profiles.active=dev -Dlogging.level.org.springframework.web=DEBUG
```

## Production Notes

For production deployment:
1. Change default passwords
2. Use Docker secrets for sensitive data
3. Configure proper network security
4. Set up database backups
5. Use environment-specific configuration files
