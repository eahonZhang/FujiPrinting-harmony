package com.asdc.fushi.utils;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public class CommonDialog extends Dialog {
    private ListView ble_device_list;
    private ImageView detail_item_quit;
    private ImageView imageIv;
    private OnDialogCloseListener mListener;
    private String title;
    private TextView titleTv;

    /* loaded from: classes.dex */
    public interface OnDialogCloseListener {
        void onDialogClose();
    }

    public CommonDialog(Context context) {
        super(context, R.style.CustomDialog2);
        setContentView(R.layout.dialog_list_layout);
        setCanceledOnTouchOutside(true);
        initView();
        refreshView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
    }

    public void setAdapter(BaseAdapter baseAdapter) {
        this.ble_device_list.setAdapter((ListAdapter) baseAdapter);
    }

    public void getListView(AdapterView.OnItemClickListener onItemClickListener) {
        this.ble_device_list.setOnItemClickListener(onItemClickListener);
    }

    private void refreshView() {
        if (!TextUtils.isEmpty(this.title)) {
            this.titleTv.setText(this.title);
            this.titleTv.setVisibility(0);
        } else {
            this.titleTv.setVisibility(8);
        }
        this.detail_item_quit.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.utils.CommonDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CommonDialog.this.dismiss();
                if (CommonDialog.this.mListener != null) {
                    CommonDialog.this.mListener.onDialogClose();
                }
            }
        });
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
        refreshView();
    }

    private void initView() {
        this.titleTv = (TextView) findViewById(R.id.title);
        this.imageIv = (ImageView) findViewById(R.id.image);
        this.ble_device_list = (ListView) findViewById(R.id.ble_device_list);
        this.detail_item_quit = (ImageView) findViewById(R.id.detail_item_quit);
    }

    public CommonDialog setTitle(String str) {
        this.title = str;
        return this;
    }

    public void setOnDialogCloseListener(OnDialogCloseListener onDialogCloseListener) {
        this.mListener = onDialogCloseListener;
    }
}
