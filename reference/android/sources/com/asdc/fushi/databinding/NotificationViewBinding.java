package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public final class NotificationViewBinding implements ViewBinding {
    public final ImageView notificationLargeIcon;
    public final ImageView notificationSmallIcon;
    public final TextView notificationText;
    public final TextView notificationTitle;
    private final RelativeLayout rootView;

    private NotificationViewBinding(RelativeLayout relativeLayout, ImageView imageView, ImageView imageView2, TextView textView, TextView textView2) {
        this.rootView = relativeLayout;
        this.notificationLargeIcon = imageView;
        this.notificationSmallIcon = imageView2;
        this.notificationText = textView;
        this.notificationTitle = textView2;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static NotificationViewBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static NotificationViewBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.notification_view, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static NotificationViewBinding bind(View view) {
        int i = R.id.notification_large_icon;
        ImageView imageView = (ImageView) ViewBindings.findChildViewById(view, R.id.notification_large_icon);
        if (imageView != null) {
            i = R.id.notification_small_icon;
            ImageView imageView2 = (ImageView) ViewBindings.findChildViewById(view, R.id.notification_small_icon);
            if (imageView2 != null) {
                i = R.id.notification_text;
                TextView textView = (TextView) ViewBindings.findChildViewById(view, R.id.notification_text);
                if (textView != null) {
                    i = R.id.notification_title;
                    TextView textView2 = (TextView) ViewBindings.findChildViewById(view, R.id.notification_title);
                    if (textView2 != null) {
                        return new NotificationViewBinding((RelativeLayout) view, imageView, imageView2, textView, textView2);
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
