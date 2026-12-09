package com.asdc.fushi.ui.idcard;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import androidx.databinding.DataBindingUtil;
import androidx.exifinterface.media.ExifInterface;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.asdc.fushi.R;
import com.asdc.fushi.base.ActivityStackManager;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityLayoutIdPhotoPreviewBinding;
import com.asdc.fushi.opencv.OpencvConvert;
import com.asdc.fushi.puzzle.PuzzleUtils;
import com.asdc.fushi.ui.MainActivity;
import com.asdc.fushi.ui.adapter.DocumentBottomAdapter;
import com.asdc.fushi.ui.album.LocalAlbumActivity;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity;
import com.asdc.fushi.utils.CalcPositionUtil;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.DensityUtil;
import com.asdc.fushi.utils.FileUtils;
import com.asdc.fushi.utils.ImageUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.ShareDataLocal;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.hiti.printerprotocol.RequestState;
import com.xiaopo.flying.puzzle.PuzzleLayout;
import com.xiaopo.flying.puzzle.PuzzlePiece;
import com.xiaopo.flying.puzzle.PuzzleView;
import com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout;
import java.util.ArrayList;
import java.util.List;
import net.bither.util.NativeUtil;
import org.apache.http.HttpStatus;

/* loaded from: classes.dex */
public class LayoutPreviewActivity extends BaseActivity implements DocumentBottomAdapter.OnRvItemClickListener, View.OnClickListener {
    private static int PREVIEW_CODE = 100;
    private static String imageDiff;
    private static String mClass;
    private static ShareDataLocal mShareDataLocal;
    private static int printType;
    ActivityLayoutIdPhotoPreviewBinding binding;
    private ArrayList<LocalFile> imageURLList;
    private Bitmap mBitmap;
    private ArrayList<LocalFile> mImageList;
    private LoadImageTask mLoadImageTask;
    PointF mPiont;
    private DocumentBottomAdapter mRecycleAdapter;
    private int pieceSize;
    private PuzzleLayout puzzleLayout;
    private List<Integer> templateList;
    private int themeId;
    private int type;
    private int puzzleviewPiecePadding = 5;
    private int mPosition = -1;
    private float bi = 0.0f;
    private String mBitmapPath = "";
    private boolean isResume = true;
    final List<Bitmap> pieces = new ArrayList();

