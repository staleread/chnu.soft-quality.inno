package edu.chnu.ratushniak.config;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@EnableMongoAuditing(dateTimeProviderRef = "auditingDateTimeProvider")
public class AuditingConfiguration {

  @Bean
  public AuditorAware<String> auditorAware() {
    return () -> Optional.of(System.getProperty("user.name"));
  }

  /** MongoDB keeps milliseconds only; finer values would show up in history as false changes. */
  @Bean
  public DateTimeProvider auditingDateTimeProvider() {
    return () -> Optional.of(LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS));
  }
}
