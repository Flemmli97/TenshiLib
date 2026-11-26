package io.github.flemmli97.tenshilib.client.data;

import com.google.gson.JsonElement;
import io.github.flemmli97.tenshilib.TenshiLib;
import io.github.flemmli97.tenshilib.client.model.BedrockGeometryParser;
import io.github.flemmli97.tenshilib.client.model.DeformationChange;
import io.github.flemmli97.tenshilib.client.model.ModelPartsContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Stores Bedrock-Geo-Models.
 * The files are read under assets/<modid>/tenshilib/models
 */
public class GeoModelManager extends SimpleJsonResourceReloadListener {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(TenshiLib.MODID, "models");
    public static final String DIRECTORY = String.format("%s/%s", ID.getNamespace(), ID.getPath());

    private static final GeoModelManager INSTANCE = new GeoModelManager();

    private final Map<ResourceLocation, ModelCache> models = new HashMap<>();
    private boolean reloaded;

    private GeoModelManager() {
        super(BedrockGeometryParser.GSON, DIRECTORY);
    }

    public static GeoModelManager getInstance() {
        return INSTANCE;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager manager, ProfilerFiller profiler) {
        Set<ResourceLocation> present = new HashSet<>();
        map.forEach((res, json) -> {
            BedrockGeometryParser.BedrockGeometry read = null;
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(res.getNamespace(), res.getPath().replace(".geo", ""));
            try {
                read = BedrockGeometryParser.GSON.fromJson(json, BedrockGeometryParser.BedrockGeometry.class);
                present.add(id);
            } catch (Exception e) {
                TenshiLib.LOGGER.error("Unable to parse geo model file {}", res, e);
            }
            if (read != null) {
                this.getUnbaked(id).update(read);
            }
        });
        this.reloaded = true;
        List<ResourceLocation> missing = new ArrayList<>();
        this.models.keySet().forEach(id -> {
            if (!present.contains(id)) {
                missing.add(id);
            }
        });
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Following models could not be found! " + missing);
        }
    }

    private ModelCache getUnbaked(ResourceLocation id) {
        return this.models.computeIfAbsent(id, r -> {
            if (this.reloaded)
                TenshiLib.LOGGER.error("Model {} is not present! Returned result will be empty!", r, new FileNotFoundException(formatId(r)));
            return new ModelCache();
        });
    }

    public ReloadableCache<ModelPartsContainer> getModel(ResourceLocation id) {
        return this.getModel(id, null);
    }

    public ReloadableCache<ModelPartsContainer> getModel(ResourceLocation id, Consumer<ModelPartsContainer> onChange) {
        return this.getModel(id, DeformationChange.NONE, onChange);
    }

    public ReloadableCache<ModelPartsContainer> getModel(ResourceLocation id, DeformationChange deformation, Consumer<ModelPartsContainer> onChange) {
        return this.getUnbaked(id).bake(deformation, onChange);
    }

    private static String formatId(ResourceLocation id) {
        return String.format("%s:%s/%s.geo.json", id.getNamespace(), DIRECTORY, id.getPath());
    }
}
