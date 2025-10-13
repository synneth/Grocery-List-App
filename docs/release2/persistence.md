# Persistence

## Storage Format

The application uses JSON for data persistence via Jackson. All application state is stored in a single file at `./data/app-state.json` relative to the application directory.

### JSON Structure

The file contains two top-level arrays:

```json
{
  "lists": [ ... ],
  "groups": [ ... ]
}
```

**Lists array** - Contains ALL grocery lists (both ungrouped and grouped lists are stored here as a flat collection):

```json
{
  "name": "Sunday",
  "items": [
    {
      "name": "Milk",
      "quantity": "2L",
      "checked": false
    },
    {
      "name": "Carrots",
      "quantity": "12",
      "checked": true
    }
  ]
}
```

**Groups array** - Contains groups with references to their lists (lists are duplicated in both arrays):

```json
{
  "name": "Week 39",
  "lists": [
    {
      "name": "Monday",
      "items": [ ... ]
    },
    {
      "name": "Sunday",
      "items": [ ... ]
    }
  ]
}
```

### Data Model

- **GroceryItem**: name (string), quantity (string, nullable), checked (boolean)
- **GroceryList**: name (string), items (array of GroceryItem)
- **Group**: name (string), lists (array of GroceryList)
- **AppState**: lists (array of GroceryList), groups (array of Group)

Jackson serializes domain objects directly using their getters/setters.

### Why implicit save?

For a grocery list application, implicit save is the right choice:

**1. Matches user expectations** - Users expect their shopping lists to be saved immediately, just like mobile apps (iOS Reminders, Google Keep, etc.). Nobody wants to lose their groceries because they forgot to click "Save".

**2. Prevents data loss** - In a shopping context, data is entered incrementally (add item, check off item, add another item). Requiring manual saves would risk losing work if the user closes the app between edits.

**3. Simple mental model** - Users don't have to think about saving. The application state always matches what they see on screen. No "unsaved changes" warnings or complexity.


