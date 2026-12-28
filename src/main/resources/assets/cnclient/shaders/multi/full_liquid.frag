#version 330 core

// Liquid Glass - after nnnxxxx11/liquidglass BatchRenderer2D.glsl LiquidGlass()
// (MIT, (c) 2026 Sepehr Kalanaki), ported 1:1 from water.wtf lg_liquid.frag
// (GLSL 330). Same shape, refraction band, liquid flow, chromatic split, rim
// glow, tint and caustics. Only the input changes: water draws one quad per
// panel, this shader draws every ClickGUI panel from a list of rectangles in
// screen UV space.
//
// Extra: u_Frosted (the Frosted UI option) adds diffusion and a milky veil.

in vec2 v_TexCoord;
in vec2 v_OneTexel;

uniform sampler2D u_BlurTex;

uniform vec2 u_Size;

uniform float u_Opacity;
uniform float u_Frosted;
uniform float u_CornerRadiusPx;
uniform float u_FPower;
uniform float u_Noise;
uniform float u_GlowWeight;
uniform float u_GlowBias;
uniform float u_GlowEdge0;
uniform float u_GlowEdge1;
uniform float u_TintR;
uniform float u_TintG;
uniform float u_TintB;
uniform float u_TintStrength;
uniform float u_Highlight;
uniform float u_Motion;
uniform float u_FlowSpeed;
uniform float u_Time;

uniform int u_PanelCount;
uniform vec2 u_PanelMin[16];
uniform vec2 u_PanelMax[16];

out vec4 color;

const float M_E = 2.718281828459045;

float rand(vec2 co) {
    return fract(sin(dot(co, vec2(12.9898, 78.233))) * 43758.5453);
}

float sdRoundBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

float f(float x) {
    return 1.0 - 2.3 * pow(5.2 * M_E, -6.9 * x - 0.7);
}

float spow(float x, float e) {
    return sign(x) * pow(abs(x), e);
}

