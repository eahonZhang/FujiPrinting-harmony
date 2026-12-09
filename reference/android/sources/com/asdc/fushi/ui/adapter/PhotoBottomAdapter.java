package com.asdc.fushi.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.bean.PhotoEditBean;
import java.util.List;

/* loaded from: classes.dex */
public class PhotoBottomAdapter extends RecyclerView.Adapter {
    private Boolean IsFilterTempFragmen = false;
    private List<PhotoEditBean> list;
    private MyItemClickListener mItemClickListener;
    private MyItemLongClickListener mItemLongClickListener;

    /* loaded from: classes.dex */
    public interface MyItemClickListener {
        void onItemClick(View view, int i);
    }

    /* loaded from: classes.dex */
    public interface MyItemLongClickListener {
        void onItemLongClick(View view, int i);
    }

    public Boolean getFilterTempFragmen() {
        return this.IsFilterTempFragmen;
    }

    public void setFilterTempFragmen(Boolean bool) {
        this.IsFilterTempFragmen = bool;
    }

    public PhotoBottomAdapter(List<PhotoEditBean> list) {
        this.list = list;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new mHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.activity_edit_itemt_layout, (ViewGroup) null), this.mItemClickListener, this.mItemLongClickListener);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        mHolder mholder = (mHolder) viewHolder;
        mholder.itemView.setTag(mholder.edit_text);
        mholder.edit_text.setVisibility(0);
        mholder.edit_text.setText(this.list.get(i).getmName());
        mholder.stencil_printing_image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        mholder.stencil_printing_image.setImageResource(this.list.get(i).getResourceId());
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        if (this.list.size() == 0) {
            return 0;
        }
        return this.list.size();
    }

    /* loaded from: classes.dex */
    private class mHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        private TextView edit_text;
        private MyItemClickListener mListener;
        private MyItemLongClickListener mLongClickListener;
        private ImageView stencil_printing_image;

        mHolder(View view, MyItemClickListener myItemClickListener, MyItemLongClickListener myItemLongClickListener) {
            super(view);
            this.stencil_printing_image = (ImageView) view.findViewById(R.id.edit_image);
            this.edit_text = (TextView) view.findViewById(R.id.edit_text);
            this.mListener = myItemClickListener;
            this.mLongClickListener = myItemLongClickListener;
            view.setOnClickListener(this);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MyItemClickListener myItemClickListener = this.mListener;
            if (myItemClickListener != null) {
                myItemClickListener.onItemClick(view, getPosition());
            }
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            MyItemLongClickListener myItemLongClickListener = this.mLongClickListener;
            if (myItemLongClickListener == null) {
                return true;
            }
            myItemLongClickListener.onItemLongClick(view, getPosition());
            return true;
        }
    }

    public void setData(List<PhotoEditBean> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    public void setItemClickListener(MyItemClickListener myItemClickListener) {
        this.mItemClickListener = myItemClickListener;
    }
}
