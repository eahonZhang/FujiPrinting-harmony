package com.asdc.fushi.ui.edit.fragment;

import android.os.Bundle;
import android.util.Log;
import androidx.fragment.app.Fragment;
import com.asdc.fushi.ui.edit.LocalAlbumEditActivity;

/* loaded from: classes.dex */
public abstract class BaseEditFragment extends Fragment {
    protected LocalAlbumEditActivity activity;

    public abstract void onShow();

    protected LocalAlbumEditActivity ensureEditActivity() {
        if (this.activity == null) {
            this.activity = (LocalAlbumEditActivity) getActivity();
        }
        return this.activity;
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        ensureEditActivity();
    }

    @Override // androidx.fragment.app.Fragment
    public void onPause() {
        Log.d(getContext().toString(), "onPause");
        super.onPause();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        Log.d(getContext().toString(), "onResume");
        super.onResume();
    }
}
