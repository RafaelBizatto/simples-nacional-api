package dev.calculasimples.infra.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.calculasimples.infra.decoders.ReceitaClientErrorDecoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class ReceitaClientConfiguration {

  @Bean
  public ErrorDecoder errorDecoder(ObjectMapper objectMapper) {
    return new ReceitaClientErrorDecoder(objectMapper);
  }
}
