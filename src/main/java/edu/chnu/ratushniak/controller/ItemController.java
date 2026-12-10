package edu.chnu.ratushniak.controller;

import edu.chnu.ratushniak.model.Item;
import edu.chnu.ratushniak.model.dto.request.ItemRequest;
import edu.chnu.ratushniak.model.dto.response.ApiResponse;
import edu.chnu.ratushniak.model.dto.response.BaseMetaData;
import edu.chnu.ratushniak.model.dto.response.PaginationMetaData;
import edu.chnu.ratushniak.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("api/v1/items")
public class ItemController {

  private final ItemService itemService;

  @GetMapping("/{id}")
  @Operation(summary = "Get an item by ID")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "Item found",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.ITEM_FOUND)))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "Item not found",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.ITEM_NOT_FOUND)))
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> getItemById(
      @Parameter(example = ApiExamples.ITEM_ID) @PathVariable String id) {
    return toResponseEntity(itemService.getItemByIdAsApiResponse(id));
  }

  @GetMapping
  @Operation(summary = "Get a page of items sorted by ID, 5 per page by default")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "Page of items",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.ITEMS_PAGE)))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "400",
      description = "Invalid page or size",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.INVALID_PAGE)))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "Page not found",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.PAGE_NOT_FOUND)))
  public ResponseEntity<ApiResponse<PaginationMetaData, Item>> getItemsPage(
      @Parameter(
              description = "Request parameter. Page of paginated result. Cannot be less than zero")
          @Min(0)
          @RequestParam(name = "page", defaultValue = "0", required = false)
          Integer page,
      @Parameter(description = "Request parameter. Size of paginated page result. From 1 to 100")
          @Min(1)
          @Max(100)
          @RequestParam(name = "size", defaultValue = "5", required = false)
          Integer size) {
    return toResponseEntity(itemService.getPage(page, size));
  }

  @PostMapping
  @Operation(
      summary = "Create an item",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples = @ExampleObject(value = ApiExamples.ITEM_REQUEST))))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "201",
      description = "Item created",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.ITEM_CREATED)))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "400",
      description = "Invalid request body",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.INVALID_ITEM)))
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> createItem(
      @Valid @RequestBody ItemRequest request) {
    return toResponseEntity(itemService.createItemAsApiResponse(request));
  }

  @PutMapping("/{id}")
  @Operation(
      summary = "Replace an item",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples = @ExampleObject(value = ApiExamples.ITEM_UPDATE_REQUEST))))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "Item updated",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.ITEM_UPDATED)))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "400",
      description = "Invalid request body",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.INVALID_ITEM)))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "Item not found",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.ITEM_NOT_FOUND)))
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> updateItem(
      @Parameter(example = ApiExamples.ITEM_ID) @PathVariable String id,
      @Valid @RequestBody ItemRequest request) {
    return toResponseEntity(itemService.updateItemAsApiResponse(id, request));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete an item")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "Item deleted, data is empty",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.ITEM_DELETED)))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "Item not found",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.ITEM_NOT_FOUND)))
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> deleteItem(
      @Parameter(example = ApiExamples.ITEM_ID) @PathVariable String id) {
    return toResponseEntity(itemService.deleteItemByIdAsApiResponse(id));
  }

  private <M extends BaseMetaData> ResponseEntity<ApiResponse<M, Item>> toResponseEntity(
      ApiResponse<M, Item> response) {
    return ResponseEntity.status(response.getMeta().getCode()).body(response);
  }
}
