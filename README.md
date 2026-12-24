# CampusBite

A native Java Android app for a **single supervised campus canteen terminal**. Students use the same phone or tablet as the operator, handing it back after checkout. There is no server, cross-device sync, online payment or live connection to NUTECH. Menu prices are illustrative Pakistani rupees. Orders, staff actions and menu availability work offline.

## Project Information

- University: National University of Technology Islamabad
- Department: NUSIT (SE-2024)
- Semester: Fall 2026
- Course: CS-323: Mobile Application Development Lab
- Submitted To: Lec. Sadia Zaib

## Group Members

| Name | Registration Number |
| --- | --- |
| Mohammad Youniss Sarwari | F24608062 |
| Yahia Habibi | F24608065 |

## GitHub Repository

https://github.com/MohYounissSarwari/CampusBite

## Open in your existing Android Studio

1. Extract the ZIP into a **new** folder, for example under `C:\AndroidProjects`. Keep the old project separate so its Gradle files and IDE caches are not mixed into this copy.
2. In Android Studio, select **File → Open** and choose **CampusBiteStudio**, the directory containing `settings.gradle.kts`, `gradlew.bat` and `app`. The project name shown by Gradle is **CampusBite**.
3. Use the same JDK as StudentDashboardApp. The Gradle daemon uses JDK 25 (your project recorded `jbr-25`). Java 11 is the app's **source compatibility**. You do not need to select JDK 11 for Gradle.
4. Let Gradle finish syncing. Allow internet access for any dependencies missing from your Gradle cache. If Android Studio offers to install a missing SDK component, check **SDK Manager** for Android SDK Platform 37.0 and Android SDK Build-Tools 36.0.0.
5. Select **app**, choose your phone or emulator running Android 7.0 (API 24) or newer, and click **Run ▶**.
6. Open **Staff**, create a six-digit demo PIN and confirm it. There is no default PIN. Return to **Menu** to place the first order.

### If Run fails

- **No app configuration** — check that you opened the folder containing `settings.gradle.kts` and wait for sync to finish.
- **Java 25 toolchain missing** — use the JBR 25 from the working Studio installation. If using PowerShell outside Studio, set JAVA_HOME for that terminal to the installed JDK 25 directory. The project includes the reference Gradle daemon criteria.
- **SDK location missing** — set Android Studio's SDK path to the SDK used by StudentDashboardApp. The ZIP excludes machine-specific `local.properties`.
- **Dependency download failed** — turn off Gradle Offline Mode for the first sync when dependencies are missing.
- **INSTALL_FAILED_UPDATE_INCOMPATIBLE** — another build of pk.campusbite is signed with a different key. Use a fresh emulator to preserve saved orders on your device. Removing an installed copy deletes that copy's PIN, orders and bag.
- **Other build errors** — open **View → Tool Windows → Build** and copy the first failing task and its first error message.

### Command-line checks

In Windows PowerShell, from the project root with JDK 25 available, run

```powershell
.\gradlew.bat --version
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

The regular build has the same dependencies and version catalog as StudentDashboardApp. Three lightweight JUnit checks run with the second command. For the full suite, including the SQLite and UI walkthroughs, run

```powershell
.\gradlew.bat -PcampusTests=true :app:testDebugUnitTest
```

On macOS or Linux substitute `./gradlew` for `.\gradlew.bat`. The full suite adds Robolectric 4.18.1 only for that invocation. A first run needs internet access to fetch the test framework and Android test runtime. This is unnecessary for running CampusBite on a device.

Find the debug APK at `app/build/outputs/apk/debug/app-debug.apk` and the test report at `app/build/reports/tests/testDebugUnitTest/index.html`.

## Matched project settings

| Setting | Value |
| --- | --- |
| Build configuration | Kotlin DSL with gradle/libs.versions.toml |
| Gradle / Android Gradle Plugin | 9.6.0 / 9.4.1 |
| Daemon JDK / Java source and target | 25 / 11 |
| Compile SDK / target SDK / minimum SDK | 37 / 37 / 24 |
| AndroidX Activity KTX / AppCompat | 1.13.0 / 1.8.0 |
| ConstraintLayout / Material Components | 2.2.2 / 1.14.0 |
| Application ID | pk.campusbite |

## Three-minute demonstration

1. Set up **Staff** and return to **Menu**. Search for “iced” in Drinks, tap + beside Iced Latte, then clear search and select All.
2. Open Chicken Wrap. Add one to your bag. One wrap (Rs 320) and one iced latte (Rs 220) cost **Rs 540**. Increase a quantity, decrease it again and close/reopen to check the bag.
3. Tap **Checkout**. Try an empty name first. Enter a nickname such as Ayesha, add “No mayo, please”, select 30 min and place the order. Note the ticket number. The bag should now be empty.
4. Return the terminal to staff. Unlock **Staff** and choose **Start preparing**, then **Mark ready**. In **Orders** the same ticket should now read Ready. Customers can use the system share sheet to send a ticket themselves.
5. Staff collect cash at the counter, then select **Confirm cash and collection**. Collected orders leave the kitchen queue and remain in recent history. Staff may instead cancel an order only while queued.
6. For a failure case, put a wrap in the bag and mark it unavailable in **Staff → Manage availability**. Checkout stays blocked until it is removed or restocked. Restore availability for the next demo.

## Source map

| Path | Responsibility |
| --- | --- |
| app/src/main/java/pk/campusbite/MainActivity.java | Navigation, state restoration, splash animation, customer and operator flows |
| ScreenActivity.java in the same directory | Material controls, spacing, image shapes, input fields and repeated view components |
| Dish.java | 13 dishes, prices, categories, preparation times and search |
| Canteen.java | SQLite tables, order transaction and status changes |
| StaffPin.java | Local PIN verifier in private preferences |
| app/src/main/res | Shell layout, theme, bottom menu, icons and offline photos |
| app/src/test/java/pk/campusbite | Lightweight JUnit catalog tests |
| app/src/robolectric/java/pk/campusbite | Optional SQLite and end-to-end activity tests |
| docs | Report, screenshots, submission checklist and image sources |

## Operating limits

Use a supervised device. The first person opening Staff can configure the PIN. This classroom operator lock has no account recovery or remote identity service. Use only nicknames and non-sensitive notes. Recent tickets are shared on screen, and older orders remain in local storage. The bag is also shared, so clear unfinished selections before handing the device to another person. Pickup times use the device clock and longest preparation time in the bag. Staff set the actual readiness state. There are no background notifications. The confirmation records a manual cash handover, with no financial API.

The app requires no runtime permissions or API keys. Editing the menu is a source change in Dish.java. Keep existing dish keys stable when changing prices or titles.

## Course submission

See [the PBL checklist](docs/SUBMISSION.md). Complete the team member fields and GitHub details in the Word report. The included Git history is a project baseline. The team should review and extend it under their own Git identities, test on their target device and record their actual contributions.
