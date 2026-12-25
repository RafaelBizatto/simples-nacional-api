package com.bizatto.infra.configuration;

import com.bizatto.infra.decoders.ReceitaClientErrorDecoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class ReceitaClientConfiguration {

  @Bean
  public ErrorDecoder errorDecoder(ObjectMapper objectMapper) {
    return new ReceitaClientErrorDecoder(objectMapper);
  }
}
