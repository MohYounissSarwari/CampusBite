# CampusBite verification

Gradle 9.6.0, Android Gradle Plugin 9.4.1 and a JDK 25 daemon were used with Java 11 source compatibility, Android Platform 37.0 and Build-Tools 36.0.0. The test results below include three regular JUnit tests and the ten optional Android database and UI tests. Use `-PcampusTests=true` for those additional tests.

| Class | Method | Result |
| --- | --- | --- |
| CanteenTest | earliestPickupComesFirstAndCancellationIsFinal | Passed |
| CanteenTest | failedInsertRollsBackCheckout | Passed |
| CanteenTest | invalidOrdersLeaveBagIntact | Passed |
| CanteenTest | quantitiesAreBoundedAndPersistent | Passed |
| CanteenTest | rejectsUnusableNames | Passed |
| CanteenTest | searchCombinesTextAndCategory | Passed |
| CanteenTest | staffLockVerifiesTheConfiguredPin | Passed |
| CanteenTest | ticketSurvivesReopenAndCannotSkipStages | Passed |
| MenuTest | catalogKeysAreUniqueAndPricesArePositive | Passed |
| MenuTest | ingredientSearchRespectsCategory | Passed |
| MenuTest | mealAndDrinkUseTheMenuPrices | Passed |
| OrderingFlowTest | compactCheckoutSurvivesRecreationAndBack | Passed |
| OrderingFlowTest | studentAndOperatorUseTheSameTicket | Passed |

## Testing Environment

| Component | Details |
| --- | --- |
| Device | Google Pixel 7 |
| Device Type | Android Virtual Device (AVD) |
| Android Version | Android 15.0 (Vanilla Ice Cream) |
| API Level | 35 |
| Architecture | x86_64 |
| Development Environment | Android Studio |
| Execution Result | Successfully executed |
| Automated Tests | 13 out of 13 passed |

The application was successfully executed on the Google
Pixel 7 Android emulator using Android Studio.

Automated database and UI tests were performed separately
using Robolectric on Android API 34. All 13 automated
tests passed.
