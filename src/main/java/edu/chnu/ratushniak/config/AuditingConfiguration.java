package edu.chnu.ratushniak.config;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@EnableMongoAuditing
public class AuditingConfiguration {

  @Bean
  public AuditorAware<String> auditorAware() {
    return () -> Optional.of(System.getProperty("user.name"));
  }
}
