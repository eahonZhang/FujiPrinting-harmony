package com.asdc.fushi.ui.printer;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.KeyEvent;
import android.widget.ArrayAdapter;
import com.asdc.fushi.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class DeviceList {
    static DeviceList deviceList;
    static AlertDialog.Builder dialog;
    static Dialog dialogs;
    static List<String> itemList = new ArrayList();
    ArrayAdapter adapter;
    Context context;
    int selectItem = -1;

    /* loaded from: classes.dex */
    public interface ListCallBack {
        void select(int i);
    }

    private DeviceList(Context context) {
        this.context = context;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void destory() {
        deviceList.clear();
        deviceList = null;
        dialogs = null;
        dialog = null;
        List<String> list = itemList;
        if (list != null) {
            list.clear();
        }
    }

    public static DeviceList getInstance(Context context) {
        if (deviceList == null) {
            deviceList = new DeviceList(context);
        }
        return deviceList;
    }

    private boolean isShowing() {
        Dialog dialog2 = dialogs;
        return dialog2 != null && dialog2.isShowing();
    }

    public void add(String str) {
        if (itemList.contains(str)) {
            Log.d("printermanager", "printer item repeat, ignore " + str);
            return;
        }
        itemList.add(str);
        this.adapter.add(str);
        if (isShowing()) {
            this.adapter.notifyDataSetChanged();
            return;
        }
        AlertDialog create = dialog.create();
        dialogs = create;
        create.setCanceledOnTouchOutside(false);
        dialogs.setCancelable(false);
        dialogs.setOnKeyListener(new DialogInterface.OnKeyListener() { // from class: com.asdc.fushi.ui.printer.DeviceList.1
            @Override // android.content.DialogInterface.OnKeyListener
            public boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
                return false;
            }
        });
        dialogs.show();
    }

    public void clear() {
        this.adapter.clear();
    }

    public void build(final ListCallBack listCallBack) {
        if (dialog == null) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
            dialog = builder;
            builder.setTitle(this.context.getString(R.string.printer_list));
            ArrayAdapter arrayAdapter = new ArrayAdapter(this.context, android.R.layout.simple_selectable_list_item);
            this.adapter = arrayAdapter;
            dialog.setAdapter(arrayAdapter, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.printer.DeviceList.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    listCallBack.select(i);
                    dialogInterface.dismiss();
                    DeviceList.destory();
                }
            });
        }
    }
}
