# Smart Delivery Route and Resource Optimization System

**Client:** LogiSmart India (fictional / anonymised)  
**Project ID:** MSDS-MINOR-OPT-001  
**Stack:** Java 21, Spring Boot, React, MySQL 8, MySQL Workbench, Maven, Vite; native local setup.

## 1. Project structure
```text
Smart_Delivery_Optimization_Project/
├── backend/                 # Java Spring Boot REST API and optimization service
├── frontend/                # React + Vite dashboard
├── database/                # MySQL schema and import instructions
├── data/
│   ├── raw/                 # Original supplied workbooks
│   └── processed/            # CSV exports for database import
├── docs/                    # Completed workbook, analysis template, architecture
├── evidence/                # Place screenshots and test evidence here
├── docker-compose.yml
└── README.md
```

## 2. Dataset facts
- 1,800 delivery orders; 52 vehicles (47 Available, 5 Maintenance).
- Baseline planned distance: **77,598.98 km**.
- Baseline on-time: **1,222 / 1,800 = 67.89%**.
- Average `Delay_Min`: **8.76 minutes**.
- Vehicle demand: 1,406 Van, 344 Bike, 50 Mini Truck orders.
- Source workbooks are included in `data/raw/`. CSV exports are in `data/processed/`.

## 3. macOS MacBook Pro M3 setup (native development)

### Step 1 — Install prerequisites
Install Xcode Command Line Tools:
```bash
xcode-select --install
```
Install Homebrew from https://brew.sh if not already installed. Then:
```bash
brew update
brew install openjdk@21 maven node mysql
```
For Apple Silicon, Homebrew normally installs ARM64 packages. Confirm:
```bash
uname -m                 # expected: arm64
java -version            # Java 21
mvn -version
node -v                  # current LTS
npm -v
mysql --version
```
If Java is not found, add this to `~/.zshrc` (Homebrew's standard Apple Silicon prefix):
```bash
export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```
Reload:
```bash
source ~/.zshrc
```

### Step 2 — Install and configure MySQL
Start the service:
```bash
brew services start mysql
```
Secure/configure root credentials as appropriate for your installation:
```bash
mysql -u root
```
At the MySQL prompt:
```sql
ALTER USER 'root'@'localhost' IDENTIFIED BY 'Choose_A_Strong_Local_Password';
FLUSH PRIVILEGES;
EXIT;
```
Install **MySQL Workbench for macOS** from https://dev.mysql.com/downloads/workbench/ (choose the macOS ARM64 build if offered for your macOS version). Open Workbench → `+` beside MySQL Connections → Host `127.0.0.1`, Port `3306`, Username `root` → Store password in Keychain → Test Connection.

### Step 3 — Create schema and load CSV data
Open `database/schema.sql` in Workbench and execute the script. Select the `logismart` schema.
For each CSV: in the SCHEMAS panel, right-click the target table → **Table Data Import Wizard** → select the matching file from `data/processed/` → choose the existing table → map columns → import.
- `delivery_orders.csv` → `delivery_orders`
- `vehicle_master.csv` → `vehicles`
The distance matrix CSV is supplied for future graph-based routing; the current optimization endpoint uses `Distance_Km` from each order.
Verify:
```sql
USE logismart;
SELECT COUNT(*) FROM delivery_orders; -- 1800
SELECT COUNT(*) FROM vehicles;        -- 52
SELECT SUM(existing_planned_distance_km) FROM delivery_orders; -- 77598.98
```

### Step 4 — Configure and run Java backend
Open Terminal in the project root:
```bash
cd backend
export DB_URL='jdbc:mysql://localhost:3306/logismart?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export DB_USER='root'
export DB_PASSWORD='Choose_A_Strong_Local_Password'
mvn clean spring-boot:run
```
Check `http://localhost:8080/api/health`. Expected JSON contains `"status":"UP"`.

### Step 5 — Run React frontend
Open a second Terminal:
```bash
cd frontend
npm install
npm run dev
```
Open the Vite URL, normally `http://localhost:5173`. The frontend calls `http://localhost:8080/api`.

### Step 6 — Run optimization
Open the dashboard and click **Run optimization**. The API returns allocated/unallocated orders, allocation rate, estimated route distance and estimated cost. Capture screenshots and save them in `evidence/`. Re-run after any data or algorithm changes.

## 4. API endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Health check |
| GET | `/api/dashboard` | Source counts and baseline KPIs |
| POST | `/api/optimize` | Run greedy allocation |

## 5. Algorithm and limitations
The backend sorts orders by High/Medium/Low priority and order ID. It chooses an Available vehicle matching the order's hub and vehicle type, with enough capacity and remaining working minutes. The least cost-per-km feasible candidate is selected. Estimated travel time assumes 30 km/h plus service time. Each order is modeled as a separate trip; capacity is checked per order, while working minutes accumulate.

This is a transparent minor-project heuristic, not a globally optimal multi-stop vehicle-routing solver. The supplied zone matrix is preserved for an extension to shortest-path routing. The system does not use live traffic, GPS, driver breaks, or production delivery-window guarantees. Always report allocation rate with distance so unallocated orders are visible.

## 6. Testing checklist
1. Health endpoint responds.
2. Dashboard counts show 1,800 orders and 52 vehicles.
3. Baseline distance returns 77,598.98 km.
4. Maintenance vehicles are excluded.
5. Incompatible hub/type or insufficient capacity is not assigned.
6. Working-time overflow is rejected.
7. Allocation count + unallocated count equals total orders.
Record actual results in `docs/Completed_Student_Analysis_Template.xlsx` and screenshots in `evidence/`.

## 7. GitHub publishing
manual
1. Create a GitHub account and a new **private** repository initially (recommended while reviewing academic data).
2. In Terminal, from this project root:
```bash
git init
git add .
git status
git commit -m "Initial Smart Delivery Optimization project"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/smart-delivery-optimization.git
git push -u origin main
```
3. Replace `YOUR-USERNAME` with your GitHub username and use the repository URL shown by GitHub. Authenticate using GitHub's browser flow or a personal access token; never put a password/token in source files.
4. For later changes:
```bash
git add .
git commit -m "Describe your change"
git push
```
5. Add screenshots to `evidence/`, update the README with your run outputs, and commit again.
6. Before making the repository public, review dataset licensing/institution rules and remove any personal/confidential data. The supplied data is described as anonymised/modified for academic use, but confirm submission permissions.

## 8. Submission checklist
- `docs/Completed_Project_Workbook.docx` — answers inserted into the original workbook document; student identity fields remain blank for you.
- `docs/Completed_Student_Analysis_Template.xlsx` — populated analysis template.
- Source code folders, SQL schema, datasets, architecture, README and evidence folder.
- Add your own screenshots and actual run/test outputs before final LMS submission.
