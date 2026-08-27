# FinTrack

**FinTrack** is a modern Android application for tracking personal financial transactions, managing monthly budgets, and understanding spending through reports and insights.

The app is designed with a strong focus on **privacy, local data storage, secure backups, and a clean Material 3 interface**.

---

## ✨ Features

### 💰 Transaction Tracking

* Record income and expenses
* Categorize transactions
* Add descriptions and transaction dates
* View transaction history
* Filter transactions by type and category
* Update or delete existing transactions

### 📊 Financial Insights

* Expense breakdown by category
* Income breakdown by category
* Monthly income and expense summaries
* Transaction-based financial analytics
* Visual understanding of spending patterns

### 🎯 Budget Management

* Create monthly budgets
* Track spending against the monthly budget
* View budget status and progress
* Budget alerts and notification support
* Manage budgets independently for different months

### 💾 Data & Backup

FinTrack provides user-controlled data management:

* Create JSON backups of transactions
* Restore transactions from a FinTrack backup
* Export transactions as CSV
* CSV files can be opened with spreadsheet applications such as Excel and Google Sheets
* Restore validation before importing data
* Existing transactions are preserved during restore
* Explicit warnings before exporting sensitive financial information

### 🔐 Security & Privacy

FinTrack is designed with privacy in mind.

* Financial data is stored locally on the device
* No FinTrack server is required for transaction storage
* Automatic Android backup of financial transaction data is disabled
* User-controlled JSON and CSV exports
* Export warnings for sensitive financial information
* In-app biometric/device authentication
* App Lock can be enabled or disabled from within FinTrack
* Authentication is required when reopening a protected app
* Protected app content is prevented from appearing in the Android Recents preview
* Screenshots/screen capture are protected while App Lock is enabled

---

## 🛠️ Tech Stack

FinTrack is built using modern Android development technologies.

| Technology                   | Usage                                   |
| ---------------------------- | --------------------------------------- |
| **Kotlin**                   | Primary programming language            |
| **Jetpack Compose**          | Declarative UI                          |
| **Material 3**               | UI components and design system         |
| **Navigation Compose**       | Application navigation                  |
| **ViewModel**                | UI state and business logic             |
| **Kotlin Coroutines & Flow** | Asynchronous and reactive data handling |
| **Room**                     | Local database                          |
| **KSP**                      | Annotation/code generation              |
| **Kotlin Serialization**     | JSON backup serialization               |
| **AndroidX Biometric**       | Biometric/device authentication         |
| **Gradle Version Catalogs**  | Dependency management                   |

---

## 🏗️ Architecture

FinTrack follows a layered Android architecture with clear separation between data, UI, and application navigation.

```text
com.example.fintrack
│
├── data
│   ├── backup
│   ├── local
│   └── repository
│
├── navigation
│
├── ui
│   ├── backup
│   ├── budget
│   ├── security
│   ├── theme
│   └── transaction
│
├── FinTrackApplication
└── MainActivity
```

### Data Layer

The data layer contains:

* Room entities
* DAO interfaces
* Repository logic
* Backup/restore functionality
* Local financial data management

### UI Layer

The UI is implemented with Jetpack Compose and includes:

* Transaction screens
* Budget screens
* Dashboard
* Data & Backup
* Security/App Lock
* Reports and financial insights

### Security Layer

The security implementation includes:

* App Lock state management
* Biometric/device credential authentication
* Secure window protection
* Authentication before disabling App Lock
* Authentication when reopening the application

---

## 🗄️ Local Data Storage

FinTrack uses **Room Database** for transaction and budget storage.

The application is designed around local-first data management. Financial transaction data does not need to be transmitted to a FinTrack backend.

This means the user remains in control of their financial data.

---

## 🔄 Backup & Restore

FinTrack supports two export formats.

### JSON Backup

JSON is intended for **FinTrack backup and restoration**.

Example:

```text
FinTrack_Backup_2026-08-27.json
```

The backup contains transaction information required by FinTrack to restore the user's data.

### CSV Export

CSV is intended for **data portability and analysis**.

Example:

```text
FinTrack_Transactions_2026-08-27.csv
```

CSV files can be opened using spreadsheet software for further analysis.

### Security Notice

Exported JSON and CSV files may contain sensitive financial information.

Users should:

* Store exported files securely
* Avoid uploading them to untrusted services
* Avoid sharing them unnecessarily
* Delete old exports when they are no longer required

---

## 🔐 App Lock

FinTrack provides an optional in-app security layer.

The user can enable:

> **Biometric Authentication**

from the application's **Data & Backup** section.

Depending on the device configuration, authentication can use:

* Strong biometric authentication
* Device credential authentication

When App Lock is enabled:

```text
Open FinTrack
      ↓
Authentication
      ↓
Successful authentication
      ↓
FinTrack dashboard
```

If FinTrack is sent to the background, it is protected when the application is accessed again.

The application also protects sensitive content from being exposed through Android's recent-apps preview.

---

## 📱 Android Requirements

| Requirement             | Version              |
| ----------------------- | -------------------- |
| Minimum Android version | Android 7.0 (API 24) |
| Target SDK              | API 37               |
| Compile SDK             | API 37               |
| Language                | Kotlin               |
| UI                      | Jetpack Compose      |

A device with biometric or device credential authentication configured is required to use the optional App Lock feature.

---

## 🚀 Building the Project

Clone the repository:

```bash
git clone <repository-url>
```

Open the project in **Android Studio**.

Allow Gradle to synchronize the project and then build the application:

```bash
./gradlew build
```

To install the debug build on a connected Android device:

```bash
./gradlew installDebug
```

---

## 🧪 Testing

Before releasing a build, test the following areas:

### Transactions

* Create income
* Create expense
* Edit transaction
* Delete transaction
* Filter transactions
* Verify transaction history

### Budgets

* Create monthly budget
* Update budget
* Delete budget
* Verify budget progress
* Verify budget alerts

### Backup

* Create JSON backup
* Verify generated file
* Export CSV
* Verify CSV contents
* Restore a valid backup
* Attempt to restore an invalid backup
* Verify existing transactions are preserved

### Security

* Enable App Lock
* Authenticate successfully
* Cancel authentication
* Disable App Lock
* Close/reopen the application
* Verify authentication is required
* Check Android Recents preview
* Verify sensitive app content isn't exposed

---

## 🛡️ Privacy

FinTrack is intended to keep personal financial information under the user's control.

The application does not require a FinTrack cloud account for storing transactions.

However, users should remember that **exported backup and CSV files are separate files outside the application's protected database**. They should therefore be treated as sensitive financial documents.

---

## 📌 Project Status

FinTrack is under active development.

Current functionality includes:

* ✅ Transaction management
* ✅ Financial analytics
* ✅ Monthly budgets
* ✅ Budget alerts
* ✅ JSON backup
* ✅ JSON restore
* ✅ CSV export
* ✅ Backup validation
* ✅ Export security warnings
* ✅ Privacy controls
* ✅ In-app biometric/device authentication
* ✅ App Lock
* ✅ Recents/screenshot protection

Further improvements and features will be added as development continues.

---

## 🤝 Contributing

Contributions, suggestions, and bug reports are welcome.

When contributing:

1. Create a feature branch.
2. Keep changes focused.
3. Test the affected functionality.
4. Verify the application builds successfully.
5. Submit a pull request with a clear description of the changes.

---

## 📄 License

License information will be added when the project license is finalized.

---

## 👨‍💻 Project

**FinTrack**
Personal Finance & Transaction Tracking for Android

Built with **Kotlin + Jetpack Compose + Room + Material 3**.
