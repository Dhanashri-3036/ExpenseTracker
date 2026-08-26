# ExpenseTracker - Setup Guide
## T.Y.B.Sc.C.S. | Semester V | Web Services

---

## 1. PREREQUISITES

Install these before starting:

| Software | Version | Purpose |
|----------|---------|---------|
| JDK | 11+ | Java Runtime |
| NetBeans | 12+ | IDE |
| GlassFish / Payara | 5.x | Application Server |
| MySQL | 8.0+ | Database |
| Postman | Latest | API Testing |

---

## 2. DATABASE SETUP

### Step 1: Open MySQL Command Line or MySQL Workbench

### Step 2: Run the SQL script
```
source database/init.sql
```

This will:
- Create database `expense_tracker`
- Create table `expenses`
- Insert 20 sample records

### Step 3: Verify
```sql
USE expense_tracker;
SELECT * FROM expenses;
```

---

## 3. NETBEANS PROJECT SETUP

### Step 1: Open NetBeans
- File > Open Project
- Navigate to the `ExpenseTracker` folder
- Click Open

### Step 2: Check Dependencies
- Right-click project > Properties > Libraries
- Ensure Maven dependencies are resolved
- If not, right-click project > Build with Dependencies

### Step 3: Configure Server
- Right-click project > Properties > Run
- Server: Select GlassFish / Payara
- Context Path: `/ExpenseTracker`
- URL: `http://localhost:8080/ExpenseTracker`

### Step 4: Update Database Password (if needed)
- Open `src/main/java/com/expensetracker/util/DatabaseConnection.java`
- Change `USERNAME` and `PASSWORD` to your MySQL credentials

### Step 5: Build and Run
- Right-click project > Clean and Build
- Right-click project > Run

The dashboard opens at: `http://localhost:8080/ExpenseTracker/dashboard.html`

---

## 4. REST API ENDPOINTS

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| GET | /api/expenses | List all expenses (with filters) | 200 |
| GET | /api/expenses/{id} | Get single expense | 200/404 |
| POST | /api/expenses | Create new expense | 201/400 |
| PUT | /api/expenses/{id} | Update expense | 200/400/404 |
| DELETE | /api/expenses/{id} | Delete expense | 204/404 |
| GET | /api/dashboard | Dashboard summary | 200 |
| GET | /api/reports | Reports & analytics | 200 |
| GET | /api/insights | Spending insights | 200 |
| GET | /api/categories | Valid categories | 200 |

---

## 5. JSON EXAMPLES

### Expense Object
```json
{
  "id": 1,
  "title": "Grocery Shopping",
  "amount": 1500.00,
  "category": "Food",
  "expenseDate": "2026-08-01",
  "paymentMethod": "UPI",
  "notes": "Weekly groceries from FreshMart",
  "createdAt": "2026-08-01T10:30:00",
  "updatedAt": "2026-08-01T10:30:00"
}
```

### POST Request Body
```json
{
  "title": "Coffee",
  "amount": 150,
  "category": "Food",
  "expenseDate": "2026-08-26",
  "paymentMethod": "Cash",
  "notes": "Morning coffee"
}
```

---

## 6. POSTMAN TESTING

### Import Collection
1. Open Postman
2. File > Import
3. Select `docs/postman_collection.json`
4. Click Import

