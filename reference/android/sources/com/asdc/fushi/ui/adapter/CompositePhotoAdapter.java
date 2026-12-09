package com.asdc.fushi.ui.adapter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import androidx.fragment.app.FragmentActivity;
import com.asdc.fushi.R;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.albumtime.FileListActivity;
import com.asdc.fushi.ui.albumtime.FileListDetailsActivity;
import com.asdc.fushi.utils.ScreenUtil;
import com.bumptech.glide.Glide;
import java.io.Serializable;
import java.util.List;

/* loaded from: classes.dex */
public class CompositePhotoAdapter extends BaseAdapter {
    private List<LocalFile> list;
    private FileListActivity mContext;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public CompositePhotoAdapter(FileListActivity fileListActivity, List<LocalFile> list) {
        this.mContext = fileListActivity;
        this.list = list;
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
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        if (view == null || view.getTag() == null) {
            viewHolder = new ViewHolder();
            view = this.mContext.getLayoutInflater().inflate(R.layout.simple_list_item, (ViewGroup) null);
            viewHolder.imageView = (ImageView) view.findViewById(R.id.local_detail_imageView);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        int windowWidth = (ScreenUtil.getInstance(this.mContext).getWindowWidth() - 10) / 3;
        ViewGroup.LayoutParams layoutParams = viewHolder.imageView.getLayoutParams();
        layoutParams.width = windowWidth;
        layoutParams.height = windowWidth;
        viewHolder.imageView.setLayoutParams(layoutParams);
        this.list.get(i);
        Glide.with((FragmentActivity) this.mContext).load("file://" + this.list.get(i).getOriginalData()).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(viewHolder.imageView);
        viewHolder.imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.CompositePhotoAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Intent intent = new Intent(CompositePhotoAdapter.this.mContext, (Class<?>) FileListDetailsActivity.class);
                Bundle bundle = new Bundle();
                bundle.putSerializable("datefilelist", (Serializable) CompositePhotoAdapter.this.list);
                intent.putExtras(bundle);
                intent.putExtra("classType", CompositePhotoAdapter.this.mContext.getmClass());
                intent.putExtra("puzzlenum", CompositePhotoAdapter.this.mContext.getmPuzzlenumber());
                intent.putExtra("themeId", CompositePhotoAdapter.this.mContext.getThemeId());
                intent.putExtra("isreplace", CompositePhotoAdapter.this.mContext.getIsreplace());
                CompositePhotoAdapter.this.mContext.startActivity(intent);
            }
        });
        return view;
    }

    /* loaded from: classes.dex */
    private class ViewHolder {
        ImageView imageView;

        private ViewHolder() {
        }
    }
}
