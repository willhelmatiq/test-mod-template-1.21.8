package com.example;

import com.example.proto.Message;
import com.example.repository.MessageRepository;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;


public class TestMod implements ModInitializer {
	public static final String MOD_ID = "test-mod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final ResourceLocation MESSAGE_PACKET_ID =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "message");
	private static MessageRepository repo;

	@Override
	public void onInitialize() {
		LOGGER.info("Init {}", MOD_ID);
		MessagePayload.registerType();
		try {
			repo = new MessageRepository();
			LOGGER.info("Database connection established successfully");
		} catch (Exception e) {
			LOGGER.error("Failed to initialize MessageRepository", e);
		}

		ServerPlayNetworking.registerGlobalReceiver(MessagePayload.TYPE, (payload, context) -> {
			Message msg;
			try {
				msg = payload.toProto();
			} catch (Exception e) {
				LOGGER.error("Failed to parse protobuf message", e);
				return;
			}

			String text = msg.getText();
			if (text == null || text.isBlank() || text.length() > 256) {
				LOGGER.warn("Invalid message text from {}", context.player().getName().getString());
				return;
			}

			UUID uuid = context.player().getUUID();

			context.server().execute(() -> {
				try {
					repo.save(uuid, text);
					LOGGER.info("Stored message from {}: {}", uuid, text);
				} catch (Exception e) {
					LOGGER.error("Database insert failed", e);
				}
			});
		});

		LOGGER.info("Message channel registered: {}", MESSAGE_PACKET_ID);
	}
}