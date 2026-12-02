package com.olive.bedwarsmod;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// How the fuck do you code using java.
// To be fair i dont even know how to write good python code.

public class BedwarsMod implements ModInitializer {
	public static final String MOD_ID = "bedwarsmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Bedwars Enhancements initialized.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
