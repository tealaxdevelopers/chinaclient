 
















package net.minecraft.client.renderer.feature;

import a.F0;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;

public class FeatureRenderDispatcher$PreparedFrame
implements AutoCloseable {
    public FeatureFrameContext context;
    private SubmitNodeStorage submitNodeStorage;
    private final List<SubmitNode> allSubmits;
    private final Map<FeatureRenderPhase<?>, List<FeatureRenderDispatcher.PreparedGroup<?>>> groupsByPhase;
    private final Map<FeatureRendererType<?>, List<FeatureRenderDispatcher.PreparedGroup<?>>> groupsByFeature;
    final  FeatureRenderDispatcher this$0;

    public FeatureRenderDispatcher$PreparedFrame(FeatureRenderDispatcher featureRenderDispatcher) {
        FeatureRenderDispatcher featureRenderDispatcher2 = featureRenderDispatcher;
        Objects.requireNonNull(featureRenderDispatcher2);
        this.this$0 = featureRenderDispatcher2;
        this.allSubmits = new ArrayList<SubmitNode>();
        this.groupsByPhase = new IdentityHashMap();
        this.groupsByFeature = new IdentityHashMap();
    }

    private FeatureRenderDispatcher$PreparedFrame begin(FeatureFrameContext featureFrameContext, SubmitNodeStorage submitNodeStorage) {
        if (this.context != null) {
            throw new IllegalStateException("PreparedFrame already in use");
        }
        this.context = featureFrameContext;
        this.submitNodeStorage = submitNodeStorage;
        return this;
    }

    @Override
    public void close() {
        FeatureFrameContext featureFrameContext = Objects.requireNonNull(this.context, "Frame not in use");
        this.context = null;
        this.submitNodeStorage = null;
        for (FeatureRenderer featureRenderer : this.this$0.featureRenderers.values()) {
            featureRenderer.finishExecute(featureFrameContext);
        }
        this.this$0.stagedVertexBuffer.endDraw();
        this.allSubmits.clear();
        FeatureRenderDispatcher$PreparedFrame.clearGroups(this.groupsByPhase.values());
        FeatureRenderDispatcher$PreparedFrame.clearGroups(this.groupsByFeature.values());
    }

    public void executeTranslucentAfterTerrain() {
        FeatureFrameContext featureFrameContext = Objects.requireNonNull(this.context);
        SubmitNodeStorage submitNodeStorage = Objects.requireNonNull(this.submitNodeStorage);
        for (SubmitNodeCollection submitNodeCollection : submitNodeStorage.getSubmitsPerOrder().values()) {
            Object local8_8 = null;
            FeatureFrameContext featureFrameContext2 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase = submitNodeCollection.afterTerrain;
            FeatureRenderDispatcher$PreparedFrame preparedFrame = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame, simpleFeatureRenderPhase, featureFrameContext2};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
        }
    }

    private static void clearGroups(Collection<List<FeatureRenderDispatcher.PreparedGroup<?>>> collection) {
        collection.removeIf(list -> {
            if (list.isEmpty()) {
                return true;
            }
            list.clear();
            return false;
        });
    }

    public void executeOutline() {
        FeatureFrameContext featureFrameContext = Objects.requireNonNull(this.context);
        SubmitNodeStorage submitNodeStorage = Objects.requireNonNull(this.submitNodeStorage);
        for (SubmitNodeCollection submitNodeCollection : submitNodeStorage.getSubmitsPerOrder().values()) {
            Object local8_8 = null;
            FeatureFrameContext featureFrameContext2 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase = submitNodeCollection.outline;
            FeatureRenderDispatcher$PreparedFrame preparedFrame = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame, simpleFeatureRenderPhase, featureFrameContext2};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
        }
    }

    public void executeTranslucent() {
        FeatureFrameContext featureFrameContext = Objects.requireNonNull(this.context);
        SubmitNodeStorage submitNodeStorage = Objects.requireNonNull(this.submitNodeStorage);
        for (SubmitNodeCollection submitNodeCollection : submitNodeStorage.getSubmitsPerOrder().values()) {
            Object local68_8 = null;
            FeatureFrameContext featureFrameContext2 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase = submitNodeCollection.shadows;
            FeatureRenderDispatcher$PreparedFrame preparedFrame = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame, simpleFeatureRenderPhase, featureFrameContext2};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
            Object local62_34 = null;
            FeatureFrameContext featureFrameContext3 = featureFrameContext;
            TranslucentFeatureRenderPhase translucentFeatureRenderPhase = submitNodeCollection.translucentModels;
            FeatureRenderDispatcher$PreparedFrame preparedFrame2 = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame2, translucentFeatureRenderPhase, featureFrameContext3};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
            Object local56_29 = null;
            FeatureFrameContext featureFrameContext4 = featureFrameContext;
            TranslucentFeatureRenderPhase translucentFeatureRenderPhase2 = submitNodeCollection.seeThroughNameTags;
            FeatureRenderDispatcher$PreparedFrame preparedFrame3 = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame3, translucentFeatureRenderPhase2, featureFrameContext4};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
            Object local50_24 = null;
            FeatureFrameContext featureFrameContext5 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase2 = submitNodeCollection.nameTags;
            FeatureRenderDispatcher$PreparedFrame preparedFrame4 = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame4, simpleFeatureRenderPhase2, featureFrameContext5};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
            Object local44_19 = null;
            FeatureFrameContext featureFrameContext6 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase3 = submitNodeCollection.texts;
            FeatureRenderDispatcher$PreparedFrame preparedFrame5 = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame5, simpleFeatureRenderPhase3, featureFrameContext6};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
            Object local38_14 = null;
            FeatureFrameContext featureFrameContext7 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase4 = submitNodeCollection.translucentCustomGeometry;
            FeatureRenderDispatcher$PreparedFrame preparedFrame6 = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame6, simpleFeatureRenderPhase4, featureFrameContext7};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
        }
        for (SubmitNodeCollection submitNodeCollection : submitNodeStorage.getSubmitsPerOrder().values()) {
            Object local32_49 = null;
            FeatureFrameContext featureFrameContext8 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase = submitNodeCollection.shapeOutlines;
            FeatureRenderDispatcher$PreparedFrame preparedFrame = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame, simpleFeatureRenderPhase, featureFrameContext8};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
            Object local26_44 = null;
            FeatureFrameContext featureFrameContext9 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase5 = submitNodeCollection.gizmos;
            FeatureRenderDispatcher$PreparedFrame preparedFrame7 = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame7, simpleFeatureRenderPhase5, featureFrameContext9};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
        }
        for (SubmitNodeCollection submitNodeCollection : submitNodeStorage.getSubmitsPerOrder().values()) {
            Object local20_66 = null;
            FeatureFrameContext featureFrameContext10 = featureFrameContext;
            TranslucentFeatureRenderPhase translucentFeatureRenderPhase = submitNodeCollection.translucentBlocksAndItems;
            FeatureRenderDispatcher$PreparedFrame preparedFrame = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame, translucentFeatureRenderPhase, featureFrameContext10};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
            Object local14_61 = null;
            FeatureFrameContext featureFrameContext11 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase = submitNodeCollection.breakingOverlay;
            FeatureRenderDispatcher$PreparedFrame preparedFrame8 = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame8, simpleFeatureRenderPhase, featureFrameContext11};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
            Object local8_56 = null;
            FeatureFrameContext featureFrameContext12 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase6 = submitNodeCollection.waterMask;
            FeatureRenderDispatcher$PreparedFrame preparedFrame9 = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame9, simpleFeatureRenderPhase6, featureFrameContext12};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
        }
    }

    public boolean hasAnyOutline() {
        SubmitNodeStorage submitNodeStorage = Objects.requireNonNull(this.submitNodeStorage);
        for (SubmitNodeCollection submitNodeCollection : submitNodeStorage.getSubmitsPerOrder().values()) {
            if (this.groupsByPhase.getOrDefault(submitNodeCollection.outline, List.of()).isEmpty()) continue;
            return true;
        }
        return false;
    }

    public void executeSolid() {
        FeatureFrameContext featureFrameContext = Objects.requireNonNull(this.context);
        SubmitNodeStorage submitNodeStorage = Objects.requireNonNull(this.submitNodeStorage);
        for (SubmitNodeCollection submitNodeCollection : submitNodeStorage.getSubmitsPerOrder().values()) {
            Object local8_8 = null;
            FeatureFrameContext featureFrameContext2 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase = submitNodeCollection.solid;
            FeatureRenderDispatcher$PreparedFrame preparedFrame = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame, simpleFeatureRenderPhase, featureFrameContext2};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
        }
    }

    private void executePhase(FeatureRenderPhase<?> featureRenderPhase, FeatureFrameContext featureFrameContext) {
        ProfilerFiller profilerFiller = Profiler.get();
        for (FeatureRenderDispatcher.PreparedGroup preparedGroup : this.groupsByPhase.getOrDefault(featureRenderPhase, List.of())) {
            profilerFiller.push(preparedGroup.featureType.toString());
            preparedGroup.execute(featureFrameContext, this.this$0.featureRenderers, this.allSubmits);
            profilerFiller.pop();
        }
    }

    public boolean hasAnyAlwaysOnTop() {
        SubmitNodeStorage submitNodeStorage = Objects.requireNonNull(this.submitNodeStorage);
        for (SubmitNodeCollection submitNodeCollection : submitNodeStorage.getSubmitsPerOrder().values()) {
            if (this.groupsByPhase.getOrDefault(submitNodeCollection.alwaysOnTop, List.of()).isEmpty()) continue;
            return true;
        }
        return false;
    }

    public void executeAlwaysOnTop() {
        FeatureFrameContext featureFrameContext = Objects.requireNonNull(this.context);
        SubmitNodeStorage submitNodeStorage = Objects.requireNonNull(this.submitNodeStorage);
        for (SubmitNodeCollection submitNodeCollection : submitNodeStorage.getSubmitsPerOrder().values()) {
            Object local8_8 = null;
            FeatureFrameContext featureFrameContext2 = featureFrameContext;
            SimpleFeatureRenderPhase simpleFeatureRenderPhase = submitNodeCollection.alwaysOnTop;
            FeatureRenderDispatcher$PreparedFrame preparedFrame = this;
            F0.r();
            try {
                Object[] objectArray = new Object[]{preparedFrame, simpleFeatureRenderPhase, featureFrameContext2};
                ((FeatureRenderDispatcher$PreparedFrame)objectArray[0]).executePhase((FeatureRenderPhase)objectArray[1], (FeatureFrameContext)objectArray[2]);
            }
            finally {
                F0.b();
            }
        }
    }
}