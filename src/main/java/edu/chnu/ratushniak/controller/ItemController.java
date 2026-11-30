package edu.chnu.ratushniak.controller;

import edu.chnu.ratushniak.model.Item;
import edu.chnu.ratushniak.model.dto.request.ItemRequest;
import edu.chnu.ratushniak.model.dto.response.ApiResponse;
import edu.chnu.ratushniak.model.dto.response.BaseMetaData;
import edu.chnu.ratushniak.model.dto.response.PaginationMetaData;
import edu.chnu.ratushniak.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
      description = "Item found")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "Item not found")
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> getItemById(@PathVariable String id) {
    return toResponseEntity(itemService.getItemByIdAsApiResponse(id));
  }

  @GetMapping
  @Operation(summary = "Get a page of items sorted by ID, 5 per page by default")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "Page of items")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "400",
      description = "Invalid page or size")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "Page not found")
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
  @Operation(summary = "Create an item")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "201",
      description = "Item created")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "400",
      description = "Invalid request body")
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> createItem(
      @Valid @RequestBody ItemRequest request) {
    return toResponseEntity(itemService.createItemAsApiResponse(request));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Replace an item")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "Item updated")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "400",
      description = "Invalid request body")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "Item not found")
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> updateItem(
      @PathVariable String id, @Valid @RequestBody ItemRequest request) {
    return toResponseEntity(itemService.updateItemAsApiResponse(id, request));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete an item")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "Item deleted, data is empty")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "Item not found")
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> deleteItem(@PathVariable String id) {
    return toResponseEntity(itemService.deleteItemByIdAsApiResponse(id));
  }

  private <M extends BaseMetaData> ResponseEntity<ApiResponse<M, Item>> toResponseEntity(
      ApiResponse<M, Item> response) {
    return ResponseEntity.status(response.getMeta().getCode()).body(response);
  }
}
