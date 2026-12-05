# SecureShield 🛡️

SecureShield is an Android app that demonstrates how SQL injection attacks work and how to detect and prevent them. It lets users try common attack payloads in a safe environment and shows how the app blocks them and logs each attempt.

## Features
- User registration and login with SQLite database
- Input validation and sanitization to block SQL injection payloads (e.g., `' OR 1=1 --`)
- Parameterized queries for secure database access
- Attack Lab screen to test injection payloads and see the result
- Security logs screen that records detected attack attempts
- Dashboard showing app activity

## Tech Stack
- Language: Java
- Platform: Android (Android Studio)
- Database: SQLite

## Project Structure
- `LoginActivity`, `RegisterActivity`: user authentication
- `AttackLabActivity`: SQL injection testing screen
- `LogsActivity`, `LogAdapter`, `LogEntry`: attack log display
- `DashboardActivity`: main dashboard
- `DBHelper`: database handling
- `SecurityUtils`: input validation and attack detection

## How to Run
1. Clone the repo:
   `git clone https://github.com/nitikshandil001/SecureShield.git`
2. Open the folder in **Android Studio**.
3. Wait for Gradle sync to finish.
4. Run the app on an emulator or an Android phone.

## Author
Nitik Shandil
