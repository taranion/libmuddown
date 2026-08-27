package org.prelle.muddown;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.prelle.mudevents.PipeEvent;

import com.google.gson.annotations.SerializedName;

import lombok.Data;

/**
 * 
 */
@Data
public class MessageEnvelope implements PipeEvent {
	
	@SerializedName("v")
	private int version;
	private UUID id;
	private MessageType type;
	private LocalDateTime timestamp;
	/** MUDDown text (Only server to client) */
	private String muddown;
	/** Metadata (Only server to client) */
	private Map<String, Object> meta;
	
	/** Typed command (Only client to server) */
	private String command;
	/** Command arguments (Only client to server) */
	private String[] args;
	

	//-------------------------------------------------------------------
	/**
	 */
	public MessageEnvelope() {
		// TODO Auto-generated constructor stub
	}

}
