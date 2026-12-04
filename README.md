# Expense Manager

A lightweight Android expense tracker that automatically reads bank SMS and tracks income/expenses with charts and monthly insights.

## Features
- Manual add expense / income with categories
- **Automatic expense detection from bank SMS** (UPI, debit, credit)
- Monthly budget + "Safe to Spend" calculation
- Pie chart (category breakdown) + Bar chart (6-month trend)
- Dark / Light / System theme
- Search transactions
- Clean Material Design 3 UI

## Screenshots
(add 4–5 images here)

## Tech Stack
- Java
- Room Database (with migration)
- Material Design 3 Components
- MPAndroidChart
- Bottom Navigation + Fragments
- BroadcastReceiver for SMS

## How it works (Architecture)
- `MainActivity` → hosts fragments + FAB
- Room (`Expense` entity + `ExpenseDao`) for local storage
- `SmsReceiver` parses bank SMS using regex
- HomeFragment shows stats + charts
- Settings for budget & theme

## Setup
1. Clone the repo
2. Open in Android Studio
3. Run on emulator/device (grant SMS permission)

## Future Improvements
- Export to CSV/PDF
- Recurring expenses
- Multiple accounts / wallets
- Cloud backup (Firebase)
