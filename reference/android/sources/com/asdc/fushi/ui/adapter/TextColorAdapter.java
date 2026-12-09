package com.asdc.fushi.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.bean.TextColorBean;
import java.util.List;

/* loaded from: classes.dex */
public class TextColorAdapter extends RecyclerView.Adapter {
    private List<TextColorBean> mDatas;
    private TextColorClickListener mItemClickListener;
    private int mColor = -1;
    private int mPosition = 1;

    /* loaded from: classes.dex */
    public interface TextColorClickListener {
        void onTextColorItemClick(View view, int i);
    }

    public TextColorAdapter(List<TextColorBean> list) {
        this.mDatas = list;
    }

    public void setPosition(int i) {
        this.mPosition = i;
        this.mColor = this.mDatas.get(i).getColor();
        notifyDataSetChanged();
    }

    public void setColor(int i) {
        this.mColor = i;
        this.mPosition = -1;
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new mHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.activity_edit_itemt_color_layout, (ViewGroup) null), this.mItemClickListener);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        mHolder mholder = (mHolder) viewHolder;
        TextColorBean textColorBean = this.mDatas.get(i);
        mholder.itemView.setTag(textColorBean);
        if (this.mPosition == i || textColorBean.getColor() == this.mColor) {
            mholder.imageView.setImageResource(textColorBean.getResourceIdSelected());
        } else {
            mholder.imageView.setImageResource(textColorBean.getResourceId());
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        List<TextColorBean> list = this.mDatas;
        if (list == null) {
            return 0;
        }
        return list.size();
    }

    /* loaded from: classes.dex */
    private class mHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private ImageView imageView;
        private TextColorClickListener mListener;

        mHolder(View view, TextColorClickListener textColorClickListener) {
            super(view);
            this.imageView = (ImageView) view.findViewById(R.id.edit_image);
            this.mListener = textColorClickListener;
            view.setOnClickListener(this);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            TextColorClickListener textColorClickListener = this.mListener;
            if (textColorClickListener != null) {
                textColorClickListener.onTextColorItemClick(view, getPosition());
            }
        }
    }

    public void setItemClickListener(TextColorClickListener textColorClickListener) {
        this.mItemClickListener = textColorClickListener;
    }
}
