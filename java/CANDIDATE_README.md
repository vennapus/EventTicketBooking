# Event Ticket Booking -- Debugging Exercise (Java)

## Environment Setup
The environment setup is expected to be completed before hand. Instructions are in the Candidate_Setup.md file.

- You are encouraged to use **any AI coding tools** available to you (GitHub Copilot, Copilot Chat, Claude Code, etc.).

## Project Setup

### Open the Project

1. In VS Code: **File -> Open Folder** -> select this `java/` directory.
2. VS Code will detect the Maven project and may prompt to import it -- click **Yes**.
3. Maven will automatically download dependencies on first build.

## Project Structure

```
java/
├── pom.xml                                             <- Maven build config
├── src/main/java/com/ticketing/
│   ├── App.java                                        <- entry point with 5 test scenarios
│   ├── model/
│   │   ├── Event.java                                  <- event data model
│   │   └── TicketRequest.java                          <- ticket request model
│   └── service/
│       ├── PromoService.java                           <- promo code & group discount logic
│       ├── VenueManager.java                           <- event catalog & seat management
│       └── BookingService.java                         <- booking processing orchestration
└── src/test/java/com/ticketing/
    └── TicketingTest.java                              <- JUnit 5 test suite
```

### Run the application

```bash
mvn compile exec:java
```

### Run the tests

```bash
mvn test
```

You can also use the VS Code IDE and extensions to do this.

---

## Interview Scenario

You've joined a team maintaining a Java-based event ticketing system.
QA has filed the following bugs after the latest release:

| # | Issue | Severity |
|---|-------|----------|
| 1 | Booking totals are wrong -- single and multi-event totals don't match expected values | **Critical** |
| 2 | Promo codes ("EARLY10", "HALFPRICE", etc.) have no effect | High |
| 3 | Group discount (8% off for 5+ tickets) doesn't apply when booking exactly 5 | Medium |
| 4 | Batch booking processing throws `ConcurrentModificationException` | High |
| 5 | Looking up seat availability for an event not in the catalog throws `NullPointerException` | Medium |
| 6 | QA suspects seats can be oversold under concurrent requests | High |

## Your Task (60 minutes)

1. **Run the application** (`mvn compile exec:java`) and observe the incorrect output vs. expected values.
2. **Run the tests** (`mvn test`) to see the current state.
3. **Find and fix each bug** -- make the application output match expected values.
4. **Briefly document** what each bug was and how you fixed it (inline comments are fine).
5. **Bonus Feature (if time permits):** Implement a **booking confirmation** capability:
   - The confirmation should include:
     - Each line item: event name, quantity, unit price, and line subtotal
     - Any discounts applied (promo and/or group), with the discount amount shown
     - The final booking total
   - Example output:
     ```
     -------- BOOKING CONFIRMATION --------
     Rock Concert              x2   $75.00   $150.00
     Comedy Night              x1   $35.00    $35.00
     --------------------------------------
     Subtotal:                           $185.00
     Promo (EARLY10 -- 10% off):        -$18.50
     --------------------------------------
     TOTAL:                              $166.50
     --------------------------------------
     ```

- Focus on understanding **why** each bug occurs, not just making the output correct.
- The interviewer will ask you to explain your debugging approach and how AI tools assisted you.

## Expected Output (after all fixes)

```
Scenario 1: $185.00
Scenario 2: $94.50
Scenario 3: $690.00
Scenario 4: Batch results with 2 successful bookings (no exception)
Scenario 5: Available seats: 0 (no exception)
```
