# chnu.soft-quality.inno

REST API for shop receipt items.

## Lab: annotations demo

OpenAPI annotations as Swagger UI shows them. The responses in the screenshots are the examples from [`ApiExamples`](src/main/java/edu/chnu/ratushniak/controller/ApiExamples.java), not live calls.

### 1. Create

`POST /api/v1/items` has an example request body and examples for 201 and 400.

![Request body and responses of creating an item](screenshots/01_annot_post-item.png)

### 2. Get one

`GET /api/v1/items/{id}` has a summary, an example `id` and examples for 200 and 404.

![Parameter and responses of getting an item](screenshots/02_annot_get-item.png)

### 3. Update

`PUT /api/v1/items/{id}` has examples for 200, 400 and 404.

![Responses of updating an item](screenshots/03_annot_put-item.png)

### 4. Delete

`DELETE /api/v1/items/{id}` returns 200 with empty `data`, or 404.

![Parameter and responses of deleting an item](screenshots/04_annot_delete-item.png)

### 5. Get a page

`GET /api/v1/items` describes `page` and `size` and shows their default values.

![Parameters and the 200 response of getting a page](screenshots/05_annot_get-items.png)

It also has examples for 400 and 404.

![Error responses of getting a page](screenshots/07_annot_get-items-error-responses.png)

Swagger UI rejects values outside the limits before it sends the request.

![Swagger UI rejecting page -12 and size 0](screenshots/05_annot_get-items-swagger-validation.png)

### 6. Past states

`GET /api/v1/items/{id}/history/shadows` has examples for 200 and 404.

![Parameter and responses of getting the past states of an item](screenshots/08_annot_shadows.png)

## API

### Endpoints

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

### Response format

The HTTP status equals `meta.code`. On errors `data` is `null`.

```json
{
  "meta": {"code": 404, "success": false, "errorMessage": "Not found"},
  "data": null
}
```

The list endpoint adds `number`, `size`, `totalElements`, `totalPages`, `first` and `last` to `meta`.

## Audit

[Javers](https://javers.org) records every save and delete made through `ItemRepository`, with the author `ADMIN`. It is stored in the `jv_snapshots` and `jv_head_id` collections. The startup wipe is not recorded.

- `shadows` returns the past states of an item, newest first. `item` is `null` for a deletion.
- `changes` returns the differences between those states, including the audit fields.

History stays available after an item is deleted. Each request reads at most 100 snapshots.

Items also store when and by which OS user they were created and last modified. Item responses don't include these fields.

## Development

### Run

Needs MongoDB on `localhost:27017`. The items are wiped and seeded again on every start; the history is kept.

```bash
mise exec -- mvn spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui.html

### Test

```bash
mise exec -- mvn test
```

`InnoApplicationTests` needs MongoDB and, like the app, wipes the items. The controller tests don't need it.
