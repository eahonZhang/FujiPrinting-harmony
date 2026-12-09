package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TableLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class ActivityTypographyFragmentLayoutBinding implements ViewBinding {
    public final SeekBar editBrightnessSeekBar;
    public final SeekBar editContrastSeekBar;
    public final SeekBar editSunSeekBar;
    private final LinearLayout rootView;
    public final TableLayout toneSubMenu;
    public final TextView tvBrightness;
    public final TextView tvContrast;
    public final TextView tvSun;

    private ActivityTypographyFragmentLayoutBinding(LinearLayout linearLayout, SeekBar seekBar, SeekBar seekBar2, SeekBar seekBar3, TableLayout tableLayout, TextView textView, TextView textView2, TextView textView3) {
        this.rootView = linearLayout;
        this.editBrightnessSeekBar = seekBar;
        this.editContrastSeekBar = seekBar2;
        this.editSunSeekBar = seekBar3;
        this.toneSubMenu = tableLayout;
        this.tvBrightness = textView;
        this.tvContrast = textView2;
        this.tvSun = textView3;
    }

    @Override // androidx.viewbinding.ViewBinding
    public LinearLayout getRoot() {
        return this.rootView;
    }

    public static ActivityTypographyFragmentLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static ActivityTypographyFragmentLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.activity_typography_fragment_layout, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static ActivityTypographyFragmentLayoutBinding bind(View view) {
        int i = R.id.edit_brightness_seekBar;
        SeekBar seekBar = (SeekBar) ViewBindings.findChildViewById(view, R.id.edit_brightness_seekBar);
        if (seekBar != null) {
            i = R.id.edit_contrast_seekBar;
            SeekBar seekBar2 = (SeekBar) ViewBindings.findChildViewById(view, R.id.edit_contrast_seekBar);
            if (seekBar2 != null) {
                i = R.id.edit_sun_seekBar;
                SeekBar seekBar3 = (SeekBar) ViewBindings.findChildViewById(view, R.id.edit_sun_seekBar);
                if (seekBar3 != null) {
                    i = R.id.tone_sub_menu;
                    TableLayout tableLayout = (TableLayout) ViewBindings.findChildViewById(view, R.id.tone_sub_menu);
                    if (tableLayout != null) {
                        i = R.id.tv_brightness;
                        TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.tv_brightness);
                        if (textView != null) {
                            i = R.id.tv_contrast;
                            TextView textView2 = (TextView) ViewBindings.findChildViewById(view, R.id.tv_contrast);
                            if (textView2 != null) {
                                i = R.id.tv_sun;
                                TextView textView3 = (TextView) ViewBindings.findChildViewById(view, R.id.tv_sun);
                                if (textView3 != null) {
                                    return new ActivityTypographyFragmentLayoutBinding((LinearLayout) view, seekBar, seekBar2, seekBar3, tableLayout, textView, textView2, textView3);
                                }
                            }
                        }
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
