package com.asdc.fushi.ui.template.fragment;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import com.asdc.fushi.R;
import com.asdc.fushi.contans.EventMessage;
import com.asdc.fushi.ui.template.TemplateAlbumEditActivity;
import com.asdc.fushi.widget.imageEnhance.PhotoEnhance;
import de.greenrobot.event.EventBus;
import java.util.Objects;

/* loaded from: classes.dex */
public class TypographyTempFragment extends BaseEditTempFragment implements SeekBar.OnSeekBarChangeListener {
    public static final int INDEX = 3;
    SeekBar mBrightBar;
    SeekBar mContrastBar;
    private PhotoEnhance mPhotoEnhance;
    SeekBar mSunBar;
    TextView mTvBrightness;
    TextView mTvContrast;
    TextView mTvSun;
    private View mainView;
    private int pregress = 0;
    private Bitmap bit = null;
    private float scale = 0.78125f;

    @Override // com.asdc.fushi.ui.template.fragment.BaseEditTempFragment
    public void onShow() {
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    public static TypographyTempFragment newInstance() {
        return new TypographyTempFragment();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Log.d("TypographyFragment", "onCreateView");
        if (this.mainView == null) {
            View inflate = layoutInflater.inflate(R.layout.activity_typography_fragment_layout, (ViewGroup) null);
            this.mainView = inflate;
            this.mSunBar = (SeekBar) inflate.findViewById(R.id.edit_sun_seekBar);
            this.mTvSun = (TextView) this.mainView.findViewById(R.id.tv_sun);
            this.mBrightBar = (SeekBar) this.mainView.findViewById(R.id.edit_brightness_seekBar);
            this.mTvBrightness = (TextView) this.mainView.findViewById(R.id.tv_brightness);
            this.mContrastBar = (SeekBar) this.mainView.findViewById(R.id.edit_contrast_seekBar);
            this.mTvContrast = (TextView) this.mainView.findViewById(R.id.tv_contrast);
        }
        ViewGroup viewGroup2 = (ViewGroup) this.mainView.getParent();
        if (viewGroup2 != null) {
            viewGroup2.removeView(this.mainView);
        }
        return this.mainView;
    }

    @Override // com.asdc.fushi.ui.template.fragment.BaseEditTempFragment, androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        Log.d("TypographyFragment", "onActivityCreated");
        super.onActivityCreated(bundle);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        try {
            initView();
        } catch (Exception e) {
            Log.i("jia", e.toString());
        }
    }

    private void initView() {
        this.mSunBar.setMax(256);
        this.mSunBar.setProgress(128);
        this.mSunBar.setOnSeekBarChangeListener(this);
        this.mBrightBar.setMax(256);
        this.mBrightBar.setProgress(128);
        this.mBrightBar.setOnSeekBarChangeListener(this);
        this.mContrastBar.setMax(256);
        this.mContrastBar.setProgress(128);
        this.mContrastBar.setOnSeekBarChangeListener(this);
        this.mPhotoEnhance = new PhotoEnhance(this.activity.getMainBitmap());
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
        this.pregress = i;
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStopTrackingTouch(SeekBar seekBar) {
        int id2 = seekBar.getId();
        int i = 2;
        if (id2 == R.id.edit_brightness_seekBar) {
            this.activity.setMode(2);
            this.mPhotoEnhance.setBrightness(this.pregress);
            Objects.requireNonNull(this.mPhotoEnhance);
            StringBuilder sb = new StringBuilder();
            TemplateAlbumEditActivity templateAlbumEditActivity = this.activity;
            sb.append(templateAlbumEditActivity.normalprint_saturation);
            sb.append("饱和度,");
            templateAlbumEditActivity.normalprint_saturation = sb.toString();
            i = 1;
        } else if (id2 != R.id.edit_contrast_seekBar) {
            if (id2 == R.id.edit_sun_seekBar) {
                this.activity.setMode(2);
                this.mPhotoEnhance.setSaturation(this.pregress);
                Objects.requireNonNull(this.mPhotoEnhance);
                StringBuilder sb2 = new StringBuilder();
                TemplateAlbumEditActivity templateAlbumEditActivity2 = this.activity;
                sb2.append(templateAlbumEditActivity2.normalprint_saturation);
                sb2.append("亮度,");
                templateAlbumEditActivity2.normalprint_saturation = sb2.toString();
            }
            i = 0;
        } else {
            this.activity.setMode(2);
            this.mPhotoEnhance.setContrast(this.pregress);
            Objects.requireNonNull(this.mPhotoEnhance);
            StringBuilder sb3 = new StringBuilder();
            TemplateAlbumEditActivity templateAlbumEditActivity3 = this.activity;
            sb3.append(templateAlbumEditActivity3.normalprint_saturation);
            sb3.append("对比度,");
            templateAlbumEditActivity3.normalprint_saturation = sb3.toString();
        }
        this.bit = this.mPhotoEnhance.handleImage(i);
        this.activity.setMainBitmap(this.bit);
        this.activity.getCustomVp().setImageBitmap(this.bit);
        this.activity.setIsBeenSaved(true);
    }

    /* renamed from: com.asdc.fushi.ui.template.fragment.TypographyTempFragment$1, reason: invalid class name */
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
        Log.i("jia", "TypographyFragment====SUCCSE");
        initView();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        this.mPhotoEnhance = null;
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }

    @Override // com.asdc.fushi.ui.template.fragment.BaseEditTempFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
    }

    @Override // com.asdc.fushi.ui.template.fragment.BaseEditTempFragment, androidx.fragment.app.Fragment
    public void onPause() {
        super.onPause();
    }
}
