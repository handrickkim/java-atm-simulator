# Implementation and verification notes

## Original coursework

The April 2026 archive contains seven Java files and three Windows launch/setup scripts. The application uses Java Swing, event-driven menus, in-memory account state, transaction records, and ATM cash inventory. The recovered original public snapshot is commit `477096561b02087d120f4e2df188c6bce0a1cf50`. Its only source modification is replacement of the demonstration account holder, account identifiers, and PIN with clearly fictional values. The original private ZIP is unchanged.

## AI-assisted portfolio follow-up

- `Account`: reject negative opening balance, nonpositive/overdrawn withdrawals and transfers, invalid deposits, overflow, malformed destinations, and self-transfer even with different hyphen formatting.
- `AtmCashInventory`: reject invalid dispensing amounts, unsupported denominations, negative or zero-value deposits, and overflow before inventory mutation.
- `ShinhanAtmApp`: strict numeric input parsing; check deposit limits with `long` before updating both account and inventory; enforce numeric destination format.
- Added dependency-free core and Swing GUI integration tests, CI, build instructions, and screenshots.
- Preserved the original GUI, class architecture, language choices, and academic implementation scope. No new external Java dependency.

## Local verification

OpenJDK 21 (Linux): original smoke test passed before and after follow-up changes. Final account balance: KRW 1,190,000; ATM cash: KRW 1,840,000. The core test reports 26 checks covering valid transactions, rejection of invalid amounts, overflow, self-transfer, invalid note counts, state consistency, history, and parsing. The Swing test reports 10 visibility/state checks, covering launch, PIN screen, five invalid attempts returning to the start, successful passbook authentication, main-menu visibility, and return to the start. GUI tests were executed on a virtual X11 display using Xvfb. Screenshots are actual captures of that run, palette-compressed for the repository.

The checks are not a full banking-system audit. GUI transaction dialogs, language switching, Windows scripts, and all possible interactions were not exhaustively tested. CI is a separate verification environment; see Actions for its current result.

## Scope and limitations

The simulator maintains a single account in memory; transfer subtracts the amount and records a destination, rather than crediting a real second account. No server, persistent ledger, real payment network, physical cash recognition, receipt printer, actual transaction rollback, or production authentication. The PIN is deliberately shown for demonstration and the fifth failure resets the session rather than permanently locking an account. Unsupported financial services appear as explanatory menu items only. The Windows setup script downloads a project-local JDK from a vendor URL and was recovered as-is; it was not executed in the Linux verification environment.

The project is educational and is not affiliated with or endorsed by Shinhan Bank.
