# Grocery List Application

A JavaFX-based desktop application for managing grocery shopping lists. Organize your shopping needs into multiple lists and groups, track purchased items, and never forget what you need to buy.

## Features

### List and Item Management

Create multiple shopping lists and organize them into collapsible groups for better organization. Add grocery items to your lists with optional quantity information, and mark items as purchased by checking them off.

![Application Overview](../docs/images/app-full-overview.png)

### Navigation Panel

Navigate between lists and groups using the sidebar panel. Lists and groups are displayed in an organized hierarchy with context menus for quick actions like renaming, moving, and deleting.

![List Context Menu](../docs/images/app-list-context-menu.png)

### Item Editing

Click any item to open the edit panel where you can modify the item name, quantity, or purchased status. Changes are automatically saved as you type.

![Edit Panel](../docs/images/app-edit-panel.png)

### Quick Cleanup

Remove all checked items from a list with one click using the "Clear Completed" button. Perfect for cleaning up your list after a shopping trip.

![Clear Completed Dialog](../docs/images/app-clear-completed.png)

### Automatic Persistence

All changes are automatically saved to disk. Your lists, groups, and items persist across application sessions without any manual save action required.

## User Stories

For detailed user stories and feature specifications, see [User Stories](../user-stories.md).

## Architecture

The application follows a clean 3-module Maven architecture, separating domain logic, data persistence, and ui.

### Module Overview

![Package Diagram](../docs/images/package-diagram.png)

The application consists of three Maven modules:

- **Core Module**: Domain models with business logic and validation
- **Persistence Module**: JSON-based data storage using Jackson
- **UI Module**: JavaFX user interface with MVVM pattern

### Architecture overview

![Architecture Diagram](../docs/images/architecure-diagram.png)

#### Core Module (`core`)

Contains pure Java domain models with no external dependencies:

- `GroceryItem`: Represents a single item with name, quantity, and checked state
- `GroceryList`: Container for grocery items
- `Group`: Container for organizing multiple lists

All validation rules are enforced at the domain model level.

#### Persistence Module (`persistence`)

Handles automatic data persistence using JSON serialization:

- `DataStore`: Interface defining save/load operations
- `JsonDataStore`: Implementation using Jackson for JSON serialization
- `AppState`: Serializable wrapper containing all lists and groups

Data is automatically saved to `./data/` folder relative to the application.

#### UI Module (`ui`)

JavaFX-based user interface following MVVM (Model-View-ViewModel) pattern:

**Service Layer:**
- `AppStateService`: Manages application state and coordinates between UI and persistence

**ViewModel Layer:**
- `GroceryItemViewModel`: Bridges JavaFX properties and domain models, enabling live editing

**View Layer:**
- `MainController`: Coordinates the main application window
- `EditPanelView`: Edit panel for item details
- `ItemRowView`: Individual item display in lists
- `ListItemView`: List entries in sidebar
- `GroupItemView`: Group entries in sidebar

### Design Patterns

**MVVM (Model-View-ViewModel):**
The UI uses MVVM to separate presentation logic from domain logic. ViewModels expose JavaFX observable properties that views bind to, while keeping domain models free of JavaFX dependencies.

**Repository Pattern:**
The `DataStore` interface abstracts data access, allowing the UI layer to remain independent of persistence implementation details.

**Service Layer:**
`AppStateService` acts as a facade, coordinating between the UI, domain models, and data persistence.



