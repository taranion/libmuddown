package org.prelle.muddown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
        
        // Test 2
        json = "{\"v\":1,\"id\":\"897a47fa-a310-4664-b522-1b3c39becf13\",\"type\":\"room\",\"timestamp\":\"2026-08-18T09:30:37.390Z\",\"muddown\":\":::room{id=\\\"town-square\\\" region=\\\"northkeep\\\" lighting=\\\"bright\\\"}\\n# Town Square\\n\\nA bustling cobblestone square at the heart of Northkeep. A weathered stone fountain\\nstands in the center, its water still clear. Merchants call out from colorful stalls,\\nand the smell of fresh bread drifts from the **bakery** to the east.\\n\\n## Exits\\n- [North](go:north) — The Iron Gate\\n- [East](go:east) — Bakery Lane\\n- [South](go:south) — Docks District\\n- [West](go:west) — Temple Road\\n\\n## Present\\n- A [town crier](npc:crier) stands near the fountain, ringing a bell.\\n\\n## Items\\n- [Notice Board](item:notice-board)\\n:::\",\"meta\":{\"room_id\":\"town-square\",\"region\":\"northkeep\"}}";  
        envelope = gson.fromJson(json, MessageEnvelope.class);
        assertEquals(1, envelope.getVersion(), "Version should be 1");
        assertEquals(UUID.fromString("897a47fa-a310-4664-b522-1b3c39becf13"), envelope.getId());
        assertEquals(MessageType.ROOM, envelope.getType());

    }
    
}