    private static float getPrintScale(int i, int i2) {
        float f;
        switch (i2) {
            case 2535:
                f = 890.0f;
                break;
            case 3139:
                f = 1083.0f;
                break;
            case 3348:
                f = 770.0f;
                break;
            case 3545:
                f = 816.0f;
                break;
            case 4050:
                f = 985.0f;
                break;
            case 4060:
                f = 917.0f;
                break;
            case 4545:
                f = 1048.0f;
                break;
            case 5151:
                f = 585.0f;
                break;
            case 5335:
                f = 964.0f;
                break;
            case 9002:
            case 9003:
            case 9004:
            case 9006:
            case 9009:
            case 9012:
                f = 1100.0f;
                break;
            default:
                return 1.0f;
        }
        return f / i;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityLayoutIdPhotoPreviewBinding) DataBindingUtil.setContentView(this, R.layout.activity_layout_id_photo_preview);
        this.mImageList = (ArrayList) getIntent().getSerializableExtra("list");
        imageDiff = getIntent().getStringExtra("diff");
        printType = getIntent().getIntExtra("printType", 5151);
        mClass = getIntent().getStringExtra("classType");
        mShareDataLocal = ShareDataLocal.getInstance(this);
        initBiLi(printType);
        this.binding.documentPreFang.setOnClickListener(this);
        this.binding.documentPreSuo.setOnClickListener(this);
        this.binding.documentPreReplace.setOnClickListener(this);
        this.binding.documentPreXuan.setOnClickListener(this);
        this.imageURLList = new ArrayList<>();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        if (this.isResume) {
            initPuzzleView();
            this.isResume = false;
        }
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.1
            @Override // java.lang.Runnable
            public void run() {
                if (SavePreviewStateSingleton.getInstance().getIsreplace().booleanValue() && !StringUtil.isEmpty(SavePreviewStateSingleton.getInstance().getBitmapurl())) {
                    String bitmapurl = SavePreviewStateSingleton.getInstance().getBitmapurl();
                    try {
                        if (!bitmapurl.equals(LayoutPreviewActivity.this.mBitmapPath)) {
                            LayoutPreviewActivity.this.mBitmapPath = bitmapurl;
                            String str = AppFileManager.getInstance().getPrintFilePath(LayoutPreviewActivity.this) + bitmapurl.substring(bitmapurl.lastIndexOf("/") + 1);
                            if (!bitmapurl.equals(str)) {
                                NativeUtil.compressBitmap(bitmapurl, str);
                            }
                            LayoutPreviewActivity.this.mBitmap = NativeUtil.getBitmapFromFile(str);
                            LayoutPreviewActivity layoutPreviewActivity = LayoutPreviewActivity.this;
                            layoutPreviewActivity.mBitmap = CalcPositionUtil.convertScalcJ(layoutPreviewActivity.mBitmap, LayoutPreviewActivity.this.bi);
                        }
                        LayoutPreviewActivity.this.binding.previewView.replace(LayoutPreviewActivity.this.mBitmap);
                        ((LocalFile) LayoutPreviewActivity.this.imageURLList.get(LayoutPreviewActivity.this.mPosition)).setOriginalData(bitmapurl);
                        ((LocalFile) LayoutPreviewActivity.this.imageURLList.get(LayoutPreviewActivity.this.mPosition)).setWidth(SavePreviewStateSingleton.getInstance().getBitmapWidth());
                        ((LocalFile) LayoutPreviewActivity.this.imageURLList.get(LayoutPreviewActivity.this.mPosition)).setHeight(SavePreviewStateSingleton.getInstance().getBitmapHeight());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                SavePreviewStateSingleton.getInstance().release();
            }
        }).start();
    }

    private void initPuzzleView() {
        int i;
        if (this.binding.previewView != null) {
            this.binding.previewView.reset();
        }
        DisplayMetrics displayMetrics = DensityUtil.getDisplayMetrics(this);
        int i2 = displayMetrics.widthPixels;
        int i3 = displayMetrics.heightPixels;
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.binding.previewView.getLayoutParams();
        if (printType == 2535 && imageDiff.equals("10")) {
            i = DensityUtil.px2dip(this, (DensityUtil.dip2px(this, i2) * 4) / 6);
            layoutParams.height = i;
            layoutParams.width = i2;
        } else if (printType == 3139 && imageDiff.equals("9")) {
            layoutParams.height = i2;
            layoutParams.width = i2;
            i = i2;
        } else {
            int i4 = i3 - 270;
            int px2dip = DensityUtil.px2dip(this, (DensityUtil.dip2px(this, i4) * 4) / 6);
            layoutParams.height = i4;
            layoutParams.width = px2dip;
            i2 = px2dip;
            i = i4;
        }
        this.binding.previewView.setLayoutParams(layoutParams);
        this.binding.previewView.setShowCutLine(true);
        try {
            initBottomData();
            Log.d("bing", "type:" + this.type + ",pieceSize:" + this.pieceSize + ",themeId:" + this.themeId);
            PuzzleLayout puzzleLayout = PuzzleUtils.getPuzzleLayout(this.type, this.pieceSize, this.themeId);
            this.puzzleLayout = puzzleLayout;
            puzzleLayout.setOuterBounds(new RectF(0.0f, 0.0f, (float) i2, (float) i));
            initView();
        } catch (Exception e) {
            Log.i("jia", e.toString());
        }
    }

    private void initView() {
        this.binding.previewTop.topTitle.setText(R.string.layout_preview);
        this.binding.previewTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LayoutPreviewActivity.this.mBackClick(view);
            }
        });
        this.binding.previewTop.topNext.setVisibility(0);
        this.binding.previewTop.topNext.setOnClickListener(this);
        this.binding.previewView.setPuzzleLayout(this.puzzleLayout);
        this.binding.previewView.setPrintType(printType);
        this.binding.previewView.setTouchEnable(true);
        this.binding.previewView.setNeedDrawLine(false);
        this.binding.previewView.setNeedDrawOuterLine(false);
        this.binding.previewView.setLineSize(4);
        this.binding.previewView.setLineColor(ViewCompat.MEASURED_STATE_MASK);
        this.binding.previewView.setSelectedLineColor(ViewCompat.MEASURED_STATE_MASK);
        this.binding.previewView.setHandleBarColor(ViewCompat.MEASURED_STATE_MASK);
        this.binding.previewView.setAnimateDuration(300);
        this.binding.previewView.setOnPieceSelectedListener(new PuzzleView.OnPieceSelectedListener() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.2
            @Override // com.xiaopo.flying.puzzle.PuzzleView.OnPieceSelectedListener
            public void onPieceSelected(PuzzlePiece puzzlePiece, int i) {
                LayoutPreviewActivity.this.mPosition = i;
                if (puzzlePiece != null) {
                    LayoutPreviewActivity.this.mPiont = puzzlePiece.getCurrentDrawableCenterPoint();
                }
            }

            @Override // com.xiaopo.flying.puzzle.PuzzleView.OnPieceSelectedListener
            public void onPieceSelectCancel() {
                LayoutPreviewActivity.this.mPosition = -1;
            }
        });
        if (this.puzzleLayout instanceof StraightPuzzleLayout) {
            this.binding.previewView.setPiecePadding(this.puzzleviewPiecePadding);
        }
        initData();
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
    public final class LoadImageTask extends AsyncTask<String, Void, Boolean> {
        private LoadImageTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Boolean doInBackground(String... strArr) {
            try {
                int size = LayoutPreviewActivity.this.mImageList.size();
                if (LayoutPreviewActivity.this.imageURLList.size() == 0) {
                    for (int i = 0; i < size; i++) {
                        LayoutPreviewActivity.this.imageURLList.add((LocalFile) LayoutPreviewActivity.this.mImageList.get(i));
                    }
                    int areaCount = LayoutPreviewActivity.this.puzzleLayout.getAreaCount();
                    if (areaCount > size) {
                        for (int i2 = size; i2 < areaCount; i2++) {
                            LocalFile localFile = new LocalFile();
                            localFile.setOriginalData(((LocalFile) LayoutPreviewActivity.this.mImageList.get(0)).getOriginalData());
                            localFile.setAction(((LocalFile) LayoutPreviewActivity.this.mImageList.get(0)).getAction());
                            localFile.setDate(((LocalFile) LayoutPreviewActivity.this.mImageList.get(0)).getDate());
                            localFile.setHeight(((LocalFile) LayoutPreviewActivity.this.mImageList.get(0)).getHeight());
                            localFile.setWidth(((LocalFile) LayoutPreviewActivity.this.mImageList.get(0)).getWidth());
                            localFile.setOrientation(((LocalFile) LayoutPreviewActivity.this.mImageList.get(0)).getOrientation());
                            LayoutPreviewActivity.this.imageURLList.add(localFile);
                        }
                    }
                }
                if (LayoutPreviewActivity.this.pieces.size() != 0) {
                    LayoutPreviewActivity.this.pieces.clear();
                }
                int size2 = LayoutPreviewActivity.this.imageURLList.size();
                for (int i3 = 0; i3 < size2; i3++) {
                    if (!((LocalFile) LayoutPreviewActivity.this.imageURLList.get(i3)).getOriginalData().equals(LayoutPreviewActivity.this.mBitmapPath)) {
                        LayoutPreviewActivity layoutPreviewActivity = LayoutPreviewActivity.this;
                        layoutPreviewActivity.mBitmapPath = ((LocalFile) layoutPreviewActivity.imageURLList.get(i3)).getOriginalData();
                        LayoutPreviewActivity layoutPreviewActivity2 = LayoutPreviewActivity.this;
                        layoutPreviewActivity2.mBitmap = layoutPreviewActivity2.getPieceBitmapAfterScale(((LocalFile) layoutPreviewActivity2.imageURLList.get(i3)).getOriginalData());
                    }
                    LayoutPreviewActivity.this.pieces.add(LayoutPreviewActivity.this.mBitmap);
                    if (LayoutPreviewActivity.this.pieces.size() == size2) {
                        if (size < LayoutPreviewActivity.this.puzzleLayout.getAreaCount()) {
                            for (int i4 = 0; i4 < LayoutPreviewActivity.this.puzzleLayout.getAreaCount(); i4++) {
                                final int i5 = i4 % size2;
                                LayoutPreviewActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.LoadImageTask.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        LayoutPreviewActivity.this.binding.previewView.addPiece(LayoutPreviewActivity.this.pieces.get(i5));
                                    }
                                });
                            }
                        } else {
                            LayoutPreviewActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.LoadImageTask.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    LayoutPreviewActivity.this.binding.previewView.addPieces(LayoutPreviewActivity.this.pieces);
                                }
                            });
                        }
                    }
                }
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            } catch (OutOfMemoryError e2) {
                e2.printStackTrace();
                return false;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Boolean bool) {
            super.onPostExecute((LoadImageTask) bool);
            if (bool.booleanValue()) {
                LayoutPreviewActivity.this.binding.previewView.refreshView();
                new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.LoadImageTask.3
                    @Override // java.lang.Runnable
                    public void run() {
                        MyProgressUtil.hideProgress();
                    }
                }, 600L);
            } else {
                LayoutPreviewActivity layoutPreviewActivity = LayoutPreviewActivity.this;
                ToastUtil.showToast(layoutPreviewActivity, layoutPreviewActivity.getString(R.string.image_processing_failure));
                MyProgressUtil.hideProgress();
            }
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            MyProgressUtil.showProgress(LayoutPreviewActivity.this);
        }
    }

    public Bitmap getCroplineBg(String str, int i) {
        str.hashCode();
        char c = 65535;
        switch (str.hashCode()) {
            case 50:
                if (str.equals(ExifInterface.GPS_MEASUREMENT_2D)) {
                    c = 0;
                    break;
                }
                break;
            case 51:
                if (str.equals(ExifInterface.GPS_MEASUREMENT_3D)) {
                    c = 1;
                    break;
                }
                break;
            case 52:
                if (str.equals("4")) {
                    c = 2;
                    break;
                }
                break;
            case 54:
                if (str.equals("6")) {
                    c = 3;
                    break;
                }
                break;
            case 57:
                if (str.equals("9")) {
                    c = 4;
                    break;
                }
                break;
            case 1569:
                if (str.equals("12")) {
                    c = 5;
                    break;
                }
                break;
        }
        switch (c) {
            case 0:
                r1 = R.drawable.image_2_51x51;
                break;
            case 1:
                if (i == 5335) {
                    r1 = R.drawable.image_3_53x35;
                    break;
                }
                break;
            case 2:
                r1 = i == 4060 ? R.drawable.image_4_40x60 : 0;
                if (i == 4050) {
                    r1 = R.drawable.image_4_40x50;
                    break;
                }
                break;
            case 3:
                r1 = i == 3348 ? R.drawable.image_6_33x48 : 0;
                if (i == 3545) {
                    r1 = R.drawable.image_6_35x45;
                }
                if (i == 4545) {
                    r1 = R.drawable.image_6_45x45;
                    break;
                }
                break;
            case 4:
                r1 = R.drawable.image_9_31x39;
                break;
            case 5:
                r1 = R.drawable.image_12_25x35;
                break;
        }
        return BitmapFactory.decodeResource(getResources(), r1);
    }

    private void initBiLi(int i) {
        this.puzzleviewPiecePadding = 5;
        switch (i) {
            case 2535:
                this.bi = 1.4f;
                return;
            case 3139:
                this.bi = 1.2580645f;
                return;
            case 3348:
                this.bi = 1.4545455f;
                return;
            case 3545:
                this.bi = 1.2857143f;
                return;
            case 4050:
                this.bi = 1.25f;
                this.puzzleviewPiecePadding = 10;
                return;
            case 4060:
                this.bi = 1.5f;
                return;
            case 4545:
                this.bi = 1.0f;
                return;
            case 5151:
                this.bi = 1.0f;
                return;
            case 5335:
                this.bi = 0.6603774f;
                return;
            case 9002:
                this.bi = 0.75f;
                return;
            case 9003:
                this.bi = 0.5f;
                return;
            case 9004:
                this.bi = 1.5f;
                return;
            case 9006:
                this.bi = 1.0f;
                return;
            case 9009:
                this.bi = 1.5f;
                return;
            case 9012:
                this.bi = 1.125f;
                return;
            default:
                this.bi = 0.75f;
                return;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id2 = view.getId();
        if (id2 == R.id.top_next) {
            try {
                if (isFastClick()) {
                    return;
                }
                String str = DateUtil.getCurrentDateTimeString() + "passport.jpg";
                String str2 = AppFileManager.getInstance().getPrintFilePath(this) + str;
                try {
                    try {
                        Bitmap createBitmap = createBitmap(this.binding.previewView, getCroplineBg(imageDiff, printType));
                        if (createBitmap == null) {
                            imageSaveFailureDialog();
                            return;
                        }
                        FileUtils.storeInSD(createBitmap, AppFileManager.getInstance().getPrintFilePath(this), str);
                        ArrayList arrayList = new ArrayList();
                        LocalFile localFile = new LocalFile();
                        localFile.setOriginalData(str2);
                        localFile.setAction(2);
                        arrayList.add(localFile);
                        ArrayList arrayList2 = new ArrayList();
                        arrayList2.add(1);
                        Intent intent = new Intent(this, (Class<?>) IDPhotoPreViewActivity.class);
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("list", arrayList);
                        bundle.putSerializable("integerlist", arrayList2);
                        intent.putExtras(bundle);
                        intent.putExtra("classType", mClass);
                        intent.putExtra("print_type_value", "mobile");
                        startActivity(intent);
                        this.isResume = true;
                        return;
                    } catch (OutOfMemoryError unused) {
                        imageSaveFailureDialog();
                        return;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    imageSaveFailureDialog();
                    return;
                }
            } catch (Exception unused2) {
                ToastUtil.showToast(this, getResources().getString(R.string.image_processing_failure));
                return;
            }
        }
        switch (id2) {
            case R.id.document_pre_fang /* 2131296446 */:
                if (this.mPosition == -1) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast8));
                    return;
                } else {
                    if (this.binding.previewView.zoombyButton(1.25f, this.mPiont)) {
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
                Intent intent2 = new Intent(this, (Class<?>) LocalAlbumActivity.class);
                intent2.putExtra("classType", FunctionConstant.IdcardPrint);
                intent2.putExtra("isreplace", true);
                SavePreviewStateSingleton.getInstance().setPrintType(printType);
                SavePreviewStateSingleton.getInstance().setIsreplace(true);
                startActivity(intent2);
                return;
            case R.id.document_pre_suo /* 2131296448 */:
                if (this.mPosition == -1) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast8));
                    return;
                } else {
                    if (this.binding.previewView.zoombyButton(0.8f, this.mPiont)) {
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
                    this.binding.previewView.rotate(90.0f);
                    return;
                }
            default:
                return;
        }
    }

    public static Bitmap createBitmap(PuzzleView puzzleView, Bitmap bitmap) {
        float printScale = getPrintScale((int) puzzleView.getBounds().width(), printType);
        if (printType == 5335) {
            return mergeBitmap(puzzleView.getPuzzleViewCenter(1212, 1818, Bitmap.Config.ARGB_8888, printScale), bitmap);
        }
        Bitmap mergeBitmap = mergeBitmap(puzzleView.getPuzzleView(1212, 1818, Bitmap.Config.ARGB_8888, printScale), bitmap);
        return FunctionConstant.currentPrinter != 1 ? ImageUtils.combineTwoBitmap(1216, 1774, (1216 - mergeBitmap.getWidth()) / 2, (1774 - mergeBitmap.getHeight()) / 2, mergeBitmap) : mergeBitmap;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == PREVIEW_CODE && i2 == 200) {
            String str = (String) ((List) intent.getSerializableExtra("list")).get(0);
            try {
                if (!str.equals(this.mBitmapPath)) {
                    this.mBitmapPath = str;
                    String str2 = AppFileManager.getInstance().getPrintFilePath(this) + str.substring(str.lastIndexOf("/") + 1);
                    if (!str.equals(str2)) {
                        NativeUtil.compressBitmap(str, str2);
                    }
                    Bitmap bitmapFromFile = NativeUtil.getBitmapFromFile(str2);
                    this.mBitmap = bitmapFromFile;
                    this.mBitmap = CalcPositionUtil.convertScalcJ(bitmapFromFile, this.bi);
                }
                this.binding.previewView.replace(this.mBitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void initBottomData() {
        this.templateList = new ArrayList();
        this.binding.documentPreviewRecycle.setLayoutManager(new LinearLayoutManager(this));
        int i = printType;
        Integer valueOf = Integer.valueOf(R.mipmap.icon_num_3);
        if (i == 5335) {
            this.templateList.add(valueOf);
            this.type = 1;
            this.pieceSize = 3;
            this.themeId = 7;
        } else if (imageDiff.equals("6")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_6));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 3;
        } else if (imageDiff.equals("9")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_9));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 5;
        } else if (imageDiff.equals("12")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_12));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 6;
        } else if (imageDiff.equals("10")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_12));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 7;
        } else if (imageDiff.equals("4")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_4));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 2;
        } else if (imageDiff.equals("0")) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_2));
            this.templateList.add(valueOf);
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_4));
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_6));
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_9));
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_12));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 0;
        } else if (imageDiff.equals(ExifInterface.GPS_MEASUREMENT_2D)) {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_2));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 0;
        } else if (imageDiff.equals(ExifInterface.GPS_MEASUREMENT_3D)) {
            this.templateList.add(valueOf);
            this.type = 1;
            this.pieceSize = 3;
            this.themeId = 0;
        } else {
            this.templateList.add(Integer.valueOf(R.mipmap.icon_num_2));
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 0;
        }
        this.mRecycleAdapter = new DocumentBottomAdapter(this, this.templateList);
        this.binding.documentPreviewRecycle.setAdapter(this.mRecycleAdapter);
        if (imageDiff.equals("0")) {
            this.mRecycleAdapter.setOnRvItemClickListener(this);
        } else {
            this.mRecycleAdapter.setOnRvItemClickListener(null);
        }
    }

    public static Bitmap mergeBitmap(Bitmap bitmap, Bitmap bitmap2) {
        if (bitmap == null || bitmap.isRecycled() || bitmap2 == null || bitmap2.isRecycled()) {
            return null;
        }
        Bitmap copy = bitmap.copy(Bitmap.Config.ARGB_8888, true);
        new Canvas(copy).drawBitmap(bitmap2, new Rect(0, 0, bitmap2.getWidth(), bitmap2.getHeight()), new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight()), (Paint) null);
        return copy;
    }

    public void mBackClick(View view) {
        stopEditingPhotoDialog();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (keyEvent.getAction() != 0 || i != 4) {
            return false;
        }
        stopEditingPhotoDialog();
        return false;
    }

    private void stopEditingPhotoDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_print_dialog_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        ((ImageView) inflate.findViewById(R.id.dialog_close)).setVisibility(4);
        textView.setText(getString(R.string.stop_editing_photo_content));
        button.setText(getString(R.string.stop_editing_photo_content_cancel));
        button2.setText(getString(R.string.stop_editing_photo_content_ok));
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        if (!isFinishing()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                SavePreviewStateSingleton.getInstance().setImageList(LayoutPreviewActivity.this.imageURLList);
                if (ActivityStackManager.getInstance().checkActivity(UndeterminedPhotosActivity.class)) {
                    ActivityStackManager.getInstance().finishToActivity(UndeterminedPhotosActivity.class, true);
                    return;
                }
                Intent intent = new Intent(LayoutPreviewActivity.this, (Class<?>) UndeterminedPhotosActivity.class);
                intent.putExtra("classType", LayoutPreviewActivity.mClass);
                LayoutPreviewActivity.this.startActivity(intent);
                LayoutPreviewActivity.this.finish();
            }
        });
    }

    @Override // com.asdc.fushi.ui.adapter.DocumentBottomAdapter.OnRvItemClickListener
    public void onItemClick(int i) {
        int i2 = DensityUtil.getDisplayMetrics(this).widthPixels;
        DensityUtil.px2dip(this, (DensityUtil.dip2px(this, r0.heightPixels - 270) * 4) / 6);
        MyProgressUtil.showProgress(this);
        if (i == 0) {
            imageDiff = ExifInterface.GPS_MEASUREMENT_2D;
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 0;
            printType = 9002;
        } else if (i == 1) {
            imageDiff = ExifInterface.GPS_MEASUREMENT_3D;
            this.type = 1;
            this.pieceSize = 3;
            this.themeId = 0;
            printType = 9003;
        } else if (i == 2) {
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 2;
            imageDiff = "4";
            printType = 9004;
        } else if (i == 3) {
            imageDiff = "6";
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 3;
            printType = 9006;
        } else if (i == 4) {
            imageDiff = "9";
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 5;
            printType = 9009;
        } else if (i == 5) {
            imageDiff = "12";
            this.type = 1;
            this.pieceSize = 1;
            this.themeId = 6;
            printType = 9012;
        }
        this.binding.previewView.clearPieces();
        this.binding.previewView.clearHandling();
        this.puzzleLayout = PuzzleUtils.getPuzzleLayout(this.type, this.pieceSize, this.themeId);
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
        Log.i("LayoutPreviewActivity", "Ondetory");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    private void imageSaveFailureDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_print_dialog_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        ImageView imageView = (ImageView) inflate.findViewById(R.id.dialog_close);
        imageView.setVisibility(4);
        textView.setText(getString(R.string.idcard_imagesave_failure));
        button.setText(getString(R.string.toast5));
        button2.setText(getString(R.string.toast4));
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        if (!isFinishing()) {
            dialog.show();
        }
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.LayoutPreviewActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                Intent intent = new Intent(LayoutPreviewActivity.this, (Class<?>) MainActivity.class);
                intent.addFlags(268435456);
                LayoutPreviewActivity.this.startActivity(intent);
                LayoutPreviewActivity.this.finish();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Bitmap getPieceBitmapAfterScale(String str) {
        int i;
        try {
            int i2 = printType;
            int i3 = HttpStatus.SC_REQUEST_TOO_LONG;
            if (i2 == 2535) {
                i = HttpStatus.SC_REQUEST_TOO_LONG;
                i3 = 295;
            } else if (i2 == 3139) {
                i3 = RequestState.REQUEST_SEARCH_THUMB_PRINTOUT;
                i = 461;
            } else if (i2 == 3348) {
                i3 = RequestState.REQUEST_CLEAN_MODE_RUN;
                i = 567;
            } else if (i2 != 3545) {
                if (i2 == 4050) {
                    i = 591;
                } else if (i2 == 4060) {
                    i = 709;
                } else if (i2 == 4545) {
                    i = 531;
                    i3 = 531;
                } else if (i2 == 5151) {
                    i3 = 602;
                    i = 602;
                } else if (i2 != 5335) {
                    i3 = 1200;
                    i = 1800;
                } else {
                    i = HttpStatus.SC_REQUEST_TOO_LONG;
                    i3 = 626;
                }
                i3 = 472;
            } else {
                i = 531;
            }
            String str2 = AppFileManager.getInstance().getPrintFileCachePath(this) + str.substring(str.lastIndexOf("/") + 1);
            if (!str.equals(str2)) {
                OpencvConvert.opencvResize(str, str2, i3, i);
            }
            this.mBitmap = NativeUtil.getBitmapFromFile(str);
        } catch (Exception e) {
            e.printStackTrace();
            this.mBitmap = ImageUtils.getBitmap(this, str);
        }
        return this.mBitmap;
    }

    private Bitmap cropAndScaleBitmap(Bitmap bitmap, int i, int i2) {
        return com.asdc.fushi.print.hannto.ImageUtils.scaleImage(com.asdc.fushi.print.hannto.ImageUtils.crop(bitmap, i, i2), i, i2);
    }
}
