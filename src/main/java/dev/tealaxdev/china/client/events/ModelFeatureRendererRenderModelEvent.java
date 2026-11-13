/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.events;

import dev.tealaxdev.china.client.events.EventStage;

import net.minecraft.client.model.EntityModel;

public final class ModelFeatureRendererRenderModelEvent extends CancellableEvent {
   private EntityModel model;
   private EventStage stage;

   public EventStage getStage() {
      return this.stage;
   }

   public EntityModel getModel() {
      return this.model;
   }

   public ModelFeatureRendererRenderModelEvent(EntityModel model, EventStage stage) {
      this.model = model;
      this.stage = stage;
   }

   public void setStage(EventStage stage) {
      this.stage = stage;
   }

   public void setModel(EntityModel model) {
      this.model = model;
   }
}
