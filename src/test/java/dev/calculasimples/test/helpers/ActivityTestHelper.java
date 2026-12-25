package dev.calculasimples.test.helpers;

import dev.calculasimples.domain.dto.Activity;
import java.util.List;

public class ActivityTestHelper {

  private ActivityTestHelper() {}

  public static Activity buildActivity(String code) {
    return new Activity(
        code, 1, "Revenda de mercadorias", "I", null, false, "I", true, List.of(),
        "NAO_APLICAVEL", List.of("55", "65"), null, null);
  }
}
