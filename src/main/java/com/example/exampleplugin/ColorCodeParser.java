package com.example.exampleplugin;

import java.util.HashMap;
import java.util.Map;

public class ColorCodeParser {
    private static final Map<Character, String> COLOR_MAP = new HashMap<>();
    private static final char COLOR_CHAR = '&';

    static {
        COLOR_MAP.put('0', "#000000");
        COLOR_MAP.put('1', "#0000AA");
        COLOR_MAP.put('2', "#00AA00");
        COLOR_MAP.put('3', "#00AAAA");
        COLOR_MAP.put('4', "#AA0000");
        COLOR_MAP.put('5', "#AA00AA");
        COLOR_MAP.put('6', "#FFAA00");
        COLOR_MAP.put('7', "#AAAAAA");
        COLOR_MAP.put('8', "#555555");
        COLOR_MAP.put('9', "#5555FF");
        COLOR_MAP.put('a', "#55FF55");
        COLOR_MAP.put('b', "#55FFFF");
        COLOR_MAP.put('c', "#FF5555");
        COLOR_MAP.put('d', "#FF55FF");
        COLOR_MAP.put('e', "#FFFF55");
        COLOR_MAP.put('f', "#FFFFFF");

        COLOR_MAP.put('l', "bold");
        COLOR_MAP.put('m', "strikethrough");
        COLOR_MAP.put('n', "underline");
        COLOR_MAP.put('o', "italic");
        COLOR_MAP.put('r', "reset");
    }

    public static String parseColorCodes(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        StringBuilder result = new StringBuilder();
        char[] chars = text.toCharArray();

        for (int i = 0; i < chars.length; i++) {
            if (chars[i] == COLOR_CHAR && i + 1 < chars.length) {
                char code = Character.toLowerCase(chars[i + 1]);
                if (COLOR_MAP.containsKey(code)) {
                    result.append("§").append(code);
                    i++;
                    continue;
                }
            }
            result.append(chars[i]);
        }

        return result.toString();
    }

    public static String[] parseLines(String text) {
        return text.split("\\\\n|\\|");
    }

    public static String getColorHex(char code) {
        return COLOR_MAP.getOrDefault(Character.toLowerCase(code), "#FFFFFF");
    }
}
