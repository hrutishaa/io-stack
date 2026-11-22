package com.hrutishaa.iostack.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class AttributesTest {

    @Test
    void roundTripsSpacesAndEmpty() {
        Map<String, String> attributes = Map.of("label", "studio B", "engine", "stub-ocr");
        assertThat(Attributes.decode(Attributes.encode(attributes))).containsExactlyInAnyOrderEntriesOf(attributes);
        assertThat(Attributes.decode("")).isEmpty();
        assertThat(Attributes.encode(Map.of())).isEmpty();
    }
}
