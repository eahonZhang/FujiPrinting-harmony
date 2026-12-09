package com.asdc.fushi.ui.sdcardprint;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.base.ActivityStackManager;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.print.hiti.ErrorCheck;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.album.LocalAlbumActivity;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity;
import com.asdc.fushi.utils.ScreenUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.printercommand.Job;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class SDAlbumDetail extends BaseActivity implements View.OnClickListener {
    private static ArrayList<Job> picIdList;
    private MyAdapter adapter;
    private int albumId;
    Animation animation;
    private List<LocalFile> checkedItems;
    private TextView finish;
    private String folderName;
    private List<LocalFile> mAdapterData;
    private String mClasss;
    private int mPuzzleNumber;
    private PHPrinterManager phPrinterManager;
    private TextView processText;
    private View progress;
    private LinearLayout progressLayout;
    private RecyclerView recyclerView;
    private Socket socket;
    private int themeId;
    private TextView title;
    public static ArrayList<Job> thumbList = new ArrayList<>();
    public static String print_type_key = "printType";
    public static String print_type_value = "sd";
    private static Map<String, List<Job>> loadImageRecord = new HashMap();
    private SDImageHelper helper = SDImageHelper.getInstance();
    private Map<Integer, Integer> picIdMap = new HashMap();
    private List<Job> originalJob = new ArrayList();
    private PrintCallBack printCallBack = new PrintCallBack();
    private List<LocalFile> mListData = new ArrayList();
    private String TAG = "SDAlbumDetail";
    private List<Job> selectJobs = new ArrayList();
    private boolean noThumbGetOriginal = false;
    private boolean isGettingImage = false;
    private int currentJobIndex = 0;
    private boolean isGettingOrigiImage = false;
    private List<String> imageSelectEnable = new ArrayList();
    private int temp = -1;

    static /* synthetic */ int access$1904(SDAlbumDetail sDAlbumDetail) {
        int i = sDAlbumDetail.currentJobIndex + 1;
        sDAlbumDetail.currentJobIndex = i;
        return i;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().addFlags(128);
        setContentView(R.layout.local_album_detail);
        initViews();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        if (this.isGettingOrigiImage || this.isGettingImage) {
            return;
        }
        if (this.helper.getFolderMap().size() == 0) {
            Log.e(this.TAG, "helper.getFolderMap().size() == 0");
            finish();
            return;
        }
        List<LocalFile> checkedItems = this.helper.getCheckedItems();
        this.checkedItems = checkedItems;
        checkedItems.clear();
        SDImageHelper.getInstance().setResultOk(false);
        LocalImageHelper.getInstance().setResultOk(false);
        startGetSDPic();
    }

    private void initViews() {
        this.title = (TextView) findViewById(R.id.top_title);
        this.finish = (TextView) findViewById(R.id.top_next);
        this.recyclerView = (RecyclerView) findViewById(R.id.album_detail_gridview);
        this.progressLayout = (LinearLayout) findViewById(R.id.pic_progress);
        this.progress = findViewById(R.id.progress_bar);
        this.processText = (TextView) findViewById(R.id.progress_text);
        this.title.setVisibility(8);
        this.finish.setVisibility(0);
        this.finish.setOnClickListener(this);
        this.finish.setEnabled(true);
        this.mClasss = getIntent().getStringExtra("classType");
        this.mPuzzleNumber = getIntent().getIntExtra("puzzlenum", 0);
        this.themeId = getIntent().getIntExtra("themeId", 0);
        String stringExtra = getIntent().getStringExtra(FunctionConstant.LOCAL_FOLDER_NAME);
        this.folderName = stringExtra;
        this.title.setText(stringExtra);
        this.phPrinterManager = PHPrinterManager.getInstance(this);
        int windowWidth = ScreenUtil.getInstance(this).getWindowWidth();
        ScreenUtil.getInstance(this).getWindowHeight();
        int i = (windowWidth - 10) / 3;
        initAdatper();
    }

    private void initAdatper() {
        this.mAdapterData = new ArrayList();
        MyAdapter myAdapter = new MyAdapter(this, this.mAdapterData);
        this.adapter = myAdapter;
        this.recyclerView.setAdapter(myAdapter);
    }

    private boolean getOriginalImage(List<Job> list) {
        this.noThumbGetOriginal = false;
        this.isGettingOrigiImage = true;
        this.progressLayout.setVisibility(0);
        this.animation = AnimationUtils.loadAnimation(this, R.anim.rotate_loading);
        this.processText.setText(getString(R.string.sd_pic_loading_original));
        this.progress.startAnimation(this.animation);
        while (list.size() > 0 && list.get(0).getPhotoPath() != null && !list.get(0).getPhotoPath().equals("")) {
            this.originalJob.add(list.get(0));
            this.selectJobs.remove(0);
        }
        if (list.size() > 0) {
            this.phPrinterManager.stopCommand();
            this.phPrinterManager.restart();
            this.isGettingImage = true;
            this.phPrinterManager.getOriginalImage(list.get(0));
            this.selectJobs.remove(0);
        } else {
            this.mListData = originalJobToFile(this.originalJob);
            this.isGettingOrigiImage = false;
            jumpToNextActivity();
        }
        return true;
    }

    private void startGetSDPicCheck() {
        this.phPrinterManager.checkSdCardPlugged("startGetSDPic");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startGetSDPic() {
        this.currentJobIndex = 0;
        this.isGettingImage = true;
        this.progressLayout.setVisibility(0);
        Animation loadAnimation = AnimationUtils.loadAnimation(this, R.anim.rotate_loading);
        this.animation = loadAnimation;
        this.progress.startAnimation(loadAnimation);
        this.processText.setText(getString(R.string.sd_pic_loading));
        this.finish.setEnabled(true);
        this.albumId = SDImageHelper.sdAlbumNameToId.get(this.folderName).intValue();
        this.phPrinterManager.restart();
        this.phPrinterManager.setCommandListener(this.printCallBack);
        List<Job> list = SDImageHelper.sdPicJobMap.get(Integer.valueOf(this.albumId));
        if (list == null || list.size() == 0) {
            this.phPrinterManager.getSDPicIDList(this.helper.getSdAlbumMap().get(Integer.valueOf(this.albumId)));
            return;
        }
        initAdapterData(list);
        while (true) {
            int size = list.size();
            int i = this.currentJobIndex;
            if (size <= i || list.get(i).getThumbnailPath() == null || list.get(this.currentJobIndex).getThumbnailPath().equals("")) {
                break;
            }
            updateSingleLocalFiles(list.get(this.currentJobIndex));
            this.currentJobIndex++;
        }
        int size2 = list.size();
        int i2 = this.currentJobIndex;
        if (size2 > i2) {
            this.phPrinterManager.getSDThumbnail(list.get(i2));
            return;
        }
        this.isGettingImage = false;
        this.progress.clearAnimation();
        this.progressLayout.setVisibility(8);
    }

    private boolean checkThumbJob() {
        List<LocalFile> list = this.helper.getFolderMap().get(this.folderName);
        if (list == null) {
            return false;
        }
        return SDImageHelper.sdAlbumMap.get(SDImageHelper.sdAlbumNameToId.get(this.folderName)).PhotoNumber == 1 ? list.size() == 1 && list.get(0).getOriginalData() != null : list.size() >= 2;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() == R.id.top_next && !this.isGettingOrigiImage) {
            this.selectJobs.clear();
            if (SDImageHelper.getInstance().getCheckedItems().size() == 0) {
                ToastUtil.showToast(this, getResources().getString(R.string.toast8));
                return;
            }
            if (SDImageHelper.getInstance().getCheckedItems().size() > 9 && !this.mClasss.equals(FunctionConstant.PuzzlePrint)) {
                ToastUtil.showToast(this, getResources().getString(R.string.toast9));
                return;
            }
            setSelectJob();
            if (checkImageMoreThan25()) {
                dialogImageMoreThan25();
            } else if (this.mClasss.equals(FunctionConstant.QuickPrint)) {
                getCurrentImage();
            } else {
                getOrigiImage();
            }
        }
    }

    private void getCurrentImage() {
        this.finish.setEnabled(false);
        this.phPrinterManager.stopCommand();
        this.progress.clearAnimation();
        LocalImageHelper.getInstance().setResultOk(true);
        initListData();
        this.originalJob.clear();
        this.isGettingImage = false;
        this.isGettingOrigiImage = false;
        this.progress.clearAnimation();
        this.progressLayout.setVisibility(8);
        Intent intent = new Intent(this, (Class<?>) UndeterminedPhotosActivity.class);
        intent.putExtra(print_type_key, print_type_value);
        Bundle bundle = new Bundle();
        bundle.putSerializable("list", (Serializable) this.mListData);
        bundle.putString("joblist", new Gson().toJson(this.selectJobs));
        intent.putExtras(bundle);
        intent.putExtra("classType", this.mClasss);
        intent.putExtra("puzzlenum", this.mPuzzleNumber);
        intent.putExtra("themeId", this.themeId);
        if (!this.mClasss.equals(FunctionConstant.IdcardPrint) && !this.mClasss.equals(FunctionConstant.PuzzlePrint)) {
            intent.addFlags(67108864);
        }
        startActivity(intent);
        this.mListData.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getOrigiImage() {
        this.finish.setEnabled(false);
        this.phPrinterManager.stopCommand();
        this.progress.clearAnimation();
        LocalImageHelper.getInstance().setResultOk(true);
        initListData();
        this.originalJob.clear();
        getOriginalImage(this.selectJobs);
    }

    private boolean checkImageMoreThan25() {
        for (int i = 0; i < this.selectJobs.size(); i++) {
            if (this.selectJobs.get(i).imageSize > 26214400) {
                return true;
            }
        }
        return false;
    }

    private void dialogImageMoreThan25() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        textView.setGravity(3);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        dialog.setContentView(inflate);
        textView.setText(R.string.dialog_image_more_25);
        dialog.show();
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.sdcardprint.SDAlbumDetail.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SDAlbumDetail.this.deletMoreThan25Job();
                if (SDAlbumDetail.this.selectJobs.size() > 0) {
                    SDAlbumDetail.this.getOrigiImage();
                }
                dialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.sdcardprint.SDAlbumDetail.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deletMoreThan25Job() {
        for (int i = 0; i < this.selectJobs.size(); i++) {
            if (this.selectJobs.get(i).imageSize > 26214400) {
                this.selectJobs.remove(i);
            }
        }
        if (this.selectJobs.size() == 0) {
            Toast.makeText(this, getString(R.string.toast63), 0).show();
        }
    }

    private void setSelectJob() {
        Iterator<LocalFile> it = SDImageHelper.getInstance().getCheckedItems().iterator();
        while (it.hasNext()) {
            Job job = SDImageHelper.picPathToJob.get(it.next().getOriginalData());
            if (job != null) {
                this.selectJobs.add(job);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void jumpToNextActivity() {
        this.phPrinterManager.stopCommand();
        this.isGettingImage = false;
        this.isGettingOrigiImage = false;
        this.progress.clearAnimation();
        this.progressLayout.setVisibility(8);
        if (this.mClasss.equals("photo")) {
            ActivityStackManager.getInstance().finishActivity(LocalAlbumActivity.class);
            setResult(-1);
        } else {
            Intent intent = new Intent(this, (Class<?>) UndeterminedPhotosActivity.class);
            intent.putExtra(print_type_key, print_type_value);
            Bundle bundle = new Bundle();
            bundle.putSerializable("list", (Serializable) this.mListData);
            bundle.putSerializable("joblist", (Serializable) this.selectJobs);
            intent.putExtras(bundle);
            intent.putExtra("imageType", "fileData");
            intent.putExtra("classType", this.mClasss);
            intent.putExtra("puzzlenum", this.mPuzzleNumber);
            intent.putExtra("themeId", this.themeId);
            if (!this.mClasss.equals(FunctionConstant.IdcardPrint) && !this.mClasss.equals(FunctionConstant.PuzzlePrint)) {
                intent.addFlags(67108864);
            }
            startActivity(intent);
        }
        this.temp = -1;
    }

    public void mBackClick(View view) {
        this.progress.clearAnimation();
        this.phPrinterManager.stopCommand();
        finish();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i != 4) {
            return false;
        }
        this.progress.clearAnimation();
        this.phPrinterManager.stopCommand();
        finish();
        return false;
    }

    private void initListData() {
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(SDImageHelper.getInstance().getCheckedItems());
        for (int i = 0; i < arrayList.size(); i++) {
            if (((LocalFile) arrayList.get(i)).getOriginalData() != null) {
                this.mListData.add((LocalFile) arrayList.get(i));
            } else {
                this.mListData.add((LocalFile) arrayList.get(i));
            }
        }
    }

    /* loaded from: classes.dex */
    public class MyAdapter extends RecyclerView.Adapter<ViewHolder> {
        private Context m_context;
        private List<LocalFile> paths;

        public MyAdapter(Context context, List<LocalFile> list) {
            this.m_context = context;
            this.paths = list;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return this.paths.size();
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            return new ViewHolder(LayoutInflater.from(this.m_context).inflate(R.layout.simple_sdcard_item, viewGroup, false));
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(ViewHolder viewHolder, int i) {
            int windowWidth = (ScreenUtil.getInstance(SDAlbumDetail.this).getWindowWidth() - 10) / 3;
            ViewGroup.LayoutParams layoutParams = viewHolder.imageView.getLayoutParams();
            layoutParams.width = windowWidth;
            layoutParams.height = windowWidth;
            viewHolder.imageView.setLayoutParams(layoutParams);
            viewHolder.imageView.setTag("image" + i);
            LocalFile localFile = this.paths.get(i);
            Glide.with((FragmentActivity) SDAlbumDetail.this).load("file://" + localFile.getOriginalData()).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(viewHolder.imageView);
            viewHolder.checkBox.setTag(localFile);
            if (!SDAlbumDetail.this.mClasss.equals(FunctionConstant.IdcardPrint)) {
                viewHolder.checkBox.setChecked(SDAlbumDetail.this.checkedItems.contains(localFile));
            } else {
                viewHolder.checkBox.setId(i);
                if (i == SDAlbumDetail.this.temp) {
                    viewHolder.checkBox.setChecked(true);
                } else {
                    viewHolder.checkBox.setChecked(false);
                }
            }
            final ImageView imageView = viewHolder.imageView;
            final CheckBox checkBox = viewHolder.checkBox;
            viewHolder.imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.sdcardprint.SDAlbumDetail.MyAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (SDAlbumDetail.this.imageSelectEnable.contains((String) imageView.getTag())) {
                        LocalFile localFile2 = (LocalFile) checkBox.getTag();
                        if (!checkBox.isChecked()) {
                            if (SDAlbumDetail.this.mClasss.equals(FunctionConstant.PuzzlePrint)) {
                                if (SDAlbumDetail.this.checkedItems.size() >= SDAlbumDetail.this.mPuzzleNumber) {
                                    ToastUtil.showToast(SDAlbumDetail.this, String.format(SDAlbumDetail.this.getResources().getString(R.string.toast742), String.valueOf(SDAlbumDetail.this.mPuzzleNumber)));
                                    return;
                                }
                            } else if (SDAlbumDetail.this.checkedItems.size() >= 9) {
                                ToastUtil.showToast(SDAlbumDetail.this, SDAlbumDetail.this.getResources().getString(R.string.toast74));
                                return;
                            }
                            checkBox.setChecked(true);
                            if (SDAlbumDetail.this.checkedItems.contains(localFile2)) {
                                return;
                            }
                            SDAlbumDetail.this.checkedItems.add(localFile2);
                            return;
                        }
                        checkBox.setChecked(false);
                        if (SDAlbumDetail.this.checkedItems.contains(localFile2)) {
                            SDAlbumDetail.this.checkedItems.remove(localFile2);
                        }
                    }
                }
            });
            viewHolder.checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.asdc.fushi.ui.sdcardprint.SDAlbumDetail.MyAdapter.2
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    CheckBox checkBox2;
                    LocalFile localFile2 = (LocalFile) compoundButton.getTag();
                    Log.d(SDAlbumDetail.this.TAG, "checkBox onCheckedChanged" + z);
                    if (!SDAlbumDetail.this.mClasss.equals(FunctionConstant.IdcardPrint)) {
                        if (!z) {
                            if (SDAlbumDetail.this.checkedItems.contains(localFile2)) {
                                SDAlbumDetail.this.checkedItems.remove(localFile2);
                                return;
                            }
                            return;
                        } else {
                            if (SDAlbumDetail.this.checkedItems.contains(localFile2)) {
                                return;
                            }
                            SDAlbumDetail.this.checkedItems.add(localFile2);
                            return;
                        }
                    }
                    if (z) {
                        if (SDAlbumDetail.this.temp != -1 && (checkBox2 = (CheckBox) SDAlbumDetail.this.findViewById(SDAlbumDetail.this.temp)) != null) {
                            checkBox2.setChecked(false);
                        }
                        SDAlbumDetail.this.temp = compoundButton.getId();
                        SDAlbumDetail.this.checkedItems.clear();
                        SDAlbumDetail.this.checkedItems.add(localFile2);
                        return;
                    }
                    SDAlbumDetail.this.checkedItems.clear();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: classes.dex */
        public class ViewHolder extends RecyclerView.ViewHolder {
            CheckBox checkBox;
            ImageView imageView;

            public ViewHolder(View view) {
                super(view);
                this.imageView = (ImageView) view.findViewById(R.id.imageView);
                this.checkBox = (CheckBox) view.findViewById(R.id.checkbox);
            }
        }

        public void setData(List<LocalFile> list) {
            this.paths = list;
            notifyDataSetChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initAdapterData(List<Job> list) {
        this.mAdapterData.clear();
        for (int i = 0; i < list.size(); i++) {
            this.mAdapterData.add(new LocalFile());
            this.picIdMap.put(Integer.valueOf(list.get(i).getThumbnailId()), Integer.valueOf(i));
        }
        this.adapter.setData(this.mAdapterData);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class PrintCallBack implements ICommand.IAlbum {
        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onCleanDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onEjectPaperJamDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IAlbum
        public void onGetAlbumIdListFinished(ArrayList<Job> arrayList) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetInfoResult(BasicCommand.InfoType infoType, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetPrinterStatusFinished(ICommand.JobStatus jobStatus, int i, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetUnCleanNumber(int i) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onSendPhotoFinished(int i, ICommand.Error error) {
        }

        private PrintCallBack() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onErrorResponse(ICommand.Error error, String str) {
            SDAlbumDetail.this.isGettingImage = false;
            PHPrinterManager.getInstance(SDAlbumDetail.this).stopCommand();
            String message = ErrorCheck.getMessage(SDAlbumDetail.this, str);
            Log.d(SDAlbumDetail.this.TAG, "PrintCallBack,onErrorResponse,error: " + error + " ,s: " + message);
            Toast.makeText(SDAlbumDetail.this, message, 1).show();
            SDAlbumDetail.this.progressLayout.setVisibility(8);
            SDAlbumDetail.this.progress.clearAnimation();
            SDAlbumDetail.this.phPrinterManager.stopCommand();
            SDAlbumDetail.this.finish();
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onShowWaitingDialog(boolean z) {
            Log.d(SDAlbumDetail.this.TAG, "PrintCallBack.onShowWaitingDialog: bRet: " + z);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onCheckSdCardPlugged(Job job, String str) {
            if (str.equals("startGetSDPic")) {
                SDAlbumDetail.this.startGetSDPic();
            }
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IAlbum
        public void onGetAlbumInfoFinished(Job job) {
            if (job == null) {
                Log.e(SDAlbumDetail.this.TAG, "PrintCallBack.onGetAlbumInfoFinished: job is null ");
                Toast.makeText(SDAlbumDetail.this, R.string.ERROR_PRINTER_UNKNOWN, 0).show();
                SDAlbumDetail.this.progressLayout.setVisibility(8);
                SDAlbumDetail.this.progress.clearAnimation();
                SDAlbumDetail.this.isGettingImage = false;
                SDAlbumDetail.this.phPrinterManager.stopCommand();
                SDAlbumDetail.this.finish();
                return;
            }
            SDAlbumDetail.thumbList.clear();
            SDAlbumDetail.this.phPrinterManager.getSDPicIDList(SDAlbumDetail.this.helper.getSdAlbumMap().get(Integer.valueOf(SDAlbumDetail.this.albumId)));
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onGetThumbnailIdListFinished(ArrayList<Job> arrayList) {
            int size = arrayList.size();
            ArrayList arrayList2 = new ArrayList();
            for (int i = 0; i < size; i++) {
                arrayList2.add(null);
            }
            for (int i2 = 0; i2 < arrayList.size(); i2++) {
                arrayList2.set((size - i2) - 1, arrayList.get(i2));
            }
            arrayList.clear();
            Iterator it = arrayList2.iterator();
            while (it.hasNext()) {
                arrayList.add((Job) it.next());
            }
            Log.d(SDAlbumDetail.this.TAG, "thumbId finished, ");
            Log.d(SDAlbumDetail.this.TAG, "PrintCallBack.onGetThumbnailIdListFinished: Thumbnail list size is  " + arrayList.size());
            if (SDImageHelper.sdPicJobMap.get(Integer.valueOf(SDAlbumDetail.this.albumId)) == null || SDImageHelper.sdPicJobMap.get(Integer.valueOf(SDAlbumDetail.this.albumId)).size() != arrayList.size()) {
                SDImageHelper.sdPicJobMap.put(Integer.valueOf(SDAlbumDetail.this.albumId), arrayList);
            }
            ArrayList unused = SDAlbumDetail.picIdList = arrayList;
            SDAlbumDetail.this.initAdapterData(arrayList);
            if (arrayList.size() > 0) {
                SDAlbumDetail.this.phPrinterManager.getSDThumbnail(SDImageHelper.sdPicJobMap.get(Integer.valueOf(SDAlbumDetail.this.albumId)).get(SDAlbumDetail.this.currentJobIndex));
            } else {
                SDAlbumDetail.this.isGettingImage = false;
                SDAlbumDetail.this.phPrinterManager.stopCommand();
                SDAlbumDetail.this.finish();
            }
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onGetThumbnailFinished(Job job, boolean z) {
            if (job == null) {
                Log.e(SDAlbumDetail.this.TAG, "PrintCallBack.onGetThumbnailFinished: job is null ");
                Toast.makeText(SDAlbumDetail.this, R.string.ERROR_PRINTER_UNKNOWN, 0).show();
                SDAlbumDetail.this.isGettingImage = false;
                SDAlbumDetail.this.phPrinterManager.stopCommand();
                SDAlbumDetail.this.finish();
                return;
            }
            if (!z) {
                SDAlbumDetail.this.noThumbGetOriginal = true;
                SDAlbumDetail.this.phPrinterManager.getOriginalImage(job);
                return;
            }
            SDAlbumDetail.thumbList.add(job);
            SDAlbumDetail.this.updataSinglePicAdapter(job);
            SDImageHelper.sdPicJobMap.get(Integer.valueOf(SDAlbumDetail.this.albumId)).set(SDAlbumDetail.this.currentJobIndex, job);
            if (SDImageHelper.sdPicJobMap.get(Integer.valueOf(SDAlbumDetail.this.albumId)).size() > SDAlbumDetail.access$1904(SDAlbumDetail.this)) {
                SDAlbumDetail.this.phPrinterManager.getSDThumbnail(SDImageHelper.sdPicJobMap.get(Integer.valueOf(SDAlbumDetail.this.albumId)).get(SDAlbumDetail.this.currentJobIndex));
                return;
            }
            SDAlbumDetail.this.isGettingImage = false;
            SDAlbumDetail.this.progressLayout.setVisibility(8);
            SDAlbumDetail.this.progress.clearAnimation();
            if (SDAlbumDetail.this.checkedItems.size() + SDImageHelper.getInstance().getCurrentSize() > 0) {
                SDAlbumDetail.this.finish.setEnabled(true);
            }
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onFetchImageRatio(float f) {
            Log.d(SDAlbumDetail.this.TAG, "onFetchImageRatio: " + f);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetOriginalImageFinished(Job job) {
            Log.d("imageSize", "*******************************************" + job.imageSize);
            if (SDAlbumDetail.this.noThumbGetOriginal) {
                SDAlbumDetail.this.noThumbGetOriginal = false;
                SDAlbumDetail.thumbList.add(job);
                SDAlbumDetail.this.updataSinglePicAdapter(job);
                job.setThumbnailPath(job.getPhotoPath());
                SDImageHelper.sdPicJobMap.get(Integer.valueOf(SDAlbumDetail.this.albumId)).set(SDAlbumDetail.this.currentJobIndex, job);
                if (SDImageHelper.sdPicJobMap.get(Integer.valueOf(SDAlbumDetail.this.albumId)).size() > SDAlbumDetail.access$1904(SDAlbumDetail.this)) {
                    SDAlbumDetail.this.phPrinterManager.getSDThumbnail(SDImageHelper.sdPicJobMap.get(Integer.valueOf(SDAlbumDetail.this.albumId)).get(SDAlbumDetail.this.currentJobIndex));
                    return;
                }
                SDAlbumDetail.this.isGettingImage = false;
                SDAlbumDetail.this.progressLayout.setVisibility(8);
                SDAlbumDetail.this.progress.clearAnimation();
                if (SDAlbumDetail.this.checkedItems.size() + SDImageHelper.getInstance().getCurrentSize() > 0) {
                    SDAlbumDetail.this.finish.setEnabled(true);
                    return;
                }
                return;
            }
            Log.d(SDAlbumDetail.this.TAG, "get original image when noThumbGetOriginal is false ");
            SDAlbumDetail.this.originalJob.add(job);
            while (SDAlbumDetail.this.selectJobs.size() >= 1 && ((Job) SDAlbumDetail.this.selectJobs.get(0)).getPhotoPath() != null && !((Job) SDAlbumDetail.this.selectJobs.get(0)).getPhotoPath().equals("")) {
                SDAlbumDetail.this.originalJob.add((Job) SDAlbumDetail.this.selectJobs.get(0));
                SDAlbumDetail.this.selectJobs.remove(0);
            }
            if (SDAlbumDetail.this.selectJobs.size() >= 1) {
                SDAlbumDetail.this.phPrinterManager.getOriginalImage((Job) SDAlbumDetail.this.selectJobs.get(0));
                SDAlbumDetail.this.selectJobs.remove(0);
                return;
            }
            SDAlbumDetail.this.recyclerView.setVisibility(0);
            SDAlbumDetail.this.progressLayout.setVisibility(8);
            SDAlbumDetail.this.progress.clearAnimation();
            SDAlbumDetail sDAlbumDetail = SDAlbumDetail.this;
            sDAlbumDetail.mListData = sDAlbumDetail.originalJobToFile(sDAlbumDetail.originalJob);
            if (SDAlbumDetail.this.mListData != null) {
                SDAlbumDetail.this.jumpToNextActivity();
            }
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onRecoveryFinished(Job job) {
            Log.d(SDAlbumDetail.this.TAG, "PrintCallBack.onRecoveryFinished");
        }
    }

    private void reverseJoblist(List<Job> list) {
        int size = list.size();
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < size; i++) {
            arrayList.add(null);
        }
        for (int i2 = 0; i2 < list.size(); i2++) {
            arrayList.add((size - i2) - 1, list.get(i2));
        }
        list.clear();
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            list.add((Job) it.next());
        }
    }

    private void setJob(Job job, Job job2) {
        job.setPhotoPath(job2.getPhotoPath());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updataSinglePicAdapter(Job job) {
        updateSingleLocalFiles(job);
    }

    public void copyFile(String str, String str2) {
        try {
            if (!new File(str).exists()) {
                return;
            }
            FileInputStream fileInputStream = new FileInputStream(str);
            FileOutputStream fileOutputStream = new FileOutputStream(str2);
            byte[] bArr = new byte[1444];
            int i = 0;
            while (true) {
                int read = fileInputStream.read(bArr);
                if (read != -1) {
                    i += read;
                    System.out.println(i);
                    fileOutputStream.write(bArr, 0, read);
                } else {
                    fileInputStream.close();
                    return;
                }
            }
        } catch (Exception e) {
            System.out.println(R.string.toast41);
            e.printStackTrace();
        }
    }

    private void updateSingleLocalFiles(Job job) {
        int intValue = this.picIdMap.get(Integer.valueOf(job.getThumbnailId())).intValue();
        LocalFile localFile = this.mAdapterData.get(intValue);
        if (job.getThumbnailPath() != null) {
            localFile.setOriginalData(job.getThumbnailPath());
        } else if (job.getPhotoPath() == null) {
            return;
        } else {
            localFile.setOriginalData(job.getPhotoPath());
        }
        localFile.setOrientation(0);
        this.mAdapterData.set(intValue, localFile);
        this.helper.getFolderMap().get(this.folderName).add(localFile);
        SDImageHelper.picPathToJob.put(localFile.getOriginalData(), job);
        String str = "file://" + localFile.getOriginalData();
        ImageView imageView = (ImageView) this.recyclerView.findViewWithTag("image" + intValue);
        this.imageSelectEnable.add("image" + intValue);
        if (imageView == null) {
            this.adapter.setData(this.mAdapterData);
        } else {
            Glide.with((FragmentActivity) this).load(str).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(imageView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<LocalFile> originalJobToFile(List<Job> list) {
        if (list == null) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        for (Job job : list) {
            if (job.getPhotoPath() != null && !job.getPhotoPath().equals("")) {
                LocalFile localFile = new LocalFile();
                localFile.setOriginalData(job.getPhotoPath());
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(job.getPhotoPath(), options);
                localFile.setWidth(options.outWidth);
                localFile.setHeight(options.outHeight);
                localFile.setOrientation(0);
                arrayList.add(localFile);
            }
        }
        return arrayList;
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
