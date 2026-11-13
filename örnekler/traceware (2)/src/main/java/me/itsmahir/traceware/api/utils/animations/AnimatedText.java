package me.itsmahir.traceware.api.utils.animations;

import lombok.Getter;

public class AnimatedText {

    private Animation slideAnimation;
    private Animation widthAnimation;
    @Getter
    private String lastText = "";
    private boolean wasVisible = false;
    @Getter
    private boolean visible = false;
    private long hideTime = 0;
    private final int duration;
    private final Easing.Method easing;

    private float lastWidth = 0;

    public AnimatedText(int duration, Easing.Method easing) {
        this.duration = duration;
        this.easing = easing;
        this.slideAnimation = new Animation(0, 0, duration, easing);
        this.widthAnimation = new Animation(0, 0, duration, easing);
    }

    public void update(String text, boolean visible, float width) {
        if (visible) {
            if (!text.equals(lastText)) {
                if (lastWidth > 0 && lastWidth != width) {
                    widthAnimation = new Animation(lastWidth - width, 0, duration, easing);
                }
                this.lastText = text;
            }
            this.lastWidth = width;
        }
        this.visible = visible;
        if (visible) {
            wasVisible = true;
            hideTime = 0;
        } else {
            if (wasVisible && hideTime == 0) hideTime = System.currentTimeMillis();
        }
    }

    public boolean shouldRender() {
        if (visible) return true;
        if (!wasVisible) return false;
        return System.currentTimeMillis() - hideTime < duration;
    }

    public float getRightOffset(float width) {
        return slideAnimation.get(visible ? width : 0);
    }

    public float getLeftOffset(float slideDistance) {
        return slideAnimation.get(visible ? 0 : slideDistance);
    }

    public float getWidthOffset() {
        return widthAnimation.get(0);
    }

}