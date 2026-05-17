# Digital Complaint Management System

A comprehensive web-based complaint management platform built with Java, JSP, Servlet, MySQL, and Bootstrap.

## Features

### 1. User Authentication Module
- User Registration with validation
- Secure Login with password hashing
- Session Management (30-minute timeout)
- Password encryption using SHA-256
- Role-based access (User, Admin, Staff)

### 2. Complaint Management
- Submit new complaints with categories
- Track complaint status in real-time
- Priority levels (Low, Medium, High)
- File attachments support
- View complaint history
- Complaint ID generation

### 3. Admin Dashboard
- View all complaints
- Assign complaints to departments
- Generate reports
- Delete fake complaints
- System analytics and statistics
- User management

### 4. Department/Staff Module
- View assigned complaints
- Update complaint progress
- Add resolution notes
- Mark complaints as resolved

### 5. Notifications
- Real-time status updates
- Complaint submission alerts
- Resolution notifications

## Technology Stack

- **Frontend:** HTML5, CSS3, JavaScript, Bootstrap 5
- **Backend:** Java 11+, Servlet 5.0, JSP
- **Database:** MySQL 8.0+
- **Server:** Apache Tomcat 10
- **Build Tool:** Maven 3.6+
- **IDE:** Visual Studio Code

## Project Structure

```
DigitalComplaintManagement/
├── src/main/java/
│   ├── servlet/          # Servlet classes
│   ├── dao/              # Data Access Objects
│   ├── model/            # Entity models
│   ├── utils/            # Utility classes
│   └── filter/           # Authentication filters
├── src/main/webapp/
│   ├── WEB-INF/web.xml   # Deployment descriptor
│   ├── css/              # Stylesheets
│   ├── js/               # JavaScript files
│   ├── user/             # User pages
│   ├── admin/            # Admin pages
│   ├── staff/            # Staff pages
│   └── login.jsp         # Login page
├── database/
│   └── complaint_management.sql
├── pom.xml               # Maven configuration
└── README.md
```

## Installation & Setup

### Prerequisites

1. **Java JDK 11 or higher**
   ```bash
   java -version
   ```

