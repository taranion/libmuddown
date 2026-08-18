package org.prelle.muddown;

import com.google.gson.annotations.SerializedName;

/**
 * 
 */
public enum MessageType {

	/** Room description */
	@SerializedName("room")   ROOM,
	/** Combat round update */
	@SerializedName("combat") COMBAT,
	/** NPC dialogue */
	@SerializedName("dialogue") DIALOGUE,
	/** Server notifications. The block's scope attribute (see §3.6) determines the audience: player (default, single recipient) or world (broadcast-eligible). */
	@SerializedName("system") SYSTEM,
	/** Freeform story text */
	@SerializedName("narrative") NARRATIVE,
	
	/** Player command */
	@SerializedName("command") COMMAND,
	/** Dialogue/prompt response */
	@SerializedName("input") INPUT,

	@SerializedName("ping") PING,
	@SerializedName("pong") PONG,
	
}
