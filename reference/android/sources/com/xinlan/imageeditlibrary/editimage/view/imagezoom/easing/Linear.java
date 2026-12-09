package com.xinlan.imageeditlibrary.editimage.view.imagezoom.easing;

/* loaded from: classes.dex */
public class Linear implements Easing {
    @Override // com.xinlan.imageeditlibrary.editimage.view.imagezoom.easing.Easing
    public double easeIn(double d, double d2, double d3, double d4) {
        return ((d3 * d) / d4) + d2;
    }

    @Override // com.xinlan.imageeditlibrary.editimage.view.imagezoom.easing.Easing
    public double easeInOut(double d, double d2, double d3, double d4) {
        return ((d3 * d) / d4) + d2;
    }

    public double easeNone(double d, double d2, double d3, double d4) {
        return ((d3 * d) / d4) + d2;
    }

    @Override // com.xinlan.imageeditlibrary.editimage.view.imagezoom.easing.Easing
    public double easeOut(double d, double d2, double d3, double d4) {
        return ((d3 * d) / d4) + d2;
    }
}
