package org.biblioteca.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DateUtilsTest {

    @Test
    void parsearDataIngles() {
        assertEquals(LocalDate.of(1900, 1, 1), DateUtils.parsearDataIngles("January 1, 1900"));
        assertEquals(LocalDate.of(1900, 1, 1), DateUtils.parsearDataIngles("1900"));
        assertNull(DateUtils.parsearDataIngles(null));
        assertNull(DateUtils.parsearDataIngles("invalido"));
    }

    @Test
    void parsearDataBR() {
        assertEquals(LocalDate.of(1900, 1, 1), DateUtils.parsearDataBR("01/01/1900"));
        assertNull(DateUtils.parsearDataBR(null));
        assertNull(DateUtils.parsearDataBR(""));
        assertNull(DateUtils.parsearDataBR("31/31/3131"));
    }
}
