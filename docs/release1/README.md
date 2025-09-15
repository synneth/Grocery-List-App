# Shopping List Application - Release 1

## What the Application Does

The **Shopping List Application** is a JavaFX-based desktop application that helps users manage their grocery shopping efficiently. Built with Java 21 and Maven, it provides a modern, intuitive interface for creating and managing shopping lists with full persistence support.

### Core Features

**🛒 Complete Shopping List Management**
- Create and manage shopping lists with customizable titles
- Add items with detailed information: name, quantity, price, and notes
- Mark items as completed with checkboxes
- Calculate automatic total pricing for individual items and entire lists
- Remove items individually or in batch mode

**💾 Automatic Data Persistence**
- All changes are automatically saved to JSON format
- Lists persist between application sessions
- Thread-safe file operations ensure data integrity
- Cross-platform compatibility

**🎨 User-Friendly Interface**
- Clean, modern JavaFX interface with intuitive controls
- Editable table cells for quick item modifications
- Context menus and keyboard shortcuts
- Real-time price calculations and totals

### Screenshots

**Main Application Interface**
![Main Interface](images/Screenshot%202025-09-15%20at%2013.45.25.png)

The main window shows the shopping list with a clean table layout displaying all item details including checkboxes, names, quantities, prices, and notes.

**Adding New Items**
![Add Item Dialog](images/Screenshot%202025-09-15%20at%2013.45.37.png)

Users can add new items through a dedicated dialog with fields for all item properties including name, quantity, price, and optional notes.

**Populated Shopping List**
![Shopping List with Items](images/Screenshot%202025-09-15%20at%2013.45.49.png)

The application displays a fully populated shopping list with various items, showing automatic total price calculations and the ability to check off completed items.

**Delete Mode Interface**
![Delete Mode](images/Screenshot%202025-09-15%20at%2013.45.59.png)

The delete mode allows users to select multiple items for removal, with clear visual feedback and confirmation buttons.

**Interactive Features**
![Interactive Elements](images/Screenshot%202025-09-15%20at%2013.46.16.png)

The interface supports inline editing of item properties and real-time updates to totals and calculations.

## User Stories Implemented

1. **As a user, I want to create and manage a shopping list with items** so that I can organize my grocery shopping with detailed item information including names, quantities, prices, and notes

2. **As a user, I want my shopping list data to persist automatically** so that my lists are saved between application sessions and I don't lose my data