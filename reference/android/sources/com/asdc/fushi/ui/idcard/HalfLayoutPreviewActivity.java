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
import com.xiaopo.flying.puzzle.PuzzleLayout;
import com.xiaopo.flying.puzzle.PuzzlePiece;
import com.xiaopo.flying.puzzle.PuzzleView;
import com.xiaopo.flying.puzzle.straight.StraightPuzzleLayout;
import java.util.ArrayList;
import java.util.List;
import net.bither.util.NativeUtil;
import org.apache.http.HttpStatus;

/* loaded from: classes.dex */
public class HalfLayoutPreviewActivity extends BaseActivity implements View.OnClickListener {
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
    private float bi = 1.0f;
    private String mBitmapPath = "";
    private boolean isResume = true;
    final List<Bitmap> pieces = new ArrayList();

    private static float getPrintScale(int i, int i2) {
        if (i2 == 2535 || i2 == 3545) {
            return 910.0f / i;
        }
        return 1.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityLayoutIdPhotoPreviewBinding) DataBindingUtil.setContentView(this, R.layout.activity_layout_id_photo_preview);
        this.mImageList = (ArrayList) getIntent().getSerializableExtra("list");
        imageDiff = getIntent().getStringExtra("diff");
        printType = getIntent().getIntExtra("printType", 2535);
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
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.1
            @Override // java.lang.Runnable
            public void run() {
                if (SavePreviewStateSingleton.getInstance().getIsreplace().booleanValue() && !StringUtil.isEmpty(SavePreviewStateSingleton.getInstance().getBitmapurl())) {
                    String bitmapurl = SavePreviewStateSingleton.getInstance().getBitmapurl();
                    try {
                        if (!bitmapurl.equals(HalfLayoutPreviewActivity.this.mBitmapPath)) {
                            HalfLayoutPreviewActivity.this.mBitmapPath = bitmapurl;
                            String str = AppFileManager.getInstance().getPrintFilePath(HalfLayoutPreviewActivity.this) + bitmapurl.substring(bitmapurl.lastIndexOf("/") + 1);
                            if (!bitmapurl.equals(str)) {
                                NativeUtil.compressBitmap(bitmapurl, str);
                            }
                            HalfLayoutPreviewActivity.this.mBitmap = NativeUtil.getBitmapFromFile(str);
                            HalfLayoutPreviewActivity halfLayoutPreviewActivity = HalfLayoutPreviewActivity.this;
                            halfLayoutPreviewActivity.mBitmap = CalcPositionUtil.convertScalcJ(halfLayoutPreviewActivity.mBitmap, HalfLayoutPreviewActivity.this.bi);
                        }
                        HalfLayoutPreviewActivity.this.binding.previewView.replace(HalfLayoutPreviewActivity.this.mBitmap);
                        ((LocalFile) HalfLayoutPreviewActivity.this.imageURLList.get(HalfLayoutPreviewActivity.this.mPosition)).setOriginalData(bitmapurl);
                        ((LocalFile) HalfLayoutPreviewActivity.this.imageURLList.get(HalfLayoutPreviewActivity.this.mPosition)).setWidth(SavePreviewStateSingleton.getInstance().getBitmapWidth());
                        ((LocalFile) HalfLayoutPreviewActivity.this.imageURLList.get(HalfLayoutPreviewActivity.this.mPosition)).setHeight(SavePreviewStateSingleton.getInstance().getBitmapHeight());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                SavePreviewStateSingleton.getInstance().release();
            }
        }).start();
    }

    private void initPuzzleView() {
        if (this.binding.previewView != null) {
            this.binding.previewView.reset();
        }
        DisplayMetrics displayMetrics = DensityUtil.getDisplayMetrics(this);
        int i = displayMetrics.widthPixels;
        int i2 = displayMetrics.heightPixels;
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.binding.previewView.getLayoutParams();
        int i3 = i2 - 270;
        int px2dip = DensityUtil.px2dip(this, DensityUtil.dip2px(this, i3));
        if (px2dip + 240 > i) {
            px2dip = i - 240;
            layoutParams.setMargins(20, ((i3 - px2dip) / 2) - 50, 20, 20);
            i3 = DensityUtil.px2dip(this, DensityUtil.dip2px(this, px2dip));
        } else {
            layoutParams.setMargins(20, 20, 20, 20);
        }
        layoutParams.height = i3;
        layoutParams.width = px2dip;
        this.binding.previewView.setLayoutParams(layoutParams);
        this.binding.previewView.setIsHalf(true);
        this.binding.previewView.setShowCutLine(true);
        try {
            initBottomData();
            Log.d("bing", "type:" + this.type + ",pieceSize:" + this.pieceSize + ",themeId:" + this.themeId);
            PuzzleLayout puzzleLayout = PuzzleUtils.getPuzzleLayout(this.type, this.pieceSize, this.themeId);
            this.puzzleLayout = puzzleLayout;
            puzzleLayout.setOuterBounds(new RectF(0.0f, 0.0f, (float) px2dip, (float) i3));
            initView();
        } catch (Exception e) {
            Log.i("jia", e.toString());
        }
    }

    private void initView() {
        this.binding.previewTop.topTitle.setText(R.string.layout_preview);
        this.binding.previewTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HalfLayoutPreviewActivity.this.mBackClick(view);
            }
        });
        this.binding.previewTop.topNext.setVisibility(0);
        this.binding.previewTop.topNext.setOnClickListener(this);
        this.binding.previewView.setPuzzleLayout(this.puzzleLayout);
        this.binding.previewView.setBackgroundColor(-1);
        this.binding.previewView.setPrintType(1);
        this.binding.previewView.setTouchEnable(true);
        this.binding.previewView.setNeedDrawLine(false);
        this.binding.previewView.setNeedDrawOuterLine(false);
        this.binding.previewView.setLineSize(4);
        this.binding.previewView.setLineColor(ViewCompat.MEASURED_STATE_MASK);
        this.binding.previewView.setSelectedLineColor(ViewCompat.MEASURED_STATE_MASK);
        this.binding.previewView.setHandleBarColor(ViewCompat.MEASURED_STATE_MASK);
        this.binding.previewView.setAnimateDuration(300);
        this.binding.previewView.setOnPieceSelectedListener(new PuzzleView.OnPieceSelectedListener() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.2
            @Override // com.xiaopo.flying.puzzle.PuzzleView.OnPieceSelectedListener
            public void onPieceSelected(PuzzlePiece puzzlePiece, int i) {
                HalfLayoutPreviewActivity.this.mPosition = i;
                if (puzzlePiece != null) {
                    HalfLayoutPreviewActivity.this.mPiont = puzzlePiece.getCurrentDrawableCenterPoint();
                }
            }

            @Override // com.xiaopo.flying.puzzle.PuzzleView.OnPieceSelectedListener
            public void onPieceSelectCancel() {
                HalfLayoutPreviewActivity.this.mPosition = -1;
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
                int size = HalfLayoutPreviewActivity.this.mImageList.size();
                if (HalfLayoutPreviewActivity.this.imageURLList.size() == 0) {
                    for (int i = 0; i < size; i++) {
                        HalfLayoutPreviewActivity.this.imageURLList.add((LocalFile) HalfLayoutPreviewActivity.this.mImageList.get(i));
                    }
                    int areaCount = HalfLayoutPreviewActivity.this.puzzleLayout.getAreaCount();
                    if (areaCount > size) {
                        for (int i2 = size; i2 < areaCount; i2++) {
                            LocalFile localFile = new LocalFile();
                            localFile.setOriginalData(((LocalFile) HalfLayoutPreviewActivity.this.mImageList.get(0)).getOriginalData());
                            localFile.setAction(((LocalFile) HalfLayoutPreviewActivity.this.mImageList.get(0)).getAction());
                            localFile.setDate(((LocalFile) HalfLayoutPreviewActivity.this.mImageList.get(0)).getDate());
                            localFile.setHeight(((LocalFile) HalfLayoutPreviewActivity.this.mImageList.get(0)).getHeight());
                            localFile.setWidth(((LocalFile) HalfLayoutPreviewActivity.this.mImageList.get(0)).getWidth());
                            localFile.setOrientation(((LocalFile) HalfLayoutPreviewActivity.this.mImageList.get(0)).getOrientation());
                            HalfLayoutPreviewActivity.this.imageURLList.add(localFile);
                        }
                    }
                }
                if (HalfLayoutPreviewActivity.this.pieces.size() != 0) {
                    HalfLayoutPreviewActivity.this.pieces.clear();
                }
                int size2 = HalfLayoutPreviewActivity.this.imageURLList.size();
                for (int i3 = 0; i3 < size2; i3++) {
                    if (!((LocalFile) HalfLayoutPreviewActivity.this.imageURLList.get(i3)).getOriginalData().equals(HalfLayoutPreviewActivity.this.mBitmapPath)) {
                        HalfLayoutPreviewActivity halfLayoutPreviewActivity = HalfLayoutPreviewActivity.this;
                        halfLayoutPreviewActivity.mBitmapPath = ((LocalFile) halfLayoutPreviewActivity.imageURLList.get(i3)).getOriginalData();
                        HalfLayoutPreviewActivity halfLayoutPreviewActivity2 = HalfLayoutPreviewActivity.this;
                        halfLayoutPreviewActivity2.mBitmap = halfLayoutPreviewActivity2.getPieceBitmapAfterScale(((LocalFile) halfLayoutPreviewActivity2.imageURLList.get(i3)).getOriginalData());
                    }
                    HalfLayoutPreviewActivity.this.pieces.add(HalfLayoutPreviewActivity.this.mBitmap);
                    if (HalfLayoutPreviewActivity.this.pieces.size() == size2) {
                        if (size < HalfLayoutPreviewActivity.this.puzzleLayout.getAreaCount()) {
                            for (int i4 = 0; i4 < HalfLayoutPreviewActivity.this.puzzleLayout.getAreaCount(); i4++) {
                                final int i5 = i4 % size2;
                                HalfLayoutPreviewActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.LoadImageTask.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        HalfLayoutPreviewActivity.this.binding.previewView.addPiece(HalfLayoutPreviewActivity.this.pieces.get(i5));
                                    }
                                });
                            }
                        } else {
                            HalfLayoutPreviewActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.LoadImageTask.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    HalfLayoutPreviewActivity.this.binding.previewView.addPieces(HalfLayoutPreviewActivity.this.pieces);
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
                HalfLayoutPreviewActivity.this.binding.previewView.refreshView();
                new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.LoadImageTask.3
                    @Override // java.lang.Runnable
                    public void run() {
                        MyProgressUtil.hideProgress();
                    }
                }, 600L);
            } else {
                HalfLayoutPreviewActivity halfLayoutPreviewActivity = HalfLayoutPreviewActivity.this;
                ToastUtil.showToast(halfLayoutPreviewActivity, halfLayoutPreviewActivity.getString(R.string.image_processing_failure));
                MyProgressUtil.hideProgress();
            }
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            MyProgressUtil.showProgress(HalfLayoutPreviewActivity.this);
        }
    }

    public Bitmap getCroplineBg(String str, int i) {
        str.hashCode();
        return BitmapFactory.decodeResource(getResources(), !str.equals(ExifInterface.GPS_MEASUREMENT_2D) ? !str.equals("4") ? 0 : R.drawable.image_half_4_25x35 : R.drawable.image_half_2_35x45);
    }

    private void initBiLi(int i) {
        this.puzzleviewPiecePadding = 5;
        if (i == 2535) {
            this.bi = 1.4f;
        } else {
            if (i != 3545) {
                return;
            }
            this.bi = 1.2857143f;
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
        return mergeBitmap(puzzleView.getHalfPuzzleView(900, 900, Bitmap.Config.ARGB_8888, getPrintScale((int) puzzleView.getBounds().width(), printType)), bitmap);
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
        if (imageDiff.equals(ExifInterface.GPS_MEASUREMENT_2D)) {
            this.templateList.add(Integer.valueOf(R.mipmap.half_icon_num1_2));
            this.type = 1;
            this.pieceSize = 2;
            this.themeId = 7;
        } else if (imageDiff.equals("4")) {
            this.templateList.add(Integer.valueOf(R.mipmap.half_icon_num1_4));
            this.type = 1;
            this.pieceSize = 4;
            this.themeId = 10;
        }
        this.mRecycleAdapter = new DocumentBottomAdapter(this, this.templateList);
        this.binding.documentPreviewRecycle.setAdapter(this.mRecycleAdapter);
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                SavePreviewStateSingleton.getInstance().setImageList(HalfLayoutPreviewActivity.this.imageURLList);
                if (ActivityStackManager.getInstance().checkActivity(UndeterminedPhotosActivity.class)) {
                    ActivityStackManager.getInstance().finishToActivity(UndeterminedPhotosActivity.class, true);
                    return;
                }
                Intent intent = new Intent(HalfLayoutPreviewActivity.this, (Class<?>) UndeterminedPhotosActivity.class);
                intent.putExtra("classType", HalfLayoutPreviewActivity.mClass);
                HalfLayoutPreviewActivity.this.startActivity(intent);
                HalfLayoutPreviewActivity.this.finish();
            }
        });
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
        Log.i("HalfLayoutPreviewActivity", "Ondetory");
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
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                Intent intent = new Intent(HalfLayoutPreviewActivity.this, (Class<?>) MainActivity.class);
                intent.addFlags(268435456);
                HalfLayoutPreviewActivity.this.startActivity(intent);
                HalfLayoutPreviewActivity.this.finish();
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
            } else if (i2 != 3545) {
                i3 = 900;
                i = 900;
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
}
