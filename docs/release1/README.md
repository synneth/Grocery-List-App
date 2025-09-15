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

## Technical Implementation

**Architecture:**
- **Model-View-Controller (MVC)** design pattern
- **JavaFX 21.0.1** for modern UI components
- **Jackson 2.18.0** for JSON serialization/deserialization
- **Maven 3.9.4** for build management and dependency resolution

**Key Technical Features:**
- Thread-safe persistence layer with ReadWriteLock
- Defensive programming with input validation
- Comprehensive test coverage (96 tests across 7 test classes)
- Atomic file operations for data safety
- Cross-platform file handling

**Testing:**
- **Unit Tests:** Complete coverage of model and persistence layers
- **Integration Tests:** End-to-end functionality validation
- **UI Tests:** JavaFX controller and interface testing with TestFX
- **Performance Tests:** Benchmarking for large datasets
- **Edge Case Tests:** Boundary conditions and error handling

## User Stories Implemented

### Epic 1: Basic Shopping List Management
1. **As a user, I want to create a shopping list** so that I can organize my grocery shopping
2. **As a user, I want to add items to my list** so that I can track what I need to buy
3. **As a user, I want to edit item details** so that I can update quantities and prices
4. **As a user, I want to remove items** so that I can clean up my list

### Epic 2: Enhanced Item Management
5. **As a user, I want to add prices to items** so that I can budget my shopping
6. **As a user, I want to see total costs** so that I can manage my spending
7. **As a user, I want to add notes to items** so that I can include specific details
8. **As a user, I want to mark items as purchased** so that I can track my progress

### Epic 3: Data Persistence
9. **As a user, I want my lists to be saved automatically** so that I don't lose my data
10. **As a user, I want my lists to load when I restart the app** so that I can continue where I left off

## How to Run

**Prerequisites:**
- Java 21 or later
- Maven 3.9.4 or later

**Running the Application:**
```bash
cd shoppingList-app
mvn javafx:run
```

**Building and Testing:**
```bash
# Build the project
mvn clean compile

# Run all tests
mvn test

# Package the application
mvn clean package
```

## Development Methodology

This release was developed using:
- **GitHub Flow** branching strategy
- **Conventional Commits** for clear commit history
- **Individual feature branches** with systematic development
- **Comprehensive testing** at each layer
- **Continuous integration** with automated testing

The application represents a complete, production-ready shopping list management solution with professional software development practices and comprehensive documentation.