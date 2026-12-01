package dev.tealaxdev.china.client.events;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;

// SubmitNodeCollector only exists from 1.21.9 onwards. On 1.21.8 the event is
// still posted (with an opaque collector handle) but carries no render nodes.
public class EntityRenderEvent extends CancellableEvent {
   protected Entity entity;
   protected PoseStack poseStack;
   protected Object collector;

   public Entity getEntity() {
      return this.entity;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public Object getCollector() {
      return this.collector;
   }

   public static class Pre extends EntityRenderEvent {
      private static final EntityRenderEvent.Pre INSTANCE = new EntityRenderEvent.Pre();

      public static EntityRenderEvent.Pre create(
         Entity entity, PoseStack poseStack, Object collector
      ) {
         INSTANCE.entity = entity;
         INSTANCE.poseStack = poseStack;
         INSTANCE.collector = collector;
         INSTANCE.resetCancellation();
         return INSTANCE;
      }

      public static EntityRenderEvent.Pre create(
         Entity entity, PoseStack poseStack
      ) {
         return create(entity, poseStack, null);
      }
   }

   public static class Post extends EntityRenderEvent {
      private static final EntityRenderEvent.Post INSTANCE = new EntityRenderEvent.Post();

      public static EntityRenderEvent.Post create(
         Entity entity, PoseStack poseStack, Object collector
      ) {
         INSTANCE.entity = entity;
         INSTANCE.poseStack = poseStack;
         INSTANCE.collector = collector;
         INSTANCE.resetCancellation();
         return INSTANCE;
      }

      public static EntityRenderEvent.Post create(
         Entity entity, PoseStack poseStack
      ) {
         return create(entity, poseStack, null);
      }
   }
}
