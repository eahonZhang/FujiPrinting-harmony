package com.asdc.fushi.ui.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import com.asdc.fushi.R;
import com.asdc.fushi.utils.StringUtil;
import com.clj.fastble.BleManager;
import com.clj.fastble.data.BleDevice;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class DeviceAdapter extends BaseAdapter {
    private List<BleDevice> bleDeviceList = new ArrayList();
    private Context context;
    private OnDeviceClickListener mListener;

    /* loaded from: classes.dex */
    public interface OnDeviceClickListener {
        void onConnect(BleDevice bleDevice);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return 0L;
    }

    public DeviceAdapter(Context context) {
        this.context = context;
    }

    public void addDevice(BleDevice bleDevice) {
        removeDevice(bleDevice);
        this.bleDeviceList.add(bleDevice);
    }

    public void removeDevice(BleDevice bleDevice) {
        for (int i = 0; i < this.bleDeviceList.size(); i++) {
            if (bleDevice.getKey().equals(this.bleDeviceList.get(i).getKey())) {
                this.bleDeviceList.remove(i);
            }
        }
    }

    public void clearConnectedDevice() {
        for (int i = 0; i < this.bleDeviceList.size(); i++) {
            if (BleManager.getInstance().isConnected(this.bleDeviceList.get(i))) {
                this.bleDeviceList.remove(i);
            }
        }
    }

    public void clearScanDevice() {
        for (int i = 0; i < this.bleDeviceList.size(); i++) {
            if (!BleManager.getInstance().isConnected(this.bleDeviceList.get(i))) {
                this.bleDeviceList.remove(i);
            }
        }
    }

    public void clear() {
        clearConnectedDevice();
        clearScanDevice();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.bleDeviceList.size();
    }

    @Override // android.widget.Adapter
    public BleDevice getItem(int i) {
        if (i > this.bleDeviceList.size()) {
            return null;
        }
        return this.bleDeviceList.get(i);
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        if (view != null) {
            viewHolder = (ViewHolder) view.getTag();
        } else {
            view = View.inflate(this.context, R.layout.adapter_device, null);
            viewHolder = new ViewHolder();
            view.setTag(viewHolder);
            viewHolder.img_blue = (ImageView) view.findViewById(R.id.img_blue);
            viewHolder.txt_name = (TextView) view.findViewById(R.id.txt_name);
            viewHolder.txt_mac = (TextView) view.findViewById(R.id.txt_mac);
            viewHolder.adapter_relative = (RelativeLayout) view.findViewById(R.id.adapter_relative);
        }
        final BleDevice item = getItem(i);
        if (item != null) {
            boolean isConnected = BleManager.getInstance().isConnected(item);
            String name = item.getName();
            String mac = item.getMac();
            viewHolder.txt_name.setText(name);
            viewHolder.txt_mac.setText(getWifiMac(mac));
            if (isConnected) {
                viewHolder.img_blue.setImageResource(R.mipmap.ic_blue_remote);
                viewHolder.txt_name.setTextColor(-14816842);
                viewHolder.txt_mac.setTextColor(-14816842);
            } else {
                viewHolder.img_blue.setImageResource(R.mipmap.ic_blue_remote);
                viewHolder.txt_name.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                viewHolder.txt_mac.setTextColor(ViewCompat.MEASURED_STATE_MASK);
            }
        }
        viewHolder.adapter_relative.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.DeviceAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (DeviceAdapter.this.mListener != null) {
                    DeviceAdapter.this.mListener.onConnect(item);
                }
            }
        });
        return view;
    }

    /* loaded from: classes.dex */
    class ViewHolder {
        RelativeLayout adapter_relative;
        ImageView img_blue;
        TextView txt_mac;
        TextView txt_name;

        ViewHolder() {
        }
    }

    public void setOnDeviceClickListener(OnDeviceClickListener onDeviceClickListener) {
        this.mListener = onDeviceClickListener;
    }

    private String getWifiMac(String str) {
        if (StringUtil.isEmpty(str)) {
            return "";
        }
        String replaceAll = Long.toHexString(Long.valueOf(Long.parseLong(str.replaceAll(":", ""), 16)).longValue() - 1).toUpperCase().replaceAll("(.{2})", "$1:");
        return replaceAll.length() > 0 ? replaceAll.substring(0, replaceAll.length() - 1) : replaceAll;
    }
}
