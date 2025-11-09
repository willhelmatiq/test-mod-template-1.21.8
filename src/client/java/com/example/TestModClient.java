package com.example;

import com.example.proto.Message;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class TestModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			MessageCommand.register(dispatcher);
		});
		ClientTickEvents.END_CLIENT_TICK.register(client -> MessageCommand.tick(client));
	}

	public static void sendMessageToServer(String text) {
		try {
			Message msg = Message.newBuilder().setText(text).build();
			byte[] bytes = msg.toByteArray();
			ClientPlayNetworking.send(new MessagePayload(bytes));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}