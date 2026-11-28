#version 330

uniform sampler2D InSampler;
uniform sampler2D ControlSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
    vec2 ControlSize;
};

in vec2 texCoord;

out vec4 fragColor;

float kontrol(int i) {
    return texelFetch(ControlSampler, ivec2(i, 0), 0).r;
}

vec3 tilHsv(vec3 c) {
    float hoej = max(c.r, max(c.g, c.b));
    float lav = min(c.r, min(c.g, c.b));
    float d = hoej - lav;
    float h = 0.0;
    if (d > 0.00001) {
        if (hoej == c.r) h = mod((c.g - c.b) / d, 6.0);
        else if (hoej == c.g) h = (c.b - c.r) / d + 2.0;
        else h = (c.r - c.g) / d + 4.0;
    }
    return vec3(h * 60.0, hoej > 0.0 ? d / hoej : 0.0, hoej);
}

// Blødt udsnit af farvecirklen, så nabofarver glider over i hinanden.
float udsnit(float h, float fra, float til) {
    return smoothstep(fra - 4.0, fra + 4.0, h) * (1.0 - smoothstep(til - 4.0, til + 4.0, h));
}

void main() {
    vec3 farve = texture(InSampler, texCoord).rgb;
    vec3 hsv = tilHsv(farve);
    float h = hsv.x;
    float s = hsv.y;
    float v = hsv.z;
    // Rød ligger på begge sider af 0 grader.
    float hr = h > 180.0 ? h - 360.0 : h;

    float roed = udsnit(hr, -12.0, 12.0);
    float orange = udsnit(h, 12.0, 42.0);
    float gul = udsnit(h, 42.0, 70.0);
    float groen = udsnit(h, 70.0, 170.0);
    float blaa = udsnit(h, 170.0, 258.0);
    float lilla = udsnit(h, 258.0, 300.0);
    float pink = udsnit(h, 300.0, 348.0);

    // Brun er mørk eller afdæmpet orange.
    float brunhed = max(1.0 - smoothstep(0.64, 0.82, v), 1.0 - smoothstep(0.42, 0.62, s));
    float brun = orange * brunhed;
    orange *= 1.0 - brunhed;
    float moerkGul = gul * (1.0 - smoothstep(46.0, 53.0, h)) * (1.0 - smoothstep(0.58, 0.72, v));
    brun += moerkGul;
    gul -= moerkGul;

    // Lys, blød rød (fx grise) regnes som pink.
    float lysRoed = roed * (1.0 - smoothstep(0.45, 0.62, s)) * smoothstep(0.62, 0.80, v);
    pink += lysRoed;
    roed -= lysRoed;

    float vaegt[8] = float[8](brun, pink, lilla, orange, gul, roed, blaa, groen);

    float fremgang = kontrol(8);
    int boelge = int(kontrol(9) * 255.0 + 0.5) - 1;

    // Afstand fra midten af skærmen: 0 i midten, 1 i hjørnerne.
    vec2 p = (texCoord - 0.5) * vec2(OutSize.x / OutSize.y, 1.0);
    float afstand = length(p) / length(vec2(OutSize.x / OutSize.y, 1.0) * 0.5);
    float radius = fremgang * 1.15;

    float behold = 0.0;
    for (int i = 0; i < 8; i++) {
        float niveau = kontrol(i);
        if (i == boelge) {
            niveau = 1.0 - smoothstep(radius - 0.08, radius, afstand);
        }
        behold += vaegt[i] * niveau;
    }

    float lys = dot(farve, vec3(0.299, 0.587, 0.114));
    vec3 resultat = mix(vec3(lys), farve, clamp(behold, 0.0, 1.0));

    // Lysende ring i den nye farve forrest i bølgen.
    if (boelge >= 0 && fremgang > 0.0) {
        vec3 ringFarver[8] = vec3[8](
            vec3(0.72, 0.47, 0.23), vec3(1.00, 0.49, 0.71), vec3(0.64, 0.29, 0.88), vec3(1.00, 0.55, 0.10),
            vec3(1.00, 0.85, 0.24), vec3(0.90, 0.22, 0.23), vec3(0.24, 0.55, 1.00), vec3(0.30, 0.79, 0.31));
        float d = (afstand - radius + 0.03) / 0.028;
        float glo = exp(-d * d) * (1.0 - smoothstep(0.7, 1.0, fremgang));
        resultat = mix(resultat, ringFarver[boelge], glo * 0.65);
    }

    fragColor = vec4(resultat, 1.0);
}
