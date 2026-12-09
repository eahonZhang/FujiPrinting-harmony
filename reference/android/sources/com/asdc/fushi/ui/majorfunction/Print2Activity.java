package com.asdc.fushi.ui.majorfunction;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.contans.PrinterMessage;
import com.asdc.fushi.databinding.ActivityPrintBinding;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.print.hannto.PsImagePrepress;
import com.asdc.fushi.print.hannto.PsImagePrepress2;
import com.asdc.fushi.print.hannto.model.PsPrinterJobInfo;
import com.asdc.fushi.print.hannto.model.PsPrinterPaperSize;
import com.asdc.fushi.print.hannto.model.PsPrinterStatus;
import com.asdc.fushi.ui.MainActivity;
import com.asdc.fushi.ui.adapter.Print2Adapter;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.template.BitmapSingleton;
import com.asdc.fushi.utils.DataCleanManager;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.FileUtils;
import com.asdc.fushi.utils.ImageUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.ShareDataLocal;
import com.asdc.fushi.utils.SharedPreferencesUtils;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.hannto.avocado.lib.SendFileListener;
import com.hannto.laser.HanntoError;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.Timer;
import java.util.TimerTask;
import net.bither.util.NativeUtil;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class Print2Activity extends BaseActivity implements View.OnClickListener, RadioGroup.OnCheckedChangeListener {
    private String ProductName;
    ActivityPrintBinding binding;
    private ArrayList<Integer> copiesList;
    private ArrayList<Integer> jobIdList;
    private ArrayList<String> jobIdStringList;
    private ShareDataLocal local;
    private Print2Adapter mAdapter;
    private String mClass;
    private ArrayList<String> mDateList;
    private Dialog mDialog;
    private List<LocalFile> mImageList;
    private Timer mJobTimer;
    private TimerTask mJobTimerTask;
    private PSPrinterManager mPSPrinterManager;
    private SendFileListener mSendFileListener;
    private ShareDataLocal mShareDataLocal;
    private Timer mTimer;
    private TimerTask mTimerTask;
    private ArrayList<String> mlist;
    private Properties prop;
    int totalcopies;
    String TAG = "Print2Activity";
    int copies = 1;
    private boolean isText = false;
    private boolean isHOD = false;
    private boolean isAddDate = false;
    private boolean isPrinterPrepared = false;
    private final Object printLock = new Object();
    private int printedNum = 0;
    private int printedNumOld = 0;
    private boolean isPrinting = false;
    private boolean isSendingStatusUpdata = false;
    private int curPrintFinishedIndex = 0;
    private int mImageListCount = 0;
    private boolean isPrintTemplate = false;
    private List<String> imageDataList = null;
    private int showNumber = 0;
    private int connectTimeOutNumber = 0;
    private Handler handler = new Handler() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.18
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 0) {
                Print2Activity.this.startAnimation();
                Print2Activity.this.startPrintPhoto();
            } else {
                if (i != 1) {
                    return;
                }
                Print2Activity.this.binding.sendSheets.setText(message.obj.toString());
            }
        }
    };
    private Dialog printerErrorDialog = null;

    static /* synthetic */ int access$1508(Print2Activity print2Activity) {
        int i = print2Activity.connectTimeOutNumber;
        print2Activity.connectTimeOutNumber = i + 1;
        return i;
    }

    static /* synthetic */ int access$1712(Print2Activity print2Activity, int i) {
        int i2 = print2Activity.printedNum + i;
        print2Activity.printedNum = i2;
        return i2;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().addFlags(128);
        this.binding = (ActivityPrintBinding) DataBindingUtil.setContentView(this, R.layout.activity_print);
        EventBus.getDefault().register(this);
        this.mImageList = (List) getIntent().getSerializableExtra("list");
        this.mDateList = getIntent().getStringArrayListExtra("datelist");
        this.copiesList = getIntent().getIntegerArrayListExtra("integerlist");
        this.mClass = getIntent().getStringExtra("classType");
        this.mShareDataLocal = ShareDataLocal.getInstance(this);
        this.mPSPrinterManager = PSPrinterManager.getInstance();
        initPrintSDK();
        ShareDataLocal shareDataLocal = ShareDataLocal.getInstance(this);
        this.local = shareDataLocal;
        this.ProductName = shareDataLocal.getSerialNumber();
        getPathList();
        initView();
        this.showNumber = 0;
        this.prop = new Properties();
    }

    private void initPrintSDK() {
        this.jobIdList = new ArrayList<>();
        this.jobIdStringList = new ArrayList<>();
        this.mSendFileListener = new SendFileListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.1
            @Override // com.hannto.avocado.lib.SendFileListener
            public void onCreated(boolean z, JSONObject jSONObject, HanntoError hanntoError) {
                String str = ",isSuccess=" + z;
                if (jSONObject != null) {
                    str = str + ",response=" + jSONObject.toString();
                }
                if (hanntoError != null) {
                    str = str + ",error=" + hanntoError.getMessage();
                }
                Log.d(Print2Activity.this.TAG, "sendFileListener onCreated = " + str);
                if (jSONObject == null) {
                    Print2Activity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Print2Activity.this.stopDeviceStatusTimerEvent();
                            Print2Activity.this.resetViewEnable(false);
                            Print2Activity.this.cancleAnimation();
                            Print2Activity.this.binding.printState.setText(Print2Activity.this.getString(R.string.send_file_failure));
                        }
                    });
                }
                if (z) {
                    Print2Activity.this.binding.printState.setText(R.string.sending);
                    try {
                        if (jSONObject.has("result")) {
                            int i = jSONObject.getJSONObject("result").getInt("job_id");
                            Log.d(Print2Activity.this.TAG, "jobid = " + i);
                            Print2Activity.this.jobIdList.add(Integer.valueOf(i));
                            Print2Activity.this.jobIdStringList.add(String.valueOf(i));
                        } else if (jSONObject.has("error")) {
                            Print2Activity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.1.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    Print2Activity.this.stopDeviceStatusTimerEvent();
                                    Print2Activity.this.resetViewEnable(false);
                                    Print2Activity.this.cancleAnimation();
                                    Print2Activity.this.binding.printState.setText(Print2Activity.this.getString(R.string.send_file_failure));
                                }
                            });
                        }
                        return;
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Print2Activity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.1.3
                            @Override // java.lang.Runnable
                            public void run() {
                                Print2Activity.this.stopDeviceStatusTimerEvent();
                                Print2Activity.this.resetViewEnable(false);
                                Print2Activity.this.cancleAnimation();
                                Print2Activity.this.binding.printState.setText(Print2Activity.this.getString(R.string.send_file_failure));
                            }
                        });
                        return;
                    }
                }
                Print2Activity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.1.4
                    @Override // java.lang.Runnable
                    public void run() {
                        Print2Activity.this.stopDeviceStatusTimerEvent();
                        Print2Activity.this.resetViewEnable(false);
                        Print2Activity.this.cancleAnimation();
                        Print2Activity.this.binding.printState.setText(Print2Activity.this.getString(R.string.send_file_failure));
                    }
                });
            }

            @Override // com.hannto.avocado.lib.SendFileListener
            public void onProgressChange(boolean z, int i, HanntoError hanntoError) {
                Log.d(Print2Activity.this.TAG, "文件传输中isSuccess = " + z + " progress = " + i);
            }

            @Override // com.hannto.avocado.lib.SendFileListener
            public void onFinished(boolean z, HanntoError hanntoError) {
                Log.d(Print2Activity.this.TAG, "文件传输结束 isSuccess = " + z);
                if (z) {
                    if (Print2Activity.this.isPrintTemplate) {
                        FileUtils.deleteFile((String) Print2Activity.this.imageDataList.get(0));
                    }
                    synchronized (Print2Activity.this.imageDataList) {
                        if (Print2Activity.this.imageDataList.size() > 0) {
                            Print2Activity.this.imageDataList.remove(0);
                        } else {
                            Print2Activity.this.binding.printState.setText(R.string.send_complete);
                        }
                    }
                    Print2Activity.this.startDeviceStatusTimerEvent();
                    Print2Activity.this.startJobTimerEvent();
                    return;
                }
                Print2Activity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.1.5
                    @Override // java.lang.Runnable
                    public void run() {
                        Print2Activity.this.stopDeviceStatusTimerEvent();
                        Print2Activity.this.resetViewEnable(false);
                        Print2Activity.this.cancleAnimation();
                        Print2Activity.this.binding.printState.setText(Print2Activity.this.getString(R.string.send_file_failure));
                    }
                });
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmPrinterConnected() {
        Log.d(this.TAG, "打印机未连接");
        this.mPSPrinterManager.discoverWlanDevice(this);
    }

    /* renamed from: com.asdc.fushi.ui.majorfunction.Print2Activity$26, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass26 {
        static final /* synthetic */ int[] $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type;

        static {
            int[] iArr = new int[PrinterMessage.Type.values().length];
            $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type = iArr;
            try {
                iArr[PrinterMessage.Type.PRINTER_DISCONNECT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.PRINTER_CONNECT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.FIND_PRINTER_NO.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.FIND_PRINTER_ONLY.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[PrinterMessage.Type.FIND_PRINTER_MORE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
        }
    }

    public void onEventMainThread(PrinterMessage printerMessage) {
        MyProgressUtil.hideProgress();
        int i = AnonymousClass26.$SwitchMap$com$asdc$fushi$contans$PrinterMessage$Type[printerMessage.type.ordinal()];
        if (i == 1) {
            Log.d(this.TAG, "PRINTER_DISCONNECT  isPrinting = false");
            this.binding.printState.setText(R.string.printer_abnormal);
            stopJobTimerEvent();
            resetViewEnable(false);
            cancleAnimation();
            ToastUtil.showToast(this, getString(R.string.printer_connection_state_off_tip));
            return;
        }
        if (i != 2) {
            if (i != 3) {
                if (i != 5) {
                    return;
                }
                showWlanDeviceList();
                return;
            } else {
                Log.d(this.TAG, "FIND_PRINTER_NO isPrinting = false");
                resetViewEnable(false);
                cancleAnimation();
                ToastUtil.showToast(this, getString(R.string.toast39));
                return;
            }
        }
        Log.d(this.TAG, "onEventMainThread PRINTER_CONNECT");
        ToastUtil.showToast(this, getString(R.string.printer_connection_state_on));
        Log.d(this.TAG, "isPrinting = " + this.isPrinting);
        if (this.isPrinting) {
            if (this.mShareDataLocal.getPrinterType() == 21) {
                checkPrinterPaperSize();
            } else {
                startPrint();
            }
        }
    }

    private void recConnectWlanDevice() {
        if (this.mDialog != null && !isFinishing() && !isDestroyed()) {
            this.mDialog.dismiss();
            this.mDialog = null;
        }
        if (this.printerErrorDialog != null && !isFinishing() && !isDestroyed()) {
            this.printerErrorDialog.dismiss();
            this.printerErrorDialog = null;
        }
        this.mDialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
        layoutParams.height = -2;
        textView.setLayoutParams(layoutParams);
        textView.setGravity(3);
        View findViewById = inflate.findViewById(R.id.line);
        Button button = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        inflate.findViewById(R.id.dialog_cancle).setVisibility(8);
        inflate.findViewById(R.id.dialog_comfirm).setVisibility(8);
        findViewById.setVisibility(8);
        button.setText(R.string.switch_printer);
        button.setVisibility(0);
        textView.setText(R.string.printer_connection_state_off_tip);
        this.mDialog.setContentView(inflate);
        if (!isFinishing() && !isDestroyed()) {
            this.mDialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Print2Activity.this.mDialog.dismiss();
                Print2Activity.this.confirmPrinterConnected();
            }
        });
        Dialog dialog = this.mDialog;
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        WindowManager.LayoutParams attributes = this.mDialog.getWindow().getAttributes();
        attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
        attributes.height = -2;
        this.mDialog.getWindow().setAttributes(attributes);
    }

    private void showNoWlanDevice() {
        if (this.mDialog != null && !isFinishing() && !isDestroyed()) {
            this.mDialog.dismiss();
            this.mDialog = null;
        }
        if (this.printerErrorDialog != null && !isFinishing() && !isDestroyed()) {
            this.printerErrorDialog.dismiss();
            this.printerErrorDialog = null;
        }
        this.mDialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_device_list_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
        layoutParams.height = -2;
        textView.setLayoutParams(layoutParams);
        textView.setGravity(3);
        View findViewById = inflate.findViewById(R.id.line);
        Button button = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        inflate.findViewById(R.id.dialog_cancle).setVisibility(8);
        inflate.findViewById(R.id.dialog_comfirm).setVisibility(8);
        findViewById.setVisibility(8);
        button.setText(R.string.switch_printer);
        button.setVisibility(0);
        textView.setText(R.string.printer_connection_state_off_tip);
        this.mDialog.setContentView(inflate);
        if (!isFinishing() && !isDestroyed()) {
            this.mDialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Print2Activity.this.mDialog.dismiss();
                Print2Activity.this.mPSPrinterManager.discoverWlanDevice(Print2Activity.this);
            }
        });
        Dialog dialog = this.mDialog;
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        WindowManager.LayoutParams attributes = this.mDialog.getWindow().getAttributes();
        attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
        attributes.height = -2;
        this.mDialog.getWindow().setAttributes(attributes);
    }

    private void showWlanDeviceList() {
        PSPrinterManager pSPrinterManager = this.mPSPrinterManager;
        if (pSPrinterManager == null || pSPrinterManager.getServiceInfoList() == null) {
            return;
        }
        if (this.mDialog != null && !isFinishing() && !isDestroyed()) {
            this.mDialog.dismiss();
            this.mDialog = null;
        }
        int size = this.mPSPrinterManager.getServiceInfoList().size();
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.printer_list));
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, android.R.layout.simple_selectable_list_item);
        for (int i = 0; i < size; i++) {
            arrayAdapter.add(this.mPSPrinterManager.getServiceInfoList().get(i).getServiceName());
        }
        builder.setAdapter(arrayAdapter, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                Print2Activity.this.mPSPrinterManager.setNsdService(Print2Activity.this.mPSPrinterManager.getServiceInfoList().get(i2));
                Print2Activity.this.mPSPrinterManager.connectWlanDevice();
                Print2Activity.this.mDialog.dismiss();
            }
        });
        this.mDialog = builder.create();
        if (!isFinishing() && !isDestroyed()) {
            this.mDialog.show();
        }
        Dialog dialog = this.mDialog;
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        WindowManager.LayoutParams attributes = this.mDialog.getWindow().getAttributes();
        attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
        attributes.height = -2;
        this.mDialog.getWindow().setAttributes(attributes);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startDeviceStatusTimerEvent() {
        if (this.mTimer == null || this.mTimerTask == null) {
            this.mTimer = new Timer();
            TimerTask timerTask = new TimerTask() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.5
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    Log.d(Print2Activity.this.TAG, "mTimerTask run");
                    Print2Activity.this.getPrinterStatus();
                }
            };
            this.mTimerTask = timerTask;
            this.mTimer.schedule(timerTask, 20L, 3000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopDeviceStatusTimerEvent() {
        Log.d(this.TAG, "stopDeviceStatusTimerEvent");
        Timer timer = this.mTimer;
        if (timer != null) {
            timer.cancel();
        }
        TimerTask timerTask = this.mTimerTask;
        if (timerTask != null) {
            timerTask.cancel();
        }
        this.mTimer = null;
        this.mTimerTask = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startJobTimerEvent() {
        stopJobTimerEvent();
        this.mJobTimer = new Timer();
        TimerTask timerTask = new TimerTask() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.6
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                Log.d(Print2Activity.this.TAG, "mJobTimerTask run");
                Print2Activity.this.getPrinterJobInfo();
            }
        };
        this.mJobTimerTask = timerTask;
        this.mJobTimer.schedule(timerTask, 100L, 3000L);
    }

    private void stopJobTimerEvent() {
        Timer timer = this.mJobTimer;
        if (timer != null) {
            timer.cancel();
        }
        TimerTask timerTask = this.mJobTimerTask;
        if (timerTask != null) {
            timerTask.cancel();
        }
        this.mJobTimer = null;
        this.mJobTimerTask = null;
    }

    private void postDelayJobEvent() {
        new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.7
            @Override // java.lang.Runnable
            public void run() {
                Print2Activity.this.getPrinterJobInfo();
            }
        }, 100L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getPrinterStatus() {
        this.mPSPrinterManager.getDeviceStatus(new PSPrinterManager.DeviceStatusRequestListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.8
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // com.asdc.fushi.print.hannto.PSPrinterManager.DeviceStatusRequestListener
            public void onResponse(boolean z, PsPrinterStatus psPrinterStatus, String str) {
                char c;
                if (z) {
                    String category = psPrinterStatus.getCategory();
                    switch (category.hashCode()) {
                        case 109935:
                            if (category.equals("off")) {
                                c = 4;
                                break;
                            }
                            c = 65535;
                            break;
                        case 3227604:
                            if (category.equals("idle")) {
                                c = 0;
                                break;
                            }
                            c = 65535;
                            break;
                        case 96784904:
                            if (category.equals("error")) {
                                c = 2;
                                break;
                            }
                            c = 65535;
                            break;
                        case 109522647:
                            if (category.equals("sleep")) {
                                c = 3;
                                break;
                            }
                            c = 65535;
                            break;
                        case 422194963:
                            if (category.equals("processing")) {
                                c = 1;
                                break;
                            }
                            c = 65535;
                            break;
                        case 1322600262:
                            if (category.equals("updating")) {
                                c = 5;
                                break;
                            }
                            c = 65535;
                            break;
                        default:
                            c = 65535;
                            break;
                    }
                    if (c == 1) {
                        Print2Activity.this.binding.printState.setText(R.string.printing);
                    }
                    if (psPrinterStatus.getError() != 0) {
                        Print2Activity.this.stopDeviceStatusTimerEvent();
                        Print2Activity.this.dealPrinterError(psPrinterStatus.getError());
                        Print2Activity.this.resetViewEnable(false);
                        Print2Activity.this.cancleAnimation();
                    }
                    Print2Activity.this.connectTimeOutNumber = 0;
                    return;
                }
                if ("获取信息超时".equals(str.trim())) {
                    Print2Activity.access$1508(Print2Activity.this);
                }
                if (Print2Activity.this.connectTimeOutNumber >= 50) {
                    Print2Activity.this.mPSPrinterManager.isConnecting = false;
                    Print2Activity.this.mPSPrinterManager.disconnectWlan();
                    String string = Print2Activity.this.getString(R.string.printer_connect_error);
                    Print2Activity print2Activity = Print2Activity.this;
                    print2Activity.onPrinterErrorDialog(1, string, print2Activity.getString(R.string.understand_the_message));
                    Print2Activity.this.binding.printState.setText(R.string.printer_abnormal);
                    Print2Activity.this.resetViewEnable(false);
                    Print2Activity.this.cancleAnimation();
                    Print2Activity.this.connectTimeOutNumber = 0;
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getPrinterJobInfo() {
        if (this.jobIdList.size() > 0) {
            this.mPSPrinterManager.getJobInfo(this.jobIdList, new PSPrinterManager.JobInfoRequestListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.9
                /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
                /* JADX WARN: Code restructure failed: missing block: B:23:0x005e, code lost:
                
                    switch(r6) {
                        case 0: goto L46;
                        case 1: goto L43;
                        case 2: goto L32;
                        case 3: goto L46;
                        default: goto L64;
                    };
                 */
                /* JADX WARN: Code restructure failed: missing block: B:24:0x0063, code lost:
                
                    r7.this$0.jobIdList.remove(java.lang.Integer.valueOf(r2.getJob_id()));
                    r7.this$0.jobIdStringList.remove(java.lang.String.valueOf(r2.getJob_id()));
                 */
                /* JADX WARN: Code restructure failed: missing block: B:25:0x008b, code lost:
                
                    if (r7.this$0.imageDataList == null) goto L37;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:27:0x0097, code lost:
                
                    if (r7.this$0.imageDataList.size() <= 0) goto L37;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:28:0x0099, code lost:
                
                    r7.this$0.handler.sendEmptyMessage(0);
                 */
                /* JADX WARN: Code restructure failed: missing block: B:29:0x00a2, code lost:
                
                    com.asdc.fushi.ui.majorfunction.Print2Activity.access$1712(r7.this$0, r2.getPrt_copies());
                 */
                /* JADX WARN: Code restructure failed: missing block: B:30:0x00b1, code lost:
                
                    if (r7.this$0.mlist == null) goto L42;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:32:0x00bd, code lost:
                
                    if (r7.this$0.mlist.size() <= 0) goto L42;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:33:0x00bf, code lost:
                
                    r7.this$0.mImageList.remove(0);
                    r7.this$0.copiesList.remove(0);
                    r7.this$0.mlist.remove(0);
                 */
                /* JADX WARN: Code restructure failed: missing block: B:34:0x00da, code lost:
                
                    r7.this$0.mAdapter.setData(r7.this$0.mlist, r7.this$0.copiesList);
                    r7.this$0.binding.sendSheets.setText(r7.this$0.printedNum + "/" + r7.this$0.totalcopies);
                    r1 = true;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:37:0x0116, code lost:
                
                    r7.this$0.binding.printState.setText(com.asdc.fushi.R.string.printing);
                 */
                /* JADX WARN: Code restructure failed: missing block: B:38:0x0126, code lost:
                
                    if (r2.getCopies() <= 1) goto L61;
                 */
                /* JADX WARN: Code restructure failed: missing block: B:39:0x0128, code lost:
                
                    r2 = ((r7.this$0.printedNum + r2.getPrt_copies()) - 1) + "/" + r7.this$0.totalcopies;
                    r3 = new android.os.Message();
                    r3.what = 1;
                    r3.obj = r2;
                    r7.this$0.handler.sendMessage(r3);
                 */
                /* JADX WARN: Code restructure failed: missing block: B:42:0x015d, code lost:
                
                    r7.this$0.jobIdList.remove(java.lang.Integer.valueOf(r2.getJob_id()));
                    r7.this$0.jobIdStringList.remove(java.lang.String.valueOf(r2.getJob_id()));
                 */
                @Override // com.asdc.fushi.print.hannto.PSPrinterManager.JobInfoRequestListener
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                */
                public void onResponse(boolean z, PsPrinterJobInfo[] psPrinterJobInfoArr) {
                    boolean z2;
                    if (z) {
                        z2 = false;
                        for (int i = 0; i < psPrinterJobInfoArr.length; i++) {
                            PsPrinterJobInfo psPrinterJobInfo = psPrinterJobInfoArr[i];
                            if (Print2Activity.this.jobIdStringList.contains(String.valueOf(psPrinterJobInfo.getJob_id()))) {
                                String job_state = psPrinterJobInfo.getJob_state();
                                job_state.hashCode();
                                char c = 65535;
                                switch (job_state.hashCode()) {
                                    case -1194777649:
                                        if (job_state.equals("aborted")) {
                                            c = 0;
                                            break;
                                        }
                                        break;
                                    case -1166325227:
                                        if (job_state.equals("printing")) {
                                            c = 1;
                                            break;
                                        }
                                        break;
                                    case -673660814:
                                        if (job_state.equals("finished")) {
                                            c = 2;
                                            break;
                                        }
                                        break;
                                    case -123173735:
                                        if (job_state.equals("canceled")) {
                                            c = 3;
                                            break;
                                        }
                                        break;
                                }
                            }
                        }
                    } else {
                        z2 = false;
                    }
                    if (Print2Activity.this.totalcopies != 0 && Print2Activity.this.printedNum == Print2Activity.this.totalcopies) {
                        Print2Activity.this.binding.printState.setText(R.string.print_completed);
                        Print2Activity.this.cancleAnimation();
                        Print2Activity.this.resetViewEnable(false);
                        Print2Activity.this.printDoneDialog();
                    }
                    Print2Activity print2Activity = Print2Activity.this;
                    print2Activity.photonum(print2Activity.printedNum - Print2Activity.this.printedNumOld);
                    Print2Activity print2Activity2 = Print2Activity.this;
                    print2Activity2.printedNumOld = print2Activity2.printedNum;
                    if (z2) {
                        Print2Activity.this.startJobTimerEvent();
                    }
                }
            });
        }
    }

    private void cancelJobList() {
        if (this.jobIdList.size() > 0) {
            for (int size = this.jobIdList.size() - 1; size >= 0; size--) {
                final Integer num = this.jobIdList.get(size);
                this.mPSPrinterManager.cancelJob(num.intValue(), new PSPrinterManager.BaseRequestListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.10
                    @Override // com.asdc.fushi.print.hannto.PSPrinterManager.BaseRequestListener
                    public void onResponse(boolean z, String str) {
                        Log.d(Print2Activity.this.TAG, "cancelJob isSuccess: " + z + ",t: " + str);
                        if (z) {
                            Print2Activity.this.jobIdList.remove(Integer.valueOf(num.intValue()));
                            Print2Activity.this.jobIdStringList.remove(String.valueOf(num));
                        }
                    }
                });
            }
        }
    }

    private void getPathList() {
        this.mlist = new ArrayList<>();
        Iterator<LocalFile> it = this.mImageList.iterator();
        while (it.hasNext()) {
            this.mlist.add(it.next().getOriginalData());
        }
    }

    private void setGridView() {
        int size = this.mlist.size();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        float f = displayMetrics.density;
        this.binding.printList.setLayoutParams(new LinearLayout.LayoutParams((int) (size * 104 * f), -1));
        this.binding.printList.setColumnWidth((int) (100 * f));
        this.binding.printList.setHorizontalSpacing(5);
        this.binding.printList.setStretchMode(0);
        this.binding.printList.setNumColumns(size);
        this.binding.printList.setAdapter((ListAdapter) this.mAdapter);
        this.binding.printState.setText(R.string.notprint);
    }

    private void initView() {
        this.binding.mainView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.11
            @Override // android.view.View.OnApplyWindowInsetsListener
            public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                return windowInsets.consumeSystemWindowInsets();
            }
        });
        this.totalcopies = 0;
        for (int i = 0; i < this.copiesList.size(); i++) {
            this.totalcopies += this.copiesList.get(i).intValue();
        }
        this.mImageListCount = this.mImageList.size();
        this.binding.print.setOnClickListener(this);
        this.binding.printTop.topRight.setOnClickListener(this);
        this.binding.add.setOnClickListener(this);
        this.binding.reduce.setOnClickListener(this);
        this.binding.photoSurface.setOnCheckedChangeListener(this);
        this.binding.fine.setOnClickListener(this);
        this.binding.normal.setOnClickListener(this);
        this.binding.fineQualityExplainImage.setOnClickListener(this);
        this.binding.printTop.topTitle.setText(R.string.print);
        this.binding.printTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Print2Activity.this.mBackClick(view);
            }
        });
        this.binding.printSheetsText.setText(String.valueOf(this.mImageListCount));
        this.binding.totalFiles.setText(String.valueOf(this.mImageListCount));
        this.binding.totalSheets.setText(String.valueOf(this.totalcopies));
        this.binding.sendSheets.setText("0/" + this.binding.totalSheets.getText().toString());
        setGridView();
        initShow();
        this.binding.addDateButton.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Print2Activity.this.binding.addDateButton.setSelected(!Print2Activity.this.binding.addDateButton.isSelected());
                Print2Activity print2Activity = Print2Activity.this;
                print2Activity.isAddDate = print2Activity.binding.addDateButton.isSelected();
            }
        });
        this.binding.layoutPhotoSurface.setVisibility(8);
        this.binding.layoutPhotoQuality.setVisibility(8);
        if (this.mPSPrinterManager.isPaperSizeHalf()) {
            this.binding.tvPagerSize.setText("3x3");
        }
    }

    private void initShow() {
        if (this.mClass.equals(FunctionConstant.QuickPrint)) {
            this.binding.scrollViewLayout.setVisibility(0);
            this.binding.scrollViewLayoutDivide.setVisibility(0);
            this.binding.printList.setVisibility(0);
            this.binding.quickPrintSettings.setVisibility(0);
        } else if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            this.binding.scrollViewLayout.setVisibility(0);
            this.binding.scrollViewLayoutDivide.setVisibility(0);
            this.binding.printList.setVisibility(0);
            this.binding.quickPrintSettings.setVisibility(8);
            this.binding.generalFiles.setVisibility(0);
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            this.binding.scrollViewLayout.setVisibility(8);
            this.binding.scrollViewLayoutDivide.setVisibility(8);
            this.binding.printList.setVisibility(0);
            this.binding.quickPrintSettings.setVisibility(0);
            this.binding.addDateLayout.setVisibility(8);
        } else {
            this.binding.scrollViewLayout.setVisibility(8);
            this.binding.scrollViewLayoutDivide.setVisibility(8);
            this.binding.printList.setVisibility(0);
            this.binding.quickPrintSettings.setVisibility(0);
            this.binding.addDateLayout.setVisibility(8);
        }
        Print2Adapter print2Adapter = new Print2Adapter(this, this.mlist, this.copiesList, this.mClass);
        this.mAdapter = print2Adapter;
        print2Adapter.setOnItemClickListener(new Print2Adapter.OnItemClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.13
            @Override // com.asdc.fushi.ui.adapter.Print2Adapter.OnItemClickListener
            public void onItemClick(int i) {
                Print2Activity.this.CancelSelect(i);
            }
        });
        this.binding.printList.setAdapter((ListAdapter) this.mAdapter);
    }

    public void CancelSelect(int i) {
        if (i == 0 && this.mlist.size() == 1) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast73));
            return;
        }
        this.mImageList.remove(i);
        this.mlist.remove(i);
        this.copiesList.remove(i);
        initView();
        this.mAdapter.setData(this.mlist, this.copiesList);
        if (20 - this.totalcopies >= this.mImageListCount) {
            this.binding.add.setImageResource(R.mipmap.edit_add);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetViewEnable(boolean z) {
        this.isPrinting = z;
        Log.d(this.TAG, "resetViewEnable isPrinting = " + this.isPrinting);
        if (this.isPrinting) {
            this.binding.smooth.setEnabled(false);
            this.binding.fine.setEnabled(false);
            this.binding.normal.setEnabled(false);
            this.binding.suede.setEnabled(false);
            this.binding.print.setEnabled(false);
            this.binding.add.setEnabled(false);
            this.binding.reduce.setEnabled(false);
            this.binding.addDateButton.setEnabled(false);
            this.binding.printList.setEnabled(false);
            this.binding.fineQualityExplainImage.setEnabled(false);
            this.mAdapter.setEdit(false);
            return;
        }
        this.binding.smooth.setEnabled(true);
        this.binding.fine.setEnabled(true);
        this.binding.normal.setEnabled(true);
        this.binding.suede.setEnabled(true);
        this.binding.print.setEnabled(true);
        this.binding.add.setEnabled(true);
        this.binding.reduce.setEnabled(true);
        this.binding.addDateButton.setEnabled(true);
        this.binding.printList.setEnabled(true);
        this.binding.fineQualityExplainImage.setEnabled(true);
        this.mAdapter.setEdit(true);
    }

    public void mBackClick(View view) {
        if (this.isPrinting) {
            ToastUtil.showToast(this, getString(R.string.printing));
        } else {
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteHistoryPicture() {
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.14
            @Override // java.lang.Runnable
            public void run() {
                DataCleanManager.clearAllCache(Print2Activity.this.getApplicationContext());
            }
        }).start();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        return i == 4 && this.isPrinting;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int i = 0;
        switch (view.getId()) {
            case R.id.add /* 2131296318 */:
                this.binding.reduce.setImageResource(R.mipmap.reduce);
                if ((this.copies + 1) * this.mlist.size() > 20) {
                    this.binding.add.setImageResource(R.mipmap.edit_add2);
                    ToastUtil.showToast(this, getResources().getString(R.string.toast16));
                    return;
                }
                this.copies++;
                this.binding.printCopiesText.setText(String.valueOf(this.copies));
                while (i < this.copiesList.size()) {
                    this.copiesList.set(i, Integer.valueOf(this.copies));
                    i++;
                }
                this.mAdapter.setData(this.mlist, this.copiesList);
                this.totalcopies = this.copies * this.mlist.size();
                this.binding.totalSheets.setText(String.valueOf(this.totalcopies));
                this.binding.sendSheets.setText("0/" + this.binding.totalSheets.getText().toString());
                if (this.mImageListCount + this.totalcopies > 20) {
                    this.binding.add.setImageResource(R.mipmap.edit_add2);
                    return;
                }
                return;
            case R.id.fine /* 2131296500 */:
                this.binding.normal.setChecked(false);
                this.binding.fine.setChecked(true);
                this.isHOD = true;
                return;
            case R.id.fine_quality_explain_image /* 2131296501 */:
                hodComplainDialog();
                return;
            case R.id.normal /* 2131296655 */:
                this.binding.fine.setChecked(false);
                this.binding.normal.setChecked(true);
                this.isHOD = false;
                return;
            case R.id.print /* 2131296698 */:
                this.prop.setProperty("printStartTime", DateUtil.getCurrentDateHourMinit());
                if (this.mPSPrinterManager.isConnecting) {
                    if (this.mShareDataLocal.getPrinterType() == 21) {
                        checkPrinterPaperSize();
                        return;
                    } else {
                        startPrint();
                        return;
                    }
                }
                resetViewEnable(true);
                MyProgressUtil.showProgress(this, getString(R.string.CONNECTING));
                confirmPrinterConnected();
                return;
            case R.id.reduce /* 2131296736 */:
                this.binding.add.setImageResource(R.mipmap.edit_add);
                int i2 = this.copies;
                if (i2 - 1 != 0) {
                    this.copies = i2 - 1;
                } else {
                    this.binding.reduce.setImageResource(R.mipmap.reduce2);
                    ToastUtil.showToast(this, getResources().getString(R.string.toast17));
                }
                this.binding.printCopiesText.setText(String.valueOf(this.copies));
                while (i < this.copiesList.size()) {
                    this.copiesList.set(i, Integer.valueOf(this.copies));
                    i++;
                }
                this.mAdapter.setData(this.mlist, this.copiesList);
                this.totalcopies = this.copies * this.mlist.size();
                this.binding.totalSheets.setText(String.valueOf(this.totalcopies));
                this.binding.sendSheets.setText("0/" + this.binding.totalSheets.getText().toString());
                return;
            case R.id.top_right /* 2131296873 */:
                printCancleDialog();
                return;
            default:
                return;
        }
    }

    private void hodComplainDialog() {
        if (this.mDialog != null && !isFinishing() && !isDestroyed()) {
            this.mDialog.dismiss();
            this.mDialog = null;
        }
        if (this.printerErrorDialog != null && !isFinishing() && !isDestroyed()) {
            this.printerErrorDialog.dismiss();
            this.printerErrorDialog = null;
        }
        this.mDialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
        layoutParams.height = -2;
        textView.setLayoutParams(layoutParams);
        textView.setGravity(3);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        View findViewById = inflate.findViewById(R.id.line);
        Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button2.setVisibility(8);
        button.setVisibility(8);
        findViewById.setVisibility(8);
        button3.setText(R.string.understand_the_message);
        button3.setVisibility(0);
        textView.setText(R.string.fine_quality_complain);
        this.mDialog.setContentView(inflate);
        if (!isFinishing() && !isDestroyed()) {
            this.mDialog.show();
        }
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Print2Activity.this.mDialog.dismiss();
            }
        });
        Dialog dialog = this.mDialog;
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        WindowManager.LayoutParams attributes = this.mDialog.getWindow().getAttributes();
        attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
        attributes.height = -2;
        this.mDialog.getWindow().setAttributes(attributes);
    }

    @Override // android.widget.RadioGroup.OnCheckedChangeListener
    public void onCheckedChanged(RadioGroup radioGroup, int i) {
        switch (i) {
            case R.id.fine /* 2131296500 */:
                this.isHOD = true;
                return;
            case R.id.normal /* 2131296655 */:
                this.isHOD = false;
                return;
            case R.id.smooth /* 2131296779 */:
                this.isText = false;
                return;
            case R.id.suede /* 2131296814 */:
                this.isText = true;
                return;
            default:
                return;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkPrinterPaperSize() {
        this.mPSPrinterManager.getMeidaSize(new PSPrinterManager.PaperSizeRequestListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.16
            @Override // com.asdc.fushi.print.hannto.PSPrinterManager.PaperSizeRequestListener
            public void onResponse(boolean z, PsPrinterPaperSize psPrinterPaperSize) {
                if (z) {
                    String paper_size = psPrinterPaperSize.getPaper_size();
                    if (!paper_size.equalsIgnoreCase("no_tray")) {
                        if (Print2Activity.this.mPSPrinterManager.isPaperSizeOK(paper_size)) {
                            Print2Activity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.16.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    Print2Activity.this.startPrint();
                                }
                            });
                            return;
                        } else {
                            Print2Activity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.16.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    Print2Activity.this.onPrinterErrorDialog(1, Print2Activity.this.getString(R.string.ERROR_PRINTER_II_PAPER_SIZE), Print2Activity.this.getString(R.string.understand_the_message));
                                }
                            });
                            return;
                        }
                    }
                    String string = Print2Activity.this.getString(R.string.ERROR_PRINTER_II_PAPER_NO_TRAY);
                    Print2Activity print2Activity = Print2Activity.this;
                    print2Activity.onPrinterErrorDialog(1, string, print2Activity.getString(R.string.understand_the_message));
                    Print2Activity.this.resetViewEnable(false);
                    Print2Activity.this.cancleAnimation();
                    return;
                }
                Print2Activity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.16.3
                    @Override // java.lang.Runnable
                    public void run() {
                        Print2Activity.this.binding.printState.setText(R.string.preparepaper);
                    }
                });
                new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.16.4
                    @Override // java.lang.Runnable
                    public void run() {
                        Print2Activity.this.checkPrinterPaperSize();
                    }
                }, 100L);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startPrint() {
        if (this.isPrinting) {
            return;
        }
        resetViewEnable(true);
        this.isSendingStatusUpdata = false;
        this.printedNum = 0;
        this.printedNumOld = 0;
        this.totalcopies = 0;
        for (int i = 0; i < this.copiesList.size(); i++) {
            this.totalcopies += this.copiesList.get(i).intValue();
        }
        this.mImageListCount = this.mImageList.size();
        this.binding.totalSheets.setText(String.valueOf(this.totalcopies));
        this.binding.sendSheets.setText(this.printedNum + "/" + this.totalcopies);
        this.binding.printSheetsText.setText(String.valueOf(this.mImageListCount));
        this.binding.totalFiles.setText(String.valueOf(this.mImageListCount));
        if (this.mlist.size() == 0 || StringUtil.isEmpty(this.mlist.toString())) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast8));
            resetViewEnable(false);
            return;
        }
        String str = this.mClass;
        if (str != null && str.equals(FunctionConstant.TemplatePrint)) {
            this.isPrintTemplate = true;
            if (BitmapSingleton.getInstance().isExistNull()) {
                Toast.makeText(this, R.string.toast57, 1).show();
                resetViewEnable(false);
                return;
            } else {
                new Thread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.17
                    @Override // java.lang.Runnable
                    public void run() {
                        Bitmap combineTwoBitmap;
                        int size = BitmapSingleton.getInstance().getBitmapList().size();
                        Log.d(Print2Activity.this.TAG, "BitmapSingleton.getInstance().getBitmapList().size=" + size);
                        if (Print2Activity.this.imageDataList == null) {
                            Print2Activity.this.imageDataList = new ArrayList();
                            Print2Activity.this.imageDataList.clear();
                            for (int i2 = 0; i2 < size; i2++) {
                                try {
                                    Bitmap bitmap = BitmapSingleton.getInstance().getBitmap(i2);
                                    if (bitmap.getWidth() > bitmap.getHeight()) {
                                        combineTwoBitmap = ImageUtils.combineTwoBitmap(1810, 1215, (1810 - bitmap.getWidth()) / 2, (1215 - bitmap.getHeight()) / 2, bitmap);
                                    } else {
                                        combineTwoBitmap = ImageUtils.combineTwoBitmap(1220, 1830, (1220 - bitmap.getWidth()) / 2, (1830 - bitmap.getHeight()) / 2, bitmap);
                                    }
                                    FileUtils.storeInSD(combineTwoBitmap, AppFileManager.getInstance().getBaseFilePath(Print2Activity.this), "template_" + i2 + ".jpg");
                                    String str2 = AppFileManager.getInstance().getPrintFilePath(Print2Activity.this) + "template_" + i2 + ".jpg";
                                    NativeUtil.compressBitmap(combineTwoBitmap, str2, true);
                                    Print2Activity.this.imageDataList.add(str2);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        Print2Activity.this.handler.sendEmptyMessage(0);
                    }
                }).start();
                return;
            }
        }
        this.isPrintTemplate = false;
        generateByteImage();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startPrintPhoto() {
        Log.i(this.TAG, "printing......");
        List<String> list = this.imageDataList;
        if (list != null && list.size() > 0) {
            Log.d(this.TAG, "startPrintPhoto isPrinting: " + this.isPrinting + ", imageDataList: " + this.imageDataList + ", copiesList: " + this.copiesList);
            try {
                synchronized (this.imageDataList) {
                    if (this.mPSPrinterManager.isPaperSizeHalf()) {
                        this.mPSPrinterManager.printJobForHalf(this.mSendFileListener, this.imageDataList.get(0), this.copiesList.get(0).intValue());
                    } else {
                        this.mPSPrinterManager.printJob(this.mSendFileListener, this.imageDataList.get(0), this.copiesList.get(0).intValue());
                    }
                }
                return;
            } catch (Exception e) {
                Log.d(this.TAG, "startPrintPhoto: " + e.getMessage().toString());
                return;
            }
        }
        Log.i(this.TAG, "startPrintPhoto: imageDataList is null or empty......");
        ToastUtil.showToast(this, getString(R.string.image_processing_failure));
        cancleAnimation();
        resetViewEnable(false);
    }

    private void generateByteImage() {
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.19
            @Override // java.lang.Runnable
            public void run() {
                Looper.prepare();
                Print2Activity.this.imageDataList = new ArrayList();
                Print2Activity.this.imageDataList.clear();
                Bitmap bitmap = null;
                for (int i = 0; i < Print2Activity.this.mImageListCount; i++) {
                    try {
                        if (Print2Activity.this.mPSPrinterManager.isPaperSizeHalf()) {
                            Print2Activity print2Activity = Print2Activity.this;
                            bitmap = PsImagePrepress2.creatStandardImage(print2Activity, ((LocalFile) print2Activity.mImageList.get(i)).getOriginalData(), ((LocalFile) Print2Activity.this.mImageList.get(i)).getDate(), Print2Activity.this.isAddDate, ((LocalFile) Print2Activity.this.mImageList.get(i)).getAction());
                        } else {
                            Print2Activity print2Activity2 = Print2Activity.this;
                            bitmap = PsImagePrepress.creatStandardImage(print2Activity2, ((LocalFile) print2Activity2.mImageList.get(i)).getOriginalData(), ((LocalFile) Print2Activity.this.mImageList.get(i)).getDate(), Print2Activity.this.isAddDate, ((LocalFile) Print2Activity.this.mImageList.get(i)).getAction());
                        }
                        String str = AppFileManager.getInstance().getPrintFilePath(Print2Activity.this) + "standard_" + i + ".jpg";
                        NativeUtil.compressBitmap(bitmap, str, true);
                        Print2Activity.this.imageDataList.add(str);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                if (bitmap != null && !bitmap.isRecycled()) {
                    bitmap.recycle();
                }
                Print2Activity.this.handler.sendEmptyMessage(0);
                Looper.loop();
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAnimation() {
        this.binding.progressLayout.setVisibility(0);
        this.binding.progressBar.startAnimation(AnimationUtils.loadAnimation(this, R.anim.rotate_loading));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancleAnimation() {
        this.binding.progressBar.clearAnimation();
        this.binding.progressLayout.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dealPrinterError(int i) {
        if (i == -7305) {
            onPrinterErrorDialog(2, getString(R.string.ERROR_PRINTER_II_7305), getString(R.string.click_ok_retry));
            return;
        }
        if (i == -7301) {
            onPrinterErrorDialog(1, getString(R.string.ERROR_PRINTER_II_7301), getString(R.string.understand_the_message));
            return;
        }
        if (i == -7201) {
            onPrinterErrorDialog(0, getString(R.string.ERROR_PRINTER_II_7201), getString(R.string.click_ok_retry));
            return;
        }
        if (i == -7101) {
            onPrinterErrorDialog(0, getString(R.string.ERROR_PRINTER_II_7101), getString(R.string.click_ok_retry));
            return;
        }
        switch (i) {
            case -7205:
                onPrinterErrorDialog(1, getString(R.string.ERROR_PRINTER_II_7205), getString(R.string.understand_the_message));
                return;
            case -7204:
                onPrinterErrorDialog(1, getString(R.string.ERROR_PRINTER_II_7204), getString(R.string.understand_the_message));
                return;
            case -7203:
                onPrinterErrorDialog(0, getString(R.string.ERROR_PRINTER_II_7203), getString(R.string.click_ok_retry));
                return;
            default:
                switch (i) {
                    case -7108:
                        onPrinterErrorDialog(0, getString(R.string.ERROR_PRINTER_II_7108), getString(R.string.click_ok_retry));
                        return;
                    case -7107:
                        onPrinterErrorDialog(1, getString(R.string.ERROR_PRINTER_II_7107), getString(R.string.understand_the_message));
                        return;
                    case -7106:
                        onPrinterErrorDialog(1, getString(R.string.ERROR_PRINTER_II_7106), getString(R.string.understand_the_message));
                        return;
                    case -7105:
                        onPrinterErrorDialog(0, getString(R.string.ERROR_PRINTER_II_7105), getString(R.string.click_ok_retry));
                        return;
                    case -7104:
                        onPrinterErrorDialog(1, getString(R.string.ERROR_PRINTER_II_7104), getString(R.string.understand_the_message));
                        return;
                    default:
                        return;
                }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onPrinterErrorDialog(final int i, String str, String str2) {
        Dialog dialog = this.printerErrorDialog;
        if (dialog == null || !dialog.isShowing()) {
            this.printerErrorDialog = new Dialog(this, R.style.custom_alertDialog);
            View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
            TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
            layoutParams.height = -2;
            textView.setLayoutParams(layoutParams);
            textView.setGravity(3);
            Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
            Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
            View findViewById = inflate.findViewById(R.id.line);
            Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
            button2.setVisibility(8);
            button.setVisibility(8);
            findViewById.setVisibility(8);
            button3.setText(str2);
            button3.setVisibility(0);
            textView.setText(str);
            this.printerErrorDialog.setContentView(inflate);
            if (!isFinishing() && !isDestroyed()) {
                this.printerErrorDialog.show();
            }
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.20
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    int i2 = i;
                    Print2Activity.this.startDeviceStatusTimerEvent();
                    Print2Activity.this.printerErrorDialog.dismiss();
                }
            });
            Dialog dialog2 = this.mDialog;
            if (dialog2 == null || dialog2.getWindow() == null) {
                return;
            }
            WindowManager.LayoutParams attributes = this.mDialog.getWindow().getAttributes();
            attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
            attributes.height = -2;
            this.mDialog.getWindow().setAttributes(attributes);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void printDoneDialog() {
        String str;
        String str2;
        if (this.mDialog != null && !isFinishing() && !isDestroyed()) {
            this.mDialog.dismiss();
            this.mDialog = null;
        }
        if (this.printerErrorDialog != null && !isFinishing() && !isDestroyed()) {
            this.printerErrorDialog.dismiss();
            this.printerErrorDialog = null;
        }
        this.mDialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button2.setVisibility(8);
        button.setVisibility(8);
        button3.setVisibility(0);
        this.mDialog.setCanceledOnTouchOutside(false);
        this.mDialog.setContentView(inflate);
        textView.setText(R.string.print_completed);
        if (!isFinishing() && !isDestroyed()) {
            this.mDialog.show();
        }
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            str = "normalprint";
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            str = "identificationphotoprint";
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            str = "templateprint";
        } else {
            str = this.mClass.equals(FunctionConstant.PuzzlePrint) ? "puzzleprint" : "quickprint";
        }
        if (this.isAddDate) {
            SubmitMTAKVEvent(str, "name", "添加日期");
        }
        this.prop.setProperty("printEndTime", DateUtil.getCurrentDateHourMinit());
        this.prop.setProperty("printName", this.ProductName);
        this.prop.setProperty("printCount", this.binding.totalSheets.getText().toString() + "张");
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            str2 = "一般打印";
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            str2 = "证件照打印";
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            str2 = "模板打印";
        } else {
            str2 = this.mClass.equals(FunctionConstant.PuzzlePrint) ? "拼图打印" : "快速打印";
        }
        this.prop.setProperty("printType", str2);
        StringUtil.isEmpty(this.ProductName);
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.21
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Print2Activity.this.mDialog.dismiss();
                Print2Activity.this.stopPrinterCommand();
                Print2Activity.this.deleteHistoryPicture();
                Intent intent = new Intent(Print2Activity.this, (Class<?>) MainActivity.class);
                intent.addFlags(268435456);
                Print2Activity.this.startActivity(intent);
                Print2Activity.this.finish();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.22
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Print2Activity.this.mDialog.dismiss();
            }
        });
        Dialog dialog = this.mDialog;
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        WindowManager.LayoutParams attributes = this.mDialog.getWindow().getAttributes();
        attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
        attributes.height = -2;
        this.mDialog.getWindow().setAttributes(attributes);
    }

    private void savepicture() {
        String filePath = AppFileManager.getFilePath(this);
        if (this.mImageList != null) {
            for (int i = 0; i < this.mImageList.size(); i++) {
                FileUtils.copyFile(this.mImageList.get(i).getOriginalData(), filePath);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void photonum(int i) {
        int printedPhotosNumber = this.local.getPrintedPhotosNumber() + i;
        ShareDataLocal.getInstance(this).setPrintedPhotosNumber(printedPhotosNumber);
        if (printedPhotosNumber >= 40) {
            this.local.setPrintedPhotosNumber(0);
        }
        if (40 - printedPhotosNumber > 10 || !this.local.getColorBandRemine()) {
            return;
        }
        ToastUtil.showToast(this, getResources().getString(R.string.ribbon_reminding_Zero));
    }

    private void isSave() {
        SharedPreferencesUtils sharedPreferencesUtils = new SharedPreferencesUtils(this, "issavepicture");
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("NormalPrint", 1);
                return;
            } else {
                sharedPreferencesUtils.put("NormalPrint", 0);
                return;
            }
        }
        if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("IdcardPrint", 1);
                return;
            } else {
                sharedPreferencesUtils.put("IdcardPrint", 0);
                return;
            }
        }
        if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("PuzzlePrint", 1);
                return;
            } else {
                sharedPreferencesUtils.put("PuzzlePrint", 0);
                return;
            }
        }
        if (this.mClass.equals(FunctionConstant.QuickPrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("QuickPrint", 1);
                return;
            } else {
                sharedPreferencesUtils.put("QuickPrint", 0);
                return;
            }
        }
        if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("TemplatePrint", 0);
            } else {
                sharedPreferencesUtils.put("TemplatePrint", 0);
            }
        }
    }

    private Boolean getIsSavePictureButton() {
        int intValue;
        SharedPreferencesUtils sharedPreferencesUtils = new SharedPreferencesUtils(this, "issavepicture");
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            intValue = ((Integer) sharedPreferencesUtils.getSharedPreference("NormalPrint", 0)).intValue();
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            intValue = ((Integer) sharedPreferencesUtils.getSharedPreference("IdcardPrint", 0)).intValue();
        } else if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            intValue = ((Integer) sharedPreferencesUtils.getSharedPreference("PuzzlePrint", 0)).intValue();
        } else if (this.mClass.equals(FunctionConstant.QuickPrint)) {
            intValue = ((Integer) sharedPreferencesUtils.getSharedPreference("QuickPrint", 0)).intValue();
        } else {
            intValue = this.mClass.equals(FunctionConstant.TemplatePrint) ? ((Integer) sharedPreferencesUtils.getSharedPreference("TemplatePrint", 0)).intValue() : 0;
        }
        if (intValue == 0) {
            return false;
        }
        return true;
    }

    private void printCancleDialog() {
        if (this.mDialog != null && !isFinishing() && !isDestroyed()) {
            this.mDialog.dismiss();
            this.mDialog = null;
        }
        if (this.printerErrorDialog != null && !isFinishing() && !isDestroyed()) {
            this.printerErrorDialog.dismiss();
            this.printerErrorDialog = null;
        }
        this.mDialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_print_dialog_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        ImageView imageView = (ImageView) inflate.findViewById(R.id.dialog_close);
        textView.setText(getString(R.string.print_cancle));
        button.setText(getString(R.string.print_cancle_pageup));
        button2.setText(getString(R.string.print_cancle_homepage));
        this.mDialog.setCanceledOnTouchOutside(false);
        this.mDialog.setContentView(inflate);
        if (!isFinishing() && !isDestroyed()) {
            this.mDialog.show();
        }
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.23
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Print2Activity.this.mDialog.dismiss();
            }
        });
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.24
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Print2Activity.this.stopPrinterCommand();
                Print2Activity.this.mDialog.dismiss();
                Print2Activity.this.finish();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.Print2Activity.25
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Print2Activity.this.stopPrinterCommand();
                Print2Activity.this.mDialog.dismiss();
                Intent intent = new Intent(Print2Activity.this, (Class<?>) MainActivity.class);
                intent.addFlags(268435456);
                Print2Activity.this.startActivity(intent);
                Print2Activity.this.finish();
            }
        });
        Dialog dialog = this.mDialog;
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        WindowManager.LayoutParams attributes = this.mDialog.getWindow().getAttributes();
        attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
        attributes.height = -2;
        this.mDialog.getWindow().setAttributes(attributes);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopPrinterCommand() {
        List<String> list;
        stopDeviceStatusTimerEvent();
        stopJobTimerEvent();
        cancelJobList();
        if (!this.isPrintTemplate || (list = this.imageDataList) == null || list.size() <= 0) {
            return;
        }
        Iterator<String> it = this.imageDataList.iterator();
        while (it.hasNext()) {
            FileUtils.deleteFile(it.next());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        stopPrinterCommand();
        EventBus.getDefault().unregister(this);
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

    /* loaded from: classes.dex */
    public class PrintJob {
        private int copy;
        private String image;

        public PrintJob(String str, int i) {
            this.image = str;
            this.copy = i;
        }

        public String getImage() {
            return this.image;
        }

        public void setImage(String str) {
            this.image = str;
        }

        public int getCopy() {
            return this.copy;
        }

        public void setCopy(int i) {
            this.copy = i;
        }
    }
}
