package io.github.ccl4_12138.mytransexporter.neoforge;

import io.github.ccl4_12138.mytransexporter.client.ClientExporter;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@Mod(value = "my_trans_exporter", dist = Dist.CLIENT)
public final class NeoForgeClient {
    public NeoForgeClient() {
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.addListener(this::tick);
    }
    private void registerCommands(RegisterClientCommandsEvent event) {
        ClientExporter.register(event.getDispatcher(), (source, text) -> source.sendSuccess(() -> text, false), true);
    }
    private void tick(ClientTickEvent.Post event) { ClientExporter.tick(); }
}
