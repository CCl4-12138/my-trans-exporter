package io.github.ccl4_12138.mytransexporter.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import java.lang.reflect.Method;
import java.util.List;

/** Optional integration: third-party symbols are intentionally not linked at class loading time. */
final class CompassAccess {
    private CompassAccess() { }

    static List<ResourceLocation> ids(boolean biome, boolean neoForge) throws ReflectiveOperationException {
        String owner = biome ? "com.chaosthedude.naturescompass.NaturesCompass"
                : "com.chaosthedude.explorerscompass.ExplorersCompass";
        String field = biome ? "allowedBiomes" : neoForge ? "allowedStructureKeys" : "allowedStructureIDs";
        Object value = Class.forName(owner).getField(field).get(null);
        if (!(value instanceof List<?> list)) throw new IllegalStateException("罗盘条目尚未同步，请先打开对应罗盘界面。");
        return list.stream().map(ResourceLocation.class::cast).distinct().toList();
    }

    static Method nameMethod(boolean biome, boolean neoForge) throws ReflectiveOperationException {
        String owner = biome ? "com.chaosthedude.naturescompass." + (neoForge ? "util" : "utils") + ".BiomeUtils"
                : "com.chaosthedude.explorerscompass.util.StructureUtils";
        Class<?> type = Class.forName(owner);
        return biome ? type.getMethod("getBiomeNameForDisplay", Level.class, ResourceLocation.class)
                : type.getMethod(neoForge ? "getPrettyStructureName" : "getStructureName", ResourceLocation.class);
    }
}
