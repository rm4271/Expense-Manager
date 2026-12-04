# RupeeRadar
<p align="center">
  <img src="assets/rupeeradar-logo.png" 
       alt="RupeeRadar Logo" 
       width="320">
</p>
**RupeeRadar** is a Java-based Android expense tracking application designed to simplify personal finance management. It combines manual transaction tracking with SMS-based transaction detection, monthly budgeting, and visual spending insights.

## Features

- **Dashboard:** View monthly income, expenses, savings, and spending summaries.
- **Manual Transactions:** Add income and expenses with custom categories.
- **SMS-Based Detection:** Automatically detect supported bank transactions through incoming SMS messages.
- **Monthly Budget:** Set a monthly budget and monitor your remaining safe-to-spend amount.
- **Spending Analytics:** Visualize category-wise expenses using pie charts.
- **Spending Trends:** Analyse spending patterns through six-month trend charts.
- **Transaction History:** Browse and search recorded transactions.
- **Theme Customization:** Switch between Light, Dark, and System themes.
- **Local Database:** Store transaction records using Room Persistence Library.

## Screenshots

| Dashboard | Transactions |
|---|---|
| ![Dashboard](screenshots/dashboard.png) | ![Transactions](screenshots/transactions.png) |

| Add Transaction | Statistics |
|---|---|
| ![Add Transaction](screenshots/add-transaction.png) | ![Statistics](screenshots/statistics.png) |

### Settings

![Settings](screenshots/settings.png)

## Tech Stack

| Technology | Purpose |
|---|---|
| Java | Application development |
| Android SDK | Android platform |
| Room Database | Local data persistence |
| Material Components | UI components |
| XML Layouts | Interface design |
| Fragments | Modular screen structure |
| MPAndroidChart | Data visualization |
| BroadcastReceiver | Incoming SMS event handling |
| Gradle Kotlin DSL | Build configuration |

## Architecture Overview

| Component | Responsibility |
|---|---|
| `MainActivity` | Main activity and navigation |
| `HomeFragment` | Dashboard and financial summaries |
| `TransactionsFragment` | Transaction history and management |
| `StatsFragment` | Charts and spending insights |
| `SettingsFragment` | Budget, theme, and SMS settings |
| `Expense` | Room database transaction entity |
| `ExpenseDao` | Database queries and operations |
| `AppDatabase` | Database configuration and migration |
| `SmsReceiver` | Processes supported incoming transaction SMS messages |

## Getting Started

### Prerequisites

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle and Android Gradle Plugin versions
- Android device or emulator

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/rm4271/Expense-Manager.git
   ```

2. Open the cloned project in Android Studio.
3. Allow Gradle to sync and download dependencies.
4. Select the `app` run configuration.
5. Run the application on an Android device or emulator.

## SMS Permissions

RupeeRadar requests SMS permissions for its SMS-related functionality.

- SMS detection requires the relevant permissions.
- Detection depends on supported bank message formats and transaction patterns.
- Manual transaction entry is available independently of SMS detection.

## Download APK

The installable Android APK will be published under the repository's [GitHub Releases](https://github.com/rm4271/Expense-Manager/releases) page.

## Project Configuration

| Property | Value |
|---|---|
| Application ID | `com.rahul.expensetracker` |
| Minimum SDK | 24 |
| Target SDK | 36 |
| Java Compatibility | 11 |
| Version | 1.0 |

## Future Improvements

- Export transactions to CSV/PDF
- Recurring transactions
- Multiple accounts and wallets
- Cloud backup

---

Developed as an Android application project using Java.
