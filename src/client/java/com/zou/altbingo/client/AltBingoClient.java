package com.zou.altbingo.client;

import net.fabricmc.api.ClientModInitializer;

public class AltBingoClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BingoClientNetworking.register();
		BingoKeyBindings.register();
		BingoClientEvents.register();
		CreateWorldScreenHook.register();
	}
}