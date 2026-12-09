package com.asdc.fushi.ui.idcard;

import android.os.Bundle;
import android.view.View;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityIdPhotoReplaceBackBinding;

/* loaded from: classes.dex */
public class IdPhotoReplaceBackActivity extends BaseActivity implements View.OnClickListener {
    ActivityIdPhotoReplaceBackBinding binding;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityIdPhotoReplaceBackBinding) DataBindingUtil.setContentView(this, R.layout.activity_id_photo_replace_back);
        initView();
    }

    private void initView() {
        this.binding.idPhotoReTopLayout.topNext.setVisibility(0);
        this.binding.idPhotoReTopLayout.topTitle.setText(getString(R.string.replace_background));
        this.binding.idPhotoReTopLayout.topNext.setOnClickListener(this);
        this.binding.idPhotoReTopLayout.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IdPhotoReplaceBackActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                IdPhotoReplaceBackActivity.this.mBackClick(view);
            }
        });
        this.binding.idPhotoReImage.setOnClickListener(this);
        this.binding.originalPhotoBut.setOnClickListener(this);
        this.binding.whitePhotoBut.setOnClickListener(this);
        this.binding.bluePhotoBut.setOnClickListener(this);
        this.binding.redPhotoBut.setOnClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        view.getId();
    }

    public void mBackClick(View view) {
        finish();
    }
}
