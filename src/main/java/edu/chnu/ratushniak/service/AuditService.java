package edu.chnu.ratushniak.service;

import edu.chnu.ratushniak.model.Item;
import edu.chnu.ratushniak.model.dto.response.ApiResponse;
import edu.chnu.ratushniak.model.dto.response.BaseMetaData;
import edu.chnu.ratushniak.model.dto.response.ItemChange;
import edu.chnu.ratushniak.model.dto.response.ItemShadow;
import java.util.List;
import lombok.AllArgsConstructor;
import org.javers.core.Javers;
import org.javers.core.diff.Change;
import org.javers.core.diff.changetype.PropertyChange;
import org.javers.core.diff.changetype.ValueChange;
import org.javers.repository.jql.JqlQuery;
import org.javers.repository.jql.QueryBuilder;
import org.javers.shadow.Shadow;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuditService {

  private final Javers javers;

  public ApiResponse<BaseMetaData, ItemShadow> getShadowsAsApiResponse(String id) {
    var shadows = javers.<Item>findShadows(historyQuery(id));

    return toApiResponse(shadows.stream().map(this::toItemShadow).toList());
  }

  public ApiResponse<BaseMetaData, ItemChange> getChangesAsApiResponse(String id) {
    var changes = javers.findChanges(historyQuery(id));

    return toApiResponse(changes.stream().map(this::toItemChange).toList());
  }

  private JqlQuery historyQuery(String id) {
    return QueryBuilder.byInstanceId(id, Item.class).build();
  }

  private ItemShadow toItemShadow(Shadow<Item> shadow) {
    var commit = shadow.getCommitMetadata();
    // A deletion is returned as an item with no values, not even an ID.
    var item = shadow.get().getId() == null ? null : shadow.get();

    return new ItemShadow(commit.getId().value(), commit.getAuthor(), commit.getCommitDate(), item);
  }

  private ItemChange toItemChange(Change change) {
    var commit = change.getCommitMetadata().orElseThrow();
    var property = change instanceof PropertyChange<?> p ? p.getPropertyName() : null;
    var oldValue = change instanceof ValueChange v ? v.getLeft() : null;
    var newValue = change instanceof ValueChange v ? v.getRight() : null;

    return new ItemChange(
        commit.getId().value(),
        commit.getAuthor(),
        commit.getCommitDate(),
        change.getClass().getSimpleName(),
        property,
        oldValue,
        newValue);
  }

  private <D> ApiResponse<BaseMetaData, D> toApiResponse(List<D> history) {
    if (history.isEmpty()) {
      return new ApiResponse<>(new BaseMetaData(404, false, "Not found"));
    }

    return new ApiResponse<>(new BaseMetaData(200, true), history);
  }
}
