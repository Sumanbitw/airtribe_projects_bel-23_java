package airtribe.projects.task_manager.parser;

import java.util.HashMap;
import java.util.Map;

// Minimal stand-in for the instructor-provided SimpleJson helper (which was not available).
// It can write quoted strings and read ONE flat JSON object such as {"title":"Pay rent","dueDate":null}.
// Values come back as String, Double, Boolean or null. Nested objects/arrays are rejected.
public class SimpleJson {

    private final String text;
    private int pos = 0;

    private SimpleJson(String text) {
        this.text = text;
    }

    // Wraps a value in quotes and escapes characters that would break the JSON. null becomes null.
    public static String quote(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '"') {
                sb.append("\\\"");
            } else if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else if (c == '\t') {
                sb.append("\\t");
            } else if (c < 0x20) {
                sb.append(String.format("\\u%04x", (int) c));
            } else {
                sb.append(c);
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    // Throws IllegalArgumentException if the text is not a flat JSON object.
    public static Map<String, Object> parseObject(String json) {
        if (json == null) {
            throw new IllegalArgumentException("JSON is null");
        }
        SimpleJson reader = new SimpleJson(json);
        Map<String, Object> result = reader.readObject();
        reader.skipSpaces();
        if (reader.pos != json.length()) {
            throw new IllegalArgumentException("Unexpected text after the JSON object");
        }
        return result;
    }

    private Map<String, Object> readObject() {
        Map<String, Object> result = new HashMap<>();
        skipSpaces();
        expect('{');
        skipSpaces();
        if (peek() == '}') {
            pos++;
            return result;
        }
        while (true) {
            skipSpaces();
            String key = readString();
            skipSpaces();
            expect(':');
            skipSpaces();
            result.put(key, readValue());
            skipSpaces();
            if (peek() == ',') {
                pos++;
            } else {
                expect('}');
                return result;
            }
        }
    }

    private Object readValue() {
        char c = peek();
        if (c == '"') {
            return readString();
        }
        if (text.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        if (text.startsWith("true", pos)) {
            pos += 4;
            return Boolean.TRUE;
        }
        if (text.startsWith("false", pos)) {
            pos += 5;
            return Boolean.FALSE;
        }
        if (c == '-' || (c >= '0' && c <= '9')) {
            int start = pos;
            while (pos < text.length() && "+-.eE0123456789".indexOf(text.charAt(pos)) >= 0) {
                pos++;
            }
            try {
                return Double.valueOf(text.substring(start, pos));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Bad number in JSON");
            }
        }
        throw new IllegalArgumentException("Unsupported JSON value at position " + pos);
    }

    private String readString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (pos < text.length()) {
            char c = text.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                if (pos >= text.length()) {
                    break;
                }
                char e = text.charAt(pos++);
                if (e == 'n') {
                    sb.append('\n');
                } else if (e == 't') {
                    sb.append('\t');
                } else if (e == 'r') {
                    sb.append('\r');
                } else if (e == 'u' && pos + 4 <= text.length()) {
                    try {
                        sb.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException("Bad unicode escape in JSON");
                    }
                    pos += 4;
                } else {
                    sb.append(e); // covers \" \\ and \/
                }
            } else {
                sb.append(c);
            }
        }
        throw new IllegalArgumentException("Unterminated string in JSON");
    }

    private void skipSpaces() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    private char peek() {
        if (pos >= text.length()) {
            throw new IllegalArgumentException("Unexpected end of JSON");
        }
        return text.charAt(pos);
    }

    private void expect(char expected) {
        if (peek() != expected) {
            throw new IllegalArgumentException("Expected '" + expected + "' at position " + pos);
        }
        pos++;
    }
}
