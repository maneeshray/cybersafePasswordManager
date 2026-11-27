# CyberSafe Password Management System

Java desktop password manager (Swing + JDBC + MySQL) for the course
*Object Oriented Techniques using Java (CCSE0355)*, NIET Greater Noida.

## Requirements
* JDK 17 or later (`javac -version`)
* MySQL Server 8.x running on your machine
* MySQL Connector/J: download the "Platform Independent" zip from
  https://dev.mysql.com/downloads/connector/j/ and copy `mysql-connector-j-x.y.z.jar`
  into the `lib/` folder (rename is optional).

## Setup
1. Edit `config/db.properties` and set your MySQL `db.user` and `db.password`.
2. (Optional) create the schema yourself: `mysql -u root -p < database/cybersafe.sql`.
   If you skip this, the application creates the database and tables on first start.
3. Build: `build.bat` (Windows) or `./build.sh` (Linux/macOS)
   or manually: `javac -d out -cp "lib/*" $(find src -name "*.java")`
4. Run: `run.bat` or `./run.sh`

## Using the application
1. Click **Create an account**, choose a username and a master password (min. 8 characters).
2. Log in. From the dashboard use **Add / View / Update / Delete Password**.
3. In **View Passwords** tick *Show passwords* to reveal them, use *Search* to filter,
   and *Copy password* to copy the selected one to the clipboard.

## Security design
* Master password: stored only as a PBKDF2-HMAC-SHA256 hash (65,536 iterations, random 16-byte salt).
* Saved passwords: AES-256-GCM, random 12-byte IV per value. The AES key is derived from the
  master password with a second salt and is never stored, so **a forgotten master password
  cannot be recovered**.
* All SQL uses prepared statements (no SQL injection). Password arrays are wiped after use.

## Package layout (`src/com/cybersafe`)
`Main` - entry point | `ui` - Swing screens | `service` - business logic |
`security` - hashing and encryption | `db` - JDBC and DAOs | `model` - data classes |
`exception` - custom exceptions | `util` - validation
