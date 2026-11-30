package edu.chnu.ratushniak.service;

import edu.chnu.ratushniak.model.Item;
import edu.chnu.ratushniak.model.dto.request.ItemRequest;
import edu.chnu.ratushniak.model.dto.response.ApiResponse;
import edu.chnu.ratushniak.model.dto.response.BaseMetaData;
import edu.chnu.ratushniak.model.dto.response.PaginationMetaData;
import edu.chnu.ratushniak.repository.ItemRepository;
import jakarta.annotation.PostConstruct;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ItemService {

  private final ItemRepository itemRepository;

  @PostConstruct
  public void init() {
    itemRepository.deleteAll();
    var items =
        List.of(
            new Item("Milk", "000001", 1),
            new Item("Bread", "00002", 2),
            new Item("Sugar", "00003", 3),
            new Item("Salt", "00004", 1),
            new Item("Meat", "00005", 1),
            new Item("Chips", "00006", 3),
            new Item("Coca-Cola", "00007", 1),
            new Item("Hot dog", "00008", 1));

    itemRepository.saveAll(items);
  }

  public List<Item> getAllItems() {
    return itemRepository.findAll();
  }

  public Item getItemById(String id) {
    return itemRepository.findById(id).orElse(null);
  }

  public Item createItem(Item item) {
    return itemRepository.save(item);
  }

  public void deleteItemById(String id) {
    itemRepository.deleteById(id);
  }

  public Item updateItem(Item item) {
    return itemRepository.save(item);
  }

  public ApiResponse<BaseMetaData, Item> getItemByIdAsApiResponse(String id) {
    var item = itemRepository.findById(id).orElse(null);

    if (item == null) {
      return new ApiResponse<>(new BaseMetaData(404, false, "Not found"), null);
    }

    return new ApiResponse<>(new BaseMetaData(200, true), item);
  }

  public ApiResponse<BaseMetaData, Item> createItemAsApiResponse(ItemRequest request) {
    var created = createItem(new Item(request.name(), request.code(), request.quantity()));

    return new ApiResponse<>(new BaseMetaData(201, true), created);
  }

  public ApiResponse<BaseMetaData, Item> updateItemAsApiResponse(String id, ItemRequest request) {
    var existing = itemRepository.findById(id).orElse(null);

    if (existing == null) {
      return new ApiResponse<>(new BaseMetaData(404, false, "Not found"), null);
    }

    var item = new Item(id, request.name(), request.code(), request.quantity());

    item.setCreatedDate(existing.getCreatedDate());
    item.setCreatedBy(existing.getCreatedBy());

    var updated = updateItem(item);

    return new ApiResponse<>(new BaseMetaData(200, true), updated);
  }

  public ApiResponse<BaseMetaData, Item> deleteItemByIdAsApiResponse(String id) {
    if (!itemRepository.existsById(id)) {
      return new ApiResponse<>(new BaseMetaData(404, false, "Not found"), null);
    }

    deleteItemById(id);

    return new ApiResponse<>(new BaseMetaData(200, true), List.of());
  }

  public ApiResponse<PaginationMetaData, Item> getPage(Integer page, Integer size) {
    var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    var items = itemRepository.findAll(pageable);

    var metaData = new PaginationMetaData();

    metaData.setNumber(items.getNumber());
    metaData.setSize(items.getSize());
    metaData.setTotalElements(items.getTotalElements());
    metaData.setTotalPages(items.getTotalPages());
    metaData.setFirst(items.isFirst());
    metaData.setLast(items.isLast());

    if (page > 0 && page >= items.getTotalPages()) {
      metaData.setCode(404);
      metaData.setSuccess(false);
      metaData.setErrorMessage("Page not found");

      return new ApiResponse<>(metaData);
    }

    var list = items.getContent();
    var response = new ApiResponse<>(metaData, list);

    return response;
  }
}
