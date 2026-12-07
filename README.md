# WorkFlowPro

A simple task management system I built to learn full-stack development with Spring Boot and React. The idea came from seeing how my team at work struggled with task tracking in spreadsheets - I wanted to build something that actually made sense for small teams.

## What it does

- **Managers** create tasks, assign them to team members, set priorities and deadlines
- **Employees** see their assigned tasks, update status, and add comments
- **Admins** can manage users and see everything

Nothing fancy - just the basics done right.

## Tech Stack

| Layer | Tech |
|-------|------|
| Backend | Java 17, Spring Boot 3.2, Spring Security, JPA/Hibernate |
| Database | MySQL (or H2 for quick testing) |
| Auth | JWT tokens |
| Frontend | React 18, React Router, Axios |
| API Docs | Swagger/OpenAPI |

## Screenshots

*TODO: Add screenshots*

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+
- Node.js 18+
- MySQL (optional - can use H2 for testing)

### Run the backend with H2 (no MySQL required)
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```
The development profile uses an in-memory H2 database. Data is cleared when the backend stops.

### Run the backend with MySQL
Start MySQL, then provide the credentials for a MySQL user that can access (and, if needed, create) `workflowpro_db`. For example, in the same terminal where you start the backend:
```bash
brew services start mysql
export DB_USERNAME=root
export DB_PASSWORD='your-mysql-password'
cd backend
mvn spring-boot:run
```

`DB_PASSWORD` may be left unset if that MySQL account has no password. The default profile uses MySQL; do not activate the `dev` profile if you need data to survive backend restarts. The database and tables are created/updated automatically when the account has the required privileges.

The API will be at http://localhost:8080.

### Run the frontend
In another terminal:
```bash
cd frontend
npm install
npm start
```
The app will be at http://localhost:3000.

### API Documentation
Swagger UI: http://localhost:8080/swagger-ui.html

## Project Structure

```
WorkFlowPro/
├── backend/                 # Spring Boot API
│   └── src/main/java/com/workflowpro/
│       ├── controller/      # REST endpoints
│       ├── service/         # Business logic
│       ├── repository/      # Database access
│       ├── entity/          # JPA entities
│       ├── dto/             # Request/Response objects
│       ├── security/        # JWT auth stuff
│       └── exception/       # Error handling
├── frontend/                # React app
│   └── src/
│       ├── components/      # Reusable UI components
│       ├── pages/           # Page components
│       ├── services/        # API calls
│       └── context/         # React Context (auth state)
└── README.md
```

## Features

- [x] User registration & login with JWT
- [x] Role-based access (Admin, Manager, Employee)
- [x] Create, edit, delete tasks
- [x] Assign tasks to employees
- [x] Task status workflow (To Do → In Progress → Completed)
- [x] Task priorities (Low, Medium, High)
- [x] Due dates with overdue indicators
- [x] Comments on tasks
- [x] Dashboard with task stats
- [x] Responsive design

## What I learned

Building this project taught me a lot about:
- Setting up Spring Security with JWT (way more complex than I expected!)
- React hooks and Context API for state management
- Proper REST API design
- Handling relationships in JPA (OneToMany, ManyToOne)
- Why DTOs are important (learned this the hard way when I got circular JSON errors)

## Future improvements

Things I'd add if I continue working on this:
- [ ] Email notifications for task assignments
- [ ] Task attachments/file uploads
- [ ] Search and filtering
- [ ] Due date reminders
- [ ] Dark mode
- [ ] Unit tests (I know, I know...)

## License

MIT - do whatever you want with it
