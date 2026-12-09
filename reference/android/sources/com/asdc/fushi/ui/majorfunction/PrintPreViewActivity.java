package com.asdc.fushi.ui.majorfunction;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.FragmentActivity;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityStencilPreviewBinding;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.sdcardprint.SDAlbumDetail;
import com.bumptech.glide.Glide;
import java.io.Serializable;
import java.util.List;

/* loaded from: classes.dex */
public class PrintPreViewActivity extends BaseActivity implements View.OnClickListener {
    ActivityStencilPreviewBinding binding;
    private int bitmapCount;
    private String jobstring;
    protected int location_position = 0;
    private String mClass;
    private List<String> mDateList;
    private List<LocalFile> mImageList;
    private List<Integer> mIntegerList;
    private String print_type;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityStencilPreviewBinding) DataBindingUtil.setContentView(this, R.layout.activity_stencil_preview);
        this.mClass = getIntent().getStringExtra("classType");
        this.mImageList = (List) getIntent().getSerializableExtra("list");
        this.mIntegerList = getIntent().getIntegerArrayListExtra("integerlist");
        this.mDateList = getIntent().getStringArrayListExtra("datelist");
        this.jobstring = getIntent().getStringExtra("joblist");
        this.print_type = getIntent().getStringExtra(SDAlbumDetail.print_type_key);
        initView();
    }

    private void initView() {
        this.binding.stencilPreviewTop.topNext.setVisibility(0);
        this.binding.stencilPreviewTop.topTitle.setText(R.string.print_preview);
        this.binding.stencilPreviewTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintPreViewActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PrintPreViewActivity.this.mBackClick(view);
            }
        });
        this.binding.stencilPreviewTop.topNext.setOnClickListener(this);
        this.binding.editImageLeft.setOnClickListener(this);
        this.binding.editImageRight.setOnClickListener(this);
        int size = this.mImageList.size();
        this.bitmapCount = size;
        if (size == 0) {
            finish();
        } else if (size == 1) {
            this.binding.editImageLeft.setVisibility(8);
            this.binding.editImageRight.setVisibility(8);
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.binding.stencilPreviewImage.getLayoutParams();
            layoutParams.setMargins(20, 20, 20, 20);
            this.binding.stencilPreviewImage.setLayoutParams(layoutParams);
        } else {
            this.binding.editImageLeft.setVisibility(0);
            this.binding.editImageRight.setVisibility(0);
        }
        loadImage("file://" + this.mImageList.get(0).getOriginalData());
    }

    public void mBackClick(View view) {
        finish();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id2 = view.getId();
        if (id2 == R.id.edit_image_left) {
            int i = this.location_position;
            if (i == 0) {
                this.location_position = this.bitmapCount - 1;
            } else {
                this.location_position = i - 1;
            }
            loadImage("file://" + this.mImageList.get(this.location_position).getOriginalData());
            return;
        }
        if (id2 == R.id.edit_image_right) {
            int i2 = this.location_position;
            if (i2 == this.bitmapCount - 1) {
                this.location_position = 0;
            } else {
                this.location_position = i2 + 1;
            }
            loadImage("file://" + this.mImageList.get(this.location_position).getOriginalData());
            return;
        }
        if (id2 != R.id.top_next) {
            return;
        }
        Intent intent = new Intent();
        intent.setClass(this, PrintActivity.class);
        if (FunctionConstant.currentPrinter == 1) {
            intent.setClass(this, PrintActivity.class);
        } else if (FunctionConstant.currentPrinter == 2) {
            intent.setClass(this, Print2Activity.class);
        } else {
            intent.setClass(this, Print2ProActivity.class);
        }
        Bundle bundle = new Bundle();
        bundle.putSerializable("list", (Serializable) this.mImageList);
        bundle.putSerializable("integerlist", (Serializable) this.mIntegerList);
        List<String> list = this.mDateList;
        if (list != null) {
            bundle.putSerializable("datelist", (Serializable) list);
        }
        bundle.putSerializable("joblist", this.jobstring);
        intent.putExtras(bundle);
        intent.putExtra("classType", this.mClass);
        intent.putExtra("print_type_value", this.print_type);
        startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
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

    private void loadImage(String str) {
        Glide.with((FragmentActivity) this).load(str).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(this.binding.stencilPreviewImage);
    }
}
