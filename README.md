# Project Idea: Task Tracker

## 1. Project Description
As a busy individual managing everyday work, I need a simple and intuitive mobile application to organize my daily responsibilities in one place. I want to quickly jot down tasks as they come up, assign priorities and deadlines, and track my progress throughout the day. When tasks are marked as finished, they should not vanish immediately; instead, they should neatly move to the bottom of the list, with an easy option in the interface to wipe all finished tasks if I so desire. The app should store my data locally so I have uninterrupted access offline, while automatically backing up and synchronizing my personal tasks with the app's secure cloud service whenever an internet connection is available.

---

## 2. Domain Details
The core entity persisted by the application is a **Task**. Each task record contains the following fields:

1. **`id`** (`String` / `Long`, System generated): A unique identifier assigned to each task to distinguish it within the local database and on the server.
2. **`title`** (`String`, required): A concise summary or name of the task to be performed (e.g., *"Finish quarterly expense report"*).
3. **`description`** (`String`, optional): Detailed notes, instructions, or context regarding the task.
4. **`dueDate`** (`DateTime` / `String`, optional): The scheduled target date and time by which the task should be finished.
5. **`priority`** (`String` / `Enum`, required): The urgency level of the task, chosen via a dropdown menu with predefined values (*Low*, *Medium*, *High*, *Urgent*).
6. **`status`** (`String` / `Enum`, required): The execution state of the task, selectable from predefined states (*To-Do*, *In Progress*, *Blocked*, *Completed*).

---

## 3. CRUD Operations

* **Create**: The user taps a floating action button (`+`) on the main list screen, which navigates to a dedicated form. The user enters a title, an optional description, selects a due date using a date picker, selects a priority from the dropdown, and sets an initial status. Tapping "Save" validates the input and adds the new task to the system.
* **Read**: When opening the app, the user is presented with a scrollable list of tasks, sorted so active items appear first and completed items are placed at the bottom. The top app bar includes a filter toggle button that allows the user to quickly show or hide completed tasks. Tapping on any individual item opens the task detail view, displaying the full description and complete metadata.
* **Update**: From the detail view (or via a quick checkbox/toggle in the list view), the user can modify any field (e.g., updating the description, rescheduling the due date, changing priority, or marking the status as "Completed"). Marking a task as "Completed" immediately moves it beneath all pending tasks in the list. Tapping "Save Changes" updates the task record.
* **Delete**: The user can remove a task by tapping a delete icon in the task detail screen or by swiping the task in the list. A confirmation dialog appears asking the user to confirm the deletion. Once confirmed, the task is removed from the active view.

---

## 4. Persistence Details

The application follows an offline-first architecture where operations are recorded locally and synchronized with the remote backend:

* **Local Database (e.g., SQLite / Room / CoreData)**:
  * **Create**: Persisted immediately to local storage upon submission.
  * **Read**: Queried directly from the local database for rapid UI rendering.
  * **Update**: Updated locally immediately.
  * **Delete**: Not shown in the UI anymore but flagged as deleted in local storage.
* **Server (Remote REST API / WebSockets)**:
  * **Create**: `POST /tasks` pushes a newly created task to the cloud backup.
  * **Read**: `GET /tasks` retrieves the user's backed-up task list when setting up a new session or syncing down remote changes.
  * **Update**: `PUT /tasks/{id}` updates the task record on the cloud backup.
  * **Delete**: `DELETE /tasks/{id}` removes the task from the cloud backup.

Create: 

Read: GET /tasks 

Update: PUT /tasks/{id} 

Delete: DELETE /tasks/{id} 

*(All 4 operations are persisted both locally on the device and remotely on the server).*

---

## 5. Offline Scenarios

When network connectivity is unavailable, the application provides full functionality through local fallback and background synchronization:

* **Create (Offline)**: The user creates a new task while offline. The application saves the record directly into the local database, tagging it with a local synchronization flag (`isSynced = false`). The task immediately appears in the list view with a subtle indicator showing it is pending upload. Once network access returns, a background sync worker sends the task to the server and marks it as synced.
* **Read (Offline)**: If the app is launched or refreshed without an internet connection, it skips remote network requests and queries the local database directly. All previously cached tasks, along with any tasks created while offline, are displayed instantly to the user without error screens.
* **Update (Offline)**: When the user modifies an existing task without an internet connection, the changes are applied immediately to the local database, and the record is flagged as `isSynced = false`. When connectivity is restored, the updated data is pushed to the server via an update request.
* **Delete (Offline)**: If a user deletes a task while offline, it is immediately hidden from the UI and marked locally as `isDeleted = true` (soft delete) so it is not accidentally reloaded. As soon as the device reconnects to the internet, the pending delete command is sent to the server to delete the item remotely, and the local cached row is purged.

---

## 6. App Mockup

| Task List Screen | Add / Edit Screen |
| :---: | :---: |
| <img src="mockups/List_Tasks_Screen.png" width="280" alt="List Screen" /> | <img src="mockups/Edit_Screen.png" width="280" alt="Add/Edit Screen" /> |
