package com.asdc.fushi.ui.idcard.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public class BackgroundReplacement extends BaseIdPhotoEditFragment {
    View mBackgroundReplacement;

    @Override // com.asdc.fushi.ui.idcard.fragment.BaseIdPhotoEditFragment
    public void onShow() {
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.mBackgroundReplacement = layoutInflater.inflate(R.layout.fragment_background_replacement, (ViewGroup) null);
        return super.onCreateView(layoutInflater, viewGroup, bundle);
    }

    public static BackgroundReplacement newInstance() {
        return new BackgroundReplacement();
    }
}
