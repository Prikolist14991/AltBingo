package com.zou.altbingo;

import net.fabricmc.api.ModInitializer;
import com.zou.altbingo.network.BingoPayloads;
import com.zou.altbingo.events.BingoEventHandlers;
import com.zou.altbingo.rewards.BaseConfigGenerator;
import com.zou.altbingo.bingo.theme.ThemeRegistry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AltBingo implements ModInitializer {
	public static final String MOD_ID = "altbingo";
	public static final String MODID = MOD_ID;

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ThemeRegistry.init();
		BaseConfigGenerator.ensureBaseConfig();
		BingoPayloads.registerServerReceivers();
		BingoEventHandlers.register();
		LOGGER.info("AltBingo initialized");
	}
}
