package com.asdc.fushi.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import com.asdc.fushi.R;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity;
import com.asdc.fushi.utils.ScreenUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.bumptech.glide.Glide;
import java.util.List;

/* loaded from: classes.dex */
public class PhotoAdapter extends BaseAdapter {
    private List<Integer> Intergerlist;
    HolderView holder;
    private boolean isCloseShowSmall;
    public boolean isUriPath = true;
    private List<LocalFile> list;
    private String mClass;
    private UndeterminedPhotosActivity mContext;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public PhotoAdapter(UndeterminedPhotosActivity undeterminedPhotosActivity, List<LocalFile> list, List<Integer> list2, String str, boolean z) {
        this.mContext = undeterminedPhotosActivity;
        this.list = list;
        this.Intergerlist = list2;
        this.mClass = str;
        this.isCloseShowSmall = z;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        if (this.list.size() == 0) {
            return 0;
        }
        return this.list.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.list.get(i);
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        if (view == null) {
            this.holder = new HolderView();
            view = LayoutInflater.from(this.mContext).inflate(R.layout.item_photo, (ViewGroup) null);
            this.holder.photo = (ImageView) view.findViewById(R.id.photo);
            this.holder.photo_checkbox = (CheckBox) view.findViewById(R.id.photo_checkbox_image);
            this.holder.photo_sheets = (TextView) view.findViewById(R.id.photo_sheets);
            this.holder.photo_pixelSmall = (ImageView) view.findViewById(R.id.photo_pixel_small);
            view.setTag(this.holder);
        } else {
            this.holder = (HolderView) view.getTag();
        }
        int windowWidth = (ScreenUtil.getInstance(this.mContext).getWindowWidth() - 10) / 3;
        ViewGroup.LayoutParams layoutParams = this.holder.photo.getLayoutParams();
        layoutParams.width = windowWidth;
        layoutParams.height = windowWidth;
        this.holder.photo.setLayoutParams(layoutParams);
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            this.holder.photo_sheets.setVisibility(0);
        } else {
            this.holder.photo_sheets.setVisibility(8);
        }
        LocalFile localFile = this.list.get(i);
        if ((localFile.getWidth() >= 640 || localFile.getHeight() >= 480) && (localFile.getWidth() >= 480 || localFile.getHeight() >= 640)) {
            this.holder.photo_pixelSmall.setVisibility(8);
        } else {
            this.holder.photo_pixelSmall.setVisibility(0);
        }
        if (this.isCloseShowSmall) {
            this.holder.photo_pixelSmall.setVisibility(8);
        }
        List<LocalFile> list = this.list;
        if (list != null && list.size() > 0) {
            if (this.mContext.selectedlist.contains(Integer.valueOf(i))) {
                this.holder.photo_checkbox.setChecked(true);
            }
            if (this.mContext.selectedlist.size() == this.list.size()) {
                this.mContext.binding.selectAll.setSelected(true);
            }
        }
        Glide.with((FragmentActivity) this.mContext).load("file://" + localFile.getOriginalData()).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(this.holder.photo);
        this.holder.photo_checkbox.setId(i);
        this.holder.photo.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.PhotoAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                CheckBox checkBox = (CheckBox) PhotoAdapter.this.mContext.findViewById(i);
                if (checkBox.isChecked()) {
                    checkBox.setChecked(false);
                    PhotoAdapter.this.removeSelected(Integer.valueOf(i));
                } else {
                    checkBox.setChecked(true);
                    PhotoAdapter.this.addSelected(i);
                }
            }
        });
        this.holder.photo_pixelSmall.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.PhotoAdapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                ToastUtil.showToast(PhotoAdapter.this.mContext, PhotoAdapter.this.mContext.getString(R.string.pixel_small));
            }
        });
        List<Integer> list2 = this.Intergerlist;
        if (list2 != null && list2.size() > 0) {
            this.holder.photo_sheets.setText(String.valueOf(this.Intergerlist.get(i)));
        }
        this.holder.photo_sheets.getBackground().setAlpha(60);
        return view;
    }

    /* loaded from: classes.dex */
    private class HolderView {
        private ImageView photo;
        private CheckBox photo_checkbox;
        private ImageView photo_pixelSmall;
        private TextView photo_sheets;

        private HolderView() {
        }
    }

    public void addSelected(int i) {
        this.mContext.addSelected(i);
    }

    public void removeSelected(Integer num) {
        this.mContext.removeSelected(num);
    }

    public void CheckALL(int i) {
        this.mContext.selectedlist.clear();
        for (int i2 = 0; i2 < i; i2++) {
            CheckBox checkBox = (CheckBox) this.mContext.findViewById(i2);
            this.mContext.selectedlist.add(Integer.valueOf(i2));
            if (checkBox != null) {
                checkBox.setChecked(true);
            }
        }
    }

    public void removeselected(int i) {
        this.mContext.selectedlist.clear();
        for (int i2 = 0; i2 < i; i2++) {
            CheckBox checkBox = (CheckBox) this.mContext.findViewById(i2);
            if (checkBox != null) {
                checkBox.setChecked(false);
            }
        }
    }

    public void setData(List<LocalFile> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    public void setSheetsData(List<Integer> list) {
        this.Intergerlist = list;
        notifyDataSetChanged();
    }
}
