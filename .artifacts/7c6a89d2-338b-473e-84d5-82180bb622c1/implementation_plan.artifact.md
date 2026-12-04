# Implementation Plan - Wlet Enhancements (Backup/Restore, Saving Targets, Detailed Spending, Performance)

This plan outlines the implementation of backup & restore functionality, custom saving targets, detailed spending attributes (payment methods & tags), and performance optimizations for the Wlet expense tracker app.

## User Review Required

- **Backup format**: Using JSON export/import for portability and readability across devices.
- **Saving Targets**: A new database entity `SavingTarget` allowing users to set goals, track saved amounts, and deadlines.
- **Detailed Spending**: Adding `paymentMethod` and `tags` to transactions to enable finer categorization and filtering.

## Open Questions

- None. Architecture aligns with existing Room database and Jetpack Compose structure.

## Proposed Changes

### Database & Models
- #### [MODIFY] [Transaction.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/data/local/entities/Transaction.kt)
  - Add `paymentMethod: String` (e.g. "Cash", "Credit Card", "E-Wallet", "Bank") and `tags: String` (comma-separated tags).
  - Add `@Entity(indices = [...])` for performance optimization.
- #### [NEW] [SavingTarget.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/data/local/entities/SavingTarget.kt)
  - Define entity for saving goals (id, title, targetAmount, currentAmount, deadline, category).
- #### [NEW] [SavingTargetDao.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/data/local/dao/SavingTargetDao.kt)
  - Room DAO for saving targets (CRUD operations).
- #### [MODIFY] [AppDatabase.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/data/AppDatabase.kt)
  - Register `SavingTarget` entity and `SavingTargetDao`, increment database version (or handle migration/destructive migration).

### Repository & ViewModel
- #### [MODIFY] [FinanceRepository.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/data/repository/FinanceRepository.kt)
  - Add methods for saving targets and full backup/restore data export/import.
- #### [MODIFY] [FinanceViewModel.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/ui/FinanceViewModel.kt)
  - Expose saving targets `StateFlow`.
  - Add functions for backup export (JSON string/file) and restore.
  - Apply performance optimizations (e.g. `distinctUntilChanged`, `SharingStarted.WhileSubscribed`).

### Backup & Restore Utility
- #### [NEW] [BackupRestoreManager.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/data/BackupRestoreManager.kt)
  - Utility class to serialize/deserialize transactions, categories, saving targets, and settings to/from JSON.

### UI & Features
- #### [MODIFY] [HomeScreen.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/ui/home/HomeScreen.kt)
  - Update transaction creation/edit dialog to include Payment Method and Tags selectors.
- #### [NEW] [SavingTargetsScreen.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/ui/savings/SavingTargetsScreen.kt)
  - UI for viewing, adding, editing, and contributing to saving goals.
- #### [MODIFY] [SettingsScreen.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/ui/settings/SettingsScreen.kt)
  - Add Backup Export, Backup Import, and Saving Targets menu items.
- #### [MODIFY] [DashboardScreen.kt](file:///C:/Users/patri/AndroidStudioProjects/Wlet/app/src/main/java/com/example/wlet/ui/dashboard/DashboardScreen.kt)
  - Optimize rendering and add filter options by payment method or tags.

## Verification Plan

### Automated Tests
- Build project using `gradle_build` (`app:assembleDebug`).
- Run unit tests if any.

### Manual Verification
- Deploy app to emulator/device.
- Test creating a transaction with payment method and tags.
- Test creating, editing, and adding funds to a Saving Target.
- Test exporting backup JSON and restoring it.
- Verify UI performance and responsiveness.
