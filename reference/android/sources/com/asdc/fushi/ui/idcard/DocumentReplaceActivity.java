package com.asdc.fushi.ui.idcard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListAdapter;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityLocalAlbumDetailBinding;
import com.asdc.fushi.ui.adapter.DocumentReplaceAdapter;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.utils.ToastUtil;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class DocumentReplaceActivity extends BaseActivity implements View.OnClickListener {
    public static List<String> mReplaceItems;
    ActivityLocalAlbumDetailBinding binding;
    private List<LocalFile> mImage;
    private DocumentReplaceAdapter mReplaceAdapter;
    int selectorPosition = 0;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityLocalAlbumDetailBinding) DataBindingUtil.setContentView(this, R.layout.activity_local_album_detail);
        this.mImage = (List) getIntent().getSerializableExtra("mUrl");
        initView();
    }

    private void initView() {
        this.binding.localAlbumDetailTop.topTitle.setText(getResources().getString(R.string.replace_pictures));
        this.binding.localAlbumDetailTop.topNext.setVisibility(0);
        this.binding.localAlbumDetailTop.topNext.setOnClickListener(this);
        this.binding.localAlbumDetailTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.DocumentReplaceActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DocumentReplaceActivity.this.mBackClick(view);
            }
        });
        this.binding.albumDetailGridview.setVisibility(0);
        this.binding.picProgress.setVisibility(8);
        mReplaceItems = new ArrayList();
        this.mReplaceAdapter = new DocumentReplaceAdapter(this, this.mImage);
        this.binding.albumDetailGridview.setAdapter((ListAdapter) this.mReplaceAdapter);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() != R.id.top_next) {
            return;
        }
        if (mReplaceItems.size() == 0) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast12));
            return;
        }
        Intent intent = new Intent(this, (Class<?>) LayoutPreviewActivity.class);
        Bundle bundle = new Bundle();
        bundle.putSerializable("list", (Serializable) mReplaceItems);
        intent.putExtras(bundle);
        setResult(200, intent);
        finish();
    }

    public void mBackClick(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }
}
