package com.asdc.fushi.bean.puzzleBean;

/* loaded from: classes.dex */
public class Coordinates {
    private float x;
    private float y;

    public Coordinates(float f, float f2) {
        this.x = f;
        this.y = f2;
    }

    public float getX() {
        return this.x;
    }

    public void setX(float f) {
        this.x = f;
    }

    public float getY() {
        return this.y;
    }

    public void setY(float f) {
        this.y = f;
    }

    public String toString() {
        return "Coordinates{x=" + this.x + ", y=" + this.y + '}';
    }
}
