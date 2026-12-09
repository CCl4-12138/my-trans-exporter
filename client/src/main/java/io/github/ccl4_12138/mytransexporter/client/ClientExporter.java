package io.github.ccl4_12138.mytransexporter.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.ccl4_12138.mytransexporter.*;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;

public final class ClientExporter {
    private static final Logger LOGGER = LoggerFactory.getLogger("my_trans_exporter");
    private static final AtomicBoolean BUSY = new AtomicBoolean();
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "my-trans-exporter-writer");
        thread.setDaemon(true);
        return thread;
    });
    private static Object observedLevel;
    private static final Set<Boolean> OPENED = new HashSet<>();
    private ClientExporter() { }

    /** Compass packets populate static lists. Require a fresh screen per level to avoid stale server data. */
    public static void tick() {
        Minecraft client = Minecraft.getInstance();
        if (observedLevel != client.level) {
            observedLevel = client.level;
            OPENED.clear();
        }
        if (client.screen != null && client.level != null) {
            String name = client.screen.getClass().getName();
            if (name.equals("com.chaosthedude.naturescompass.gui.NaturesCompassScreen")) OPENED.add(true);
            if (name.equals("com.chaosthedude.explorerscompass.gui.ExplorersCompassScreen")) OPENED.add(false);
        }
    }

    public static <S> void register(CommandDispatcher<S> dispatcher, BiConsumer<S, Component> feedback, boolean neoForge) {
        registerCommand(dispatcher, feedback, neoForge, true, "exportBiomeTrans");
        registerCommand(dispatcher, feedback, neoForge, false, "exportStructureTrans");
    }

    private static <S> void registerCommand(CommandDispatcher<S> dispatcher, BiConsumer<S, Component> feedback,
                                             boolean neoForge, boolean biome, String name) {
        LiteralArgumentBuilder<S> root = LiteralArgumentBuilder.<S>literal(name)
                .executes(ctx -> export(biome, neoForge, ExportFormat.JSON, text -> feedback.accept(ctx.getSource(), text)));
        for (ExportFormat format : ExportFormat.values()) {
            root.then(LiteralArgumentBuilder.<S>literal(format.name().toLowerCase(java.util.Locale.ROOT))
                    .executes(ctx -> export(biome, neoForge, format, text -> feedback.accept(ctx.getSource(), text))));
        }
        dispatcher.register(root);
    }

    private static int export(boolean biome, boolean neoForge, ExportFormat format,
                              java.util.function.Consumer<Component> feedback) {
        Minecraft client = Minecraft.getInstance();
        tick();
        if (client.level == null) {
            feedback.accept(Component.literal("请先进入世界。"));
            return 0;
        }
        if (!BUSY.compareAndSet(false, true)) {
            feedback.accept(Component.literal("正在导出，请等待上一次导出完成。"));
            return 0;
        }
        try {
            // Resolve optional API first so a missing compass gets a useful diagnostic.
            Method nameMethod = CompassAccess.nameMethod(biome, neoForge);
            if (!OPENED.contains(biome)) throw new IllegalStateException("请先在当前世界/维度打开一次对应罗盘界面，等待列表加载后再导出。");
            var ids = CompassAccess.ids(biome, neoForge);
            if (ids.isEmpty()) throw new IllegalStateException("罗盘列表为空。请确认列表已加载，且没有被黑名单全部过滤。");
            var entries = new ArrayList<ExportEntry>();
            String kind = biome ? "biome" : "structure";
            for (ResourceLocation id : ids) {
                String key = Util.makeDescriptionId(kind, id);
                String rawName = I18n.get(key);
                String display = (String) (biome ? nameMethod.invoke(null, client.level, id) : nameMethod.invoke(null, id));
                entries.add(new ExportEntry(id.toString(), key, rawName, display, I18n.exists(key)));
            }
            ExportSnapshot snapshot = new ExportSnapshot(kind, client.options.languageCode,
                    client.level.dimension().location().toString(), biome ? "naturescompass" : "explorerscompass", entries);
            Path directory = client.gameDirectory.toPath().resolve("exported_trans");
            Object level = client.level;
            WRITER.execute(() -> {
                Component result;
                try {
                    Path path = ExportWriter.write(directory, snapshot, format);
                    LOGGER.info("Exported {} {} entries to {}", snapshot.entries().size(), snapshot.kind(), path);
                    long count = format == ExportFormat.LANG ? snapshot.entries().stream().filter(ExportEntry::hasTranslation).count()
                            : snapshot.entries().size();
                    result = Component.literal("已导出 " + count + " 条到: " + path);
                } catch (Exception error) {
                    LOGGER.error("Failed to write translation export", error);
                    result = Component.literal("导出失败，请查看日志: " + error.getMessage());
                } finally {
                    BUSY.set(false);
                }
                Component message = result;
                client.execute(() -> { if (client.level == level) feedback.accept(message); });
            });
            feedback.accept(Component.literal("正在导出 " + entries.size() + " 个罗盘条目…"));
            return 1;
        } catch (ClassNotFoundException error) {
            feedback.accept(Component.literal("请安装对应的 " + (biome ? "Nature's Compass" : "Explorer's Compass") + " 1.21.1 版本。"));
        } catch (IllegalStateException error) {
            feedback.accept(Component.literal(error.getMessage()));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
            LOGGER.error("Compass integration failed", error);
            feedback.accept(Component.literal("罗盘接口不兼容或名称读取失败，请查看日志并核对罗盘版本。"));
        }
        BUSY.set(false);
        return 0;
    }
}