// smooth flowing field (two layers of domain-warped waves)
vec2 flow(vec2 q, float t) {
    vec2 w = vec2(sin(q.y * 1.7 + t * 1.10) + sin(q.x * 1.3 - t * 0.70 + q.y * 0.6),
                  cos(q.x * 1.5 - t * 0.90) + sin(q.y * 1.1 + t * 1.30 - q.x * 0.4));
    q += w * 0.55;
    return vec2(sin(q.y * 2.3 - t * 1.6) + 0.5 * sin(q.x * 3.1 + t * 2.1),
                cos(q.x * 2.1 + t * 1.4) + 0.5 * cos(q.y * 2.9 - t * 1.8)) * 0.5;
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
    vec2 quadSize = rectSize * u_Size;
    vec2 half_ = quadSize * 0.5;
    float r = min(max(u_CornerRadiusPx, 0.0), min(half_.x, half_.y));
    float t = u_Time * u_FlowSpeed;

    // Panel-local position in GUI pixels, y down (same as water's v_uv).
    vec2 local = vec2((v_TexCoord.x - center.x) * u_Size.x, (center.y - v_TexCoord.y) * u_Size.y);

    // panel shape with a slight surface-tension wobble on the rim (<= ~0.8 px)
    float ang = atan(local.y, local.x);
    float wobble = (sin(ang * 3.0 + t * 1.3) * 0.6 + sin(ang * 5.0 - t * 1.7) * 0.4) * 0.8 * u_Motion;
    float sd = sdRoundBox(local, half_, r) + wobble;
    float mask = 1.0 - smoothstep(-0.75, 0.75, sd);
    if (mask <= 0.0) {
        discard;
    }
    float inside = max(-sd, 0.0); // px from the rim

    // inward normal from the SDF gradient
    vec2 e = vec2(0.5, 0.0);
    vec2 g = vec2(sdRoundBox(local + e.xy, half_, r) - sdRoundBox(local - e.xy, half_, r),
                  sdRoundBox(local + e.yx, half_, r) - sdRoundBox(local - e.yx, half_, r));
    vec2 n = length(g) > 1e-5 ? normalize(g) : vec2(0.0, -1.0);

    float frost = clamp(u_Frosted, 0.0, 1.0);

    // lens band: f() profile over a fixed px band
    float band = clamp(min(half_.x, half_.y) * 0.45, 6.0, 28.0);
    float d01 = clamp(inside / band, 0.0, 1.0);
    float k = spow(f(d01), max(0.25, u_FPower));
    vec2 bendPx = -n * (1.0 - clamp(k, -1.5, 1.0)) * band * 0.85;

    // gentle moving liquid, stronger in the body than on the rim
    vec2 qp = local * 0.045;
    vec2 fl = flow(qp, t);
    float body = smoothstep(0.0, 1.0, d01);
    vec2 flowPx = fl * u_Motion * (1.0 + 2.0 * body);

    // Frosted glass bends and flows less.
    bendPx *= 1.0 - 0.6 * frost;
    flowPx *= 1.0 - 0.5 * frost;

    vec2 toUV = vec2(1.0 / u_Size.x, -1.0 / u_Size.y); // GUI px (y down) -> GL uv (y up)
    vec2 uv = v_TexCoord + (bendPx + flowPx) * toUV;
    // light chromatic split only inside the lens band
    vec2 ca = n * (1.0 - d01) * 0.9 * toUV;
    vec3 col = vec3(texture(u_BlurTex, clamp(uv - ca, vec2(0.001), vec2(0.999))).r,
                    texture(u_BlurTex, clamp(uv, vec2(0.001), vec2(0.999))).g,
                    texture(u_BlurTex, clamp(uv + ca, vec2(0.001), vec2(0.999))).b);
    col += vec3(rand(gl_FragCoord.xy * 1e-3) - 0.5) * u_Noise * 0.5;

    // directional rim glow
    vec2 p = local / max(half_, vec2(1.0));
    float glow = sin(atan(p.y, p.x) - 0.5);
    float reach = clamp(max(abs(u_GlowEdge0 - u_GlowEdge1), 0.02) * 6.0, 0.05, 1.0);
    float glowMask = 1.0 - clamp(d01 / reach, 0.0, 1.0);
    col *= 1.0 + glow * u_GlowWeight * glowMask + u_GlowBias;

    // glass colour: absorption through the body, a thicker tint toward the rim
    vec3 tint = vec3(u_TintR, u_TintG, u_TintB);
    float edgeT = 1.0 - d01;
    col *= mix(vec3(1.0), tint, clamp(u_TintStrength * (1.2 + edgeT * 0.8), 0.0, 1.0));
    col = mix(col, tint, u_TintStrength * 0.3);

    // soft caustic shimmer (subtle) + sliding sheen
    vec2 fl2 = flow(qp * 1.7 + 3.1, t * 1.2);
    float caustic = pow(1.0 - abs(sin((fl2.x + fl2.y) * 3.14159)), 18.0);
    col += vec3(caustic * 0.035 * u_Motion * body);
    float spec = pow(max(dot(normalize(vec3(-fl, 3.0)), normalize(vec3(-0.4, 0.6, 1.0))), 0.0), 60.0);
    col += vec3(spec * 0.12 * u_Motion * u_Highlight);

    // crisp rim light, brightest on the top-left
    float rim = 1.0 - smoothstep(0.0, 1.6, inside);
    float lit = 0.55 + 0.45 * max(dot(-n, normalize(vec2(-0.6, -0.8))), 0.0);
    col += mix(vec3(1.0), tint, 0.3) * rim * 0.32 * u_Highlight * lit;

    if (frost > 0.0) {
        // Frosted option: diffuse the backdrop through a wider, softer kernel.
        vec2 spread = (1.0 / u_Size) * (5.0 * frost);
        vec4 base = texture(u_BlurTex, clamp(uv, vec2(0.001), vec2(0.999)));
        vec4 diffused = base * 0.28;
        diffused += texture(u_BlurTex, clamp(uv + vec2( spread.x, 0.0), vec2(0.001), vec2(0.999))) * 0.10;
        diffused += texture(u_BlurTex, clamp(uv + vec2(-spread.x, 0.0), vec2(0.001), vec2(0.999))) * 0.10;
        diffused += texture(u_BlurTex, clamp(uv + vec2(0.0,  spread.y), vec2(0.001), vec2(0.999))) * 0.10;
        diffused += texture(u_BlurTex, clamp(uv + vec2(0.0, -spread.y), vec2(0.001), vec2(0.999))) * 0.10;
        diffused += texture(u_BlurTex, clamp(uv + vec2( spread.x,  spread.y), vec2(0.001), vec2(0.999))) * 0.08;
        diffused += texture(u_BlurTex, clamp(uv + vec2(-spread.x,  spread.y), vec2(0.001), vec2(0.999))) * 0.08;
        diffused += texture(u_BlurTex, clamp(uv + vec2( spread.x, -spread.y), vec2(0.001), vec2(0.999))) * 0.08;
        diffused += texture(u_BlurTex, clamp(uv + vec2(-spread.x, -spread.y), vec2(0.001), vec2(0.999))) * 0.08;
        vec3 diffusedRgb = mix(base.rgb, diffused.rgb, frost);
        col = mix(col, diffusedRgb * (col / max(base.rgb, vec3(0.02))), 0.5 * frost);
        float grain = rand(gl_FragCoord.xy * 1e-3) - 0.5;
        col += vec3(grain * 0.06 * frost);
        float luminance = dot(col, vec3(0.299, 0.587, 0.114));
        vec3 veil = mix(vec3(luminance), vec3(0.93, 0.96, 1.0), 0.45);
        col = mix(col, veil, 0.26 * frost);
    }

    color = vec4(clamp(col, 0.0, 1.0), mask * u_Opacity);
}
