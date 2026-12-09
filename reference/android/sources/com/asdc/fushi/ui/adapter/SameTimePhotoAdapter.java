package com.asdc.fushi.ui.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import androidx.fragment.app.FragmentActivity;
import com.asdc.fushi.R;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.albumtime.FileListDetailsActivity;
import com.asdc.fushi.utils.ScreenUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.bumptech.glide.Glide;
import java.util.List;

/* loaded from: classes.dex */
public class SameTimePhotoAdapter extends BaseAdapter {
    HolderView holder;
    private List<LocalFile> list;
    private String mClass;
    private FileListDetailsActivity mContext;
    private int puzzleNum;
    private int temp = -1;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public SameTimePhotoAdapter(FileListDetailsActivity fileListDetailsActivity, List<LocalFile> list, String str) {
        this.mContext = fileListDetailsActivity;
        this.list = list;
        this.mClass = str;
    }

    public int getPuzzleNum() {
        return this.puzzleNum;
    }

    public void setPuzzleNum(int i) {
        this.puzzleNum = i;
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
        return Integer.valueOf(i);
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        if (view == null) {
            this.holder = new HolderView();
            view = LayoutInflater.from(this.mContext).inflate(R.layout.item_photo_list, (ViewGroup) null);
            this.holder.photo_image = (ImageView) view.findViewById(R.id.photo_image);
            this.holder.checkbox_image = (CheckBox) view.findViewById(R.id.checkbox_image);
            view.setTag(this.holder);
        } else {
            this.holder = (HolderView) view.getTag();
        }
        int windowWidth = (ScreenUtil.getInstance(this.mContext).getWindowWidth() - 10) / 3;
        ViewGroup.LayoutParams layoutParams = this.holder.photo_image.getLayoutParams();
        layoutParams.width = windowWidth;
        layoutParams.height = windowWidth;
        this.holder.photo_image.setLayoutParams(layoutParams);
        Glide.with((FragmentActivity) this.mContext).load("file://" + this.list.get(i).getOriginalData()).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(this.holder.photo_image);
        this.holder.checkbox_image.setId(i);
        this.holder.checkbox_image.setTag(this.list.get(i));
        if (FileListDetailsActivity.selectFileList.contains(this.holder.checkbox_image.getTag())) {
            this.holder.checkbox_image.setChecked(true);
        } else {
            this.holder.checkbox_image.setChecked(false);
        }
        this.holder.photo_image.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.SameTimePhotoAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                CheckBox checkBox = (CheckBox) SameTimePhotoAdapter.this.mContext.findViewById(i);
                if (!checkBox.isChecked()) {
                    if (SameTimePhotoAdapter.this.mClass.equals(FunctionConstant.PuzzlePrint)) {
                        FileListDetailsActivity unused = SameTimePhotoAdapter.this.mContext;
                        if (FileListDetailsActivity.selectFileList.size() >= SameTimePhotoAdapter.this.puzzleNum) {
                            ToastUtil.showToast(SameTimePhotoAdapter.this.mContext, String.format(SameTimePhotoAdapter.this.mContext.getString(R.string.toast742), String.valueOf(SameTimePhotoAdapter.this.puzzleNum)));
                            return;
                        }
                    } else {
                        FileListDetailsActivity unused2 = SameTimePhotoAdapter.this.mContext;
                        if (FileListDetailsActivity.selectFileList.size() >= 9) {
                            ToastUtil.showToast(SameTimePhotoAdapter.this.mContext, SameTimePhotoAdapter.this.mContext.getResources().getString(R.string.toast9));
                            return;
                        }
                    }
                    if (SameTimePhotoAdapter.this.mClass.equals(FunctionConstant.IdcardPrint) && SameTimePhotoAdapter.this.temp != -1) {
                        try {
                            ((CheckBox) SameTimePhotoAdapter.this.mContext.findViewById(SameTimePhotoAdapter.this.temp)).setChecked(false);
                        } catch (Exception e) {
                            Log.e("", e.getMessage());
                        }
                    }
                    checkBox.setChecked(true);
                    SameTimePhotoAdapter.this.addSelected(i);
                    SameTimePhotoAdapter.this.temp = i;
                    return;
                }
                checkBox.setChecked(false);
                SameTimePhotoAdapter.this.removeSelected(Integer.valueOf(i));
            }
        });
        return view;
    }

    /* loaded from: classes.dex */
    private class HolderView {
        private CheckBox checkbox_image;
        private ImageView photo_image;

        private HolderView() {
        }
    }

    public void addSelected(int i) {
        this.mContext.addSelected(i);
    }

    public void removeSelected(Integer num) {
        this.mContext.removeSelected(num);
    }

    public void setData(List<LocalFile> list) {
        this.list = list;
        notifyDataSetChanged();
    }
}
