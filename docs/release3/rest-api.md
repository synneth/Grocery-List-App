<!-- ===== AI-GENERATED START ===== -->
<!--
  This .md file was formatted by chatGPT 5 after an iterative conversation 
  about REST API standards, conventions, and best practices. 
-->

# REST API Specification

**Version:** 1.0.0
**Base URL:** `http://localhost:8080/api`
**Content-Type:** `application/json`

## Response Format

**Success:**
```json
{ "id": "...", "name": "...", ... }
```

**Error:**
```json
{ "error": "message", "status": 400, "timestamp": "2025-10-14T12:00:00Z" }
```

## Status Codes

| Code | Description |
|------|-------------|
| 200 | OK - Request succeeded |
| 201 | Created - Resource created |
| 204 | No Content - Success, no response body |
| 400 | Bad Request - Validation error |
| 404 | Not Found - Resource not found |
| 500 | Internal Server Error |

## Validation Rules

| Field | Rules |
|-------|-------|
| List name | 1-40 chars, unique, required |
| Group name | 1-40 chars, unique, required |
| Item name | 1-80 chars, required (not unique) |
| Item quantity | Optional, free text |

## Endpoints

### Health

| Method | Path | Description | Response |
|--------|------|-------------|----------|
| GET | `/health` | Server health check | `{ "status": "UP" }` |

### Lists

| Method | Path | Request Body | Response | Status |
|--------|------|--------------|----------|--------|
| GET | `/lists` | - | `GroceryList[]` | 200 |
| GET | `/lists/{id}` | - | `GroceryList` | 200, 404 |
| POST | `/lists` | `{ "name": "..." }` | `GroceryList` | 201, 400 |
| PUT | `/lists/{id}` | `{ "name": "..." }` | `GroceryList` | 200, 400, 404 |
| DELETE | `/lists/{id}` | - | - | 204, 404 |

### Items

| Method | Path | Request Body | Response | Status |
|--------|------|--------------|----------|--------|
| GET | `/lists/{listId}/items` | - | `GroceryItem[]` | 200, 404 |
| POST | `/lists/{listId}/items` | `{ "name": "...", "quantity": "..." }` | `GroceryItem` | 201, 400, 404 |
| PUT | `/lists/{listId}/items/{index}` | `{ "name": "...", "quantity": "...", "checked": bool }` | `GroceryItem` | 200, 400, 404 |
| DELETE | `/lists/{listId}/items/{index}` | - | - | 204, 404 |
| DELETE | `/lists/{listId}/items/checked` | - | `{ "deletedCount": n }` | 200, 404 |

### Groups

| Method | Path | Request Body | Response | Status |
|--------|------|--------------|----------|--------|
| GET | `/groups` | - | `Group[]` | 200 |
| GET | `/groups/{id}` | - | `Group` | 200, 404 |
| POST | `/groups` | `{ "name": "..." }` | `Group` | 201, 400 |
| PUT | `/groups/{id}` | `{ "name": "..." }` | `Group` | 200, 400, 404 |
| DELETE | `/groups/{id}` | - | - | 204, 400, 404 |
| POST | `/groups/{id}/ungroup` | - | `{ "ungroupedListIds": [...] }` | 200, 404 |
| POST | `/groups/{groupId}/lists/{listId}` | - | `GroceryList` | 200, 400, 404 |
| DELETE | `/groups/{groupId}/lists/{listId}` | - | `GroceryList` | 200, 404 |

**Notes:**
- DELETE `/groups/{id}` fails with 400 if group contains lists (use ungroup instead)
- POST `/groups/{groupId}/lists/{listId}` fails with 400 if group has 50 lists (limit)
- POST `/lists/{listId}/items` fails with 400 if list has 500 items (limit)

## Data Models

### GroceryList
```typescript
{
  id: string
  name: string              // 1-40 chars, unique
  items: GroceryItem[]      // max 500
  groupId: string | null    // null if ungrouped
}
```

### GroceryItem
```typescript
{
  name: string      // 1-80 chars
  quantity: string  // optional, free text
  checked: boolean
}
```

### Group
```typescript
{
  id: string
  name: string         // 1-40 chars, unique
  lists: GroceryList[] // max 50
}
```

<!-- ===== AI-GENERATED END ===== -->
