package com.asdc.fushi.ui.adapter;

import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import androidx.fragment.app.FragmentActivity;
import com.asdc.fushi.R;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.idcard.DocumentReplaceActivity;
import com.bumptech.glide.Glide;
import java.util.List;

/* loaded from: classes.dex */
public class DocumentReplaceAdapter extends BaseAdapter {
    private DocumentReplaceActivity mContext;
    public String mDiff;
    private List<LocalFile> mItemList;
    private int selectorPosition = -1;
    private int temp = -1;

    public String getmDiff() {
        return this.mDiff;
    }

    public void setmDiff(String str) {
        this.mDiff = str;
        notifyDataSetChanged();
    }

    public DocumentReplaceAdapter(DocumentReplaceActivity documentReplaceActivity, List<LocalFile> list) {
        this.mContext = documentReplaceActivity;
        this.mItemList = list;
        DocumentReplaceActivity.mReplaceItems.clear();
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
            view = View.inflate(this.mContext, R.layout.repalce_list_item, null);
            viewHolder.imageView = (ImageView) view.findViewById(R.id.local_repalce_imageView);
            viewHolder.checkBox = (CheckBox) view.findViewById(R.id.local_repalce_image);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        Glide.with((FragmentActivity) this.mContext).load("file://" + this.mItemList.get(i).getOriginalData()).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(viewHolder.imageView);
        viewHolder.checkBox.setId(i);
        viewHolder.imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.DocumentReplaceAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                CheckBox checkBox = (CheckBox) DocumentReplaceAdapter.this.mContext.findViewById(i);
                DocumentReplaceActivity.mReplaceItems.clear();
                if (!checkBox.isChecked()) {
                    if (DocumentReplaceAdapter.this.temp != -1) {
                        ((CheckBox) DocumentReplaceAdapter.this.mContext.findViewById(DocumentReplaceAdapter.this.temp)).setChecked(false);
                    }
                    checkBox.setChecked(true);
                    DocumentReplaceAdapter.this.addSelected(i);
                    DocumentReplaceAdapter.this.temp = i;
                    return;
                }
                checkBox.setChecked(false);
                DocumentReplaceAdapter.this.removeSelected(Integer.valueOf(i));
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

    public void changeState(int i) {
        this.selectorPosition = i;
        notifyDataSetChanged();
    }

    public boolean isItemSelected(int i) {
        return DocumentReplaceActivity.mReplaceItems.contains(this.mItemList.get(i).getOriginalData());
    }

    public void addSelected(int i) {
        DocumentReplaceActivity.mReplaceItems.add(this.mItemList.get(i).getOriginalData());
    }

    public void removeSelected(Integer num) {
        DocumentReplaceActivity.mReplaceItems.remove(this.mItemList.get(num.intValue()));
    }

    public void addData(List<LocalFile> list) {
        this.mItemList.addAll(list);
        notifyDataSetChanged();
    }
}
