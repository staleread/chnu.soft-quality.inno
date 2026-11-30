package edu.chnu.ratushniak.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

@Data
public class AuditMetadata {

  @JsonIgnore @CreatedDate private LocalDateTime createdDate;
  @JsonIgnore @CreatedBy private String createdBy;
  @JsonIgnore @LastModifiedDate private LocalDateTime lastModifiedDate;
  @JsonIgnore @LastModifiedBy private String lastModifiedBy;
}
