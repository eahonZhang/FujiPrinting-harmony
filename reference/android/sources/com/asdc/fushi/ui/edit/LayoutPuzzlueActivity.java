package com.asdc.fushi.ui.edit;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PointF;
import android.graphics.RectF;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import androidx.core.view.ViewCompat;
import androidx.databinding.DataBindingUtil;
import androidx.exifinterface.media.ExifInterface;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.databinding.ActivityLayoutPreviewBinding;
import com.asdc.fushi.puzzle.PuzzleUtils;
import com.asdc.fushi.ui.adapter.DocumentBottomAdapter;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.idcard.DocumentReplaceActivity;
import com.asdc.fushi.utils.CalcPositionUtil;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.DensityUtil;
import com.asdc.fushi.utils.FileUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.hiti.printerprotocol.RequestState;
import com.xiaopo.flying.puzzle.PuzzleLayout;
import com.xiaopo.flying.puzzle.PuzzlePiece;
import com.xiaopo.flying.puzzle.PuzzleView;
import com.xiaopo.flying.puzzle.SquarePuzzleView;
import com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout;
import io.netty.handler.codec.rtsp.RtspHeaders;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import net.bither.util.NativeUtil;

/* loaded from: classes.dex */
public class LayoutPuzzlueActivity extends BaseActivity implements DocumentBottomAdapter.OnRvItemClickListener, View.OnClickListener {
    private static int PREVIEW_CODE = 100;
    private static int printType = 9573;
    ActivityLayoutPreviewBinding binding;
    private String imageDiff;
    private Bitmap mBitmap;
    private ArrayList<LocalFile> mImageList;
    private LoadImageTask mLoadImageTask;
    PointF mPiont;
    SquarePuzzleView mPreImg;
    private DocumentBottomAdapter mRecycleAdapter;
    private List<LocalFile> mTiImageList;
    int pieceSize;
    private PuzzleLayout puzzleLayout;
    private List<Integer> templateList;
    int themeId;
    int type;
    int mPosition = -1;
    private float bi = 0.0f;

