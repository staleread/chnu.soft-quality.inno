package edu.chnu.ratushniak.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.chnu.ratushniak.model.Item;
import edu.chnu.ratushniak.service.AuditService;
import java.util.UUID;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuditController.class)
@Import({AuditService.class, AuditControllerTests.InMemoryJavers.class})
class AuditControllerTests {

  @TestConfiguration
  static class InMemoryJavers {
    @Bean
    Javers javers() {
      return JaversBuilder.javers().build();
    }
  }

  @Autowired private MockMvc mockMvc;

  @Autowired private Javers javers;

  private final String id = UUID.randomUUID().toString();

  private final String url = "/api/v1/items/" + id + "/history";

  /** Creates, updates and deletes one item. */
  @BeforeEach
  void recordHistory() {
    var item = new Item(id, "Tea", "00009", 1);
    item.setCreatedBy("author");
    javers.commit("ADMIN", item);
    item.setQuantity(5);
    javers.commit("ADMIN", item);
    javers.commitShallowDelete("ADMIN", item);
  }

  @Test
  void shadowsReturnStatesNewestFirst() throws Exception {
    mockMvc
        .perform(get(url + "/shadows"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.meta.code").value(200))
        .andExpect(jsonPath("$.data.length()").value(3))
        .andExpect(jsonPath("$.data[0].author").value("ADMIN"))
        .andExpect(jsonPath("$.data[0].item").isEmpty())
        .andExpect(jsonPath("$.data[1].item.quantity").value(5))
        .andExpect(jsonPath("$.data[2].item.quantity").value(1))
        .andExpect(jsonPath("$.data[2].item.createdBy").doesNotExist());
  }

  @Test
  void changesReturnCreationUpdateAndRemoval() throws Exception {
    var update = "$.data[?(@.type == 'ValueChange' && @.property == 'quantity')]";

    mockMvc
        .perform(get(url + "/changes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[?(@.type == 'NewObject')]").isNotEmpty())
        .andExpect(jsonPath("$.data[?(@.type == 'ObjectRemoved')]").isNotEmpty())
        .andExpect(jsonPath(update + ".oldValue").value(1))
        .andExpect(jsonPath(update + ".newValue").value(5));
  }

  @ParameterizedTest
  @ValueSource(strings = {"shadows", "changes"})
  void unknownIdReturns404(String history) throws Exception {
    mockMvc
        .perform(get("/api/v1/items/unknown/history/" + history))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.meta.code").value(404))
        .andExpect(jsonPath("$.meta.success").value(false))
        .andExpect(jsonPath("$.data").isEmpty());
  }
}
