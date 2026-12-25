package dev.calculasimples.test.helpers;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;
import static com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS;
import static java.nio.charset.StandardCharsets.UTF_8;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

public class JsonTestHelper {

  public static final ObjectMapper MAPPER =
      Jackson2ObjectMapperBuilder.json()
          .serializationInclusion(NON_NULL)
          .featuresToDisable(WRITE_DATES_AS_TIMESTAMPS)
          .build();

  private JsonTestHelper() {}

  public static String getContentAsString(String location) {
    try {
      return new ClassPathResource("json/" + location).getContentAsString(UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public static <T> T read(String location, Class<T> type) {
    try {
      return MAPPER.readValue(getContentAsString(location), type);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
