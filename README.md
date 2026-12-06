# Java ATM Simulator

A Java Swing-based ATM simulator demonstrating object-oriented programming, graphical user interface development, transaction management, and input validation.

## Project Overview

Originally developed as a Java programming midterm project in April 2026 at Soonchunhyang University.

Inspired by the Shinhan Bank ATM interface, this project simulates essential banking operations using Java Swing and the Java Standard Library.

## Core Features

- Graphical user interface using Java Swing
- Card and bankbook session selection
- PIN authentication
- Session reset after five incorrect PIN attempts
- Balance inquiry
- Cash deposit and withdrawal
- Simulated account transfer
- Transaction history and bankbook statements
- ATM banknote inventory management
- Insufficient balance and cash availability validation
- Self-transfer prevention
- Korean and English language support

## Technology Stack

- Java
- Java Swing
- Object-Oriented Programming (OOP)
- Java Standard Library
- Event-Driven Programming
- OpenJDK 21
- PowerShell and Windows Batch Scripts

## System Architecture

| Class / Enum | Responsibility |
|---|---|
| ShinhanAtmApp | Application entry point, GUI, and ATM operations |
| Account | Account information, authentication, and balance management |
| AtmCashInventory | Banknote inventory and cash management |
| TransactionRecord | Transaction history management |
| TransactionType | Transaction type definitions |
| Language | Korean and English language options |
| SessionMedium | Card and bankbook session options |

## Transaction Workflow

1. Select a card or bankbook session.
2. Authenticate using a demonstration PIN.
3. Select an ATM operation.
4. Validate user input, account balance, and cash availability.
5. Update the simulated account and ATM state.
6. Record the transaction.
7. Return to the main menu or end the session.

## Banknote Management

The simulator supports four Korean banknote denominations:

- KRW 50,000
- KRW 10,000
- KRW 5,000
- KRW 1,000

Cash withdrawal and deposit operations update both the account balance and ATM cash inventory.

## Project History

The original academic project files were recovered from an archived ZIP file dated April 2026.

This repository is intended to preserve the original Java implementation while documenting any subsequent improvements separately.

## Development Objectives

- Apply object-oriented programming concepts to a practical simulation.
- Design an interactive desktop application using Java Swing.
- Implement account and transaction management.
- Validate financial transaction inputs.
- Manage ATM cash inventory.
- Handle invalid operations and authentication failures.

## Repository Roadmap

- [x] Recover original project files
- [ ] Review and anonymize demonstration account information
- [ ] Upload original Java source files
- [ ] Document build and execution instructions
- [ ] Verify graphical user interface behavior
- [ ] Expand automated transaction tests
- [ ] Configure GitHub Actions CI
- [ ] Add application screenshots

## Limitations

This project is an educational ATM simulation, not a production banking system.

- No real banking server integration
- No actual financial transactions
- No physical card or bankbook sensors
- No physical banknote verification
- No production-grade authentication
- No physical receipt printer

This project is not affiliated with or endorsed by Shinhan Bank.

## Author

**Jaehyun Kim**

AI & Big Data, Soonchunhyang University

GitHub: https://github.com/handrickkim
