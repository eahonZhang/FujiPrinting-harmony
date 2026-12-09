package com.asdc.fushi.ui.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.ui.template.StencilPrintingActivity;
import com.bumptech.glide.Glide;
import java.util.List;

/* loaded from: classes.dex */
public class StencilPrintingAdapter extends RecyclerView.Adapter {
    private List<String> list;
    public StencilPrintingActivity mContext;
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

    public StencilPrintingAdapter(StencilPrintingActivity stencilPrintingActivity, List<String> list) {
        this.list = list;
        this.mContext = stencilPrintingActivity;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new mHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_stencil_printing, (ViewGroup) null), this.mItemClickListener, this.mItemLongClickListener);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        mHolder mholder = (mHolder) viewHolder;
        final String str = this.list.get(i);
        Glide.with((FragmentActivity) this.mContext).load("file:///android_asset/thumbnail/" + str).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(mholder.stencil_printing_image);
        mholder.stencil_printing_image.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.StencilPrintingAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Log.i("jia", "type=" + str);
                StencilPrintingAdapter.this.mContext.mStickerItem(str);
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.list.size();
    }

    /* loaded from: classes.dex */
    private class mHolder extends RecyclerView.ViewHolder implements View.OnLongClickListener, View.OnClickListener {
        private View layout_item;
        private MyItemClickListener mListener;
        private MyItemLongClickListener mLongClickListener;
        private ImageView stencil_printing_image;

        mHolder(View view, MyItemClickListener myItemClickListener, MyItemLongClickListener myItemLongClickListener) {
            super(view);
            this.layout_item = view.findViewById(R.id.layout_item);
            this.stencil_printing_image = (ImageView) view.findViewById(R.id.stencil_printing_image);
            this.mListener = myItemClickListener;
            this.mLongClickListener = myItemLongClickListener;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            String str = (String) view.getTag();
            Log.i("jia", "type=" + str);
            StencilPrintingAdapter.this.mContext.mStickerItem(str);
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

    public void setData(List<String> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    public void setItemClickListener(MyItemClickListener myItemClickListener) {
        this.mItemClickListener = myItemClickListener;
    }

    public void setOnItemLongClickListener(MyItemLongClickListener myItemLongClickListener) {
        this.mItemLongClickListener = myItemLongClickListener;
    }
}
