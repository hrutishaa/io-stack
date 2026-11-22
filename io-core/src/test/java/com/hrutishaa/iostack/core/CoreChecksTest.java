package com.hrutishaa.iostack.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class CoreChecksTest {

    @Test
    void blankSessionBecomesDefault() {
        assertThat(SessionIds.normalize("  ")).isEqualTo(SessionIds.DEFAULT);
        assertThat(SessionIds.normalize(null)).isEqualTo("default");
    }

    @Test
    void sessionRejectsSpacesAndLongIds() {
        assertThatThrownBy(() -> SessionIds.normalize("studio b"))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> SessionIds.normalize("a".repeat(65)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void requiredTextTrimsAndRejectsBlank() {
        assertThat(TextChecks.required("text", "  hello  ")).isEqualTo("hello");
        assertThatThrownBy(() -> TextChecks.required("text", "   "))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("text is required");
    }

    @Test
    void requiredTextRejectsOverflow() {
        assertThatThrownBy(() -> TextChecks.required("text", "x".repeat(TextChecks.MAX_TEXT + 1)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void tagsNormalizeDeduplicateAndRejectBadTokens() {
        assertThat(Tags.normalize(List.of(" Follow-Up ", "follow-up", "Q3"))).containsExactly("follow-up", "q3");
        assertThatThrownBy(() -> Tags.normalize(List.of("has space")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void confidenceDefaultsAndRejectsOutOfRange() {
        assertThat(Confidence.check(null, 0.5)).isEqualTo(0.5);
        assertThatThrownBy(() -> Confidence.check(1.2, 1.0)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> Confidence.check(Double.NaN, 1.0)).isInstanceOf(BadRequestException.class);
    }
}
