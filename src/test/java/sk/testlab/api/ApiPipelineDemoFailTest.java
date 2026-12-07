package sk.testlab.api;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Intentional red run for the pipeline example (week 10).
 * Included only by Maven profile {@code suite-demo-fail}.
 * Do not use this class as a real acceptance check.
 */
@Tag("pipeline-demo-fail")
class ApiPipelineDemoFailTest {

    @Test
    void deliberatelyWrongExpectation() {
        assertEquals(
                1,
                8563,
                "Demo failure: pipeline must stay red when a test fails."
        );
    }
}