2. **MySQL Server 8.0+**
   - Download from [mysql.com](https://www.mysql.com/)
   - Ensure MySQL is running

3. **Apache Tomcat 10**
   - Download from [tomcat.apache.org](https://tomcat.apache.org/)
   - Extract to a location (note the path)

4. **Maven 3.6+**
   - Download from [maven.apache.org](https://maven.apache.org/)

5. **Visual Studio Code**
   - Extensions needed:
     - Extension Pack for Java
     - Maven for Java
     - Tomcat for Java
     - Debugger for Java

### Step-by-Step Setup

#### 1. Database Setup

```bash
# Open MySQL Command Line or MySQL Workbench
mysql -u root -p

# Run the SQL script
source database/complaint_management.sql;
```

The database script creates:
- 8 main tables (users, complaints, departments, etc.)
- Indexes for performance
- Stored procedures
- Triggers for audit trails
- Sample data (admin, staff, users)

**Sample Credentials:**
- Admin: username=`admin`, password=`$2a$10$...` (hashed)
- User: username=`user1`, password=`$2a$10$...` (hashed)

Note: Passwords are hashed. Update with actual values in database after setup.

#### 2. Database Configuration

Update `src/main/java/utils/DBConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/complaint_management";
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password"; // Change this
```

#### 3. Configure Tomcat in VS Code

1. Install extension: **Tomcat for Java**
2. Press `Ctrl+Shift+P` and search "Tomcat: Manage Tomcat Server"
3. Add Tomcat installation folder
4. Set as default server

#### 4. Build & Deploy

```bash
# Navigate to project directory
cd DigitalComplaintManagement

# Clean and build with Maven
mvn clean install

# Or use Maven in VS Code (Ctrl+Shift+P)
```

#### 5. Run the Application

1. **Using VS Code Tomcat Extension:**
   - Right-click Tomcat server in Explorer
   - Select "Add Folder"
   - Choose the project folder
   - Right-click again and select "Run"

2. **Or using Maven:**
   ```bash
   mvn tomcat:run
   ```

3. **Or directly in Tomcat:**
   - Copy `target/complaint-management.war` to `TOMCAT_HOME/webapps/`
   - Restart Tomcat

#### 6. Access Application

Open browser and navigate to:
```
http://localhost:8080/complaint-management/login.jsp
```

## Database Schema

### users table
- user_id, username, email, password, first_name, last_name
- phone_number, role (USER/ADMIN/STAFF), department_id
- is_active, registration_date, last_login
- address, city, state, zip_code

### complaints table
- complaint_id, complaint_number, user_id, category, title, description
- priority (LOW/MEDIUM/HIGH)
- status (SUBMITTED/PENDING/ASSIGNED/IN_PROGRESS/RESOLVED/CLOSED/REJECTED)
- assigned_to_department, assigned_to_staff
- submitted_date, last_updated, resolved_date
- attachment_path, is_fake

### Other tables
- departments, complaint_status_history, resolution_notes
- feedback, notifications, attachments, activity_logs

## Default Test Credentials

After running the SQL script:

| Role | Username | Password | Usage |
|------|----------|----------|-------|
| Admin | admin | (hashed) | Manage system |
| Staff | tech_staff | (hashed) | Handle complaints |
| Staff | hostel_staff | (hashed) | Handle complaints |
| User | user1 | (hashed) | File complaints |
| User | user2 | (hashed) | File complaints |

## Complaint Categories

- Technical Issues
- Hostel Issues
- Water Problems
- Electricity Problems
- Transport Issues
- Internet/WiFi Issues
- Staff Complaints
- Maintenance Issues
- Other

## Complaint Status Workflow

```
SUBMITTED → PENDING → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED
                                                    ↓
                                                REJECTED (Fake complaints)
```

## Security Features Implemented

1. **Password Security**
   - SHA-256 hashing with PasswordUtil class
   - Password validation rules
   - Secure password comparison

2. **Input Validation**
   - ValidationUtil for all user inputs
   - Email and phone format validation
   - File upload restrictions (5MB max)
   - Allowed file types only

3. **SQL Injection Prevention**
   - PreparedStatements for all queries
   - Input sanitization
   - Parameter binding

4. **Session Management**
   - Session timeout after 30 minutes
   - HttpOnly cookies
   - Role-based access control

5. **Error Handling**
   - Custom error pages (404, 500)
   - Exception handling in all DAOs
   - Logging for audit trails

## Maven Dependencies

Key dependencies in pom.xml:
- Jakarta Servlet API 6.0.0
- Jakarta JSP API 3.0.0
- MySQL Connector Java 8.0.33
- Apache Commons FileUpload 1.5
- PDF iText 5.5.13
- Jakarta Mail API 2.1.0
- GSON 2.10.1

## Build & Deploy Options

### Option 1: Maven Command Line
```bash
mvn clean package
mvn tomcat:run
```

### Option 2: VS Code
- Use Maven extension
- Run Maven build task
- Deploy via Tomcat extension

### Option 3: Manual Deployment
```bash
# Copy WAR file
cp target/complaint-management.war $TOMCAT_HOME/webapps/

# Restart Tomcat
cd $TOMCAT_HOME/bin
./shutdown.sh
./startup.sh
```

## Troubleshooting

### Connection Issues
- Ensure MySQL is running: `mysql -u root -p`
- Check DB URL in DBConnection.java
- Verify MySQL port (default 3306)

### Tomcat Issues
- Check Tomcat is running on port 8080
- Verify Tomcat home directory in VS Code settings
- Check logs in `logs/` folder

### JSP/Servlet Issues
- Ensure Java version 11+ with `java -version`
- Clear Maven cache: `mvn clean`
- Rebuild: `mvn install`

### Database Issues
- Import SQL script properly
- Check user permissions
- Verify database exists: `SHOW DATABASES;`

## API Endpoints (Servlets)

- `POST /login` - User login
- `POST /register` - User registration
- `GET /logout` - User logout
- `POST /createComplaint` - Create complaint
- `POST /assignComplaint` - Assign complaint (Admin)
- `POST /updateComplaintStatus` - Update status (Admin/Staff)

## File Upload Configuration

- Max file size: 5MB
- Allowed types: PDF, DOC, DOCX, JPG, PNG, GIF, TXT
- Upload directory: `src/main/webapp/uploads/`

## Performance Optimization

- Database indexes on frequently queried columns
- Connection pooling ready (can implement with JDBC)
- Pagination for large datasets
- Caching strategies for static content

## Development Tips

1. **Logging:** Use System.err for debugging
2. **Testing:** Run sample queries in MySQL Workbench
3. **Validation:** Always validate on both client and server
4. **Security:** Use prepared statements, never concatenate SQL
5. **Session:** Check session before accessing protected pages

## Project Modules to Implement

Based on the provided structure, the following modules are created:

✅ **Completed:**
- Database Schema with all tables
- User Model and UserDAO
- Complaint Model and ComplaintDAO
- Department, Feedback, Notification models
- Login, Register, Logout servlets
- Create, Assign, Update complaint servlets
- User Dashboard and Complaint Form JSP
- Utility classes (DBConnection, PasswordUtil, ValidationUtil)
- pom.xml with all dependencies
- web.xml configuration
- Basic CSS styling

⏳ **To Be Completed:**
- Remaining JSP pages (my-complaints, complaint-details, profile)
- Admin dashboard (all-complaints, analytics, reports)
- Staff dashboard
- Feedback submission servlet and page
- Notification system display
- PDF report generation
- File upload handler servlet
- Search and filter functionality
- Analytics dashboard with charts
- Email notification system (optional)
- Advanced CSS/JS for UI enhancements

## Next Steps

1. Complete database setup with SQL script
2. Configure MySQL credentials in DBConnection.java
3. Set up Tomcat in VS Code
4. Build with `mvn clean install`
5. Run on Tomcat server
6. Test with sample credentials
7. Implement remaining modules as needed

## Support & Documentation

- Java Servlet Docs: https://eclipse-ee4j.github.io/servlet-api/
- JSP Docs: https://eclipse-ee4j.github.io/jsp-api/
- Bootstrap 5 Docs: https://getbootstrap.com/
- MySQL Docs: https://dev.mysql.com/doc/

## License

This project is created for educational purposes.

## Version

- **Version:** 1.0.0
- **Last Updated:** May 2026
- **Compatibility:** Java 11+, Tomcat 10+, MySQL 8.0+

---

**Happy Coding!** For issues or questions, refer to the documentation or check the source code comments.
