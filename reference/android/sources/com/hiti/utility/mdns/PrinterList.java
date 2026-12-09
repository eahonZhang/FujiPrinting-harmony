package com.hiti.utility.mdns;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.widget.ImageView;
import android.widget.SimpleAdapter;
import com.hiti.bitmapmanager.BitmapMonitor;
import com.hiti.bitmapmanager.BitmapMonitorResult;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.utility.mdns.IMdns;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;

/* loaded from: classes.dex */
public abstract class PrinterList {
    SimpleAdapter adapter;
    AlertDialog.Builder builder;
    ArrayList<HashMap<String, Object>> mArrayListItem;
    Context mContext;

    protected abstract IMdns.IAdapter getAdapterIds();

    protected abstract int getIconId(IMdns.Icon icon);

    protected abstract int getIconSize();

    protected abstract void onClose();

    protected abstract void selectItem(int i);

    public PrinterList(Context context, String str) {
        this.mArrayListItem = null;
        this.mContext = context;
        this.mArrayListItem = new ArrayList<>();
        initial(context, str);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class MyViewBinder implements SimpleAdapter.ViewBinder {
        MyViewBinder() {
        }

        @Override // android.widget.SimpleAdapter.ViewBinder
        public boolean setViewValue(View view, Object obj, String str) {
            if (!(view instanceof ImageView) || !(obj instanceof Bitmap)) {
                return false;
            }
            ImageView imageView = (ImageView) view;
            imageView.setImageBitmap((Bitmap) obj);
            imageView.getLayoutParams().height = PrinterList.this.getIconSize();
            imageView.getLayoutParams().width = PrinterList.this.getIconSize();
            return true;
        }
    }

    public void initial(Context context, String str) {
        if (this.builder == null) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            this.builder = builder;
            builder.setTitle(str);
            IMdns.IAdapter adapterIds = getAdapterIds();
            SimpleAdapter simpleAdapter = new SimpleAdapter(this.mContext, this.mArrayListItem, adapterIds.itemListId(), new String[]{"ItemImage", "ItemName"}, new int[]{adapterIds.imageViewId(), adapterIds.textViewId()});
            this.adapter = simpleAdapter;
            simpleAdapter.setViewBinder(new MyViewBinder());
            this.builder.setAdapter(this.adapter, new DialogInterface.OnClickListener() { // from class: com.hiti.utility.mdns.PrinterList.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.dismiss();
                    PrinterList.this.clear();
                    PrinterList.this.selectItem(i);
                }
            });
            this.builder.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.hiti.utility.mdns.PrinterList.2
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialogInterface) {
                    dialogInterface.dismiss();
                    PrinterList.this.clear();
                    PrinterList.this.onClose();
                }
            });
        }
    }

    void clear() {
        this.mArrayListItem.clear();
    }

    public void show() {
        this.builder.show();
    }

    public boolean isShowing() {
        return this.builder.show().isShowing();
    }

    public void refresh(String str, String str2) {
        createDeviceIcon(str, str2);
        this.adapter.notifyDataSetChanged();
    }

    private Bitmap createDeviceIcon(String str, String str2) {
        Bitmap bitmap;
        BitmapMonitorResult bitmapMonitorResult;
        Bitmap bitmap2;
        IMdns.Icon icon = IMdns.Icon.printer;
        if (WirelessType.TYPE_P310W.contains(str) || WirelessType.TYPE_P461.contains(str) || WirelessType.TYPE_P462.contains(str)) {
            icon = IMdns.Icon.p310;
        } else if (WirelessType.TYPE_P520L.contains(str)) {
            icon = IMdns.Icon.p520;
        } else if (WirelessType.TYPE_P750L.contains(str)) {
            icon = IMdns.Icon.p750;
        }
        int iconSize = getIconSize();
        InputStream openRawResource = this.mContext.getResources().openRawResource(getIconId(icon));
        if (openRawResource != null) {
            bitmap = BitmapFactory.decodeStream(openRawResource);
            bitmapMonitorResult = BitmapMonitor.CreateScaledBitmap(bitmap, iconSize, iconSize, true);
            bitmap2 = bitmap;
        } else {
            bitmap = null;
            bitmapMonitorResult = null;
            bitmap2 = null;
        }
        if (bitmapMonitorResult != null && bitmapMonitorResult.IsSuccess()) {
            bitmap2 = bitmapMonitorResult.GetBitmap();
        }
        if (bitmap != null && !bitmap.isRecycled()) {
            bitmap.recycle();
        }
        if (bitmap2 != null) {
            HashMap<String, Object> hashMap = new HashMap<>();
            hashMap.put("ItemImage", bitmap2);
            hashMap.put("ItemName", str2);
            this.mArrayListItem.add(hashMap);
        }
        return bitmap2;
    }
}
