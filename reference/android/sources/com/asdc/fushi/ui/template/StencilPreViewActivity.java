package com.asdc.fushi.ui.template;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityStencilPreviewBinding;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.majorfunction.Print2Activity;
import com.asdc.fushi.ui.majorfunction.Print2ProActivity;
import com.asdc.fushi.ui.majorfunction.PrintActivity;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class StencilPreViewActivity extends BaseActivity implements View.OnClickListener {
    ActivityStencilPreviewBinding binding;
    private int bitmapCount;
    protected int location_position = 0;
    private String mClass;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityStencilPreviewBinding) DataBindingUtil.setContentView(this, R.layout.activity_stencil_preview);
        this.mClass = getIntent().getStringExtra("classType");
        initView();
    }

    private void initView() {
        this.binding.stencilPreviewTop.topNext.setVisibility(0);
        this.binding.stencilPreviewTop.topTitle.setText(R.string.print_preview);
        this.binding.stencilPreviewTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.StencilPreViewActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                StencilPreViewActivity.this.mBackClick(view);
            }
        });
        int size = BitmapSingleton.getInstance().getBitmapList().size();
        this.bitmapCount = size;
        if (size == 0) {
            finish();
        } else if (size == 1) {
            this.binding.editImageLeft.setVisibility(4);
            this.binding.editImageRight.setVisibility(4);
        } else {
            this.binding.editImageLeft.setVisibility(0);
            this.binding.editImageRight.setVisibility(0);
        }
        this.binding.stencilPreviewImage.setImageBitmap(BitmapSingleton.getInstance().getBitmap(this.location_position));
        this.binding.stencilPreviewTop.topNext.setOnClickListener(this);
        this.binding.editImageLeft.setOnClickListener(this);
        this.binding.editImageRight.setOnClickListener(this);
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
            this.binding.stencilPreviewImage.setImageBitmap(BitmapSingleton.getInstance().getBitmap(this.location_position));
            return;
        }
        if (id2 != R.id.edit_image_right) {
            if (id2 == R.id.top_next && !isFastClick()) {
                ArrayList arrayList = new ArrayList();
                ArrayList arrayList2 = new ArrayList();
                for (int i2 = 0; i2 < this.bitmapCount; i2++) {
                    LocalFile localFile = new LocalFile();
                    localFile.setAction(3);
                    arrayList.add(localFile);
                    arrayList2.add(1);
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
                bundle.putSerializable("list", arrayList);
                bundle.putSerializable("integerlist", arrayList2);
                intent.putExtras(bundle);
                intent.putExtra("classType", this.mClass);
                intent.putExtra("print_type_value", "mobile");
                startActivity(intent);
                return;
            }
            return;
        }
        int i3 = this.location_position;
        if (i3 == this.bitmapCount - 1) {
            this.location_position = 0;
        } else {
            this.location_position = i3 + 1;
        }
        this.binding.stencilPreviewImage.setImageBitmap(BitmapSingleton.getInstance().getBitmap(this.location_position));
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
}
