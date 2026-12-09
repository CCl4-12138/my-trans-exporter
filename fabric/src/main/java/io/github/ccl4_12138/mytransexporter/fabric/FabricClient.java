package io.github.ccl4_12138.mytransexporter.fabric;

import io.github.ccl4_12138.mytransexporter.client.ClientExporter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
                ClientExporter.register(dispatcher, (source, text) -> source.sendFeedback(text), false));
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientExporter.tick());
    }
}
