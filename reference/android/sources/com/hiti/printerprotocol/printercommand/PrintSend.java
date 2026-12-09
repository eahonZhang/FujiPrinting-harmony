package com.hiti.printerprotocol.printercommand;

import android.content.Context;
import android.graphics.Bitmap;
import com.hiti.printerprotocol.utility.IMobile;
import com.hiti.printerprotocol.utility.ISDcard;
import com.hiti.printerprotocol.utility.MobileUtility;
import com.hiti.printerprotocol.utility.SDcardUtility;
import com.hiti.utility.LogManager;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class PrintSend {
    LogManager LOG;
    String TAG;
    Context mContext;
    ArrayList<Integer> mPhotoCopiesList;
    ArrayList<Integer> mPhotoIdList;
    ArrayList<String> mPhotoPathList;
    ArrayList<Integer> mPhotoSidList;
    Type mType;
    MobileUtility mMobileUtility = null;
    SDcardUtility mSDcardUtility = null;
    String IP = "192.168.5.1";
    int mPort = 54321;

    /* loaded from: classes.dex */
    public enum Step {
        PrintChecking,
        PhotoSentDone,
        PaperSizeUnMatch,
        Initial,
        Printing,
        Sending,
        copyChange,
        PrintDone,
        recoveryDone,
        BurnFirmware,
        ejectPapaerDone,
        PrinterError,
        Timeout,
        ConnectFail,
        NoPhoto
    }

    /* loaded from: classes.dex */
    public enum Type {
        mobile,
        sdCard
    }

    public PrintSend(Context context, Type type) {
        this.mContext = null;
        this.mPhotoPathList = null;
        this.mPhotoCopiesList = null;
        this.mPhotoIdList = null;
        this.mPhotoSidList = null;
        Type type2 = Type.mobile;
        this.LOG = null;
        this.TAG = "PrintSend";
        this.mContext = context;
        this.mType = type;
        this.LOG = new LogManager(0);
        if (type == Type.mobile) {
            this.mPhotoPathList = new ArrayList<>();
        } else {
            this.mPhotoIdList = new ArrayList<>();
            this.mPhotoSidList = new ArrayList<>();
        }
        this.mPhotoCopiesList = new ArrayList<>();
    }

    public void prepare(MobileUtility.PhotoType photoType, IMobile iMobile) {
        MobileUtil mobileUtil = new MobileUtil(this.mContext, photoType);
        this.mMobileUtility = mobileUtil;
        mobileUtil.SetMobileListener(iMobile);
    }

    public void addPhoto(Object obj, int i) {
        this.LOG.i(this.TAG, "addPhoto type: " + this.mMobileUtility.getPhotoType());
        LogManager logManager = this.LOG;
        String str = this.TAG;
        StringBuilder sb = new StringBuilder("object instanceof byte[]: ");
        boolean z = obj instanceof byte[];
        sb.append(z);
        logManager.i(str, sb.toString());
        int i2 = AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType[this.mMobileUtility.getPhotoType().ordinal()];
        if (i2 == 1) {
            if (obj instanceof String) {
                this.mMobileUtility.addPhoto((String) obj, i);
            }
        } else if (i2 == 2) {
            if (z) {
                this.mMobileUtility.addPhoto((byte[]) obj, i);
            }
        } else if (i2 == 3 && (obj instanceof Bitmap)) {
            this.mMobileUtility.addPhoto((Bitmap) obj, i);
        }
    }

    /* renamed from: com.hiti.printerprotocol.printercommand.PrintSend$1, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType;

        static {
            int[] iArr = new int[MobileUtility.PhotoType.values().length];
            $SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType = iArr;
            try {
                iArr[MobileUtility.PhotoType.Path.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType[MobileUtility.PhotoType.Byte.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType[MobileUtility.PhotoType.Bitmap.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    public void prepare(Job job, int i, ISDcard iSDcard) {
        if (job == null) {
            return;
        }
        this.mPhotoIdList.add(Integer.valueOf(job.getThumbnailId()));
        this.mPhotoCopiesList.add(Integer.valueOf(i));
        prepare(job, this.mPhotoIdList, this.mPhotoCopiesList, iSDcard);
    }

    public void prepare(Job job, ArrayList<Integer> arrayList, ArrayList<Integer> arrayList2, ISDcard iSDcard) {
        if (job == null) {
            return;
        }
        for (int i = 0; i < arrayList.size(); i++) {
            this.mPhotoSidList.add(Integer.valueOf(job.getStorageId()));
        }
        SDcardUtility sDcardUtility = new SDcardUtility(this.mContext, arrayList, this.mPhotoSidList, arrayList2);
        this.mSDcardUtility = sDcardUtility;
        sDcardUtility.SetPrintingPhotoListener(iSDcard);
    }

    public void setPrintSetting(boolean z, boolean z2, int i) {
        if (this.mType == Type.mobile) {
            MobileUtility mobileUtility = this.mMobileUtility;
            if (mobileUtility != null) {
                mobileUtility.SetPrinterInfo(2, z, false, z2 ? 2 : 1, i);
                return;
            }
            return;
        }
        SDcardUtility sDcardUtility = this.mSDcardUtility;
        if (sDcardUtility != null) {
            sDcardUtility.SetPrinterInfo(2, z, false, z2 ? 2 : 1, i);
        }
    }

    public void send(Job job) {
        if (job == null) {
            return;
        }
        sendPhoto(job);
    }

    private void sendPhoto(Job job) {
        if (this.mType == Type.mobile) {
            this.mMobileUtility.SendPhoto(job);
        } else {
            this.mSDcardUtility.SendPhoto(job);
        }
    }

    public void ejectPaperJam(Job job) {
        if (job == null) {
            return;
        }
        ejectPaperJamProcess(job);
    }

    private void ejectPaperJamProcess(Job job) {
        if (this.mType == Type.mobile) {
            this.mMobileUtility.EjectPaperJam(job);
        } else {
            this.mSDcardUtility.EjectPaperJam(job);
        }
    }

    public void stop() {
        stopProcess();
    }

    private void stopProcess() {
        if (this.mType == Type.mobile) {
            MobileUtility mobileUtility = this.mMobileUtility;
            if (mobileUtility != null) {
                mobileUtility.Stop();
                return;
            }
            return;
        }
        SDcardUtility sDcardUtility = this.mSDcardUtility;
        if (sDcardUtility != null) {
            sDcardUtility.Stop();
        }
    }

    public void closeSocket() {
        closeSocketProcess();
    }

    private void closeSocketProcess() {
        if (this.mType == Type.mobile) {
            MobileUtility mobileUtility = this.mMobileUtility;
            if (mobileUtility != null) {
                mobileUtility.closeSocket();
                return;
            }
            return;
        }
        SDcardUtility sDcardUtility = this.mSDcardUtility;
        if (sDcardUtility != null) {
            sDcardUtility.closeSocket();
        }
    }

    /* loaded from: classes.dex */
    class MobileUtil extends MobileUtility {
        public MobileUtil(Context context, MobileUtility.PhotoType photoType) {
            super(context, photoType);
        }
    }
}
