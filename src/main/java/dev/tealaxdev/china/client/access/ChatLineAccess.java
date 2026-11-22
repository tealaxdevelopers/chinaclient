package dev.tealaxdev.china.client.access;

import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;

import net.minecraft.network.chat.MessageSignature;
import net.minecraft.util.FormattedCharSequence;

public interface ChatLineAccess {
   void setContent(FormattedCharSequence content);

   void setSignature(MessageSignature signature);

   void cnclient$setAddTime(long addTime);

   long cnclient$getAddTime();

   ClampedInterpolatedFloat getProgress();

   MessageSignature getSignature();

   FormattedCharSequence getContent();
}
