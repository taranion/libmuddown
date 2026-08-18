package org.prelle.muddown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

/**
 * Unit test for parsing MessageEnvelope JSON payloads.
 */
public class MessageEnvelopeTest {

    private Gson gson;

    //-------------------------------------------------------------------
    @BeforeEach
    void setUp() {
        class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {
            @Override
            public void write(final JsonWriter out, final LocalDateTime value) throws IOException {
                if (value == null) {
                    out.nullValue();
                } else {
                    out.value(value.toString());
                }
            }

            @Override
            public LocalDateTime read(final JsonReader in) throws IOException {
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    return null;
                }
                String text = in.nextString();
                try {
                    return Instant.parse(text).atZone(ZoneOffset.UTC).toLocalDateTime();
                } catch (DateTimeParseException e) {
                    return LocalDateTime.parse(text);
                }
            }
        }

        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    //-------------------------------------------------------------------
    @Test
    void testParseSystemMessageEnvelope() {
        String json = "{\"v\":1,\"id\":\"e26eddee-a5fa-497b-bbdc-b75729fca0e1\",\"type\":\"system\",\"timestamp\":\"2026-08-18T08:46:08.951Z\",\"muddown\":\":::system{type=\\\"welcome\\\"}\\n**Welcome to Northkeep**, Adventurer-9737!\\n\\nType commands or click links to explore. Try: `look`, `go north`, `help`\\n:::\"}";

        MessageEnvelope envelope = gson.fromJson(json, MessageEnvelope.class);

        assertNotNull(envelope, "Envelope should not be null");
        assertEquals(1, envelope.getVersion(), "Version should be 1");
        assertEquals(UUID.fromString("e26eddee-a5fa-497b-bbdc-b75729fca0e1"), envelope.getId());
        assertEquals(MessageType.SYSTEM, envelope.getType());
        assertEquals(LocalDateTime.of(2026, 8, 18, 8, 46, 8, 951_000_000), envelope.getTimestamp());
        assertEquals(
                ":::system{type=\"welcome\"}\n**Welcome to Northkeep**, Adventurer-9737!\n\nType commands or click links to explore. Try: `look`, `go north`, `help`\n:::",
                envelope.getMuddown()
        );
        
        // Test 3 - Nested complex meta object
        json = "{\"v\":1,\"id\":\"bfa29203-3e2d-4279-95c3-3f26812e1582\",\"type\":\"system\",\"timestamp\":\"2026-08-18T18:50:04.720Z\",\"muddown\":\"\",\"meta\":{\"inventoryState\":{\"items\":[],\"equipped\":{\"weapon\":null,\"armor\":null,\"accessory\":null}}}}";
        envelope = gson.fromJson(json, MessageEnvelope.class);
        assertNotNull(envelope);
        assertEquals(UUID.fromString("bfa29203-3e2d-4279-95c3-3f26812e1582"), envelope.getId());
        assertEquals(MessageType.SYSTEM, envelope.getType());
        assertNotNull(envelope.getMeta());
        assertTrue(envelope.getMeta().containsKey("inventoryState"));
    }
    
}
