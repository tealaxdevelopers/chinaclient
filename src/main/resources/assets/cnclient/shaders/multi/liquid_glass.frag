#version 330 core

// Liquid Glass V2 (Clear) by Jacques, adapted for cnclient:
// https://github.com/Jacquesqwq/LiquidGlassShader
// The original shader draws one rounded quad. This version draws every GUI
// panel from a list of rectangles in screen UV space.

in vec2 v_TexCoord;
in vec2 v_OneTexel;

uniform sampler2D u_BlurTex;
uniform sampler2D u_Texture;

uniform float u_Opacity;
uniform float u_PowerFactor;
uniform float u_Noise;
uniform float u_RefractionPower;
uniform float u_GlowWeight;
uniform float u_GlowBias;
uniform float u_GlowEdge0;
uniform float u_GlowEdge1;

uniform int u_PanelCount;
uniform vec2 u_PanelMin[16];
uniform vec2 u_PanelMax[16];

out vec4 color;

const float M_E = 2.718281828459045;
const vec2 CENTER = vec2(0.5);

float rand(vec2 co) {
    return fract(sin(dot(co, vec2(12.9898, 78.233))) * 43758.5453);
}

float f(float x) {
    return 1.0 - 2.3 * pow(5.2 * M_E, -6.9 * x - 0.7);
}

float sdSuperellipse(vec2 p, float n, float r) {
    vec2 absP = abs(p);
    float numerator = pow(absP.x, n) + pow(absP.y, n) - pow(r, n);
    float denominator = n * sqrt(pow(absP.x, 2.0 * n - 2.0) + pow(absP.y, 2.0 * n - 2.0)) + 0.00001;
    return numerator / denominator;
}

float Glow(vec2 uv) {
    vec2 glowUV = uv * 2.0 - 1.0;
    return sin(atan(glowUV.y, glowUV.x) - 0.5);
}

bool OutOfBounds(vec2 uv) {
    return max(uv.x, uv.y) > 1.0 || min(uv.x, uv.y) < 0.0;
}

void main() {
    // Topmost panel that covers this pixel.
    int hit = -1;
    for (int i = 0; i < 16; i++) {
        if (i >= u_PanelCount) {
            break;
        }
        vec2 rectMin = u_PanelMin[i];
        vec2 rectMax = u_PanelMax[i];
        if (v_TexCoord.x >= rectMin.x && v_TexCoord.x <= rectMax.x
            && v_TexCoord.y >= rectMin.y && v_TexCoord.y <= rectMax.y) {
            hit = i;
        }
    }
    if (hit < 0) {
        discard;
    }

    vec2 rectMin = u_PanelMin[hit];
    vec2 rectMax = u_PanelMax[hit];
    vec2 rectSize = rectMax - rectMin;
    if (rectSize.x <= 0.0 || rectSize.y <= 0.0) {
        discard;
    }

    vec2 localUV = (v_TexCoord - rectMin) / rectSize;
    vec2 p = (localUV - CENTER) * 2.0;

    float d = sdSuperellipse(p, u_PowerFactor, 1.0);

    // Small edge smoothing only for corner stair-stepping.
    float edge = 1.0 - smoothstep(-0.003, 0.003, d);
    if (edge <= 0.0) {
        discard;
    }

    float dist = max(-d, 0.0);

    // Refraction.
    float refraction = pow(f(dist), u_RefractionPower);

    // Refracted screen-space position.
    vec2 center = (rectMin + rectMax) * 0.5;
    vec2 targetUV = center + (v_TexCoord - center) * refraction;

    if (OutOfBounds(targetUV)) {
        discard;
    }

    vec4 glass = texture(u_BlurTex, targetUV);

    // Stable screen-space grain.
    float noise = (rand(gl_FragCoord.xy * 1e-3) - 0.5) * u_Noise;
    glass.rgb += vec3(noise);

    // Keep RGB coverage aligned with alpha.
    glass.rgb *= edge;

    // Directional rim lighting.
    float glow = Glow(localUV);

    // Edge glow mask.
    float glowMask = 1.0 - smoothstep(u_GlowEdge1, u_GlowEdge0, dist);

    float glowStrength = glow * u_GlowWeight * glowMask + 1.0 + u_GlowBias;
    glass.rgb *= glowStrength;

    color = vec4(glass.rgb, edge * u_Opacity);
}
