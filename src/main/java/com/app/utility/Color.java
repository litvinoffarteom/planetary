package com.app.utility;

public class Color {
    public static final Color SUN = new Color(1.0f, 0.85f, 0.35f, true);
    public static final Color MERCURY = new Color(0.66f, 0.62f, 0.58f);
    public static final Color VENUS = new Color(0.92f, 0.72f, 0.42f);
    public static final Color EARTH = new Color(0.28f, 0.55f, 0.92f);
    public static final Color MARS = new Color(0.85f, 0.38f, 0.25f);
    public static final Color JUPITER = new Color(0.82f, 0.65f, 0.48f);
    public static final Color SATURN = new Color(0.90f, 0.80f, 0.55f);
    public static final Color URANUS = new Color(0.50f, 0.82f, 0.88f);
    public static final Color NEPTUNE = new Color(0.30f, 0.45f, 0.90f);
    public static final Color ORBIT = new Color(0.35f, 0.45f, 0.65f);
    public static final Color STAR = new Color(0.85f, 0.90f, 1.0f);

    private final float r;
    private final float g;
    private final float b;
    private final boolean emissive;

    public Color(float r, float g, float b) {
        this(r, g, b, false);
    }

    public Color(float r, float g, float b, boolean emissive) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.emissive = emissive;
    }

    public float getR() {
        return r;
    }

    public float getG() {
        return g;
    }

    public float getB() {
        return b;
    }

    public boolean isEmissive() {
        return emissive;
    }
}
