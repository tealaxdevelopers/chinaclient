#version 330

#define TAU 6.28318530718

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
in vec2 oneTexel;

uniform vec2 InSize;
uniform int RenderMode;
uniform float FillOpacity;
uniform vec4 OutlineColor;
uniform vec4 FriendColor;
uniform float OutlineWidth;

uniform int u_FillMode;
uniform float u_ShaderTime;
uniform vec2 u_Resolution;
uniform vec4 u_GradientColor;
uniform float u_GradientFactor;

out vec4 fragColor;

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

vec4 getFill(vec3 centerColor, float alpha) {
    if (u_FillMode == 1) {
        float time = u_ShaderTime / 5.0;
        float distance = sqrt(gl_FragCoord.x * gl_FragCoord.x + gl_FragCoord.y * gl_FragCoord.y) + time;
        distance = distance / u_GradientFactor;
        distance = ((sin(distance) + 1.0) / 2.0);
        float j = 1.0 - distance;
        float r = centerColor.r * distance + u_GradientColor.r * j;
        float g = centerColor.g * distance + u_GradientColor.g * j;
        float b = centerColor.b * distance + u_GradientColor.b * j;
        float a = alpha * distance + u_GradientColor.a * j;
        return vec4(r, g, b, a);
    }

    if (u_FillMode == 4) {
        float zoom = 1;
        vec2 uv = (gl_FragCoord.xy / u_Resolution.xy - 0.5) * zoom + 0.5;
        float theta = uv.x * 3.14159;
        float phi = uv.y * 3.14159 * 0.5;
        vec3 dir = vec3(cos(phi) * cos(theta), sin(phi), cos(phi) * sin(theta));
        float time = u_ShaderTime / 750.0;
        float rot = time * 0.2;
        mat2 rotMat = mat2(cos(rot), -sin(rot), sin(rot), cos(rot));
        dir.xz = rotMat * dir.xz;
        float dist = length(dir.xy);
        float angle = atan(dir.y, dir.x);
        float spiral = sin(dist * 10.0 - angle * 3.0 - time * 2.0);
        float hue = fract(dist * 2.0 - time * 0.3 + angle / 6.28318);
        vec3 rainbowColor = hsv2rgb(vec3(hue, 0.8, 1.0));
        float rings = sin(dist * 20.0 - time * 3.0);
        rings = pow(max(0.0, rings), 3.0);
        vec3 finalColor = rainbowColor * (spiral * 0.3 + 0.7);
        finalColor += vec3(1.0) * rings * 0.5;
        float glow = exp(-dist * 3.0);
        finalColor += vec3(1.0, 0.9, 1.0) * glow * 0.5;
        return vec4(finalColor, alpha);
    }

    return vec4(centerColor, alpha);
}

void main() {
    vec4 current = texture(DiffuseSampler, texCoord);

    if (current.a > 0.0) {
        if (RenderMode == 1) discard;
        vec4 fill = getFill(current.rgb, FillOpacity);
        fragColor = vec4(fill.rgb, current.a * fill.a);
    } else {
        if (RenderMode == 0) discard;

        float maxR = ceil(OutlineWidth + 1.0);
        float alpha = 0.0;
        vec3 nearestColor = vec3(0.0);

        for (float x = -maxR; x <= maxR; x += 1.0) {
            for (float y = -maxR; y <= maxR; y += 1.0) {
                vec2 offset = vec2(x, y);
                float dist = length(offset);

                if (dist > maxR) continue;

                vec4 tex = texture(DiffuseSampler, texCoord + offset * oneTexel);

                if (tex.a > 0.0) {
                    float edge = 1.0 - smoothstep(OutlineWidth, OutlineWidth + 1.0, dist);
                    if (edge > alpha) {
                        alpha = edge;
                        nearestColor = tex.rgb;
                    }
                }
            }
        }

        if (alpha > 0.0) {
            vec3 finalOutlineColor = OutlineColor.rgb;
            if (FriendColor.a >= 0.0 && distance(nearestColor, FriendColor.rgb) < 0.05) {
                finalOutlineColor = FriendColor.rgb;
            }
            fragColor = vec4(getFill(finalOutlineColor, 1.0).rgb, alpha * OutlineColor.a);
        } else {
            discard;
        }
    }
}