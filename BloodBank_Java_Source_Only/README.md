# Blood Bank Management System (Core Java)

A beginner-friendly console application demonstrating Core Java, OOP, Collections Framework, exception handling, and file handling.

## Features
1. Donor registration with input validation
2. View all registered donors
3. Search registered donors by blood group
4. Add units to a simple blood inventory
5. View inventory
6. Submit blood requests
7. View request history and status
8. Fulfil pending requests when enough inventory is available
9. Save donors, inventory, and requests to local files in `data/`

## Requirements
- Java JDK 17 or later
- VS Code or another Java editor (optional)

## Run on Ubuntu/Linux
Open a terminal in this project directory and run:

```bash
javac -d out src/*.java
java -cp out Main
```

On first run, the application creates a `data` directory. It stores serialized Java objects in:
- `data/donors.dat`
- `data/inventory.dat`
- `data/requests.dat`

Keep the `data` directory if you want to retain your test records. Delete it only if you want to reset the demo data.

## Suggested manual test
1. Register a donor with blood group O+.
2. View all donors.
3. Search donors for O+.
4. Add 3 units of O+ to inventory.
5. Submit a request for 2 units of O+.
6. View requests and note its request ID.
7. Fulfil that request using the ID.
8. View inventory; O+ should now have 1 unit.
9. Exit and run the program again; the records should remain.

## Important limitations
This is an educational prototype, not a real blood-bank or clinical system. Inventory units are manually entered and are not automatically linked to donor registrations. It does not implement authentication, role-based permissions, clinical eligibility, blood testing, traceability, privacy compliance, or real hospital workflows. Do not use real patient or donor data.
