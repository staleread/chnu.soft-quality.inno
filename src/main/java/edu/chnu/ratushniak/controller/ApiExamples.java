package edu.chnu.ratushniak.controller;

final class ApiExamples {

  static final String ITEM_ID = "665f1c2e9b1d4a3b8c7e1a10";
  static final String ITEM_REQUEST =
      """
      {
        "name": "Laptop",
        "code": "LT-001",
        "quantity": 10
      }
      """;

  static final String ITEM_UPDATE_REQUEST =
      """
      {
        "name": "Laptop Pro",
        "code": "LT-001",
        "quantity": 7
      }
      """;

  static final String ITEM_FOUND =
      """
      {
        "meta": {
          "code": 200,
          "success": true,
          "errorMessage": null
        },
        "data": [
          {
            "id": "665f1c2e9b1d4a3b8c7e1a10",
            "name": "Laptop",
            "code": "LT-001",
            "quantity": 10
          }
        ]
      }
      """;

  static final String ITEM_CREATED =
      """
      {
        "meta": {
          "code": 201,
          "success": true,
          "errorMessage": null
        },
        "data": [
          {
            "id": "665f1c2e9b1d4a3b8c7e1a10",
            "name": "Laptop",
            "code": "LT-001",
            "quantity": 10
          }
        ]
      }
      """;

  static final String ITEM_UPDATED =
      """
      {
        "meta": {
          "code": 200,
          "success": true,
          "errorMessage": null
        },
        "data": [
          {
            "id": "665f1c2e9b1d4a3b8c7e1a10",
            "name": "Laptop Pro",
            "code": "LT-001",
            "quantity": 7
          }
        ]
      }
      """;

  static final String ITEM_DELETED =
      """
      {
        "meta": {
          "code": 200,
          "success": true,
          "errorMessage": null
        },
        "data": []
      }
      """;

  static final String ITEMS_PAGE =
      """
      {
        "meta": {
          "code": 200,
          "success": true,
          "errorMessage": null,
          "number": 0,
          "size": 2,
          "totalElements": 8,
          "totalPages": 4,
          "first": true,
          "last": false
        },
        "data": [
          {
            "id": "665f1c2e9b1d4a3b8c7e1a10",
            "name": "Milk",
            "code": "000001",
            "quantity": 1
          },
          {
            "id": "665f1c2e9b1d4a3b8c7e1a11",
            "name": "Bread",
            "code": "00002",
            "quantity": 2
          }
        ]
      }
      """;

  static final String ITEM_NOT_FOUND =
      """
      {
        "meta": {
          "code": 404,
          "success": false,
          "errorMessage": "Not found"
        },
        "data": null
      }
      """;

  static final String PAGE_NOT_FOUND =
      """
      {
        "meta": {
          "code": 404,
          "success": false,
          "errorMessage": "Page not found",
          "number": 100,
          "size": 5,
          "totalElements": 8,
          "totalPages": 2,
          "first": false,
          "last": true
        },
        "data": null
      }
      """;

  static final String INVALID_ITEM =
      """
      {
        "meta": {
          "code": 400,
          "success": false,
          "errorMessage": "name: must not be blank; quantity: must be greater than or equal to 0"
        },
        "data": null
      }
      """;

  static final String INVALID_PAGE =
      """
      {
        "meta": {
          "code": 400,
          "success": false,
          "errorMessage": "page: must be greater than or equal to 0; size: must be less than or equal to 100"
        },
        "data": null
      }
      """;

  static final String SHADOWS =
      """
      {
        "meta": {
          "code": 200,
          "success": true,
          "errorMessage": null
        },
        "data": [
          {
            "commitId": "2.00",
            "author": "ADMIN",
            "date": "2026-12-10T10:20:45.456",
            "item": {
              "id": "665f1c2e9b1d4a3b8c7e1a10",
              "name": "Laptop Pro",
              "code": "LT-001",
              "quantity": 7
            }
          },
          {
            "commitId": "1.00",
            "author": "ADMIN",
            "date": "2026-12-10T10:15:30.123",
            "item": {
              "id": "665f1c2e9b1d4a3b8c7e1a10",
              "name": "Laptop",
              "code": "LT-001",
              "quantity": 10
            }
          }
        ]
      }
      """;

  static final String CHANGES =
      """
      {
        "meta": {
          "code": 200,
          "success": true,
          "errorMessage": null
        },
        "data": [
          {
            "commitId": "2.00",
            "author": "ADMIN",
            "date": "2026-12-10T10:20:45.456",
            "type": "ValueChange",
            "property": "name",
            "oldValue": "Laptop",
            "newValue": "Laptop Pro"
          },
          {
            "commitId": "2.00",
            "author": "ADMIN",
            "date": "2026-12-10T10:20:45.456",
            "type": "ValueChange",
            "property": "quantity",
            "oldValue": 10,
            "newValue": 7
          },
          {
            "commitId": "1.00",
            "author": "ADMIN",
            "date": "2026-12-10T10:15:30.123",
            "type": "InitialValueChange",
            "property": "name",
            "oldValue": null,
            "newValue": "Laptop"
          }
        ]
      }
      """;

  static final String HISTORY_NOT_FOUND =
      """
      {
        "meta": {
          "code": 404,
          "success": false,
          "errorMessage": "Not found"
        },
        "data": null
      }
      """;

  private ApiExamples() {}
}
