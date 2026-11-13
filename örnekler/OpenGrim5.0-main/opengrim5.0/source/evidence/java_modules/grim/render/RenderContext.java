package grim.render;

import grim.game.World;

import java.awt.Color;

 
public interface RenderContext {
    World world();

    Vec3d cameraPos();

    void drawBox(Box box, Color outline, Color fill, boolean outlineEnabled, boolean fillEnabled);

    void drawBox(Box box, Color outline, Color fill, boolean outlineEnabled, boolean fillEnabled, float lineWidth);

    void drawLine(Vec3d from, Vec3d to, Color color, float width);

    void drawTracer(Vec3d from, Vec3d to, Color color, float width);

    void drawText(String text, Vec3d position, Color color, float scale, boolean shadow);

    void drawText(String text, Vec3d position, Color color, float scale, boolean shadow, boolean throughWalls);

    void drawCircle(Vec3d center, float radius, Color color, float width);

    void drawCylinder(Vec3d base, float radius, float height, Color color);

    void drawSphere(Vec3d center, float radius, Color color);

    void drawQuad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, Color color);

    void draw2DRect(float x, float y, float width, float height, Color color);

    void draw2DOutline(float x, float y, float width, float height, Color color, float lineWidth);

    void draw2DLine(float x1, float y1, float x2, float y2, Color color, float lineWidth);

    void draw2DText(String text, float x, float y, Color color, float scale, boolean shadow);

    float textWidth(String text, float scale);

    int screenWidth();

    int screenHeight();

    ScreenPos worldToScreen(Vec3d position);

    void setFog(Color color, float start, float end);

    void clearFog();
}
