package com.techtools.app.ui.tools;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class MorseMessage {
    private static final String SYMBOLS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.,?:/-";
    private static final String[] CODES = {
            ".-", "-...", "-.-.", "-..", ".", "..-.", "--.", "....", "..", ".---", "-.-",
            ".-..", "--", "-.", "---", ".--.", "--.-", ".-.", "...", "-", "..-", "...-",
            ".--", "-..-", "-.--", "--..", "-----", ".----", "..---", "...--", "....-",
            ".....", "-....", "--...", "---..", "----.", ".-.-.-", "--..--", "..--..",
            "---...", "-..-.", "-....-"
    };

    final String preview;
    // Alternating on/off durations in dot units, starting and ending with a light pulse.
    final List<Integer> durations;

    private MorseMessage(String preview, List<Integer> durations) {
        this.preview = preview;
        this.durations = Collections.unmodifiableList(durations);
    }

    static MorseMessage encode(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        StringBuilder preview = new StringBuilder();
        List<Integer> durations = new ArrayList<>();
        boolean wordBreak = false;
        for (int i = 0; i < normalized.length();) {
            int c = normalized.codePointAt(i);
            i += Character.charCount(c);
            if (Character.getType(c) == Character.NON_SPACING_MARK) continue;
            if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                wordBreak = true;
                continue;
            }
            int index = SYMBOLS.indexOf(Character.toUpperCase(c));
            if (index < 0) throw new IllegalArgumentException(new String(Character.toChars(c)));
            if (!durations.isEmpty()) {
                durations.add(wordBreak ? 7 : 3);
                preview.append(wordBreak ? " / " : " ");
            }
            wordBreak = false;
            String code = CODES[index];
            preview.append(code);
            for (int j = 0; j < code.length(); j++) {
                if (j > 0) durations.add(1);
                durations.add(code.charAt(j) == '.' ? 1 : 3);
            }
        }
        return new MorseMessage(preview.toString(), durations);
    }
}
