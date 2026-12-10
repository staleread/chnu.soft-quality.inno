# Lab: history demo

Five requests against one item, run in Swagger UI on port 8089.

## 1. Create

`POST /api/v1/items` returns 201 and the new item's ID.

![Creating Tea returns 201 and its ID](../screenshots/01_post-item.png)

## 2. Update

`PUT /api/v1/items/{id}` changes the name to `Green tea` and the quantity to 5.

![Updating the name and quantity returns 200](../screenshots/02_update-item.png)

## 3. Delete

`DELETE /api/v1/items/{id}` returns 200 with empty `data`.

![Deleting the item returns 200 with empty data](../screenshots/03_delete-item.png)

## 4. Past states

`GET /api/v1/items/{id}/history/shadows` returns the deletion (`item: null`), the updated item and the original one.

![Shadows of the deleted item](../screenshots/04_item-shadows.png)

Full response: [item-shadows.json](../screenshots/item-shadows.json)

## 5. Changes

`GET /api/v1/items/{id}/history/changes` lists the differences, newest first. The screenshot shows the removal; the full response also has the update (`name`, `quantity`) and the creation.

![Changes showing the removal of the item](../screenshots/05_items-changes.png)

Full response: [item-changes.json](../screenshots/item-changes.json)
