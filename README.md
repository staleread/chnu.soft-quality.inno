# chnu.soft-quality.inno

REST API for shop receipt items.

## Run

Needs MongoDB on `localhost:27017`. The items are wiped and seeded again on every start; the history is kept.

```bash
mise exec -- mvn spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui.html

## Test

```bash
mise exec -- mvn test
```

`InnoApplicationTests` needs MongoDB and, like the app, wipes the items. The controller tests don't need it.

## Endpoints

| Request | Success | Errors |
|---|---|---|
| `GET /api/v1/items?page=0&size=5` | 200 | 400 invalid `page` or `size`, 404 page past the end |
| `GET /api/v1/items/{id}` | 200 | 404 |
| `POST /api/v1/items` | 201 | 400 invalid body |
| `PUT /api/v1/items/{id}` | 200 | 400 invalid body, 404 |
| `DELETE /api/v1/items/{id}` | 200, empty `data` | 404 |
| `GET /api/v1/items/{id}/history/shadows` | 200 | 404 no history |
| `GET /api/v1/items/{id}/history/changes` | 200 | 404 no history |

`size` is 1 to 100. The body for create and update:

```json
{"name": "Tea", "code": "00009", "quantity": 1}
```

## Response format

The HTTP status equals `meta.code`. On errors `data` is `null`.

```json
{
  "meta": {"code": 404, "success": false, "errorMessage": "Not found"},
  "data": null
}
```

The list endpoint adds `number`, `size`, `totalElements`, `totalPages`, `first` and `last` to `meta`.

## History

[Javers](https://javers.org) records every save and delete made through `ItemRepository`, with the author `ADMIN`. It is stored in the `jv_snapshots` and `jv_head_id` collections. The startup wipe is not recorded.

- `shadows` returns the past states of an item, newest first. `item` is `null` for a deletion.
- `changes` returns the differences between those states, including the audit fields.

History stays available after an item is deleted. Each request reads at most 100 snapshots.

Items also store when and by which OS user they were created and last modified. Item responses don't include these fields.

## Lab: history demo

Five requests against one item, run in Swagger UI on port 8089.

### 1. Create

`POST /api/v1/items` returns 201 and the new item's ID.

![Creating Tea returns 201 and its ID](screenshots/01_post-item.png)

### 2. Update

`PUT /api/v1/items/{id}` changes the name to `Green tea` and the quantity to 5.

![Updating the name and quantity returns 200](screenshots/02_update-item.png)

### 3. Delete

`DELETE /api/v1/items/{id}` returns 200 with empty `data`.

![Deleting the item returns 200 with empty data](screenshots/03_delete-item.png)

### 4. Past states

`GET /api/v1/items/{id}/history/shadows` returns the deletion (`item: null`), the updated item and the original one.

![Shadows of the deleted item](screenshots/04_item-shadows.png)

Full response: [item-shadows.json](screenshots/item-shadows.json)

### 5. Changes

`GET /api/v1/items/{id}/history/changes` lists the differences, newest first. The screenshot shows the removal; the full response also has the update (`name`, `quantity`) and the creation.

![Changes showing the removal of the item](screenshots/05_items-changes.png)

Full response: [item-changes.json](screenshots/item-changes.json)
