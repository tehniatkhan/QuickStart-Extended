# QuickStart – Assignment 2 + Assignment 3

QuickStart is the continued Assignment 2 Android application. The existing splash, login, registration, password recovery, reset password, and profile activities are retained.

## Assignment 3 additions
- **Adapter and data display:** a custom `BaseAdapter` displays application modules in a `ListView`.
- **Data source:** an internal Java `ArrayList<AppItem>` provides the module data. The registration/profile account data continues to use `SharedPreferences`.
- **Options menu:** add a module, open Profile, or Log out.
- **Context menu:** long-press a list item to edit or delete it.
- **Popup menu:** tap the three-dot control or a list row for View details, Edit, and Share.
- **Tab navigation:** All, Learning, Planning, and Messages tabs filter the displayed data.
- **Navigation drawer:** Dashboard, Learning, Calendar, Tasks, Progress, Messages, Profile, and Log out.

## Navigation flow
Splash → Login → Home dashboard. From the dashboard, use tabs to filter modules, the hamburger button to open the navigation drawer, the overflow options menu for application-level actions, and long-press/tap the item controls for item-specific actions. Profile and logout continue to use the existing Assignment 2 activities.

## Build
Open the `QuickStart` folder in Android Studio and allow Gradle to sync. The project uses Java/XML and AndroidX DrawerLayout. Minimum SDK is 23.

## Demo login
`demo@quickstart.com` / `123456` (if no account has been registered yet).
