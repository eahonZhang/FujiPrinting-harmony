package com.asdc.fushi.ui.puzzleprint;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.PointF;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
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
import com.asdc.fushi.R;
import com.asdc.fushi.base.ActivityStackManager;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityPreviewBinding;
import com.asdc.fushi.opencv.OpencvConvert;
import com.asdc.fushi.puzzle.PuzzleUtils;
import com.asdc.fushi.ui.MainActivity;
import com.asdc.fushi.ui.album.LocalAlbumActivity;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity;
import com.asdc.fushi.utils.BitmapBmpUtil;
import com.asdc.fushi.utils.CalcPositionUtil;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.DensityUtil;
import com.asdc.fushi.utils.FileUtils;
import com.asdc.fushi.utils.ImageUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.xiaopo.flying.puzzle.PuzzleLayout;
import com.xiaopo.flying.puzzle.PuzzlePiece;
import com.xiaopo.flying.puzzle.PuzzleView;
import com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout;
import io.netty.handler.codec.rtsp.RtspHeaders;
import java.util.ArrayList;
import java.util.List;
import net.bither.util.NativeUtil;

/* loaded from: classes.dex */
public class PuzzlueActivity extends BaseActivity implements View.OnClickListener {
    private static int PREVIEW_CODE = 100;
    private static int printType = 9573;
    private static int themeId;
    ActivityPreviewBinding binding;
    private String imageDiff;
    private Bitmap mBitmap;
    private String mClass;
    private ArrayList<LocalFile> mImageList;
    private int mInchNumber;
    PointF mPiont;
    PuzzleView mPrePuzzleView;
    private int mPuzzleNumber;
    int pieceSize;
    private String preActivity;
    private PuzzleLayout puzzleLayout;
    int type;
    int mPosition = -1;
    private float bi = 0.0f;
    private String mBitmapPath = "";
    private boolean isReplaced = false;
    private boolean isResume = true;
    private Handler handler = new Handler() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            try {
                if (PuzzlueActivity.this.isResume) {
                    PuzzlueActivity.this.initPuzzleView();
                    PuzzlueActivity.this.initView();
                    PuzzlueActivity.this.initData();
                    PuzzlueActivity.this.isResume = false;
                }
                PuzzlueActivity.this.reloadData();
            } catch (Exception e) {
                Log.i("jia", e.toString());
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityPreviewBinding) DataBindingUtil.setContentView(this, R.layout.activity_preview);
        this.mImageList = (ArrayList) getIntent().getSerializableExtra(RtspHeaders.Values.URL);
        this.preActivity = getIntent().getStringExtra("preActivity");
        this.imageDiff = getIntent().getStringExtra("diff");
        this.mClass = getIntent().getStringExtra("classType");
        this.mPuzzleNumber = getIntent().getIntExtra("puzzlenum", 0);
        themeId = getIntent().getIntExtra("themeId", 0);
        if (this.mPuzzleNumber != 0) {
            this.imageDiff = this.mPuzzleNumber + "";
        }
        if (this.mPuzzleNumber > this.mImageList.size()) {
            int size = this.mImageList.size();
            if (!isLifeFourFold()) {
                while (size < this.mPuzzleNumber) {
                    LocalFile localFile = new LocalFile();
                    localFile.setOriginalData(this.mImageList.get(0).getOriginalData());
                    localFile.setAction(this.mImageList.get(0).getAction());
                    localFile.setDate(this.mImageList.get(0).getDate());
                    localFile.setHeight(this.mImageList.get(0).getHeight());
                    localFile.setWidth(this.mImageList.get(0).getWidth());
                    localFile.setOrientation(this.mImageList.get(0).getOrientation());
                    this.mImageList.add(localFile);
                    size++;
                }
            } else {
                for (int i = size; i < this.mPuzzleNumber; i++) {
                    int i2 = i % size;
                    LocalFile localFile2 = new LocalFile();
                    localFile2.setOriginalData(this.mImageList.get(i2).getOriginalData());
                    localFile2.setAction(this.mImageList.get(i2).getAction());
                    localFile2.setDate(this.mImageList.get(i2).getDate());
                    localFile2.setHeight(this.mImageList.get(i2).getHeight());
                    localFile2.setWidth(this.mImageList.get(i2).getWidth());
                    localFile2.setOrientation(this.mImageList.get(i2).getOrientation());
                    this.mImageList.add(localFile2);
                }
            }
        }
        this.binding.previewTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PuzzlueActivity.this.mBackClick(view);
            }
        });
        this.binding.previewTop.topTitle.setText(R.string.printer_template);
        this.binding.previewTop.topNext.setVisibility(0);
        this.binding.previewTop.topNext.setOnClickListener(this);
        this.binding.documentPreFang.setOnClickListener(this);
        this.binding.documentPreSuo.setOnClickListener(this);
        this.binding.documentPreReplace.setOnClickListener(this);
        this.binding.documentPreXuan.setOnClickListener(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        MyProgressUtil.showProgress(this);
        this.handler.sendEmptyMessage(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initView() {
        this.mPrePuzzleView.setPuzzleLayout(this.puzzleLayout);
        this.mPrePuzzleView.setPrintType(printType);
        this.mPrePuzzleView.setTouchEnable(true);
        this.mPrePuzzleView.setNeedDrawOuterLine(false);
        this.mPrePuzzleView.setNeedFillArea(false);
        this.mPrePuzzleView.setLineSize(4);
        this.mPrePuzzleView.setLineColor(ViewCompat.MEASURED_STATE_MASK);
        this.mPrePuzzleView.setSelectedLineColor(ViewCompat.MEASURED_STATE_MASK);
        this.mPrePuzzleView.setHandleBarColor(ViewCompat.MEASURED_STATE_MASK);
        this.mPrePuzzleView.setAnimateDuration(300);
        this.mPrePuzzleView.setNeedDrawLine(false);
        this.mPrePuzzleView.setShowCutLine(isShowCutLine());
        this.mPrePuzzleView.setOnPieceSelectedListener(new PuzzleView.OnPieceSelectedListener() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.2
            @Override // com.xiaopo.flying.puzzle.PuzzleView.OnPieceSelectedListener
            public void onPieceSelected(PuzzlePiece puzzlePiece, int i) {
                if (puzzlePiece != null) {
                    PuzzlueActivity.this.mPiont = puzzlePiece.getCurrentDrawableCenterPoint();
                }
                PuzzlueActivity.this.mPosition = i;
            }

            @Override // com.xiaopo.flying.puzzle.PuzzleView.OnPieceSelectedListener
            public void onPieceSelectCancel() {
                PuzzlueActivity.this.mPosition = -1;
            }
        });
        if (isShowCutLine()) {
            if (this.puzzleLayout instanceof StraightPuzzleLayout) {
                this.mPrePuzzleView.setPiecePadding(2.0f);
            }
        } else if (isLifeFourFold()) {
            this.mPrePuzzleView.setPrintType(0);
            this.mPrePuzzleView.setBgDrawale(getResources().getDrawable(R.drawable.life_fourfold));
            this.mPrePuzzleView.setPiecePadding(0.0f);
        } else if (this.puzzleLayout instanceof StraightPuzzleLayout) {
            this.mPrePuzzleView.setPiecePadding(10.0f);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initPuzzleView() {
        int i;
        this.binding.previewViewLayout.removeAllViews();
        this.mPrePuzzleView = new PuzzleView(this);
        DisplayMetrics displayMetrics = DensityUtil.getDisplayMetrics(this);
        int i2 = displayMetrics.widthPixels;
        int i3 = displayMetrics.heightPixels;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        int i4 = i3 - 270;
        int px2dip = DensityUtil.px2dip(this, (DensityUtil.dip2px(this, i4) * 4) / 6);
        if (px2dip + 240 > i2) {
            if (isThreeInch()) {
                i = i2 - 440;
                layoutParams.setMargins(200, 200, 200, 200);
            } else if (isFourInch()) {
                i = i2 - 240;
                layoutParams.setMargins(20, 20, 20, 20);
            } else {
                i = i2 - 240;
                layoutParams.setMargins(20, 20, 20, 20);
            }
            px2dip = i;
            i4 = DensityUtil.px2dip(this, (DensityUtil.dip2px(this, px2dip) * 6) / 4);
        } else {
            layoutParams.setMargins(20, 20, 20, 20);
        }
        layoutParams.height = i4;
        layoutParams.width = px2dip;
        layoutParams.addRule(14);
        layoutParams.addRule(15);
        this.mPrePuzzleView.setLayoutParams(layoutParams);
        this.mPrePuzzleView.setBackgroundColor(-1);
        this.binding.previewViewLayout.addView(this.mPrePuzzleView);
        PuzzleLayout puzzleLayout = PuzzleUtils.getPuzzleLayout(1, this.mPuzzleNumber, themeId);
        this.puzzleLayout = puzzleLayout;
        puzzleLayout.setOuterBounds(new RectF(0.0f, 0.0f, px2dip, i4));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initData() {
        this.mPrePuzzleView.post(new Runnable() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    PuzzlueActivity.this.loadPhoto();
                } catch (Exception e) {
                    Log.i("jia_load", e.toString());
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadPhoto() {
        if (this.mImageList == null) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast13));
            return;
        }
        final ArrayList arrayList = new ArrayList();
        final int areaCount = this.mImageList.size() > this.puzzleLayout.getAreaCount() ? this.puzzleLayout.getAreaCount() : this.mImageList.size();
        this.mBitmapPath = "";
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.4
            @Override // java.lang.Runnable
            public void run() {
                for (int i = 0; i < areaCount; i++) {
                    if (!((LocalFile) PuzzlueActivity.this.mImageList.get(i)).getOriginalData().equals(PuzzlueActivity.this.mBitmapPath)) {
                        PuzzlueActivity puzzlueActivity = PuzzlueActivity.this;
                        puzzlueActivity.mBitmap = puzzlueActivity.getPieceBitmapAfterScale(((LocalFile) puzzlueActivity.mImageList.get(i)).getOriginalData());
                        PuzzlueActivity puzzlueActivity2 = PuzzlueActivity.this;
                        puzzlueActivity2.mBitmapPath = ((LocalFile) puzzlueActivity2.mImageList.get(i)).getOriginalData();
                    }
                    arrayList.add(PuzzlueActivity.this.mBitmap);
                    if (arrayList.size() == areaCount) {
                        if (PuzzlueActivity.this.mImageList.size() < PuzzlueActivity.this.puzzleLayout.getAreaCount()) {
                            for (int i2 = 0; i2 < PuzzlueActivity.this.puzzleLayout.getAreaCount(); i2++) {
                                if (i2 > areaCount) {
                                    PuzzlueActivity.this.mPrePuzzleView.addPiece((Bitmap) arrayList.get(0));
                                } else {
                                    PuzzlueActivity.this.mPrePuzzleView.addPiece((Bitmap) arrayList.get(i2 % areaCount));
                                }
                            }
                        } else {
                            PuzzlueActivity.this.mPrePuzzleView.addPieces(arrayList);
                        }
                    }
                }
                PuzzlueActivity.this.mPrePuzzleView.refreshView();
                PuzzlueActivity.this.mPosition = -1;
                MyProgressUtil.hideProgress();
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reloadData() {
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.5
            @Override // java.lang.Runnable
            public void run() {
                if (SavePuzzlueStateSingleton.getInstance().getIsreplace().booleanValue() && !StringUtil.isEmpty(SavePuzzlueStateSingleton.getInstance().getBitmapurl())) {
                    String bitmapurl = SavePuzzlueStateSingleton.getInstance().getBitmapurl();
                    String str = AppFileManager.getInstance().getPrintFilePath(PuzzlueActivity.this) + bitmapurl.substring(bitmapurl.lastIndexOf("/") + 1);
                    if (!bitmapurl.equals(str)) {
                        NativeUtil.compressBitmap(bitmapurl, str);
                    }
                    PuzzlueActivity.this.mBitmap = NativeUtil.getBitmapFromFile(str);
                    PuzzlueActivity.this.mPrePuzzleView.replace(PuzzlueActivity.this.mBitmap);
                    if (PuzzlueActivity.this.mPosition != -1) {
                        ((LocalFile) PuzzlueActivity.this.mImageList.get(PuzzlueActivity.this.mPosition)).setHeight(SavePuzzlueStateSingleton.getInstance().getBitmapHeight());
                        ((LocalFile) PuzzlueActivity.this.mImageList.get(PuzzlueActivity.this.mPosition)).setWidth(SavePuzzlueStateSingleton.getInstance().getBitmapWidth());
                        ((LocalFile) PuzzlueActivity.this.mImageList.get(PuzzlueActivity.this.mPosition)).setOriginalData(bitmapurl);
                    }
                    SavePuzzlueStateSingleton.getInstance().release();
                    PuzzlueActivity.this.isReplaced = true;
                }
                MyProgressUtil.hideProgress();
            }
        }).start();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id2 = view.getId();
        if (id2 == R.id.top_next) {
            try {
                if (isFastClick(3000) || this.mPrePuzzleView == null) {
                    return;
                }
                String str = DateUtil.getCurrentDateTimeString() + "passport.jpg";
                String str2 = AppFileManager.getInstance().getPrintFilePath(this) + str;
                if (isShowCutLine()) {
                    if (isThreeInch()) {
                        FileUtils.storeInSD(createBitmap(this.mPrePuzzleView, BitmapFactory.decodeResource(getResources(), R.drawable.image_1_63x89), getmInchNumber()), AppFileManager.getInstance().getPrintFilePath(this), str);
                    } else if (isFourInch()) {
                        FileUtils.storeInSD(createBitmap(this.mPrePuzzleView, BitmapFactory.decodeResource(getResources(), R.drawable.image_1_82x102), getmInchNumber()), AppFileManager.getInstance().getPrintFilePath(this), str);
                    } else if (isFiveInch()) {
                        FileUtils.storeInSD(createBitmap(this.mPrePuzzleView, BitmapFactory.decodeResource(getResources(), R.drawable.image_1_89x127), getmInchNumber()), AppFileManager.getInstance().getPrintFilePath(this), str);
                    }
                } else if (isLifeFourFold()) {
                    FileUtils.storeInSD(createLifeFourFoldBitmap(this.mPrePuzzleView, BitmapFactory.decodeResource(getResources(), R.drawable.life_fourfold)), AppFileManager.getInstance().getPrintFilePath(this), str);
                } else {
                    FileUtils.storeInSD(createBitmap(this.mPrePuzzleView), AppFileManager.getInstance().getPrintFilePath(this), str);
                }
                ArrayList arrayList = new ArrayList();
                LocalFile localFile = new LocalFile();
                localFile.setOriginalData(str2);
                if (isLifeFourFold()) {
                    localFile.setAction(11);
                }
                arrayList.add(localFile);
                ArrayList arrayList2 = new ArrayList();
                arrayList2.add(1);
                Intent intent = new Intent(this, (Class<?>) PuzzlePreViewActivity.class);
                Bundle bundle = new Bundle();
                bundle.putSerializable("list", arrayList);
                bundle.putSerializable("integerlist", arrayList2);
                intent.putExtras(bundle);
                intent.putExtra("classType", this.mClass);
                intent.putExtra("print_type_value", "mobile");
                startActivity(intent);
                this.isResume = true;
                return;
            } catch (Exception unused) {
                imageSaveFailureDialog();
                return;
            }
        }
        switch (id2) {
            case R.id.document_pre_fang /* 2131296446 */:
                if (this.mPosition == -1) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast14));
                    return;
                } else {
                    if (this.mPrePuzzleView.zoombyButton(1.25f, this.mPiont)) {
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
                intent2.putExtra("classType", FunctionConstant.PuzzlePrint);
                intent2.putExtra("puzzlenum", 1);
                intent2.putExtra("isreplace", true);
                SavePuzzlueStateSingleton.getInstance().setIsreplace(true);
                startActivity(intent2);
                return;
            case R.id.document_pre_suo /* 2131296448 */:
                if (this.mPosition == -1) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast15));
                    return;
                } else {
                    if (this.mPrePuzzleView.zoombyButton(0.8f, this.mPiont)) {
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
                    this.mPrePuzzleView.rotate(90.0f);
                    return;
                }
            default:
                return;
        }
    }

    private int getmInchNumber() {
        if (this.mPuzzleNumber != 1) {
            return 0;
        }
        switch (themeId) {
            case 8:
                return 3;
            case 9:
                return 5;
            case 10:
                return 4;
            default:
                return 0;
        }
    }

    private boolean isThreeInch() {
        return this.mPuzzleNumber == 1 && themeId == 8;
    }

    private boolean isFourInch() {
        return this.mPuzzleNumber == 1 && themeId == 10;
    }

    private boolean isFiveInch() {
        return this.mPuzzleNumber == 1 && themeId == 9;
    }

    private boolean isLifeFourFold() {
        return this.mPuzzleNumber == 8 && themeId == 15;
    }

    private boolean isShowCutLine() {
        return this.mPuzzleNumber == 1;
    }

    public Bitmap createBitmap(PuzzleView puzzleView) {
        return puzzleView.getPuzzleView(1200, 1800, Bitmap.Config.ARGB_8888, 1100.0f / ((int) puzzleView.getBounds().width()));
    }

    public Bitmap createBitmap(PuzzleView puzzleView, Bitmap bitmap, int i) {
        int width = (int) puzzleView.getBounds().width();
        Bitmap bitmap2 = null;
        if (FunctionConstant.currentPrinter != 1) {
            if (i == 3) {
                bitmap2 = puzzleView.getPuzzleViewsThreeInch(1280, 1818, Bitmap.Config.ARGB_8888, 850.0f / width);
            } else if (i == 5) {
                bitmap2 = puzzleView.getPuzzleViewFiveInch(1280, 1818, Bitmap.Config.ARGB_8888, 1272.0f / width);
            } else if (i == 4) {
                bitmap2 = puzzleView.getPuzzleViewFourInch(1280, 1818, Bitmap.Config.ARGB_8888, 1281.0f / width);
            }
            bitmap2 = ImageUtils.combineTwoBitmap(1216, 1774, (1216 - bitmap2.getWidth()) / 2, (1774 - bitmap2.getHeight()) / 2, bitmap2);
        } else if (i == 3) {
            bitmap2 = puzzleView.getPuzzleViewsThreeInch(1280, 1818, Bitmap.Config.ARGB_8888, 868.0f / width);
        } else if (i == 5) {
            bitmap2 = puzzleView.getPuzzleViewFiveInch(1280, 1818, Bitmap.Config.ARGB_8888, 1300.0f / width);
        } else if (i == 4) {
            bitmap2 = puzzleView.getPuzzleViewFourInch(1280, 1818, Bitmap.Config.ARGB_8888, 1314.0f / width);
        }
        return BitmapBmpUtil.mergeBitmap(bitmap2, bitmap);
    }

    public Bitmap createLifeFourFoldBitmap(PuzzleView puzzleView, Bitmap bitmap) {
        return BitmapBmpUtil.mergeBitmap(puzzleView.getPuzzleViewLifeFourFold(1200, 1800, Bitmap.Config.ARGB_8888, 1200.0f / ((int) puzzleView.getBounds().width())), bitmap);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == PREVIEW_CODE && i2 == 200) {
            String str = (String) ((List) intent.getSerializableExtra("list")).get(0);
            try {
                String str2 = AppFileManager.getInstance().getPrintFilePath(this) + str.substring(str.lastIndexOf("/") + 1);
                if (!str.equals(str2)) {
                    NativeUtil.compressBitmap(str, str2);
                }
                this.mPrePuzzleView.replace(CalcPositionUtil.convertScalcJ(NativeUtil.getBitmapFromFile(str2), this.bi));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void initPuzzleData() {
        if (this.imageDiff.equals("6")) {
            this.type = 1;
            this.pieceSize = 1;
            themeId = 3;
            return;
        }
        if (this.imageDiff.equals("9")) {
            this.type = 1;
            this.pieceSize = 1;
            themeId = 5;
            return;
        }
        if (this.imageDiff.equals("5")) {
            this.type = 1;
            this.pieceSize = 5;
            return;
        }
        if (this.imageDiff.equals("12")) {
            this.type = 1;
            this.pieceSize = 1;
            themeId = 6;
            return;
        }
        if (this.imageDiff.equals("4")) {
            this.type = 1;
            this.pieceSize = 1;
            themeId = 2;
        } else if (this.imageDiff.equals("0")) {
            this.type = 1;
            this.pieceSize = 1;
            themeId = 0;
        } else if (this.imageDiff.equals(ExifInterface.GPS_MEASUREMENT_2D)) {
            this.type = 1;
            this.pieceSize = 1;
        } else if (this.imageDiff.equals(ExifInterface.GPS_MEASUREMENT_3D)) {
            this.type = 1;
            this.pieceSize = 3;
        }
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
        Log.i("PuzzlueActivity", "Ondetory");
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                SavePuzzlueStateSingleton.getInstance().release();
                if (PuzzlueActivity.this.isReplaced) {
                    SavePuzzlueStateSingleton.getInstance().setImageList(PuzzlueActivity.this.mImageList);
                }
                if (!ActivityStackManager.getInstance().checkActivity(UndeterminedPhotosActivity.class)) {
                    if ("PhotoPreviewActivity".equals(PuzzlueActivity.this.preActivity)) {
                        PuzzlueActivity.this.finish();
                        return;
                    }
                    Intent intent = new Intent(PuzzlueActivity.this, (Class<?>) UndeterminedPhotosActivity.class);
                    intent.putExtra("classType", PuzzlueActivity.this.mClass);
                    intent.putExtra("puzzlenum", PuzzlueActivity.this.mPuzzleNumber);
                    intent.putExtra("themeId", PuzzlueActivity.themeId);
                    intent.putExtra("diff", PuzzlueActivity.this.imageDiff);
                    PuzzlueActivity.this.startActivity(intent);
                    PuzzlueActivity.this.finish();
                    return;
                }
                ActivityStackManager.getInstance().finishToActivity(UndeterminedPhotosActivity.class, true);
            }
        });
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
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzlueActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                Intent intent = new Intent(PuzzlueActivity.this, (Class<?>) MainActivity.class);
                intent.addFlags(268435456);
                PuzzlueActivity.this.startActivity(intent);
                PuzzlueActivity.this.finish();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Bitmap getPieceBitmapAfterScale(String str) {
        try {
            if (isLifeFourFold()) {
                String str2 = AppFileManager.getInstance().getPrintFileCachePath(this) + (DateUtil.getCurrentDateTimeString() + "lifefour.jpg");
                OpencvConvert.opencvResize(str, str2, 600, 450);
                this.mBitmap = NativeUtil.getBitmapFromFile(str2);
            } else {
                this.mBitmap = ImageUtils.getBitmap(this, str);
            }
        } catch (Exception e) {
            e.printStackTrace();
            this.mBitmap = ImageUtils.getBitmap(this, str);
        }
        return this.mBitmap;
    }
}
