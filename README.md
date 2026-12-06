# Java ATM Simulator

[![Java ATM CI](https://github.com/handrickkim/java-atm-simulator/actions/workflows/ci.yml/badge.svg)](https://github.com/handrickkim/java-atm-simulator/actions/workflows/ci.yml)

A Java Swing ATM simulator developed as an April 2026 Java programming midterm project at Soonchunhyang University. It demonstrates object-oriented programming, event-driven GUI development, transaction management, cash inventory, and input validation using only the Java Standard Library.

![ATM main menu](assets/main-menu.png)

## Features

- Card or passbook session selection and demonstration PIN authentication.
- Session reset after five incorrect PIN attempts.
- Balance inquiry, cash withdrawal, deposit, and simulated account transfer.
- Banknote inventory for KRW 50,000, 10,000, 5,000, and 1,000 denominations.
- Transaction history displayed as a passbook statement.
- Korean and English interfaces.
- Validation of amounts, balance, available cash, and self-transfers.

The additional financial-service buttons explain features outside the coursework scope rather than executing real banking operations.

## Architecture

| Class / enum | Responsibility |
|---|---|
| `ShinhanAtmApp` | Swing application, screen navigation, transaction dialogs |
| `Account` | Account details, PIN comparison, balance and transaction history |
| `AtmCashInventory` | Banknote inventory, dispense planning, deposit accounting |
| `TransactionRecord` | Timestamped transaction records and localized formatting |
| `TransactionType` | Transaction categories |
| `Language` | Korean and English language options |
| `SessionMedium` | Card and passbook session options |

## Quick start

Requires JDK 21. No Maven, Gradle, or external Java libraries are needed.

### Linux / macOS

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java tests/*.java
java -cp out ShinhanAtmApp
```

### Windows PowerShell (with JDK 21 on PATH)

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem src,tests -Filter *.java | Select-Object -ExpandProperty FullName)
java -cp out ShinhanAtmApp
```

The recovered Windows launcher scripts (`START_ATM.bat`, `setup-local-jdk.ps1`, `run.ps1`) are also included. They support a project-local JDK; review them before running, as the setup script downloads a JDK and the batch file invokes PowerShell with an execution-policy override. They were not executed during the Linux verification.

### Fictional demo account

- Account: `000-000-000001`
- PIN: `0000`
- Initial simulated balance: KRW 1,250,000
- Initial ATM cash: KRW 1,800,000

These values are public test fixtures, not real account credentials.

## Screenshots

| Welcome screen | PIN screen |
|---|---|
| ![Welcome screen](assets/welcome.png) | ![PIN screen](assets/pin.png) |

Actual Swing screenshots captured on a virtual display during the GUI integration test.

## Tests

After compiling the source and tests as above:

```bash
java -Djava.awt.headless=true -cp out ShinhanAtmApp --smoke-test
java -Djava.awt.headless=true -cp out AtmCoreTest
```

Optional GUI test on a desktop with a display:

```bash
java -cp out AtmGuiTest
```

On Linux with Xvfb:

```bash
xvfb-run -a -s '-screen 0 1280x800x24' java -cp out AtmGuiTest
```

Local verification on OpenJDK 21:

| Test | Result |
|---|---|
| Original smoke test | Passed |
| Core transaction and validation checks | 26 passed |
| Swing GUI integration checks | 10 passed |

The original smoke test ends with account balance KRW 1,190,000 and ATM cash KRW 1,840,000. GUI checks cover authentication and screen transitions, not every transaction dialog. GitHub Actions compiles the project and runs the test suites; see the workflow for its actual status.

## Project history and contribution

- **Original coursework (April 2026):** recovered seven Java source files and three execution/setup scripts from the original ZIP archive. The original public snapshot is [commit 4770965](https://github.com/handrickkim/java-atm-simulator/commit/477096561b02087d120f4e2df188c6bce0a1cf50), with fictional demo identifiers substituted before publication.
- **AI-assisted portfolio follow-up (December 2026):** input validation and overflow safeguards, automated core/GUI tests, CI, screenshots, and updated documentation. No external Java dependencies were added.

See [implementation notes](docs/implementation-notes.md) for the changes and verification scope, and [recovered Korean coursework notes](docs/original-project-notes.ko.md) for the original design rationale.

## Limitations

Educational simulation only. There is no real banking integration, persistent account ledger, actual recipient account credit, production-grade authentication, physical sensors, actual transaction undo, or receipt printer. The displayed PIN is deliberately public for demonstration. Unsupported services are documented rather than implemented. This project is not affiliated with or endorsed by Shinhan Bank.

**Jaehyun Kim** · AI & Big Data, Soonchunhyang University · [GitHub](https://github.com/handrickkim)
