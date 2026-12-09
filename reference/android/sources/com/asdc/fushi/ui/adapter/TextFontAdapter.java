package com.asdc.fushi.ui.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;

/* loaded from: classes.dex */
public class TextFontAdapter extends RecyclerView.Adapter {
    private Context mContext;
    private String[] mFonts;
    private TextFontClickListener mItemClickListener;
    private int mPosition = 0;

    /* loaded from: classes.dex */
    public interface TextFontClickListener {
        void onTextFontItemClick(View view, int i);
    }

    public TextFontAdapter(Context context, String[] strArr) {
        this.mContext = context;
        this.mFonts = strArr;
    }

    public void setPosition(int i) {
        this.mPosition = i;
        notifyDataSetChanged();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new mHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.activity_edit_itemt_font_layout, (ViewGroup) null), this.mItemClickListener);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        mHolder mholder = (mHolder) viewHolder;
        mholder.itemView.setTag(mholder.edit_text);
        mholder.edit_text.setTypeface(Typeface.createFromAsset(this.mContext.getAssets(), "fonts/" + this.mFonts[i] + ".ttf"));
        if (this.mPosition == i) {
            mholder.edit_text.setTextColor(SupportMenu.CATEGORY_MASK);
        } else {
            mholder.edit_text.setTextColor(ViewCompat.MEASURED_STATE_MASK);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        String[] strArr = this.mFonts;
        if (strArr == null) {
            return 0;
        }
        return strArr.length;
    }

    /* loaded from: classes.dex */
    private class mHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private TextView edit_text;
        private TextFontClickListener mListener;

        mHolder(View view, TextFontClickListener textFontClickListener) {
            super(view);
            this.edit_text = (TextView) view.findViewById(R.id.edit_text);
            this.mListener = textFontClickListener;
            view.setOnClickListener(this);
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            TextFontClickListener textFontClickListener = this.mListener;
            if (textFontClickListener != null) {
                textFontClickListener.onTextFontItemClick(view, getPosition());
            }
        }
    }

    public void setItemClickListener(TextFontClickListener textFontClickListener) {
        this.mItemClickListener = textFontClickListener;
    }
}
