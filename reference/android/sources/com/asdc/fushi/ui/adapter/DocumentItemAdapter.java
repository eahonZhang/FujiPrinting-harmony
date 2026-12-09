package com.asdc.fushi.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import androidx.fragment.app.FragmentActivity;
import com.asdc.fushi.R;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.idcard.DocumentLayoutActivity;
import com.bumptech.glide.Glide;
import java.util.List;

/* loaded from: classes.dex */
public class DocumentItemAdapter extends BaseAdapter {
    HolderView holder;
    private List<LocalFile> list;
    private DocumentLayoutActivity mContext;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public DocumentItemAdapter(DocumentLayoutActivity documentLayoutActivity, List<LocalFile> list) {
        this.mContext = documentLayoutActivity;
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
    public View getView(final int i, View view, ViewGroup viewGroup) {
        if (view == null) {
            this.holder = new HolderView();
            view = LayoutInflater.from(this.mContext).inflate(R.layout.document_item_list, (ViewGroup) null);
            this.holder.photo = (ImageView) view.findViewById(R.id.cocument_item_image);
            this.holder.uncheck = (ImageView) view.findViewById(R.id.uncheck);
            view.setTag(this.holder);
        } else {
            this.holder = (HolderView) view.getTag();
        }
        Glide.with((FragmentActivity) this.mContext).load("file://" + this.list.get(i).getOriginalData()).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(this.holder.photo);
        if (this.list.size() == 1) {
            this.holder.uncheck.setVisibility(4);
        } else {
            this.holder.uncheck.setVisibility(0);
        }
        this.holder.uncheck.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.DocumentItemAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                DocumentItemAdapter.this.mContext.CancelSelect(i);
            }
        });
        return view;
    }

    /* loaded from: classes.dex */
    private class HolderView {
        private ImageView photo;
        private ImageView uncheck;

        private HolderView() {
        }
    }

    public void setData(List<LocalFile> list) {
        this.list = list;
        notifyDataSetChanged();
    }
}
