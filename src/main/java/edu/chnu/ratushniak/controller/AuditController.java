package edu.chnu.ratushniak.controller;

import edu.chnu.ratushniak.model.dto.response.ApiResponse;
import edu.chnu.ratushniak.model.dto.response.BaseMetaData;
import edu.chnu.ratushniak.model.dto.response.ItemChange;
import edu.chnu.ratushniak.model.dto.response.ItemShadow;
import edu.chnu.ratushniak.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("api/v1/items/{id}/history")
public class AuditController {

  private final AuditService auditService;

  @GetMapping("/shadows")
  @Operation(summary = "Get past states of an item, newest first")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "States of the item",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.SHADOWS)))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "No history for this ID",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.HISTORY_NOT_FOUND)))
  public ResponseEntity<ApiResponse<BaseMetaData, ItemShadow>> getShadows(
      @Parameter(example = ApiExamples.ITEM_ID) @PathVariable String id) {
    return toResponseEntity(auditService.getShadowsAsApiResponse(id));
  }

  @GetMapping("/changes")
  @Operation(summary = "Get changes of an item, newest first")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "Changes of the item",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.CHANGES)))
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "404",
      description = "No history for this ID",
      useReturnTypeSchema = true,
      content = @Content(examples = @ExampleObject(value = ApiExamples.HISTORY_NOT_FOUND)))
  public ResponseEntity<ApiResponse<BaseMetaData, ItemChange>> getChanges(
      @Parameter(example = ApiExamples.ITEM_ID) @PathVariable String id) {
    return toResponseEntity(auditService.getChangesAsApiResponse(id));
  }

  private <D> ResponseEntity<ApiResponse<BaseMetaData, D>> toResponseEntity(
      ApiResponse<BaseMetaData, D> response) {
    return ResponseEntity.status(response.getMeta().getCode()).body(response);
  }
}
