package com.asdc.fushi.ui.edit.fragment;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.asdc.fushi.R;
import com.asdc.fushi.bean.CropBean;
import com.asdc.fushi.contans.EventMessage;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.ui.adapter.CropBottomAdapter;
import com.xinlan.imageeditlibrary.editimage.utils.Matrix3;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class CropFragment extends BaseEditFragment implements CropBottomAdapter.MyItemClickListener {
    View mCorpFragment;
    private CropBottomAdapter mCropBottomAdapter;
    List<CropBean> mCropList;
    RecyclerView mCropView;
    private String orginaltip;
    public boolean isApplyCropImage = false;
    public int mPosition = 0;

    @Override // com.asdc.fushi.ui.edit.fragment.BaseEditFragment
    public void onShow() {
    }

    public static CropFragment newInstance() {
        return new CropFragment();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Log.d("CropFragment", "onCreateView");
        View inflate = layoutInflater.inflate(R.layout.activity_filter_fragment_layout, (ViewGroup) null);
        this.mCorpFragment = inflate;
        this.mCropView = (RecyclerView) inflate.findViewById(R.id.filter_recycle);
        return this.mCorpFragment;
    }

    @Override // com.asdc.fushi.ui.edit.fragment.BaseEditFragment, androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        Log.d("CropFragment", "onActivityCreated");
        super.onActivityCreated(bundle);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        this.orginaltip = getString(R.string.edit_original);
        this.activity.getCustomVp().getBitmapRect();
        initView();
    }

    /* renamed from: com.asdc.fushi.ui.edit.fragment.CropFragment$1, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$asdc$fushi$contans$EventMessage;

        static {
            int[] iArr = new int[EventMessage.values().length];
            $SwitchMap$com$asdc$fushi$contans$EventMessage = iArr;
            try {
                iArr[EventMessage.SUCESS.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
        }
    }

    public void onEventMainThread(EventMessage eventMessage) {
        if (AnonymousClass1.$SwitchMap$com$asdc$fushi$contans$EventMessage[eventMessage.ordinal()] != 1) {
            return;
        }
        Log.i("jia", "CropFragment====SUCCSE");
        initData();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    private void initView() {
        initData();
        this.mCropView.setHasFixedSize(true);
        this.mCropView.setLayoutManager(new StaggeredGridLayoutManager(1, 0));
        CropBottomAdapter cropBottomAdapter = new CropBottomAdapter(this.mCropList, getActivity());
        this.mCropBottomAdapter = cropBottomAdapter;
        this.mCropView.setAdapter(cropBottomAdapter);
        this.mCropBottomAdapter.setItemClickListener(this);
    }

    private void initData() {
        this.mCropList = new ArrayList();
        boolean isPaperSizeHalf = PSPrinterManager.getInstance().isPaperSizeHalf();
        Float valueOf = Float.valueOf(1.0f);
        Integer valueOf2 = Integer.valueOf(R.mipmap.crop_one_red);
        Integer valueOf3 = Integer.valueOf(R.mipmap.crop_one);
        if (isPaperSizeHalf) {
            this.mCropList.add(new CropBean(valueOf3, valueOf2, valueOf, "1:1"));
            return;
        }
        this.mCropList.add(new CropBean(Integer.valueOf(R.mipmap.crop_yuan), Integer.valueOf(R.mipmap.crop_yuan_red), Float.valueOf(-1.0f), this.orginaltip));
        this.mCropList.add(new CropBean(valueOf3, valueOf2, valueOf, "1:1"));
        this.mCropList.add(new CropBean(Integer.valueOf(R.mipmap.crop_two), Integer.valueOf(R.mipmap.crop_two_red), Float.valueOf(0.6666667f), "2:3"));
        this.mCropList.add(new CropBean(Integer.valueOf(R.mipmap.crop_four), Integer.valueOf(R.mipmap.crop_four_red), Float.valueOf(0.75f), "3:4"));
        this.mCropList.add(new CropBean(Integer.valueOf(R.mipmap.crop_eight), Integer.valueOf(R.mipmap.crop_eight_red), Float.valueOf(0.5625f), "9:16"));
    }

    public Bitmap applyCropImage() {
        int i = 0;
        this.isApplyCropImage = false;
        try {
            RectF cropRect = this.activity.getCropPanel().getCropRect();
            float[] fArr = new float[9];
            this.activity.getCustomVp().getImageViewMatrix().getValues(fArr);
            Matrix3 inverseMatrix = new Matrix3(fArr).inverseMatrix();
            Matrix matrix = new Matrix();
            matrix.setValues(inverseMatrix.getValues());
            matrix.mapRect(cropRect);
            int i2 = (int) cropRect.left;
            int i3 = (int) cropRect.top;
            int width = (int) cropRect.width();
            int height = (int) cropRect.height();
            if (i2 < 0) {
                i2 = 0;
            }
            if (i3 >= 0) {
                i = i3;
            }
            if (i2 + width > this.activity.getMainBitmap().getWidth()) {
                width = this.activity.getMainBitmap().getWidth() - i2;
            }
            if (i + height > this.activity.getMainBitmap().getHeight()) {
                height = this.activity.getMainBitmap().getHeight() - i;
            }
            Bitmap createBitmap = Bitmap.createBitmap(this.activity.getMainBitmap(), i2, i, width, height);
            this.isApplyCropImage = true;
            return createBitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return this.activity.getMainBitmap();
        }
    }

    @Override // com.asdc.fushi.ui.adapter.CropBottomAdapter.MyItemClickListener
    public void onItemClick(View view, int i) {
        if (this.activity.isRotate) {
            this.activity.showToastSavePleast();
            return;
        }
        if (this.activity.isClickFullView && this.activity.isBeenSaved) {
            this.activity.showToastSavePleast();
            return;
        }
        this.mPosition = i;
        this.activity.setMode(1);
        this.activity.setIsBeenSaved(true);
        if (!PSPrinterManager.getInstance().isPaperSizeHalf() && i == 0) {
            this.activity.resetBitmapWithWhiteEdge();
        }
        this.mCropBottomAdapter.setSelected(i);
        if (this.mCropList.get(i).getmName().equals(this.orginaltip)) {
            this.activity.getCropPanel().setVisibility(8);
        } else {
            this.activity.getCropPanel().setVisibility(0);
        }
        this.activity.getCropPanel().setRatioCropRect(this.activity.getCustomVp().getViewRect(), this.mCropList.get(i).getmRatio().floatValue());
    }

    @Override // com.asdc.fushi.ui.edit.fragment.BaseEditFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
    }

    @Override // com.asdc.fushi.ui.edit.fragment.BaseEditFragment, androidx.fragment.app.Fragment
    public void onPause() {
        super.onPause();
    }
}
