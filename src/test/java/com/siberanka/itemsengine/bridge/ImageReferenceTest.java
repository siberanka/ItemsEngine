package com.siberanka.itemsengine.bridge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ImageReferenceTest {
    @ParameterizedTest
    @CsvSource({
        "demo:icon,demo:icon,0,0",
        "demo:sheet:2,demo:sheet,2,0",
        "demo:sheet:2:3,demo:sheet,2,3"
    })
    void parsesBoundedImageAndSpriteReferences(
            String input, String expectedId, int expectedRow, int expectedColumn) {
        ImageReference reference = ImageReference.parse(input);
        assertEquals(expectedId, reference.imageId());
        assertEquals(expectedRow, reference.row());
        assertEquals(expectedColumn, reference.column());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "", "missing_namespace", ":icon", "demo:", "demo:sheet:-1:0",
        "demo:sheet:0:-1", "demo:sheet:4097:0", "demo:sheet:0:4097",
        "demo:sheet:not-a-row:0", "demo:sheet:0:not-a-column", "a:b:0:0:extra"
    })
    void rejectsMalformedOrUnboundedReferences(String input) {
        assertNull(ImageReference.parse(input));
    }
}
