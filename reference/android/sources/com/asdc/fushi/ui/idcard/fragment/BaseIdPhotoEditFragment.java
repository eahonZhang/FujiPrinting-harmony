package com.asdc.fushi.ui.idcard.fragment;

import android.os.Bundle;
import android.util.Log;
import androidx.fragment.app.Fragment;
import com.asdc.fushi.ui.idcard.IDPhotoEditActivity;

/* loaded from: classes.dex */
public abstract class BaseIdPhotoEditFragment extends Fragment {
    protected IDPhotoEditActivity activity;

    public abstract void onShow();

    /* JADX INFO: Access modifiers changed from: protected */
    public IDPhotoEditActivity ensureEditActivity() {
        if (this.activity == null) {
            this.activity = (IDPhotoEditActivity) getActivity();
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
