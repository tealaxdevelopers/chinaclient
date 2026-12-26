#version 330 core

// Liquid Glass V2 (Clear) by Jacques, adapted for cnclient:
// https://github.com/Jacquesqwq/LiquidGlassShader
// The original shader draws one rounded quad. This version draws every GUI
// panel from a list of rectangles in screen UV space. The corners use a fixed
// pixel radius and the refraction pull is capped, so thin and tall panels look
// the same as a square card.

in vec2 v_TexCoord;
in vec2 v_OneTexel;

uniform sampler2D u_BlurTex;
uniform sampler2D u_Texture;

uniform vec2 u_Size;

uniform float u_Opacity;
uniform float u_CornerScale;
uniform float u_Noise;
uniform float u_RefractionPower;
uniform float u_RefractionLimit;
uniform float u_GlowWeight;
uniform float u_GlowBias;
uniform float u_GlowEdge0;
uniform float u_GlowEdge1;

uniform int u_PanelCount;
uniform vec2 u_PanelMin[16];
uniform vec2 u_PanelMax[16];

out vec4 color;

const float M_E = 2.718281828459045;

float rand(vec2 co) {
    return fract(sin(dot(co, vec2(12.9898, 78.233))) * 43758.5453);
}

float f(float x) {
    return 1.0 - 2.3 * pow(5.2 * M_E, -6.9 * x - 0.7);
}

float sdRoundedBox(vec2 p, vec2 halfSize, float radius) {
    vec2 q = abs(p) - halfSize + radius;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
}

float Glow(vec2 localUV) {
    vec2 glowUV = localUV * 2.0 - 1.0;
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

    vec2 center = (rectMin + rectMax) * 0.5;
    vec2 rectPx = rectSize * u_Size;
    float minSide = min(rectPx.x, rectPx.y);
    if (minSide <= 0.0) {
        discard;
    }

    vec2 localUV = (v_TexCoord - rectMin) / rectSize;
    vec2 pPx = (v_TexCoord - center) * u_Size;

    // Rounded rectangle with a corner radius based on the shorter side.
    float cornerRadius = minSide * 0.5 * clamp(u_CornerScale, 0.0, 1.0);
    float dPx = sdRoundedBox(pPx, rectPx * 0.5, cornerRadius);

    // One pixel of edge smoothing.
    float edge = 1.0 - smoothstep(-0.75, 0.75, dPx);
    if (edge <= 0.0) {
        discard;
    }

    // Distance from the edge, normalized so 1 is the center of the short side.
    float dist = clamp(max(-dPx, 0.0) / (minSide * 0.5), 0.0, 1.0);

    // Refraction. It is strongest at the edge and fades to none inside.
    float refraction = pow(f(dist), u_RefractionPower);

    // Pull the sample toward the panel center, capped so tall panels do not
    // smear across the whole panel like a funhouse mirror.
    vec2 pullPx = pPx * (refraction - 1.0);
    float maxPull = minSide * u_RefractionLimit;
    float pullLength = length(pullPx);
    if (pullLength > maxPull && pullLength > 0.0) {
        pullPx *= maxPull / pullLength;
    }
    vec2 targetUV = v_TexCoord + pullPx / u_Size;
    if (OutOfBounds(targetUV)) {
        discard;
    }

    vec4 glass = texture(u_BlurTex, targetUV);

    // Subtle glass grain.
    float noise = (rand(gl_FragCoord.xy * 1e-3) - 0.5) * u_Noise;
    glass.rgb += vec3(noise);

    // Directional rim lighting near the edge.
    float glow = Glow(localUV);
    float glowMask = 1.0 - smoothstep(u_GlowEdge1, u_GlowEdge0, dist);
    float glowStrength = glow * u_GlowWeight * glowMask + 1.0 + u_GlowBias;
    glass.rgb *= glowStrength;

    color = vec4(glass.rgb, edge * u_Opacity);
}