    private static float getPrintScale(int i, int i2) {
        float f = 1134.0f;
        if (i2 != 3238 && i2 != 3248) {
            f = 1110.0f;
            if (i2 != 4748 && i2 != 4773) {
                f = 1122.0f;
                if (i2 != 9548 && i2 != 9573) {
                    return 1.0f;
                }
            }
        }
        return f / i;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityLayoutPreviewBinding) DataBindingUtil.setContentView(this, R.layout.activity_layout_preview);
        this.mImageList = (ArrayList) getIntent().getSerializableExtra(RtspHeaders.Values.URL);
        this.imageDiff = getIntent().getStringExtra("diff");
        this.mTiImageList = (List) getIntent().getSerializableExtra("listUrl");
        try {
            initBottomData();
            initPuzzleView();
            initView();
        } catch (Exception e) {
            Log.i("jia", e.toString());
        }
    }

    private void initView() {
        this.binding.previewTop.topTitle.setText(R.string.printer_template);
        this.binding.previewTop.topNext.setOnClickListener(this);
        this.binding.previewTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LayoutPuzzlueActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LayoutPuzzlueActivity.this.mBackClick(view);
            }
        });
        this.binding.documentPreFang.setOnClickListener(this);
        this.binding.documentPreSuo.setOnClickListener(this);
        this.binding.documentPreReplace.setOnClickListener(this);
        this.binding.documentPreXuan.setOnClickListener(this);
        this.mPreImg.setPuzzleLayout(this.puzzleLayout);
        this.mPreImg.setPrintType(printType);
        this.mPreImg.setTouchEnable(true);
        this.mPreImg.setNeedDrawLine(false);
        this.mPreImg.setNeedDrawOuterLine(false);
        this.mPreImg.setLineSize(4);
        this.mPreImg.setLineColor(ViewCompat.MEASURED_STATE_MASK);
        this.mPreImg.setSelectedLineColor(ViewCompat.MEASURED_STATE_MASK);
        this.mPreImg.setHandleBarColor(ViewCompat.MEASURED_STATE_MASK);
        this.mPreImg.setAnimateDuration(300);
        this.mPreImg.setOnPieceSelectedListener(new PuzzleView.OnPieceSelectedListener() { // from class: com.asdc.fushi.ui.edit.LayoutPuzzlueActivity.1
            @Override // com.xiaopo.flying.puzzle.PuzzleView.OnPieceSelectedListener
            public void onPieceSelected(PuzzlePiece puzzlePiece, int i) {
                if (puzzlePiece != null) {
                    LayoutPuzzlueActivity.this.mPiont = puzzlePiece.getCurrentDrawableCenterPoint();
                }
                LayoutPuzzlueActivity.this.mPosition = i;
            }

            @Override // com.xiaopo.flying.puzzle.PuzzleView.OnPieceSelectedListener
            public void onPieceSelectCancel() {
                LayoutPuzzlueActivity.this.mPosition = -1;
            }
        });
        if (this.puzzleLayout instanceof StraightPuzzleLayout) {
            this.mPreImg.setPiecePadding(2.0f);
        }
        initData();
    }

    private void initPuzzleView() {
        this.binding.previewViewLayout.removeAllViews();
        this.mPreImg = new SquarePuzzleView(this);
        DisplayMetrics displayMetrics = DensityUtil.getDisplayMetrics(this);
        int i = displayMetrics.widthPixels;
        int i2 = displayMetrics.heightPixels;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        int i3 = i2 - 270;
        float f = i3;
        int px2dip = DensityUtil.px2dip(this, (DensityUtil.dip2px(this, f) * 4) / 6);
        layoutParams.height = i3;
        layoutParams.width = px2dip;
        layoutParams.setMargins(20, 20, 20, 20);
        layoutParams.addRule(14);
        this.mPreImg.setLayoutParams(layoutParams);
        this.mPreImg.setBackgroundColor(-1);
        this.binding.previewViewLayout.addView(this.mPreImg);
        PuzzleLayout puzzleLayout = PuzzleUtils.getPuzzleLayout(this.type, this.pieceSize, this.themeId);
        this.puzzleLayout = puzzleLayout;
        puzzleLayout.setOuterBounds(new RectF(0.0f, 0.0f, px2dip, f));
    }

    private void initData() {
        ArrayList<LocalFile> arrayList = this.mImageList;
        if (arrayList == null) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast13));
            return;
        }
        if (arrayList.size() == 0) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast13));
            return;
        }
        LoadImageTask loadImageTask = this.mLoadImageTask;
        if (loadImageTask != null) {
            loadImageTask.cancel(true);
        }
        MyProgressUtil.showProgress(this);
        LoadImageTask loadImageTask2 = new LoadImageTask();
        this.mLoadImageTask = loadImageTask2;
        loadImageTask2.execute(new String[0]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public final class LoadImageTask extends AsyncTask<String, Void, Bitmap> {
        private LoadImageTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(String... strArr) {
            try {
                String originalData = ((LocalFile) LayoutPuzzlueActivity.this.mImageList.get(0)).getOriginalData();
                String str = AppFileManager.getInstance().getPrintFilePath(LayoutPuzzlueActivity.this) + originalData.substring(originalData.lastIndexOf("/") + 1);
                Log.i("jia", str + "---file");
                if (!originalData.equals(str)) {
                    NativeUtil.compressBitmap(originalData, str);
                }
                LayoutPuzzlueActivity.this.mBitmap = NativeUtil.getBitmapFromFile(str);
                LayoutPuzzlueActivity.this.initBiLi();
                LayoutPuzzlueActivity layoutPuzzlueActivity = LayoutPuzzlueActivity.this;
                layoutPuzzlueActivity.mBitmap = CalcPositionUtil.convertScalcJ(layoutPuzzlueActivity.mBitmap, LayoutPuzzlueActivity.this.bi);
                return LayoutPuzzlueActivity.this.mBitmap;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            } catch (OutOfMemoryError e2) {
                e2.printStackTrace();
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            super.onPostExecute((LoadImageTask) bitmap);
            if (bitmap != null) {
                ArrayList arrayList = new ArrayList();
                int areaCount = LayoutPuzzlueActivity.this.mImageList.size() > LayoutPuzzlueActivity.this.puzzleLayout.getAreaCount() ? LayoutPuzzlueActivity.this.puzzleLayout.getAreaCount() : LayoutPuzzlueActivity.this.mImageList.size();
                for (int i = 0; i < areaCount; i++) {
                    arrayList.add(bitmap);
                    if (arrayList.size() == areaCount) {
                        if (LayoutPuzzlueActivity.this.mImageList.size() < LayoutPuzzlueActivity.this.puzzleLayout.getAreaCount()) {
                            for (int i2 = 0; i2 < LayoutPuzzlueActivity.this.puzzleLayout.getAreaCount(); i2++) {
                                LayoutPuzzlueActivity.this.mPreImg.addPiece((Bitmap) arrayList.get(i2 % areaCount));
                            }
                        } else {
                            LayoutPuzzlueActivity.this.mPreImg.addPieces(arrayList);
                        }
                    }
                }
                LayoutPuzzlueActivity.this.mPreImg.refreshView();
                new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.edit.LayoutPuzzlueActivity.LoadImageTask.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MyProgressUtil.hideProgress();
                    }
                }, 600L);
                return;
            }
            LayoutPuzzlueActivity layoutPuzzlueActivity = LayoutPuzzlueActivity.this;
            ToastUtil.showToast(layoutPuzzlueActivity, layoutPuzzlueActivity.getString(R.string.image_processing_failure));
            MyProgressUtil.hideProgress();
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            MyProgressUtil.showProgress(LayoutPuzzlueActivity.this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initBiLi() {
        if (this.imageDiff.equals(ExifInterface.GPS_MEASUREMENT_2D)) {
            this.bi = ((this.mPreImg.getLayoutParams().height / 2) - 15) / this.mPreImg.getLayoutParams().width;
            return;
        }
        if (this.imageDiff.equals("12")) {
            this.bi = ((this.mPreImg.getLayoutParams().height / 4) - 25) / ((this.mPreImg.getLayoutParams().width / 3) - 20);
            return;
        }
        if (this.imageDiff.equals("6")) {
            this.bi = ((this.mPreImg.getLayoutParams().height / 3) - 20) / ((this.mPreImg.getLayoutParams().width / 2) - 15);
            return;
        }
        if (this.imageDiff.equals("4")) {
            this.bi = ((this.mPreImg.getLayoutParams().height / 2) - 10) / ((this.mPreImg.getLayoutParams().width / 2) - 10);
            return;
        }
        if (this.imageDiff.equals("9")) {
            this.bi = ((this.mPreImg.getLayoutParams().height / 3) - 20) / ((this.mPreImg.getLayoutParams().width / 3) - 20);
        } else if (this.imageDiff.equals(ExifInterface.GPS_MEASUREMENT_3D)) {
            this.bi = ((this.mPreImg.getLayoutParams().height / 3) - 20) / this.mPreImg.getLayoutParams().width;
        } else if (this.imageDiff.equals("0")) {
            this.bi = ((this.mPreImg.getLayoutParams().height / 2) - 15) / this.mPreImg.getLayoutParams().width;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id2 = view.getId();
        if (id2 == R.id.top_next) {
            try {
                if (this.mPreImg == null) {
                    return;
                }
                String str = DateUtil.getCurrentDateTimeString() + "passport.jpg";
                String str2 = AppFileManager.getInstance().getPrintFilePath(this) + str;
                try {
                    FileUtils.storeInSD(createBitmap(this.mPreImg), AppFileManager.getInstance().getPrintFilePath(this), str);
                    Intent intent = new Intent();
                    intent.putExtra("mUrl", str2);
                    intent.putExtra(RtspHeaders.Values.TIME, DateUtil.getCurrentDate());
                    setResult(200, intent);
                    finish();
                    return;
                } catch (Exception unused) {
                    ToastUtil.showToast(this, getString(R.string.image_processing_failure));
                    return;
                } catch (OutOfMemoryError unused2) {
                    ToastUtil.showToast(this, getString(R.string.image_processing_failure));
                    return;
                }
            } catch (Exception unused3) {
                ToastUtil.showToast(this, getString(R.string.image_processing_failure));
                return;
            } catch (OutOfMemoryError unused4) {
                ToastUtil.showToast(this, getString(R.string.image_processing_failure));
                return;
            }
        }
        switch (id2) {
            case R.id.document_pre_fang /* 2131296446 */:
                if (this.mPosition == -1) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast14));
                    return;
                } else {
                    if (this.mPreImg.zoombyButton(1.25f, this.mPiont)) {
                        return;
                    }
                    ToastUtil.showToast(this, getString(R.string.toast59));
                    return;
                }
            case R.id.document_pre_replace /* 2131296447 */:
                if (this.mPosition == -1) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast8));
                    return;
                }
                Intent intent2 = new Intent(this, (Class<?>) DocumentReplaceActivity.class);
                Bundle bundle = new Bundle();
                bundle.putSerializable("mUrl", (Serializable) this.mTiImageList);
                intent2.putExtras(bundle);
                startActivityForResult(intent2, PREVIEW_CODE);
                return;
            case R.id.document_pre_suo /* 2131296448 */:
                if (this.mPosition == -1) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast15));
                    return;
                } else {
                    if (this.mPreImg.zoombyButton(0.8f, this.mPiont)) {
                        return;
                    }
                    ToastUtil.showToast(this, getString(R.string.toast59));
                    return;
                }
            case R.id.document_pre_xuan /* 2131296449 */:
                if (this.mPosition == -1) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast8));
                    return;
                } else {
                    this.mPreImg.rotate(90.0f);
                    return;
                }
            default:
                return;
        }
    }

    public static Bitmap createBitmap(PuzzleView puzzleView) {
        puzzleView.clearHandling();
        puzzleView.invalidate();
        return puzzleView.getPuzzleView(1280, 1818, Bitmap.Config.ARGB_8888, getPrintScale((int) puzzleView.getBounds().width(), printType));
    }

    private static Bitmap loadBitmapFromView(View view) {
        view.setDrawingCacheEnabled(true);
        view.setDrawingCacheQuality(1048576);
        view.setDrawingCacheBackgroundColor(-1);
        int width = view.getWidth();
        int height = view.getHeight();
        Bitmap createBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        canvas.drawColor(-1);
        view.layout(0, 0, width, height);
        view.draw(canvas);
        return createBitmap;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == PREVIEW_CODE && i2 == 200) {
            final String str = (String) ((List) intent.getSerializableExtra("list")).get(0);
            new Thread(new Runnable() { // from class: com.asdc.fushi.ui.edit.LayoutPuzzlueActivity.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        StringBuilder sb = new StringBuilder();
                        sb.append(AppFileManager.getInstance().getPrintFilePath(LayoutPuzzlueActivity.this));
                        String str2 = str;
                        sb.append(str2.substring(str2.lastIndexOf("/") + 1));
                        String sb2 = sb.toString();
                        if (!str.equals(sb2)) {
                            NativeUtil.compressBitmap(str, sb2);
                        }
                        LayoutPuzzlueActivity.this.mBitmap = NativeUtil.getBitmapFromFile(sb2);
                        LayoutPuzzlueActivity layoutPuzzlueActivity = LayoutPuzzlueActivity.this;
                        layoutPuzzlueActivity.mBitmap = CalcPositionUtil.convertScalcJ(layoutPuzzlueActivity.mBitmap, LayoutPuzzlueActivity.this.bi);
                        LayoutPuzzlueActivity.this.mPreImg.replace(LayoutPuzzlueActivity.this.mBitmap);
                    } catch (Exception unused) {
                        LayoutPuzzlueActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.edit.LayoutPuzzlueActivity.2.2
                            @Override // java.lang.Runnable
                            public void run() {
                                ToastUtil.showToast(LayoutPuzzlueActivity.this, LayoutPuzzlueActivity.this.getString(R.string.image_processing_failure));
                            }
                        });
                    } catch (OutOfMemoryError unused2) {
                        LayoutPuzzlueActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.edit.LayoutPuzzlueActivity.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                ToastUtil.showToast(LayoutPuzzlueActivity.this, LayoutPuzzlueActivity.this.getString(R.string.image_processing_failure));
                            }
                        });
                    }
                }
            }).start();
        }
    }

    private void initBottomData() {
        this.binding.previewTop.topNext.setVisibility(0);
        this.templateList = new ArrayList();
        this.binding.documentPreviewRecycle.setLayoutManager(new StaggeredGridLayoutManager(1, 0));
        boolean equals = this.imageDiff.equals("6");
        Integer valueOf = Integer.valueOf(R.mipmap.icon_num_6);
        if (equals) {
            this.templateList.add(valueOf);
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 3;
        } else if (this.imageDiff.equals("9")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_9));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 5;
        } else if (this.imageDiff.equals("12")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_12));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 6;
        } else if (this.imageDiff.equals("4")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_4));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 2;
        } else if (this.imageDiff.equals("0")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_2));
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_3));
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_4));
            this.templateList.add(valueOf);
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_9));
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_12));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 0;
        } else if (this.imageDiff.equals(ExifInterface.GPS_MEASUREMENT_2D)) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_2));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 0;
        } else if (this.imageDiff.equals(ExifInterface.GPS_MEASUREMENT_3D)) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_3));
            this.type = 1;
            this.pieceSize = 3;
            this.themeId = 0;
        }
        this.mRecycleAdapter = new DocumentBottomAdapter(this, this.templateList);
        this.binding.documentPreviewRecycle.setAdapter(this.mRecycleAdapter);
        if (this.imageDiff.equals("0")) {
            this.mRecycleAdapter.setOnRvItemClickListener(this);
        } else {
            this.mRecycleAdapter.setOnRvItemClickListener(null);
        }
    }

    public void mBackClick(View view) {
        finish();
    }

    @Override // com.asdc.fushi.ui.adapter.DocumentBottomAdapter.OnRvItemClickListener
    public void onItemClick(int i) {
        this.mPreImg.reset();
        this.mPosition = -1;
        if (i == 0) {
            MyProgressUtil.showProgress(this);
            this.imageDiff = ExifInterface.GPS_MEASUREMENT_2D;
            printType = 9573;
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 0;
            initPuzzleView();
            initView();
            return;
        }
        if (i == 1) {
            MyProgressUtil.showProgress(this);
            this.imageDiff = ExifInterface.GPS_MEASUREMENT_3D;
            printType = 9548;
            this.type = 1;
            this.pieceSize = 3;
            this.themeId = 0;
            initPuzzleView();
            initView();
            return;
        }
        if (i == 2) {
            MyProgressUtil.showProgress(this);
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 2;
            this.imageDiff = "4";
            printType = 4773;
            initPuzzleView();
            initView();
            return;
        }
        if (i == 3) {
            MyProgressUtil.showProgress(this);
            this.imageDiff = "6";
            printType = 4748;
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 3;
            initPuzzleView();
            initView();
            return;
        }
        if (i == 4) {
            MyProgressUtil.showProgress(this);
            this.imageDiff = "9";
            printType = 3248;
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 5;
            initPuzzleView();
            initView();
            return;
        }
        if (i != 5) {
            return;
        }
        MyProgressUtil.showProgress(this);
        this.imageDiff = "12";
        printType = 3238;
        this.type = 1;
        this.pieceSize = 1;
        this.themeId = 6;
        initPuzzleView();
        initView();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Bitmap bitmap = this.mBitmap;
        if (bitmap != null) {
            if (!bitmap.isRecycled()) {
                this.mBitmap.recycle();
            }
            this.mBitmap = null;
        }
        System.gc();
        Log.i("LayoutPuzzlueActivity", "Ondetory");
    }

    private int[] getPrintSize(int i) {
        if (i == 3238) {
            return new int[]{RequestState.REQUEST_SAVE_RDIT_PHOTO, 449};
        }
        if (i == 3248) {
            return new int[]{RequestState.REQUEST_SAVE_RDIT_PHOTO, 567};
        }
        if (i == 4748) {
            return new int[]{555, 567};
        }
        if (i == 4773) {
            return new int[]{555, 862};
        }
        if (i == 9548) {
            return new int[]{1122, 567};
        }
        if (i != 9573) {
            return null;
        }
        return new int[]{1122, 862};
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
