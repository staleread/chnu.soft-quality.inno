# Lab: annotations demo

OpenAPI annotations as Swagger UI shows them. The responses in the screenshots are the examples from [`ApiExamples`](../src/main/java/edu/chnu/ratushniak/controller/ApiExamples.java), not live calls.

## 1. Create

`POST /api/v1/items` has an example request body and examples for 201 and 400.

![Request body and responses of creating an item](../screenshots/01_annot_post-item.png)

## 2. Get one

`GET /api/v1/items/{id}` has a summary, an example `id` and examples for 200 and 404.

![Parameter and responses of getting an item](../screenshots/02_annot_get-item.png)

## 3. Update

`PUT /api/v1/items/{id}` has examples for 200, 400 and 404.

![Responses of updating an item](../screenshots/03_annot_put-item.png)

## 4. Delete

`DELETE /api/v1/items/{id}` returns 200 with empty `data`, or 404.

![Parameter and responses of deleting an item](../screenshots/04_annot_delete-item.png)

## 5. Get a page

`GET /api/v1/items` describes `page` and `size` and shows their default values.

![Parameters and the 200 response of getting a page](../screenshots/05_annot_get-items.png)

It also has examples for 400 and 404.

![Error responses of getting a page](../screenshots/07_annot_get-items-error-responses.png)

Swagger UI rejects values outside the limits before it sends the request.

![Swagger UI rejecting page -12 and size 0](../screenshots/05_annot_get-items-swagger-validation.png)

## 6. Past states

`GET /api/v1/items/{id}/history/shadows` has examples for 200 and 404.

![Parameter and responses of getting the past states of an item](../screenshots/08_annot_shadows.png)
