package fr.shiftoffhand;

import net.fabricmc.api.ClientModInitializer;

public class ShiftOffhandClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ShiftOffhandConfig.load();
    }
}
