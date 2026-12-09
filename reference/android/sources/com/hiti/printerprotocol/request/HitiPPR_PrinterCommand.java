package com.hiti.printerprotocol.request;

import android.content.Context;
import android.os.Bundle;
import android.os.Message;
import com.hiti.printerprotocol.JobInfo;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.PrinterErrorCode;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.utility.LogManager;
import com.hiti.utility.resource.ResourceSearcher;
import io.netty.handler.codec.memcache.binary.BinaryMemcacheOpcodes;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public abstract class HitiPPR_PrinterCommand extends Thread {
    public static final int CMD_MAJOR_VERSION = 0;
    public static final int CMD_MINOR_VERSION = 9;
    public static final int MAX_PARSE_SD_CARD_SIZE_25 = 26214400;
    public static final int MAX_RE_CONNECTION_TIMES = 2;
    public static final int MAX_SEND_DATA_SIZE_10 = 10485760;
    public static final String PRINGO_PRINTER_IP = "192.168.5.1";
    public static final int PRINGO_PRINTER_PORT = 54321;
    public static final int SEND_JPEG = 1;
    public static final int SEND_MASK = 2;
    public static final int TIME_OUT = 5000;
    public static final String m_strInputPassword = "hiti";
    public LogManager LOG;
    protected Context m_Context;
    protected String m_IP;
    protected MSGHandler m_MSGHandler;
    public JobInfo m_OneJob;
    protected int m_iPort;
    public byte[] m_lpReadData;
    public int R_STRING_ERROR_PRINTER_0100 = 0;
    public int R_STRING_ERROR_PRINTER_0101 = 0;
    public int R_STRING_ERROR_PRINTER_0102 = 0;
    public int R_STRING_ERROR_PRINTER_0300 = 0;
    public int R_STRING_ERROR_PRINTER_0301 = 0;
    public int R_STRING_ERROR_PRINTER_0400 = 0;
    public int R_STRING_ERROR_PRINTER_0500 = 0;
    public int R_STRING_ERROR_PRINTER_0501 = 0;
    public int R_STRING_ERROR_PRINTER_0502 = 0;
    public int R_STRING_ERROR_PRINTER_0503 = 0;
    public int R_STRING_ERROR_PRINTER_1300 = 0;
    public int R_STRING_ERROR_PRINTER_1400 = 0;
    public int R_STRING_ERROR_PRINTER_0001 = 0;
    public int R_STRING_ERROR_PRINTER_0800 = 0;
    public int R_STRING_ERROR_PRINTER_0504 = 0;
    public int R_STRING_ERROR_PRINTER_0505 = 0;
    public int R_STRING_ERROR_PRINTER_0506 = 0;
    public int R_STRING_ERROR_PRINTER_0507 = 0;
    public int R_STRING_ERROR_PRINTER_0508 = 0;
    public int R_STRING_ERROR_PRINTER_0509 = 0;
    public int R_STRING_ERROR_PRINTER_0510 = 0;
    public int R_STRING_ERROR_PRINTER_0511 = 0;
    public int R_STRING_ERROR_PRINTER_0700 = 0;
    public int R_STRING_ERROR_PRINTER_0900 = 0;
    public int R_STRING_ERROR_PRINTER_1000 = 0;
    public int R_STRING_ERROR_PRINTER_1200 = 0;
    public int R_STRING_ERROR_PRINTER_1500 = 0;
    public int R_STRING_ERROR_PRINTER_UNKNOWN = 0;
    public int R_STRING_ERROR_PRINTER_CONNECT = 0;
    public int R_STRING_ERROR_PRINTER_TIMEOUT = 0;
    public int R_STRING_ERROR_PRINTER_BUSY = 0;
    public int R_STRING_ERROR_PRINTER_0302 = 0;
    public int R_STRING_ERROR_PRINTER_0600 = 0;
    public int R_STRING_ERROR_PRINTER_0401 = 0;
    public int R_STRING_ERROR_PRINTER_0201 = 0;
    public int R_STRING_ERROR_PRINTER_FIRMWARE_NO_CAPABILITY = 0;
    public int R_STRING_PRINTER_STATUS_INITIALIZING = 0;
    public int R_STRING_PRINTER_STATUS_IDLE = 0;
    public int R_STRING_PRINTER_STATUS_PRINTING = 0;
    public int R_STRING_PRINTER_STATUS_PAUSED = 0;
    public int R_STRING_PRINTTING_COMPLETE = 0;
    public int R_STRING_ERROR_FIND_NO_STORAGEID = 0;
    public int R_STRING_ERROR_NOT_SUPPORT_STORAGE = 0;
    public int R_STRING_ERROR_STORAGE_ACCESS_DENIED = 0;
    public int R_STRING_ERROR_SIZE_OVER_25 = 0;
    public int R_STRING_ERROR_NOTHUMBNAIL = 0;
    public int R_STRING_ERROR_NOPHOTO = 0;
    public int R_STRING_CREATE_BITMAP_FILE_FORMAT = 0;
    public int R_STRING_PRINT_DONE = 0;
    public int R_STRING_PRINT_BUSY = 0;
    public int R_STRING_PRINT_OUT_6x8_2up = 0;
    public int R_STRING_SIZE_NOT_MATCH = 0;
    public int R_STRING_VERSION = 0;
    public int R_STRING_VERSION_P232 = 0;
    public int R_STRING_VERSION_P520 = 0;
    public int R_STRING_VERSION_310W = 0;
    public int R_STRING_VERSION_750L = 0;
    public int R_STRING_VERSION_461 = 0;
    public int R_STRING_VERSION_530D = 0;
    public int R_STRING_ROOT_FOLDER = 0;
    private Socket m_Socket = null;
    private boolean m_boRun = false;
    private InputStream m_InputStream = null;
    private OutputStream m_OutputStream = null;
    private int m_iNeedRead = 0;
    private int m_offsetRead = 0;
    protected long m_offsetWrite = 0;
    private Timer m_TimeOutTimer = null;
    private TimeOutTask m_TimeOutTask = null;
    private SettingStep m_iCommunicationStep = SettingStep.Step_Complete;
    public String m_ErrorString = null;
    public byte[] m_imageData = null;
    public byte[] m_maskData = null;
    public byte[] m_duplexData = null;
    private boolean m_bNextCommand = false;
    protected boolean m_bRetry = true;
    private int m_bDirty3Times = 1;
    public int m_iResponseErrorTimes = 0;
    protected boolean m_bDirectConnect = false;
    protected boolean bIsInitiSocketFail = false;
    protected int mRetryTimes = 2;
    String TAG = "HitiPPR_PrinterCommand";

    public abstract void StartRequest();

    public HitiPPR_PrinterCommand(Context context, String str, int i, MSGHandler mSGHandler) {
        this.m_Context = null;
        this.m_MSGHandler = null;
        this.m_lpReadData = null;
        this.m_IP = "192.168.5.1";
        this.m_iPort = 54321;
        this.LOG = null;
        this.m_Context = context;
        GetResourceID(context);
        this.LOG = new LogManager(0);
        this.m_lpReadData = new byte[256];
        this.m_MSGHandler = mSGHandler;
        if (str != null) {
            this.m_IP = str;
            this.m_iPort = i;
        }
    }

    public void setTag(String str) {
        this.TAG = str;
    }

    private void GetResourceID(Context context) {
        this.R_STRING_ROOT_FOLDER = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ROOT");
        this.R_STRING_ERROR_FIND_NO_STORAGEID = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_FIND_NO_STORAGEID");
        this.R_STRING_ERROR_NOT_SUPPORT_STORAGE = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "NOT_SUPPORT_STORAGE");
        this.R_STRING_ERROR_STORAGE_ACCESS_DENIED = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "STORAGE_ACCESS_DENIED");
        this.R_STRING_ERROR_SIZE_OVER_25 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "SIZE_OVER_25");
        this.R_STRING_ERROR_NOTHUMBNAIL = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "NOTHUMBNAIL");
        this.R_STRING_ERROR_NOPHOTO = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "NOPHOTO");
        this.R_STRING_CREATE_BITMAP_FILE_FORMAT = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "CREATE_BITMAP_FILE_FORMAT");
        this.R_STRING_PRINT_DONE = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "PRINT_DONE");
        this.R_STRING_PRINT_BUSY = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "PRINT_BUSY");
        this.R_STRING_PRINT_OUT_6x8_2up = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "PRINT_OUT_6x8_2up");
        this.R_STRING_SIZE_NOT_MATCH = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "SIZE_NOT_MATCH");
        this.R_STRING_ERROR_PRINTER_0100 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0100");
        this.R_STRING_ERROR_PRINTER_0101 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0101");
        this.R_STRING_ERROR_PRINTER_0102 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0102");
        this.R_STRING_ERROR_PRINTER_0300 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0300");
        this.R_STRING_ERROR_PRINTER_0301 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0301");
        this.R_STRING_ERROR_PRINTER_0400 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0400");
        this.R_STRING_ERROR_PRINTER_0500 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0500");
        this.R_STRING_ERROR_PRINTER_0501 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0501");
        this.R_STRING_ERROR_PRINTER_0502 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0502");
        this.R_STRING_ERROR_PRINTER_0503 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0503");
        this.R_STRING_ERROR_PRINTER_1300 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_1300");
        this.R_STRING_ERROR_PRINTER_1400 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_1400");
        this.R_STRING_ERROR_PRINTER_0001 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0001");
        this.R_STRING_ERROR_PRINTER_0800 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0800");
        this.R_STRING_ERROR_PRINTER_0504 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0504");
        this.R_STRING_ERROR_PRINTER_0505 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0505");
        this.R_STRING_ERROR_PRINTER_0506 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0506");
        this.R_STRING_ERROR_PRINTER_0507 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0507");
        this.R_STRING_ERROR_PRINTER_0508 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0508");
        this.R_STRING_ERROR_PRINTER_0509 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0509");
        this.R_STRING_ERROR_PRINTER_0510 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0510");
        this.R_STRING_ERROR_PRINTER_0511 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0511");
        this.R_STRING_ERROR_PRINTER_0700 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0700");
        this.R_STRING_ERROR_PRINTER_0900 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0900");
        this.R_STRING_ERROR_PRINTER_1000 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_1000");
        this.R_STRING_ERROR_PRINTER_1200 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_1200");
        this.R_STRING_ERROR_PRINTER_1500 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_1500");
        this.R_STRING_ERROR_PRINTER_UNKNOWN = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_UNKNOWN");
        this.R_STRING_ERROR_PRINTER_CONNECT = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_CONNECT");
        this.R_STRING_ERROR_PRINTER_TIMEOUT = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_TIMEOUT");
        this.R_STRING_ERROR_PRINTER_BUSY = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_BUSY");
        this.R_STRING_ERROR_PRINTER_0600 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0600");
        this.R_STRING_ERROR_PRINTER_0401 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0401");
        this.R_STRING_ERROR_PRINTER_0201 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0201");
        this.R_STRING_ERROR_PRINTER_0302 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_0302");
        this.R_STRING_ERROR_PRINTER_FIRMWARE_NO_CAPABILITY = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "ERROR_PRINTER_FIRMWARE_NO_CAPABILITY");
        this.R_STRING_VERSION = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "version");
        this.R_STRING_VERSION_P232 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "version_p232");
        this.R_STRING_VERSION_P520 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "version_p520");
        this.R_STRING_VERSION_310W = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "version_310w");
        this.R_STRING_VERSION_750L = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "version_750l");
        this.R_STRING_VERSION_461 = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "version_461");
        this.R_STRING_VERSION_530D = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "version_530D");
        this.R_STRING_PRINTER_STATUS_INITIALIZING = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "PRINTER_STATUS_INITIALIZING");
        this.R_STRING_PRINTER_STATUS_IDLE = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "PRINTER_STATUS_IDLE");
        this.R_STRING_PRINTER_STATUS_PRINTING = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "PRINTER_STATUS_PRINTING");
        this.R_STRING_PRINTER_STATUS_PAUSED = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "PRINTER_STATUS_PAUSED");
        this.R_STRING_PRINTTING_COMPLETE = ResourceSearcher.getId(context, ResourceSearcher.RS_TYPE.STRING, "PRINTTING_COMPLETE");
    }

    public void SendMessage(int i, String str) {
        Message obtain = Message.obtain();
        obtain.what = i;
        if (str != null) {
            Bundle bundle = new Bundle();
            bundle.putString(MSGHandler.MSG, str);
            obtain.setData(bundle);
        }
        MSGHandler mSGHandler = this.m_MSGHandler;
        if (mSGHandler != null) {
            mSGHandler.sendMessage(obtain);
        }
    }

    public void SetSocket(Socket socket) {
        if (socket == null) {
            CloseSocket();
        } else {
            this.m_Socket = socket;
        }
    }

    public Socket GetSocket() {
        return this.m_Socket;
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x008b  */
    /* JADX WARN: Removed duplicated region for block: B:18:0x0095  */
    /* JADX WARN: Removed duplicated region for block: B:22:0x0098  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public boolean InitSocket() {
        InetAddress inetAddress;
        InetSocketAddress inetSocketAddress;
        boolean z;
        try {
            if (this.m_Socket == null) {
                inetAddress = InetAddress.getByName(this.m_IP);
                try {
                    inetSocketAddress = new InetSocketAddress(inetAddress, this.m_iPort);
                } catch (SocketException e) {
                    e = e;
                    inetSocketAddress = null;
                    CloseSocket();
                    this.m_bRetry = true;
                    e.printStackTrace();
                    z = false;
                    if (!z) {
                        z = DirtyNewSocket(inetAddress, inetSocketAddress);
                    }
                    if (!z) {
                    }
                    this.m_bNextCommand = false;
                    return z;
                } catch (UnknownHostException e2) {
                    e = e2;
                    inetSocketAddress = null;
                    CloseSocket();
                    this.m_bRetry = true;
                    e.printStackTrace();
                    z = false;
                    if (!z) {
                    }
                    if (!z) {
                    }
                    this.m_bNextCommand = false;
                    return z;
                } catch (IOException e3) {
                    e = e3;
                    inetSocketAddress = null;
                    CloseSocket();
                    this.m_bRetry = true;
                    e.printStackTrace();
                    z = false;
                    if (!z) {
                    }
                    if (!z) {
                    }
                    this.m_bNextCommand = false;
                    return z;
                }
                try {
                    Socket socket = new Socket();
                    this.m_Socket = socket;
                    socket.connect(inetSocketAddress, 5000);
                    this.LOG.i("InitSocket", "1st conn OK " + this.m_IP);
                    this.m_bDirectConnect = false;
                } catch (SocketException e4) {
                    e = e4;
                    CloseSocket();
                    this.m_bRetry = true;
                    e.printStackTrace();
                    z = false;
                    if (!z) {
                    }
                    if (!z) {
                    }
                    this.m_bNextCommand = false;
                    return z;
                } catch (UnknownHostException e5) {
                    e = e5;
                    CloseSocket();
                    this.m_bRetry = true;
                    e.printStackTrace();
                    z = false;
                    if (!z) {
                    }
                    if (!z) {
                    }
                    this.m_bNextCommand = false;
                    return z;
                } catch (IOException e6) {
                    e = e6;
                    CloseSocket();
                    this.m_bRetry = true;
                    e.printStackTrace();
                    z = false;
                    if (!z) {
                    }
                    if (!z) {
                    }
                    this.m_bNextCommand = false;
                    return z;
                }
            } else {
                this.m_bDirectConnect = true;
                inetAddress = null;
                inetSocketAddress = null;
            }
            this.m_InputStream = this.m_Socket.getInputStream();
            this.m_OutputStream = this.m_Socket.getOutputStream();
            this.m_boRun = true;
            this.m_iCommunicationStep = SettingStep.Step_AuthenticationRequest;
            z = true;
        } catch (SocketException e7) {
            e = e7;
            inetAddress = null;
            inetSocketAddress = null;
        } catch (UnknownHostException e8) {
            e = e8;
            inetAddress = null;
            inetSocketAddress = null;
        } catch (IOException e9) {
            e = e9;
            inetAddress = null;
            inetSocketAddress = null;
        }
        if (!z && this.m_bRetry) {
            z = DirtyNewSocket(inetAddress, inetSocketAddress);
        }
        if (!z) {
            this.m_Socket = null;
        } else {
            this.m_bDirty3Times = 1;
        }
        this.m_bNextCommand = false;
        return z;
    }

    private boolean DirtyNewSocket(InetAddress inetAddress, SocketAddress socketAddress) {
        int i;
        this.m_bDirectConnect = false;
        boolean z = false;
        while (true) {
            i = this.m_bDirty3Times;
            if (i >= 2 || z) {
                break;
            }
            this.LOG.e("m_bDirty3Times", "times=" + this.m_bDirty3Times);
            try {
                sleep(3000L);
                InetSocketAddress inetSocketAddress = new InetSocketAddress(InetAddress.getByName(this.m_IP), this.m_iPort);
                Socket socket = new Socket();
                this.m_Socket = socket;
                socket.connect(inetSocketAddress, 5000);
                this.m_InputStream = this.m_Socket.getInputStream();
                this.m_OutputStream = this.m_Socket.getOutputStream();
                this.m_boRun = true;
                this.m_iCommunicationStep = SettingStep.Step_AuthenticationRequest;
                this.LOG.i("Dirty", "Dirty success");
                z = true;
            } catch (InterruptedException e) {
                e.printStackTrace();
                z = false;
                this.m_bDirty3Times++;
            } catch (SocketException e2) {
                CloseSocket();
                e2.printStackTrace();
                z = false;
                this.m_bDirty3Times++;
            } catch (SocketTimeoutException e3) {
                CloseSocket();
                e3.printStackTrace();
                z = false;
                this.m_bDirty3Times++;
            } catch (UnknownHostException e4) {
                e4.printStackTrace();
                CloseSocket();
                z = false;
                this.m_bDirty3Times++;
            } catch (IOException e5) {
                e5.printStackTrace();
                CloseSocket();
                z = false;
                this.m_bDirty3Times++;
            }
            this.m_bDirty3Times++;
        }
        if (i == 2) {
            this.bIsInitiSocketFail = true;
        }
        return z;
    }

    public void SetRetry(boolean z) {
        this.m_bRetry = z;
    }

    public boolean Reconnection() {
        if (!this.m_bRetry) {
            return false;
        }
        this.LOG.e("Reconnection", "sleep1000");
        try {
            InitialByteDate();
            sleep(1000L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return InitSocket();
    }

    public void StopForNextCommand() {
        this.m_bNextCommand = true;
        this.m_boRun = false;
        this.LOG.i(this.TAG, "StopForNextCommand");
    }

    public void CloseSocket() {
        OutputStream outputStream = this.m_OutputStream;
        if (outputStream != null) {
            try {
                outputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            this.m_OutputStream = null;
        }
        InputStream inputStream = this.m_InputStream;
        if (inputStream != null) {
            try {
                inputStream.close();
            } catch (IOException e2) {
                e2.printStackTrace();
            }
            this.m_InputStream = null;
        }
        Socket socket = this.m_Socket;
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException e3) {
                e3.printStackTrace();
            }
            this.m_Socket = null;
        }
    }

    public int WriteRequest(byte[] bArr, int i, int i2) {
        OutputStream outputStream = this.m_OutputStream;
        if (outputStream != null) {
            try {
                outputStream.write(bArr, i, i2);
                this.m_OutputStream.flush();
                return i2;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return 0;
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x0059  */
    /* JADX WARN: Removed duplicated region for block: B:14:0x006c  */
    /* JADX WARN: Removed duplicated region for block: B:17:0x0065  */
    /* JADX WARN: Removed duplicated region for block: B:9:0x0049  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public boolean ReadResponse(int i) {
        int i2;
        int i3;
        boolean z;
        StartTimerOut(i);
        InputStream inputStream = this.m_InputStream;
        boolean z2 = false;
        if (inputStream != null && (i2 = this.m_iNeedRead) > 0) {
            try {
                i3 = inputStream.read(this.m_lpReadData, this.m_offsetRead, i2);
                z = true;
            } catch (SocketException e) {
                this.LOG.i("SocketException", e.toString());
                e.printStackTrace();
                i3 = 0;
                z = false;
                if (i3 > 0) {
                }
                if (i3 != -1) {
                }
                if (!z2) {
                }
                return z2;
            } catch (SocketTimeoutException e2) {
                this.LOG.i("SocketTimeoutException", e2.toString());
                e2.printStackTrace();
                i3 = 0;
                z = false;
                if (i3 > 0) {
                }
                if (i3 != -1) {
                }
                if (!z2) {
                }
                return z2;
            } catch (IOException e3) {
                this.LOG.i("IOException", e3.toString());
                e3.printStackTrace();
                i3 = 0;
                z = false;
                if (i3 > 0) {
                }
                if (i3 != -1) {
                }
                if (!z2) {
                }
                return z2;
            }
            if (i3 > 0) {
                this.m_iNeedRead -= i3;
                this.m_offsetRead += i3;
                StopTimerOut();
            }
            if (i3 != -1) {
                this.LOG.i("nTemp", String.valueOf(i3));
            } else {
                z2 = z;
            }
        } else {
            StopTimerOut();
        }
        if (!z2) {
            this.LOG.e("ReadResponse-Error", String.valueOf(this.m_iNeedRead));
            this.LOG.e("ReadResponse-bRet", String.valueOf(z2));
        }
        return z2;
    }

    public int GetOffsetRead() {
        return this.m_offsetRead;
    }

    public void RemoveAllResource() {
        if (this.m_imageData != null) {
            this.m_imageData = null;
        }
        if (this.m_maskData != null) {
            this.m_maskData = null;
        }
        if (this.m_duplexData != null) {
            this.m_duplexData = null;
        }
        if (this.m_OneJob != null) {
            this.m_OneJob = null;
        }
        if (this.m_lpReadData != null) {
            this.m_lpReadData = null;
        }
        this.m_offsetWrite = 0L;
        this.m_offsetRead = 0;
        this.m_iNeedRead = 0;
        StopTimerOut();
    }

    private void InitialByteDate() {
        this.m_offsetWrite = 0L;
        this.m_offsetRead = 0;
        this.m_iNeedRead = 0;
        StopTimerOut();
    }

    public boolean IsReadComplete() {
        return this.m_iNeedRead == 0;
    }

    public void StopTag(String str) {
        this.TAG = str;
        Stop();
    }

    public void Stop() {
        this.LOG.i(this.TAG, "Stop " + this.TAG);
        this.m_boRun = false;
        this.m_bNextCommand = false;
        CloseSocket();
    }

    /* loaded from: classes.dex */
    public class TimeOutTask extends TimerTask {
        public TimeOutTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            HitiPPR_PrinterCommand.this.LOG.i(HitiPPR_PrinterCommand.this.TAG, "RUN TIMEOUT");
            HitiPPR_PrinterCommand.this.m_iCommunicationStep = SettingStep.Step_TimeOutError;
            try {
                HitiPPR_PrinterCommand.this.m_InputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void StartTimerOut(int i) {
        if (this.m_TimeOutTimer == null) {
            if (i == 0) {
                i = 5000;
            }
            this.m_TimeOutTimer = new Timer(true);
            TimeOutTask timeOutTask = new TimeOutTask();
            this.m_TimeOutTask = timeOutTask;
            this.m_TimeOutTimer.schedule(timeOutTask, i);
        }
    }

    public void StopTimerOut() {
        Timer timer = this.m_TimeOutTimer;
        if (timer != null) {
            timer.cancel();
            this.m_TimeOutTimer = null;
        }
        TimeOutTask timeOutTask = this.m_TimeOutTask;
        if (timeOutTask != null) {
            timeOutTask.cancel();
            this.m_TimeOutTask = null;
        }
    }

    public void SetErrorMSG(String str) {
        this.m_ErrorString = GetErrorMSG(str);
    }

    public String GetErrorMSG(String str) {
        if (!str.contains(":")) {
            return str;
        }
        String substring = str.substring(0, str.indexOf(":"));
        if (str.length() > 5) {
            str = str.substring(str.indexOf(":") + 1, str.length());
        }
        this.LOG.i("strErrorCode", substring);
        this.LOG.i("iErrorCode", String.valueOf(substring));
        this.LOG.i("strRetMSG", str);
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0100)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0100);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0101)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0101);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0102)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0102);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0300)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0300);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0301)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0301);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0400)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0400);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0500)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0500);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0501)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0501);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0502)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0502);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0503)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0503);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_1300)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_1300);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_1400)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_1400);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0001)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0001);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0302)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0302);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0600)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0600);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0401)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0401);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0201)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0201);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0800)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0800);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0504)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0504);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0505)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0505);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0506)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0506);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0507)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0507);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0508)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0508);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0509)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0509);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0510)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0510);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0511)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0511);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0700)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0700);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0900)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0900);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_1000)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_1000);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_1200)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_1200);
        }
        if (substring.contains(PrinterErrorCode.ERROR_CODE_PRINTER_1500)) {
            return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_1500);
        }
        return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_UNKNOWN);
    }

    public String GetErrorMSGConnectFail() {
        return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_CONNECT);
    }

    public String GetErrorMSGTimeOut() {
        return this.m_Context.getString(this.R_STRING_ERROR_PRINTER_TIMEOUT);
    }

    public boolean IsRunning() {
        return this.m_boRun;
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        this.m_boRun = true;
        this.LOG.d(this.TAG, "PrinterCommand start!! " + new SimpleDateFormat("mm:ss:SS").format(new Date()));
        if (!InitSocket()) {
            DecideNextStep(SettingStep.Step_Error);
        } else {
            this.mRetryTimes = 2;
        }
        while (this.m_boRun) {
            try {
                StartRequest();
                sleep(50L);
            } catch (Exception e) {
                e.printStackTrace();
                this.m_boRun = false;
            }
        }
        if (!this.m_bNextCommand) {
            Stop();
        }
        RemoveAllResource();
    }

    public SettingStep GetCurrentStep() {
        return this.m_iCommunicationStep;
    }

    public void DecideErrorStatus() {
        if (this.m_iCommunicationStep == SettingStep.Step_TimeOutError) {
            return;
        }
        this.m_iCommunicationStep = SettingStep.Step_Error;
    }

    public void DecideNextStepAndPrepareReadBuff(int i, int i2, SettingStep settingStep) {
        this.m_iNeedRead = i;
        this.m_offsetRead = i2;
        if (settingStep != null) {
            this.m_iCommunicationStep = settingStep;
        }
    }

    public void DecideNextStep(SettingStep settingStep) {
        this.m_iCommunicationStep = settingStep;
    }

    public boolean CheckCommandSuccess() {
        byte[] bArr = this.m_lpReadData;
        if (bArr.length > 3 && bArr[2] == 64 && bArr[3] == 0) {
            return true;
        }
        this.LOG.i("CheckCommandSuccess[2]", Integer.toHexString(bArr[2]));
        this.LOG.i("CheckCommandSuccess[3]", Integer.toHexString(this.m_lpReadData[3]));
        return false;
    }

    public boolean CheckCommandSuccess(byte[] bArr) {
        byte[] bArr2 = this.m_lpReadData;
        return bArr2.length > 3 && bArr2[2] == bArr[0] && bArr2[3] == bArr[1];
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean IsResponseError() {
        return this.m_iCommunicationStep == SettingStep.Step_response_Error;
    }

    public boolean IsConnectError() {
        return this.m_iCommunicationStep == SettingStep.Step_Error;
    }

    public boolean IsTimeoutError() {
        return this.m_iCommunicationStep == SettingStep.Step_TimeOutError;
    }

    public String GetPrinterStatus(Byte b) {
        if (b.byteValue() == 0) {
            return this.m_Context.getString(this.R_STRING_PRINTER_STATUS_INITIALIZING);
        }
        if (b.byteValue() == 1) {
            return this.m_Context.getString(this.R_STRING_PRINTER_STATUS_IDLE);
        }
        if (b.byteValue() == 2) {
            return this.m_Context.getString(this.R_STRING_PRINTER_STATUS_PRINTING);
        }
        if (b.byteValue() == 3) {
            return this.m_Context.getString(this.R_STRING_PRINTER_STATUS_PAUSED);
        }
        return null;
    }

    public boolean Authentication_Request() {
        byte[] bArr = new byte[128];
        byte[] bytes = m_strInputPassword.getBytes();
        Byte b = (byte) 0;
        byte[] bytes2 = m_strInputPassword.getBytes();
        bArr[0] = 0;
        bArr[1] = 9;
        bArr[2] = Byte.MIN_VALUE;
        bArr[3] = 0;
        bArr[4] = 6;
        bArr[5] = 1;
        bArr[6] = 7;
        bArr[7] = 1;
        bArr[8] = BinaryMemcacheOpcodes.STAT;
        Byte b2 = b;
        for (int i = 0; i < 4; i++) {
            b2 = Byte.valueOf((byte) (b2.byteValue() + 1));
        }
        bArr[9] = b2.byteValue();
        for (int i2 = 0; i2 < bytes.length; i2++) {
            bArr[10 + i2] = bytes[i2];
        }
        int length = 10 + bytes.length;
        int i3 = length + 1;
        bArr[length] = 7;
        int i4 = i3 + 1;
        bArr[i3] = 1;
        int i5 = i4 + 1;
        bArr[i4] = BinaryMemcacheOpcodes.SETQ;
        for (int i6 = 0; i6 < 4; i6++) {
            b = Byte.valueOf((byte) (b.byteValue() + 1));
        }
        int i7 = i5 + 1;
        bArr[i5] = b.byteValue();
        for (int i8 = 0; i8 < bytes2.length; i8++) {
            bArr[i7 + i8] = bytes2[i8];
        }
        int length2 = i7 + bytes2.length;
        int i9 = length2 + 1;
        bArr[length2] = -1;
        return WriteRequest(bArr, 0, i9) == i9;
    }

    public boolean Get_NetWork_Info_Request() {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 7, 1, -1, 0}, 0, 8) == 8;
    }

    public boolean Get_Product_ID_Request() {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 1, 1, -1, 1, 1, 1}, 0, 10) == 10;
    }

    public boolean Get_Printer_Info_Request(String str) {
        int i = 16;
        byte[] bArr = new byte[16];
        bArr[0] = 0;
        bArr[1] = 9;
        bArr[2] = Byte.MIN_VALUE;
        bArr[3] = 0;
        bArr[4] = 1;
        bArr[5] = 1;
        bArr[6] = -1;
        bArr[7] = 5;
        bArr[8] = 1;
        bArr[9] = 1;
        bArr[10] = 1;
        bArr[11] = 4;
        bArr[12] = 1;
        bArr[13] = 5;
        bArr[14] = 1;
        bArr[15] = 6;
        if (str.equals(WirelessType.TYPE_P231) || str.equals(WirelessType.TYPE_P232) || str.equals(WirelessType.TYPE_P235)) {
            bArr[16] = 1;
            i = 18;
            bArr[17] = BinaryMemcacheOpcodes.ADDQ;
        }
        return WriteRequest(bArr, 0, i) == i;
    }

    public boolean Get_Printer_Status_Request() {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 3, 2, -1}, 0, 7) == 7;
    }

    public boolean Create_Job_Request() {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 2, 1, -1}, 0, 7) == 7;
    }

    public boolean Start_Job_Request() {
        this.LOG.i("Size " + String.valueOf(this.m_OneJob.lSize), "Start_Job_Request");
        this.LOG.i("Texture " + String.valueOf((int) this.m_OneJob.bTxtr), "Start_Job_Request");
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 2, 2, 3, 2, 1, 4, (byte) (this.m_OneJob.shJobId >> 24), (byte) (this.m_OneJob.shJobId >> 16), (byte) (this.m_OneJob.shJobId >> 8), (byte) (this.m_OneJob.shJobId & 255), 1, 1, 10, 1, this.m_OneJob.bFrmt, 2, 2, 2, 2, (byte) (this.m_OneJob.shCopies >> 8), (byte) (this.m_OneJob.shCopies & 255), 3, 2, 3, 4, (byte) ((int) (this.m_OneJob.lSize >> 24)), (byte) ((int) (this.m_OneJob.lSize >> 16)), (byte) ((int) (this.m_OneJob.lSize >> 8)), (byte) ((int) this.m_OneJob.lSize), 1, 1, 7, 1, this.m_OneJob.bQlty, 1, 1, 8, 1, this.m_OneJob.bType, 1, 1, 9, 1, this.m_OneJob.bMSize, 1, 1, BinaryMemcacheOpcodes.DECREMENTQ, 1, this.m_OneJob.bPrintLayout, 9, 1, 13, 1, this.m_OneJob.bTxtr, 9, 1, BinaryMemcacheOpcodes.APPEND, 1, this.m_OneJob.boDuplex, 1, 2, 5, 1, this.m_OneJob.boMaskColor, 1, 1, BinaryMemcacheOpcodes.APPENDQ, 1, this.m_OneJob.bSharpen, -1}, 0, 74) == 74;
    }

    public boolean Get_Job_Status() {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 3, 1, 3, 2, 1, 4, (byte) (this.m_OneJob.shJobId >> 24), (byte) (this.m_OneJob.shJobId >> 16), (byte) (this.m_OneJob.shJobId >> 8), (byte) (this.m_OneJob.shJobId & 255), -1}, 0, 15) == 15;
    }

    public long Send_Data_Request(long j) {
        long MaskHeader;
        int[] iArr = new int[this.m_OneJob.iTotal];
        iArr[0] = (int) this.m_OneJob.lSize;
        WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 4, 3, 3, 2, 1, 4, (byte) (this.m_OneJob.shJobId >> 24), (byte) (this.m_OneJob.shJobId >> 16), (byte) (this.m_OneJob.shJobId >> 8), (byte) (this.m_OneJob.shJobId & 255), 1, 4, 1, 1, 0, 3, 4, 2, 4, (byte) (j >> 24), (byte) (j >> 16), (byte) (j >> 8), (byte) j, -1}, 0, 28);
        if (this.m_OneJob.iTotal > 1) {
            if (this.m_maskData != null) {
                iArr[1] = this.m_OneJob.iMaskSize;
            }
            if (this.m_duplexData != null) {
                iArr[1] = this.m_OneJob.iDuplexSize;
            }
        }
        if (this.m_duplexData == null) {
            MaskHeader = MaskHeader(false, this.m_OneJob.iTotal, iArr);
        } else {
            MaskHeader = MaskHeader(true, this.m_OneJob.iTotal, iArr);
        }
        long WriteRequest = MaskHeader + WriteRequest(this.m_imageData, (int) this.m_offsetWrite, (int) this.m_OneJob.lSize);
        if (this.m_OneJob.iTotal <= 1) {
            return WriteRequest;
        }
        if (this.m_maskData != null) {
            WriteRequest += WriteRequest(r0, 0, this.m_OneJob.iMaskSize);
        }
        return this.m_duplexData != null ? WriteRequest + WriteRequest(r0, 0, this.m_OneJob.iDuplexSize) : WriteRequest;
    }

    public long MaskHeader(boolean z, int i, int... iArr) {
        int i2;
        int i3 = (i * 8) + 1;
        byte[] bArr = new byte[i3];
        byte b = 0;
        for (int i4 = 0; i4 < i; i4++) {
            b = (byte) (b + 1);
        }
        bArr[0] = b;
        int i5 = 1;
        int i6 = 1;
        for (int i7 = 0; i7 < i; i7++) {
            if (i7 != 0) {
                i6 = z ? 1 : 2;
            }
            int i8 = i5 + 1;
            bArr[i5] = (byte) (i6 >> 24);
            int i9 = i8 + 1;
            bArr[i8] = (byte) (i6 >> 16);
            int i10 = i9 + 1;
            bArr[i9] = (byte) (i6 >> 8);
            int i11 = i10 + 1;
            bArr[i10] = (byte) (i6 & 255);
            if (i7 == 0) {
                i2 = i3;
            } else {
                int i12 = 0;
                for (int i13 = 0; i13 < i7; i13++) {
                    i12 += iArr[i13];
                }
                i2 = i12 + i3;
            }
            int i14 = i11 + 1;
            bArr[i11] = (byte) (i2 >> 24);
            int i15 = i14 + 1;
            bArr[i14] = (byte) (i2 >> 16);
            int i16 = i15 + 1;
            bArr[i15] = (byte) (i2 >> 8);
            i5 = i16 + 1;
            bArr[i16] = (byte) (i2 & 255);
        }
        return WriteRequest(bArr, 0, i3);
    }

    public boolean Get_Printer_Capabilities_Request() {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 1, 2, -1, 1, 1, BinaryMemcacheOpcodes.REPLACEQ}, 0, 10) == 10;
    }

    public boolean Get_Update_Firmware_Request() {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 5, 2, -1}, 0, 7) == 7;
    }

    public long Send_Firmware_Data_Request(long j) {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 4, 3, 1, 4, 1, 1, 1, 3, 4, 2, 4, (byte) (j >> 24), (byte) (j >> 16), (byte) (j >> 8), (byte) j, -1}, 0, 20);
    }

    public long Send_Firmware_Content_Request(byte[] bArr) {
        return WriteRequest(bArr, 0, bArr.length);
    }

    public boolean Auto_Power_off_Request(byte[] bArr) {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 0, 0, -1, -91, 0, 6, 80, -32, 49, 0, bArr[0], bArr[1]}, 0, 16) == 16;
    }

    public boolean Configure_NetWork_Setting_Request(String str, String str2) {
        byte[] bArr = new byte[128];
        bArr[0] = 0;
        bArr[1] = 9;
        bArr[2] = Byte.MIN_VALUE;
        bArr[3] = 0;
        bArr[4] = 7;
        bArr[5] = 2;
        bArr[6] = 1;
        bArr[7] = 8;
        bArr[8] = 1;
        bArr[9] = 1;
        bArr[10] = 0;
        bArr[11] = 7;
        bArr[12] = 8;
        bArr[13] = 2;
        bArr[14] = (byte) str.length();
        byte[] bytes = str.getBytes();
        int i = 15;
        int i2 = 0;
        while (i2 < str.length()) {
            bArr[i] = bytes[i2];
            i2++;
            i++;
        }
        if (str2.length() != 0) {
            int i3 = i + 1;
            bArr[i] = 1;
            int i4 = i3 + 1;
            bArr[i3] = 8;
            int i5 = i4 + 1;
            bArr[i4] = 3;
            int i6 = i5 + 1;
            bArr[i5] = 1;
            int i7 = i6 + 1;
            bArr[i6] = 0;
            int i8 = i7 + 1;
            bArr[i7] = 8;
            int i9 = i8 + 1;
            bArr[i8] = 8;
            int i10 = i9 + 1;
            bArr[i9] = 4;
            int i11 = i10 + 1;
            bArr[i10] = (byte) str2.length();
            byte[] bytes2 = str2.getBytes();
            i = i11;
            int i12 = 0;
            while (i12 < str2.length()) {
                bArr[i] = bytes2[i12];
                i12++;
                i++;
            }
        }
        int i13 = i + 1;
        bArr[i] = -1;
        return WriteRequest(bArr, 0, i13) == i13;
    }

    public boolean Get_Print_Frame_Request() {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 0, 0, -1, -91, 0, 4, 80, Byte.MIN_VALUE, 5, 1}, 0, 14) == 14;
    }

    public boolean Error_Recovery_Request() {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 5, 1, -1}, 0, 7) == 7;
    }

    public boolean Get_Print_Frame_Or_Page_Request(byte b) {
        return WriteRequest(new byte[]{0, 9, Byte.MIN_VALUE, 0, 0, 0, -1, -91, 0, 4, 80, Byte.MIN_VALUE, 5, b}, 0, 14) == 14;
    }

    public int GetTotalSize(int i, int... iArr) {
        int i2 = 0;
        for (int i3 = 0; i3 < i; i3++) {
            i2 += iArr[i3];
        }
        return (i * 8) + 1 + i2;
    }

    public void setPhotoData(byte[] bArr) {
        this.m_imageData = bArr;
    }

    public String GetWirelessType(byte[] bArr, int i) {
        byte b = bArr[i];
        if (b == 5 && bArr[i + 1] == 4) {
            return WirelessType.TYPE_P231;
        }
        if (b == 5 && bArr[i + 1] == 7) {
            return WirelessType.TYPE_P232;
        }
        if (b == 5 && bArr[i + 1] == 2) {
            return WirelessType.TYPE_P520L;
        }
        if (b == 5 && bArr[i + 1] == 10) {
            return WirelessType.TYPE_P310W;
        }
        if (b == 5 && bArr[i + 1] == 1) {
            return WirelessType.TYPE_P750L;
        }
        if (b == 5 && bArr[i + 1] == 9) {
            return WirelessType.TYPE_P461;
        }
        if (b == 0 && bArr[i + 1] == 15) {
            return WirelessType.TYPE_P530D;
        }
        if (b == 80 && bArr[i + 1] == 19) {
            return WirelessType.TYPE_P462;
        }
        return WirelessType.TYPE_UNKNOWN;
    }

    public int GetPrinterPageNumber(String str, long j) {
        long j2;
        if (str == null) {
            return -1;
        }
        if (!str.equals(WirelessType.TYPE_P231) && !str.equals(WirelessType.TYPE_P232)) {
            if (str.equals(WirelessType.TYPE_P310W)) {
                j2 = j / 4;
            } else if (str.equals(WirelessType.TYPE_P461)) {
                j2 = j / 4;
            } else if (str.equals(WirelessType.TYPE_P462)) {
                j2 = j / 4;
            } else {
                if (str.equals(WirelessType.TYPE_P520L) || str.equals(WirelessType.TYPE_P750L)) {
                    return (int) j;
                }
                return -1;
            }
            return (int) j2;
        }
        return (int) j;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int readNotComplete(int i) {
        StopTimerOut();
        if (i <= 0) {
            DecideNextStep(SettingStep.Step_TimeOutError);
            return -100;
        }
        return GetOffsetRead();
    }

    public void setRetryTimes(int i) {
        this.LOG.d(this.TAG, "setRetryTimes times:" + i);
        this.mRetryTimes = i;
    }

    public int getRetryTimes() {
        return this.mRetryTimes;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isNeedRetry() {
        if (this.bIsInitiSocketFail) {
            return false;
        }
        this.LOG.d(this.TAG, "isNeedRetry times:" + getRetryTimes());
        return getRetryTimes() >= 0;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void reconnection(SettingStep settingStep) {
        if (this.m_boRun) {
            this.LOG.e(this.TAG, "reconnection: " + settingStep.name() + " times: " + getRetryTimes());
            StopTimerOut();
            setRetryTimes(getRetryTimes() + (-1));
            Stop();
            SendMessage(401, settingStep.name());
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void sdCardPlugCheck() {
        byte[] bArr = this.m_lpReadData;
        byte b = bArr[2];
        if (b == 71 && bArr[3] == 1) {
            SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_FIND_NO_STORAGEID));
            return;
        }
        if (b == 70 && bArr[3] == 5) {
            SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_NOT_SUPPORT_STORAGE));
        } else if (b == 70 && bArr[3] == 6) {
            SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_STORAGE_ACCESS_DENIED));
        }
    }
}
