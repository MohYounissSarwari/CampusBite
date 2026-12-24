# CS-323: Mobile Application Development Lab PBL Checklist

| Brief | Evidence or task |
| --- | --- |
| Multi-screen navigation | Menu, dish details, bag, checkout, ticket, history, operator access, kitchen queue and availability. Android Back and bottom navigation link them. |
| Branded launch | Android platform launch theme, custom bowl mark and animated CampusBite introduction. |
| Material Design | Material 3 theme, bottom navigation with quantity badge, rounded images, text fields, buttons, switches and confirmation dialogs. |
| Learned concepts | Java, XML, SQLite, SharedPreferences, lifecycle state, form checks and Android share intent. External APIs are optional in the brief. This offline workflow needs none. |
| Functional checks | See the automated tests and the manual checks below. |
| Two contributors | Fill the Word table with real names, IDs and responsibilities. Review each change with a teammate. |
| Git and GitHub | A local project history is included. Publish to the team's GitHub repository and invite the instructor using the confirmed account. |
| Word submission | Check the editable report, enter missing details and update the screenshots if the app changes. |

## Suggested split for two members

1. UI, catalog, bag, checkout, input validation, and Material styling.
2. SQLite database, operator controls, availability, test coverage, and documentation.

Record real responsibilities and commit links. These suggestions are not an attendance record.


## GitHub Repository

The CampusBite project is hosted in a public GitHub
repository for source code review, version control
and project submission.

Repository:
https://github.com/MohYounissSarwari/CampusBite

The instructor can view and download the uploaded
project directly through the public repository.

## Device checks to record before submission

| Check | Expected result |
| --- | --- |
| Cold launch, small phone and landscape | Splash transitions to Menu. Labels and controls remain reachable by scrolling. |
| Android Back and rotation on checkout | Returns to bag on Back. Name, note and time survive rotation. |
| Switch apps while staff screen is open | Staff must re-enter their PIN. |
| Offline launch after force stop | Bag, tickets and sold-out state persist. |
| Cancel a queued ticket or collect a ready ticket | A confirmation dialog precedes the change. The ticket leaves the active queue. |
| Share ticket and dismiss the chooser | Android offers installed share targets. Returning preserves the ticket. |

To refresh the PNG captures with JDK 25, run `./gradlew -PcampusTests=true :app:testDebugUnitTest --rerun-tasks -DcaptureDir=/absolute/path/to/screenshots` from the root. On Windows use gradlew.bat with an absolute Windows path. Each PNG is the app's rendered content view from a Robolectric Android 14 test. The Word file embeds a copy of each used image.
