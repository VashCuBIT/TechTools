package com.techtools.app.ui.tools;

import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class MorseMessageTest {
    @Test public void separatesSymbolsLettersAndWordsExactlyOnce() {
        MorseMessage message = MorseMessage.encode(" A  T\nE  ");
        assertEquals(".- / - / .", message.preview);
        assertEquals(Arrays.asList(1, 1, 3, 7, 3, 7, 1), message.durations);
        assertEquals(Arrays.asList(1, 3, 3), MorseMessage.encode("ET").durations);
    }

    @Test public void encodesPortugueseLettersDigitsAndPunctuation() {
        assertEquals(".- -.-. .- --- / ..--- ..--..", MorseMessage.encode("ação 2?").preview);
        assertEquals("... --- ...", MorseMessage.encode("sos").preview);
        assertEquals("----- ----. .-.-.- --..-- ---... -..-. -....-", MorseMessage.encode("09.,:/-").preview);
    }

    @Test public void neverSendsAPartialOrEmptyMessage() {
        assertTrue(MorseMessage.encode(" \n ").durations.isEmpty());
        assertThrows(IllegalArgumentException.class, () -> MorseMessage.encode("A🙂B"));
    }
}
