package com.burgertown.mailbox.client;

import com.burgertown.mailbox.MailboxMod;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Optional;

final class MailboxResources {
	private static final Logger LOGGER = LoggerFactory.getLogger(MailboxResources.class);

	private MailboxResources() {
	}

	// Returns null (and logs once per file) when the resource is missing or malformed, so the render thread never throws.
	static JsonObject readJsonOrNull(String path) {
		try {
			Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(MailboxMod.id(path));
			if (resource.isEmpty()) {
				LOGGER.error("Missing mailbox resource: {}", path);
				return null;
			}
			return JsonParser.parseString(resource.get().readAllAsString()).getAsJsonObject();
		} catch (IOException | RuntimeException e) {
			LOGGER.error("Could not read mailbox resource: {}", path, e);
			return null;
		}
	}
}