### Test All Endpoints
1. Run GET /api/expenses (should return all expenses)
2. Run POST /api/expenses (create a new expense)
3. Run PUT /api/expenses/1 (update expense #1)
4. Run DELETE /api/expenses/1 (delete expense #1)
5. Run GET /api/dashboard (dashboard summary)

---

## 7. SWAGGER / OPENAPI

### View Documentation
1. Open `docs/openapi.yaml` in any OpenAPI viewer
2. Online: Visit https://editor.swagger.io
3. Paste the YAML content
4. View interactive API documentation

---

## 8. PROJECT STRUCTURE

```
ExpenseTracker/
├── pom.xml                          # Maven configuration
├── database/
│   └── init.sql                     # Database script + sample data
├── src/main/
│   ├── java/com/expensetracker/
│   │   ├── config/
│   │   │   ├── ApplicationConfig.java   # JAX-RS app entry point
│   │   │   └── CorsFilter.java          # CORS support
│   │   ├── model/
│   │   │   └── Expense.java             # Expense POJO
│   │   ├── dao/
│   │   │   └── ExpenseDAO.java          # JDBC CRUD operations
│   │   ├── service/
│   │   │   └── ExpenseService.java      # Business logic + validation
│   │   └── resource/
│   │       ├── ExpenseResource.java     # /api/expenses CRUD
│   │       ├── DashboardResource.java   # /api/dashboard
│   │       ├── ReportResource.java      # /api/reports
│   │       ├── InsightResource.java     # /api/insights
│   │       └── CategoryResource.java    # /api/categories
│   └── webapp/
│       ├── WEB-INF/web.xml              # Web app config
│       ├── dashboard.html               # Dashboard page
│       ├── expenses.html                # All expenses page
│       ├── add-expense.html             # Add expense form
│       ├── edit-expense.html            # Edit expense form
│       ├── reports.html                 # Reports & charts
│       ├── insights.html                # Spending insights
│       ├── css/app.css                  # Shared design system
│       └── js/app.js                    # Shared JavaScript
└── docs/
    ├── openapi.yaml                     # OpenAPI/Swagger spec
    └── postman_collection.json          # Postman collection
```

---

## 9. DATA FLOW (MySQL to JSON to UI)

```
MySQL (expenses table)
    ↓ JDBC Query
Java (ExpenseDAO.java)
    ↓ ResultSet → Expense Object
Java (ExpenseService.java)
    ↓ Business Logic + Validation
Java (ExpenseResource.java) - JAX-RS
    ↓ @Produces(MediaType.APPLICATION_JSON)
Jackson (JSON Serialization)
    ↓ HTTP Response
JavaScript (Fetch API)
    ↓ JSON.parse()
HTML DOM (Dynamic UI Update)
```

---

## 10. VIVA QUESTIONS & ANSWERS

### Q1: What is REST?
**A:** REST (Representational State Transfer) is an architectural style for designing web services. It uses standard HTTP methods (GET, POST, PUT, DELETE) and is stateless, meaning each request contains all information needed to process it.

### Q2: What is JAX-RS?
**A:** JAX-RS (Java API for RESTful Web Services) is a Java specification for building REST APIs. It uses annotations like @Path, @GET, @POST, @PUT, @DELETE, @Produces, and @Consumes. We use Jersey as the JAX-RS implementation.

### Q3: What is JSON?
**A:** JSON (JavaScript Object Notation) is a lightweight data format. It uses key-value pairs. Example: `{"title": "Lunch", "amount": 250}`. Our REST API sends and receives JSON data.

### Q4: What are HTTP Methods?
**A:** 
- **GET** - Read data (retrieve expenses)
- **POST** - Create data (add new expense)
- **PUT** - Update data (edit expense)
- **DELETE** - Delete data (remove expense)

### Q5: What is CRUD?
**A:** CRUD stands for Create, Read, Update, Delete. It maps to:
- Create → POST
- Read → GET
- Update → PUT
- Delete → DELETE

### Q6: How does Java connect to MySQL?
**A:** Using JDBC (Java Database Connectivity). Steps:
1. Load MySQL driver: `Class.forName("com.mysql.cj.jdbc.Driver")`
2. Create connection: `DriverManager.getConnection(url, user, pass)`
3. Prepare statement: `conn.prepareStatement(sql)`
4. Execute query: `stmt.executeQuery()` or `stmt.executeUpdate()`
5. Process ResultSet and close connection

### Q7: How does REST return JSON?
**A:** JAX-RS uses Jackson library. The `@Produces(MediaType.APPLICATION_JSON)` annotation tells Jersey to convert Java objects to JSON automatically using Jackson's serialization.

### Q8: How does frontend consume APIs?
**A:** Using JavaScript Fetch API:
```javascript
const response = await fetch('/ExpenseTracker/api/expenses');
const data = await response.json();
// Update HTML with data
```

### Q9: What are HTTP Status Codes?
**A:**
- **200 OK** - Request successful
- **201 Created** - Resource created (POST)
- **204 No Content** - Successful delete (no body)
- **400 Bad Request** - Invalid input
- **404 Not Found** - Resource doesn't exist
- **500 Internal Server Error** - Server error

### Q10: What is CORS?
**A:** CORS (Cross-Origin Resource Sharing) allows web pages from one origin to access resources from another origin. Our CorsFilter adds `Access-Control-Allow-Origin: *` header.

### Q11: What is OpenAPI/Swagger?
**A:** OpenAPI is a specification for documenting REST APIs. Swagger is a toolset that generates interactive documentation from the OpenAPI spec. Our API docs are in `docs/openapi.yaml`.

### Q12: What annotations does JAX-RS use?
**A:**
- `@Path("/expenses")` - URL path
- `@GET` - HTTP GET method
- `@POST` - HTTP POST method
- `@PUT` - HTTP PUT method
- `@DELETE` - HTTP DELETE method
- `@Produces("application/json")` - Response format
- `@Consumes("application/json")` - Request format
- `@PathParam("id")` - Path parameter
- `@QueryParam("search")` - Query parameter

### Q13: Explain the project architecture.
**A:** Three-tier architecture:
1. **Presentation Layer** (HTML/CSS/JS) - User interface
2. **Service Layer** (JAX-RS Resources + Service) - Business logic, validation
3. **Data Layer** (DAO + JDBC) - MySQL database access

### Q14: What is Maven?
**A:** Maven is a build automation tool for Java. The `pom.xml` file defines dependencies (Jersey, MySQL, Jackson), build plugins, and project metadata.

### Q15: Why use PreparedStatement instead of Statement?
**A:** PreparedStatement prevents SQL injection attacks by using parameterized queries. It also improves performance through query caching.

---

## 11. TESTING CHECKLIST

- [ ] Database created with sample data
- [ ] Server starts without errors
- [ ] Dashboard loads and shows totals
- [ ] Add Expense creates a new record
- [ ] Expenses page shows all records
- [ ] Search filters expenses
- [ ] Category filter works
- [ ] Edit Expense updates data
- [ ] Delete Expense removes record (with confirmation)
- [ ] Reports page shows charts
- [ ] Insights page shows analysis
- [ ] Postman tests all pass
- [ ] Navigation between pages works

---

**Project:** ExpenseTracker | **Tagline:** Financial Clarity  
**Subject:** Web Services | **Class:** T.Y.B.Sc.C.S. Sem V
