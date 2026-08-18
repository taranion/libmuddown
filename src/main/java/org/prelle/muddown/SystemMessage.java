package org.prelle.muddown;

import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Represents a System container block (:::system{...}) according to MUDdown specification §3.6.
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class SystemMessage extends MuddownMessage {

    public static final String BLOCK_TYPE = "system";

    /** Notification subtype (e.g. "welcome", "notification", "warning") */
    private String type;

    /** Audience scope (e.g. "player" [default] or "world") */
    private String scope = "player";

    public SystemMessage(Map<String, Object> attributes, String payload) {
        super(BLOCK_TYPE);
        setAttributes(attributes);
        setPayload(payload);
        if (attributes != null) {
            this.type = getStringAttribute("type");
            String sc = getStringAttribute("scope");
            if (sc != null && !sc.isBlank()) {
                this.scope = sc;
            }
        }
    }
}
