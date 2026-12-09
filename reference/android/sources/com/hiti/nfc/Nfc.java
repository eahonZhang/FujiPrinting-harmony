package com.hiti.nfc;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.nfc.FormatException;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.MifareUltralight;
import android.nfc.tech.Ndef;
import android.nfc.tech.NdefFormatable;
import android.nfc.tech.NfcV;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
import com.hiti.nfc.mifare.MifareUltraTech;
import com.hiti.nfc.nfcv.NfcvTech;
import java.io.IOException;
import java.util.Locale;

/* loaded from: classes.dex */
public class Nfc {
    public static final String NFC_DATA = "NFC data";
    public static final int NFC_IS_WRITING = 5;
    public static final int NFC_WRITE_FAILED = 3;
    public static final int NFC_WRITE_SUCCESS = 4;
    private static final boolean localLOG = false;
    private static final String tag = "Nfc";
    protected NfcTagData tagData;

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes.dex */
    public class NfcTagData {
        byte[] ID;
        NdefMessage ndefMsg = null;
        public Tag nfcTag;
        String[] techArray;

        protected NfcTagData() {
        }
    }

    public static Nfc getNfcInstance(Intent intent) {
        Tag tag2 = (Tag) intent.getParcelableExtra("android.nfc.extra.TAG");
        if (tag2 == null) {
            return null;
        }
        if (MifareUltralight.get(tag2) != null) {
            return new MifareUltraTech(intent);
        }
        if (NfcV.get(tag2) != null) {
            return new NfcvTech(intent);
        }
        if (Ndef.get(tag2) != null) {
            return new Nfc(intent);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Nfc(Intent intent) {
        this.tagData = null;
        Tag tag2 = (Tag) intent.getParcelableExtra("android.nfc.extra.TAG");
        if (tag2 != null) {
            NfcTagData nfcTagData = new NfcTagData();
            this.tagData = nfcTagData;
            nfcTagData.nfcTag = tag2;
            this.tagData.ID = tag2.getId();
            this.tagData.techArray = tag2.getTechList();
            Parcelable[] parcelableArrayExtra = intent.getParcelableArrayExtra("android.nfc.extra.NDEF_MESSAGES");
            if (parcelableArrayExtra != null) {
                this.tagData.ndefMsg = (NdefMessage) parcelableArrayExtra[0];
            }
        }
    }

    public void readNFC(final Handler handler) {
        new Thread(new Runnable() { // from class: com.hiti.nfc.Nfc.1
            @Override // java.lang.Runnable
            public void run() {
                if (Nfc.this.tagData.ndefMsg == null) {
                    Nfc.this.tagData.ndefMsg = Nfc.this.InternalReadNFC();
                }
                Message obtain = Message.obtain();
                Bundle bundle = new Bundle();
                bundle.putParcelable(Nfc.NFC_DATA, Nfc.this.tagData.ndefMsg);
                obtain.setData(bundle);
                handler.sendMessage(obtain);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public NdefMessage InternalReadNFC() {
        Ndef ndef = Ndef.get(this.tagData.nfcTag);
        try {
            if (ndef != null) {
                try {
                    ndef.connect();
                    NdefMessage ndefMessage = ndef.getNdefMessage();
                    try {
                        if (!ndef.isConnected()) {
                            return ndefMessage;
                        }
                        ndef.close();
                        return ndefMessage;
                    } catch (IOException e) {
                        e.printStackTrace();
                        return ndefMessage;
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                    try {
                        if (ndef.isConnected()) {
                            ndef.close();
                        }
                    } catch (IOException e3) {
                        e3.printStackTrace();
                    }
                }
            }
            return null;
        } catch (Throwable th) {
            try {
                if (ndef.isConnected()) {
                    ndef.close();
                }
            } catch (IOException e4) {
                e4.printStackTrace();
            }
            throw th;
        }
    }

    public static void enableNdefExchangeMode(NfcAdapter nfcAdapter, Activity activity, PendingIntent pendingIntent) {
        if (nfcAdapter == null || activity == null || pendingIntent == null) {
            throw new IllegalArgumentException("all the parameter should not be null");
        }
        IntentFilter intentFilter = new IntentFilter("android.nfc.action.NDEF_DISCOVERED");
        try {
            intentFilter.addDataType("application/" + activity.getApplicationContext().getPackageName().toLowerCase(Locale.ENGLISH).replace("com.", ""));
        } catch (IntentFilter.MalformedMimeTypeException e) {
            e.printStackTrace();
        }
        IntentFilter intentFilter2 = new IntentFilter("android.nfc.action.TAG_DISCOVERED");
        Tag tag2 = (Tag) activity.getIntent().getParcelableExtra("android.nfc.extra.TAG");
        String[][] strArr = null;
        if (tag2 != null) {
            if (MifareUltralight.get(tag2) != null) {
                strArr = new String[][]{new String[]{MifareUltralight.class.getName()}};
            } else if (NfcV.get(tag2) != null) {
                strArr = new String[][]{new String[]{NfcV.class.getName()}};
            }
        }
        nfcAdapter.enableForegroundDispatch(activity, pendingIntent, new IntentFilter[]{intentFilter, intentFilter2}, strArr);
    }

    public void writeNFC(final String str, final String str2, final String str3, final Handler handler) {
        if (str3 == null || handler == null) {
            return;
        }
        new Thread(new Runnable() { // from class: com.hiti.nfc.Nfc.2
            int retVal = 3;

            @Override // java.lang.Runnable
            public void run() {
                NdefMessage produceNdefMessage = Nfc.this.produceNdefMessage(str, str2, str3);
                Nfc.this.internalWriteNFC(produceNdefMessage);
                if (produceNdefMessage.equals(Nfc.this.InternalReadNFC())) {
                    this.retVal = 4;
                }
                Message obtain = Message.obtain();
                obtain.what = this.retVal;
                handler.sendMessage(obtain);
            }
        }).start();
    }

    protected int internalWriteNFC(NdefMessage ndefMessage) {
        if (ndefMessage == null) {
            return 3;
        }
        int length = ndefMessage.toByteArray().length;
        Ndef ndef = Ndef.get(this.tagData.nfcTag);
        try {
            try {
                if (ndef != null) {
                    try {
                        try {
                            if (!ndef.isWritable()) {
                                try {
                                    if (ndef.isConnected()) {
                                        ndef.close();
                                    }
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                                return 3;
                            }
                            if (ndef.getMaxSize() < length) {
                                try {
                                    if (ndef.isConnected()) {
                                        ndef.close();
                                    }
                                } catch (IOException e2) {
                                    e2.printStackTrace();
                                }
                                return 3;
                            }
                            ndef.connect();
                            ndef.writeNdefMessage(ndefMessage);
                            try {
                                if (ndef.isConnected()) {
                                    ndef.close();
                                }
                            } catch (IOException e3) {
                                e3.printStackTrace();
                            }
                        } catch (FormatException e4) {
                            e4.printStackTrace();
                            if (!ndef.isConnected()) {
                                return 3;
                            }
                            ndef.close();
                            return 3;
                        }
                    } catch (IOException e5) {
                        e5.printStackTrace();
                        if (!ndef.isConnected()) {
                            return 3;
                        }
                        ndef.close();
                        return 3;
                    }
                } else {
                    NdefFormatable ndefFormatable = NdefFormatable.get(this.tagData.nfcTag);
                    try {
                        try {
                            if (ndefFormatable == null) {
                                return 3;
                            }
                            try {
                                ndefFormatable.connect();
                                ndefFormatable.format(ndefMessage);
                                try {
                                    if (ndefFormatable.isConnected()) {
                                        ndef.close();
                                    }
                                } catch (IOException e6) {
                                    e6.printStackTrace();
                                }
                            } catch (FormatException e7) {
                                e7.printStackTrace();
                                if (ndefFormatable.isConnected()) {
                                    ndef.close();
                                }
                                return 3;
                            } catch (IOException e8) {
                                e8.printStackTrace();
                                if (ndefFormatable.isConnected()) {
                                    ndef.close();
                                }
                                return 3;
                            }
                        } catch (Throwable th) {
                            try {
                                if (ndefFormatable.isConnected()) {
                                    ndef.close();
                                }
                            } catch (IOException e9) {
                                e9.printStackTrace();
                            }
                            throw th;
                        }
                    } catch (IOException e10) {
                        e10.printStackTrace();
                        return 3;
                    }
                }
                return 4;
            } catch (IOException e11) {
                e11.printStackTrace();
                return 3;
            }
        } catch (Throwable th2) {
            try {
                if (ndef.isConnected()) {
                    ndef.close();
                }
            } catch (IOException e12) {
                e12.printStackTrace();
            }
            throw th2;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public NdefMessage produceNdefMessage(String str, String str2, String str3) {
        NdefRecord createMime;
        if (str != null) {
            createMime = NdefRecord.createMime("application/" + str3, str.getBytes());
        } else {
            createMime = NdefRecord.createMime("application/" + str3, null);
        }
        NdefRecord createApplicationRecord = NdefRecord.createApplicationRecord(str3);
        if (str2 != null) {
            return new NdefMessage(createMime, NdefRecord.createMime("printer/" + str2, null), createApplicationRecord);
        }
        return new NdefMessage(createMime, createApplicationRecord);
    }
}
