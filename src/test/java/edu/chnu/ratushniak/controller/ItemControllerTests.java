package edu.chnu.ratushniak.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.chnu.ratushniak.model.Item;
import edu.chnu.ratushniak.repository.ItemRepository;
import edu.chnu.ratushniak.service.ItemService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ItemController.class)
@Import(ItemService.class)
class ItemControllerTests {

  private static final String URL = "/api/v1/items";
  private static final String VALID_BODY =
      """
      {"name": "Tea", "code": "00009", "quantity": 1}
      """;

  @Autowired private MockMvc mockMvc;

  @MockitoBean private ItemRepository itemRepository;

  private final Item item = new Item("1", "Tea", "00009", 1);

  @BeforeEach
  void forgetSeeding() {
    clearInvocations(itemRepository);
  }

  @Test
  void getReturnsItem() throws Exception {
    when(itemRepository.findById("1")).thenReturn(Optional.of(item));

    mockMvc
        .perform(get(URL + "/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.meta.code").value(200))
        .andExpect(jsonPath("$.meta.success").value(true))
        .andExpect(jsonPath("$.data[0].id").value("1"));
  }

  @Test
  void getMissingItemReturns404() throws Exception {
    mockMvc
        .perform(get(URL + "/1"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.meta.code").value(404))
        .andExpect(jsonPath("$.meta.success").value(false));
  }

  @Test
  void pageReturnsItemsWithPaginationData() throws Exception {
    when(itemRepository.findAll(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(item), PageRequest.of(0, 5), 1));

    mockMvc
        .perform(get(URL))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.meta.totalElements").value(1))
        .andExpect(jsonPath("$.data.length()").value(1));
  }

  @Test
  void firstPageOfEmptyCollectionReturnsEmptyData() throws Exception {
    when(itemRepository.findAll(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 5), 0));

    mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
  }

  @Test
  void pagePastEndReturns404() throws Exception {
    when(itemRepository.findAll(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(), PageRequest.of(2, 5), 8));

    mockMvc
        .perform(get(URL).param("page", "2"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.meta.errorMessage").value("Page not found"));
  }

  @ParameterizedTest
  @CsvSource({"page, -1", "page, abc", "size, 0", "size, 101"})
  void invalidPageParameterReturns400(String name, String value) throws Exception {
    mockMvc
        .perform(get(URL).param(name, value))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.meta.code").value(400));
  }

  @Test
  void createReturns201() throws Exception {
    when(itemRepository.save(any(Item.class))).thenReturn(item);

    mockMvc
        .perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.meta.code").value(201))
        .andExpect(jsonPath("$.data[0].id").value("1"));
  }

  @Test
  void createWithMissingFieldsNamesThem() throws Exception {
    mockMvc
        .perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(
            jsonPath("$.meta.errorMessage")
                .value(
                    "code: must not be blank; name: must not be blank;"
                        + " quantity: must not be null"));

    verify(itemRepository, never()).save(any());
  }

  @Test
  void createWithMalformedJsonReturns400() throws Exception {
    mockMvc
        .perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.meta.success").value(false));
  }

  @Test
  void updateReturns200() throws Exception {
    when(itemRepository.findById("1")).thenReturn(Optional.of(item));
    when(itemRepository.save(any(Item.class))).thenReturn(item);

    mockMvc
        .perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].id").value("1"));
  }

  @Test
  void updateKeepsCreationAuditFields() throws Exception {
    var createdDate = LocalDateTime.of(2026, 1, 1, 12, 0);
    item.setCreatedDate(createdDate);
    item.setCreatedBy("author");
    when(itemRepository.findById("1")).thenReturn(Optional.of(item));
    when(itemRepository.save(any(Item.class))).thenReturn(item);

    mockMvc
        .perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isOk());

    var saved = ArgumentCaptor.forClass(Item.class);
    verify(itemRepository).save(saved.capture());
    assertEquals(createdDate, saved.getValue().getCreatedDate());
    assertEquals("author", saved.getValue().getCreatedBy());
  }

  @Test
  void responseHidesAuditFields() throws Exception {
    item.setCreatedDate(LocalDateTime.of(2026, 1, 1, 12, 0));
    item.setCreatedBy("author");
    item.setLastModifiedDate(LocalDateTime.of(2026, 1, 2, 12, 0));
    item.setLastModifiedBy("editor");
    when(itemRepository.findById("1")).thenReturn(Optional.of(item));

    mockMvc
        .perform(get(URL + "/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].createdDate").doesNotExist())
        .andExpect(jsonPath("$.data[0].createdBy").doesNotExist())
        .andExpect(jsonPath("$.data[0].lastModifiedDate").doesNotExist())
        .andExpect(jsonPath("$.data[0].lastModifiedBy").doesNotExist());
  }

  @Test
  void updateMissingItemReturns404WithoutSaving() throws Exception {
    mockMvc
        .perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isNotFound());

    verify(itemRepository, never()).save(any());
  }

  @Test
  void deleteReturnsEmptyData() throws Exception {
    when(itemRepository.existsById("1")).thenReturn(true);

    mockMvc
        .perform(delete(URL + "/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").isEmpty());

    verify(itemRepository).deleteById("1");
  }

  @Test
  void deleteMissingItemReturns404() throws Exception {
    mockMvc.perform(delete(URL + "/1")).andExpect(status().isNotFound());

    verify(itemRepository, never()).deleteById(any());
  }

  @Test
  void unexpectedErrorHidesDetails() throws Exception {
    when(itemRepository.findById("1")).thenThrow(new IllegalStateException("secret"));

    mockMvc
        .perform(get(URL + "/1"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.meta.errorMessage").value("Internal server error"));
  }
}
