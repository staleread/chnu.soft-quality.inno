package edu.chnu.ratushniak.controller;

import edu.chnu.ratushniak.model.Item;
import edu.chnu.ratushniak.model.dto.request.ItemRequest;
import edu.chnu.ratushniak.model.dto.response.ApiResponse;
import edu.chnu.ratushniak.model.dto.response.BaseMetaData;
import edu.chnu.ratushniak.model.dto.response.PaginationMetaData;
import edu.chnu.ratushniak.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.StringToClassMapItem;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> getItemById(@PathVariable String id) {
    return toResponseEntity(itemService.getItemByIdAsApiResponse(id));
  }

  @GetMapping
  @Operation(
      method = "GET",
      summary = "Get  ALL items, ASC, PAGEABLE. Default 5 items per page",
      description = "Fetch a PAGE of items  by page number and size ")
  @ApiResponses(
      value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Success. Return page of items",
            content = {
              @Content(
                  mediaType = "application/json",
                  schema =
                      @Schema(
                          type = "object",
                          properties = {
                            @StringToClassMapItem(key = "meta", value = PaginationMetaData.class),
                            @StringToClassMapItem(key = "data", value = Item.class)
                          }))
            })
      })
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
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> createItem(
      @Valid @RequestBody ItemRequest request) {
    return toResponseEntity(itemService.createItemAsApiResponse(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> updateItem(
      @PathVariable String id, @Valid @RequestBody ItemRequest request) {
    return toResponseEntity(itemService.updateItemAsApiResponse(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> deleteItem(@PathVariable String id) {
    return toResponseEntity(itemService.deleteItemByIdAsApiResponse(id));
  }

  private <M extends BaseMetaData> ResponseEntity<ApiResponse<M, Item>> toResponseEntity(
      ApiResponse<M, Item> response) {
    return ResponseEntity.status(response.getMeta().getCode()).body(response);
  }
}
