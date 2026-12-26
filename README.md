# Smart Contact Manager

An Android app to save, search, edit and delete contacts. It is written in Kotlin, and all contacts are stored on the phone, so no internet is needed to use it.

## Screenshots

| Home | Add contact | Contact list |
|:---:|:---:|:---:|
| <img src="screenshots/home.png" width="230"> | <img src="screenshots/add.png" width="230"> | <img src="screenshots/list.png" width="230"> |
| Empty state with search and add button | Form for a new contact | Saved contact with edit and delete |

## Features

- Add a contact with first name, last name, phone number and category
- Edit or delete a contact (delete asks for confirmation)
- Live search by first name, last name, phone or category
- Initials shown for each contact
- Validation: first name and phone number are required
- An empty category is saved as `Other`
- Data stays after the app is closed

## Tech Stack

| Technology | Why it is used |
|---|---|
| Kotlin | Programming language |
| XML layouts | Screen design |
| View Binding | Access views safely without `findViewById` |
| Room (with KSP) | Local database |
| Coroutines | Database work without freezing the screen |
| Flow / StateFlow | Streams data and search text |
| LiveData + ViewModel | Keeps data across screen rotation and updates the UI |
| RecyclerView + DiffUtil | Efficient scrolling list |
| Material Components | Contact cards |

## Architecture

The app follows the **MVVM** pattern. Each layer has one job.

```mermaid
flowchart LR
    V[View<br>MainActivity + Adapter] --> VM[ContactViewModel]
    VM --> R[ContactRepository]
    R --> D[ContactDao]
    D --> DB[(Room database)]
    DB -. Flow .-> VM
    VM -. LiveData .-> V
```

## Workflow Chart

```mermaid
flowchart TD
    A([Open app]) --> B[Load contacts]
    B --> C{Any contacts?}
    C -- No --> D[Show 'No contacts found']
    C -- Yes --> E[Show contact list]
    D --> F{User action}
    E --> F
    F -- Type in search --> S[Filter contacts] --> C
    F -- Add Contact --> G[Open form]
    F -- Edit icon --> H[Open form with details]
    G --> I{Save?}
    H --> I
    I -- Cancel --> F
    I -- Save --> J{First name and phone filled?}
    J -- No --> K[Show error] --> I
    J -- Yes --> L[(Insert or update)]
    F -- Delete icon --> M{Confirm?}
    M -- Cancel --> F
    M -- Delete --> N[(Delete)]
    L --> B
    N --> B
```

## Code Structure

```
SmartContactManager/
├── app/
│   ├── src/main/
│   │   ├── java/com/pycompany/smartcontactmanager/
│   │   │   ├── MainActivity.kt        # Screen and dialogs
│   │   │   ├── contact.kt             # Contact data model
│   │   │   ├── contactDao.kt          # Database queries
│   │   │   ├── contactDatabase.kt     # Room database
│   │   │   ├── ContactRepository.kt   # Data access layer
│   │   │   ├── ContactViewModel.kt    # App logic and search state
│   │   │   └── ContactAdapter.kt      # Contact list
│   │   ├── res/
│   │   │   ├── layout/                # activity_main, item_contact, dialog_contact
│   │   │   ├── drawable/
│   │   │   └── values/                # colors, strings, themes
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts               # App settings and libraries
├── gradle/libs.versions.toml          # Plugin and library versions
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Code Explanation

### 1. contact.kt: what a contact is

```kotlin
@Entity(tableName = "contacts", indices = [Index(value = ["firstName"]), Index(value = ["lastName"])])
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String = "",
    val category: String = "Personal",
    val createdAt: Long = System.currentTimeMillis()
)
```

- `@Entity` turns the class into a table called `contacts`. Each object is one row.
- `autoGenerate = true` gives every contact a unique `id`.
- The indices make lookups and sorting by name faster.
- `createdAt` records when the contact was added.
- `email` exists in the table, but the form does not ask for it yet.

### 2. contactDao.kt: talking to the database

```kotlin
@Insert suspend fun insert(contact: Contact)
@Update suspend fun update(contact: Contact)
@Delete suspend fun delete(contact: Contact)
```

Room writes the SQL for these three. `suspend` means they run inside a coroutine.

```sql
SELECT * FROM contacts
WHERE firstName LIKE '%' || :query || '%'
   OR lastName  LIKE '%' || :query || '%'
   OR phone     LIKE '%' || :query || '%'
   OR category  LIKE '%' || :query || '%'
ORDER BY firstName COLLATE NOCASE ASC
```

- `LIKE '%text%'` matches the text anywhere in a field.
- An empty search matches every contact.
- `COLLATE NOCASE` ignores capital letters while sorting.
- The queries return `Flow`, so a new list arrives whenever the table changes.

### 3. contactDatabase.kt: one shared database

```kotlin
return INSTANCE ?: synchronized(this) {
    INSTANCE ?: Room.databaseBuilder(...).build().also { INSTANCE = it }
}
```

This is the **singleton** pattern. The database is created only once. `synchronized` stops two threads from creating it at the same time.

### 4. ContactRepository.kt: the middle layer

It passes insert, update and delete to the DAO, and picks a query based on the sort option (first name, last name or date added). The ViewModel never needs to know about SQL.

### 5. ContactViewModel.kt: the logic

```kotlin
val contacts = combine(searchQuery, sortOption) { query, sort -> query to sort }
    .flatMapLatest { (query, sort) -> repository.getContacts(query, sort) }
    .asLiveData()
```

1. `searchQuery` and `sortOption` hold the current choices.
2. `combine` reacts when either one changes.
3. `flatMapLatest` drops the old query and runs the new one.
4. `asLiveData()` lets the screen observe the result.

Sorting is supported here through `setSort()`, but the screen has no sort control yet, so the list is sorted by first name.

### 6. ContactAdapter.kt: showing the list

- Puts name, phone and category into each card (`item_contact.xml`).
- Builds initials from the first letters, for example **Pugazh R → PR**.
- Sends edit and delete taps back to `MainActivity`.
- `DiffUtil` redraws only the contacts that changed.

### 7. MainActivity.kt: the screen

| Function | What it does |
|---|---|
| `setupRecyclerView()` | Connects the list and the adapter |
| `setupButtons()` | Opens the form from **+ Add Contact** |
| `setupSearch()` | Sends typed text to the ViewModel |
| `observeContacts()` | Updates the list and the empty message |
| `showContactDialog()` | One form for both add and edit, with validation |
| `showDeleteDialog()` | Asks before deleting |

## Example: what happens when you save

1. You tap **Save**.
2. `MainActivity` checks the first name and phone number.
3. `viewModel.insert()` starts a coroutine.
4. The repository calls the DAO, and Room stores the row.
5. Room sends a new list through `Flow`.
6. The list on screen updates by itself.

## Installation

```bash
git clone https://github.com/pugazh-ppk/Smartcontact_Manager.git
```

1. Open the folder in Android Studio.
2. Use JDK 17 or newer for Gradle.
3. Wait for Gradle sync to finish.
4. Choose an emulator or phone (Android 7.0 or newer) and press **Run**.

## How to Use

| To do this | Steps |
|---|---|
| Add | Tap **+ Add Contact**, fill the form, tap **Save** |
| Search | Type a name, phone number or category in the search box |
| Edit | Tap **✎**, change the details, tap **Save** |
| Delete | Tap **✕**, then tap **Delete** |

## Future Improvements

- Sort menu on the screen
- Email field in the form
- Call a contact directly

## Author

[pugazh-ppk](https://github.com/pugazh-ppk)
