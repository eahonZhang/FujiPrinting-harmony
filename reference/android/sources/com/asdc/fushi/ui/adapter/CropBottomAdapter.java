package com.asdc.fushi.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.bean.CropBean;
import com.asdc.fushi.ui.edit.fragment.CropFragment;
import com.asdc.fushi.ui.idcard.fragment.CropIdPhotoFragment;
import com.asdc.fushi.ui.puzzleprint.fragment.Crop2Fragment;
import java.util.List;

/* loaded from: classes.dex */
public class CropBottomAdapter extends RecyclerView.Adapter {
    private Context mContext;
    private List<CropBean> mImageList;
    private MyItemClickListener mItemClickListener;
    private MyItemLongClickListener mItemLongClickListener;
    private int selected = -1;

    /* loaded from: classes.dex */
    public interface MyItemClickListener {
        void onItemClick(View view, int i);
    }

    /* loaded from: classes.dex */
    public interface MyItemLongClickListener {
        void onItemLongClick(View view, int i);
    }

    public CropBottomAdapter(List<CropBean> list, Context context) {
        this.mImageList = list;
        this.mContext = context;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new mHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.activity_edit_itemt_layout, (ViewGroup) null), this.mItemClickListener, this.mItemLongClickListener);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        mHolder mholder = (mHolder) viewHolder;
        mholder.stencil_printing_image.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        if (i == this.selected) {
            mholder.edit_text.setTextColor(this.mContext.getResources().getColor(R.color.black));
            mholder.stencil_printing_image.setImageResource(this.mImageList.get(i).getmPath2().intValue());
        } else {
            mholder.edit_text.setTextColor(this.mContext.getResources().getColor(R.color.line_color));
            mholder.stencil_printing_image.setImageResource(this.mImageList.get(i).getmPath().intValue());
        }
        mholder.edit_text.setText(this.mImageList.get(i).getmName());
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        if (this.mImageList.size() == 0) {
            return 0;
        }
        return this.mImageList.size();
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

    public void setData(List<CropBean> list) {
        this.mImageList = list;
        notifyDataSetChanged();
    }

    public void setItemClickListener(CropFragment cropFragment) {
        this.mItemClickListener = cropFragment;
    }

    public void setItemClickListenerIdPhoto(CropIdPhotoFragment cropIdPhotoFragment) {
        this.mItemClickListener = cropIdPhotoFragment;
    }

    public void setItemClickListener2(Crop2Fragment crop2Fragment) {
        this.mItemClickListener = crop2Fragment;
    }

    public void setOnItemLongClickListener(MyItemLongClickListener myItemLongClickListener) {
        this.mItemLongClickListener = myItemLongClickListener;
    }

    public void setSelected(int i) {
        this.selected = i;
        notifyDataSetChanged();
    }
}
