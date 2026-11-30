package edu.chnu.ratushniak.controller;

import edu.chnu.ratushniak.model.Item;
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
          @RequestParam(name = "page", defaultValue = "0", required = false)
          Integer page,
      @Parameter(
              description =
                  "Request parameter. Size of paginated page result. Cannot be less than zero")
          @RequestParam(name = "size", defaultValue = "5", required = false)
          Integer size) {
    return toResponseEntity(itemService.getPage(page, size));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> createItem(@RequestBody Item item) {
    return toResponseEntity(itemService.createItemAsApiResponse(item));
  }

  @PutMapping
  public ResponseEntity<ApiResponse<BaseMetaData, Item>> updateItem(@RequestBody Item item) {
    return toResponseEntity(itemService.updateItemAsApiResponse(item));
  }

  @DeleteMapping("/{id}")
  public void deleteItem(@PathVariable String id) {
    itemService.deleteItemById(id);
  }

  private <M extends BaseMetaData> ResponseEntity<ApiResponse<M, Item>> toResponseEntity(
      ApiResponse<M, Item> response) {
    return ResponseEntity.status(response.getMeta().getCode()).body(response);
  }
}
