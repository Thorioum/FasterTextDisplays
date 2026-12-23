package net.thorioum.fastertextdisplays;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FasterTextDisplays implements ClientModInitializer {
	public static FasterTextDisplays INSTANCE;



	@Override
	public void onInitializeClient() {
		if (INSTANCE == null) {
			//this block of code is ran before mc gets a chance to initialize
			INSTANCE = this;
			return;
		}
	}

}
