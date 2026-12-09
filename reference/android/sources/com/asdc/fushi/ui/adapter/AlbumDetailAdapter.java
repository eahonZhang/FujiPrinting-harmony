package com.asdc.fushi.ui.adapter;

import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import androidx.fragment.app.FragmentActivity;
import com.asdc.fushi.R;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.ui.album.LocalAlbumDetailActivity;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.utils.ScreenUtil;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.bumptech.glide.Glide;
import java.util.List;

/* loaded from: classes.dex */
public class AlbumDetailAdapter extends BaseAdapter {
    private LocalAlbumDetailActivity mContext;
    public String mDiff;
    private List<LocalFile> mItemList;
    private int puzzleNum;
    private int temp = -1;

    public void setPuzzleNum(int i) {
        this.puzzleNum = i;
    }

    public String getmDiff() {
        return this.mDiff;
    }

    public void setmDiff(String str) {
        this.mDiff = str;
        notifyDataSetChanged();
    }

    public AlbumDetailAdapter(LocalAlbumDetailActivity localAlbumDetailActivity, List<LocalFile> list) {
        this.mContext = localAlbumDetailActivity;
        this.mItemList = list;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        List<LocalFile> list = this.mItemList;
        if (list != null) {
            return list.size();
        }
        return 0;
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        List<LocalFile> list = this.mItemList;
        if (list != null) {
            return list.get(i);
        }
        return null;
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        if (this.mItemList != null) {
            return i;
        }
        return 0L;
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        if (view == null || view.getTag() == null) {
            viewHolder = new ViewHolder();
            view = View.inflate(this.mContext, R.layout.simple_list_item, null);
            viewHolder.imageView = (ImageView) view.findViewById(R.id.local_detail_imageView);
            viewHolder.checkBox = (CheckBox) view.findViewById(R.id.local_checkbox_image);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        int windowWidth = (ScreenUtil.getInstance(this.mContext).getWindowWidth() - 10) / 3;
        ViewGroup.LayoutParams layoutParams = viewHolder.imageView.getLayoutParams();
        layoutParams.width = windowWidth;
        layoutParams.height = windowWidth;
        viewHolder.imageView.setLayoutParams(layoutParams);
        LocalFile localFile = this.mItemList.get(i);
        if (localFile != null && !StringUtil.isEmpty(localFile.getOriginalData())) {
            Glide.with((FragmentActivity) this.mContext).load("file://" + localFile.getOriginalData()).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(viewHolder.imageView);
        }
        viewHolder.checkBox.setId(i);
        viewHolder.checkBox.setTag(localFile);
        if (this.mContext.getCheckedItems().contains(viewHolder.checkBox.getTag())) {
            viewHolder.checkBox.setChecked(true);
        } else {
            viewHolder.checkBox.setChecked(false);
        }
        viewHolder.imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.AlbumDetailAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                CheckBox checkBox;
                CheckBox checkBox2 = (CheckBox) AlbumDetailAdapter.this.mContext.findViewById(i);
                if (checkBox2 == null) {
                    return;
                }
                if (checkBox2.isChecked()) {
                    checkBox2.setChecked(false);
                    AlbumDetailAdapter.this.removeSelected(Integer.valueOf(i));
                    return;
                }
                if (AlbumDetailAdapter.this.getmDiff().equals(FunctionConstant.PuzzlePrint)) {
                    if (LocalImageHelper.getInstance().getCheckedItems().size() >= AlbumDetailAdapter.this.puzzleNum) {
                        ToastUtil.showToast(AlbumDetailAdapter.this.mContext, String.format(AlbumDetailAdapter.this.mContext.getString(R.string.toast742), String.valueOf(AlbumDetailAdapter.this.puzzleNum)));
                        return;
                    }
                } else if (LocalImageHelper.getInstance().getCheckedItems().size() >= 9) {
                    ToastUtil.showToast(AlbumDetailAdapter.this.mContext, AlbumDetailAdapter.this.mContext.getResources().getString(R.string.toast9));
                    return;
                }
                if (AlbumDetailAdapter.this.getmDiff().equals(FunctionConstant.IdcardPrint) && AlbumDetailAdapter.this.temp != -1 && (checkBox = (CheckBox) AlbumDetailAdapter.this.mContext.findViewById(AlbumDetailAdapter.this.temp)) != null) {
                    checkBox.setChecked(false);
                }
                checkBox2.setChecked(true);
                AlbumDetailAdapter.this.addSelected(i);
                AlbumDetailAdapter.this.temp = i;
            }
        });
        return view;
    }

    /* loaded from: classes.dex */
    private class ViewHolder {
        CheckBox checkBox;
        ImageView imageView;

        private ViewHolder() {
        }
    }

    public void addSelected(int i) {
        if (getmDiff().equals(FunctionConstant.IdcardPrint)) {
            this.mContext.getCheckedItems().clear();
        }
        this.mContext.getCheckedItems().add(this.mItemList.get(i));
    }

    public void removeSelected(Integer num) {
        this.mContext.getCheckedItems().remove(this.mItemList.get(num.intValue()));
    }

    public void setData(List<LocalFile> list) {
        this.mItemList = list;
        notifyDataSetChanged();
    }
}
