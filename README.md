# Shopping List App

This repository contains our IT1901 group project - a comprehensive JavaFX-based shopping list management application.

**Coding project folder:** `shoppingList-app/`

## 📖 Release 1 Documentation
Complete application documentation with screenshots and technical details:
→ **[Release 1 Documentation](docs/release1/README.md)**

## 🚀 Quick Start

**Running the Application:**
```bash
cd shoppingList-app
mvn javafx:run
```

## ☁️ Open in Eclipse Che
Open the project directly in Eclipse Che:
**[Open in Eclipse Che](https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2512)**

## 🔧 Requirements
- **Java 21** or later
- **Maven 3.9.4** or later
- **Libraries:** JavaFX 21.0.1 (controls, fxml), Jackson 2.18.0, JUnit 5.10.1

## 📂 Project Structure
```
├── shoppingList-app/          # Main application code
│   ├── src/main/java/         # Source code
│   ├── src/test/java/         # Test suite (96 tests)
│   └── pom.xml               # Maven configuration
├── docs/release1/            # Release documentation
│   ├── README.md            # Complete app documentation
│   └── images/              # Application screenshots
└── devfile.yaml             # Eclipse Che configuration
```

## 📋 Features Overview
- ✅ Complete shopping list management
- ✅ Item details: name, quantity, price, notes
- ✅ Automatic total price calculations
- ✅ Mark items as completed
- ✅ JSON data persistence
- ✅ Modern JavaFX interface
- ✅ Comprehensive test coverage (96 tests)

## 📚 Documentation
- **[Release 1 Full Documentation](docs/release1/README.md)** - Complete guide with screenshots
- **[AI Tools Documentation](docs/release1/ai-tools.md)** - AI development approach
- **[Development Conventions](docs/conventions/)** - Git workflow and standards

## 🧪 Testing & Building
```bash
# Run all tests
mvn test

# Build project
mvn clean compile

# Package application
mvn clean package
```

---
*Developed for IT1901 - Group Software Engineering Course*