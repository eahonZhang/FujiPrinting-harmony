package com.asdc.fushi.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.asdc.fushi.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class IdcardTypeAdapter extends BaseAdapter {
    private Context context;
    private LayoutInflater mInflater;
    private List<String> mList = new ArrayList();
    private OnTypeClickListener mListener;

    /* loaded from: classes.dex */
    public interface OnTypeClickListener {
        void onItemClick(int i);
    }

    /* loaded from: classes.dex */
    public static class ViewHolder {
        public LinearLayout mLayout;
        public TextView mTextView;
        public TextView mTextView2;
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return 0L;
    }

    public IdcardTypeAdapter(Context context) {
        this.context = context;
        this.mInflater = (LayoutInflater) context.getSystemService("layout_inflater");
    }

    public void setData(List<String> list) {
        this.mList = list;
        notifyDataSetChanged();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mList.size();
    }

    @Override // android.widget.Adapter
    public String getItem(int i) {
        if (i > this.mList.size()) {
            return null;
        }
        return this.mList.get(i);
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        if (view == null) {
            view = this.mInflater.inflate(R.layout.spiner_item_layout, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.mLayout = (LinearLayout) view.findViewById(R.id.layout);
            viewHolder.mTextView = (TextView) view.findViewById(R.id.textView);
            viewHolder.mTextView2 = (TextView) view.findViewById(R.id.textView2);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        String item = getItem(i);
        if (item.contains(";")) {
            String[] split = item.split(";");
            if (split.length > 1) {
                viewHolder.mTextView2.setText(split[1]);
            }
            viewHolder.mTextView.setText(split[0]);
        } else {
            viewHolder.mTextView2.setVisibility(8);
            viewHolder.mTextView.setText(item);
        }
        viewHolder.mLayout.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.IdcardTypeAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (IdcardTypeAdapter.this.mListener != null) {
                    IdcardTypeAdapter.this.mListener.onItemClick(i);
                }
            }
        });
        return view;
    }

    public void setOnTypeClickListener(OnTypeClickListener onTypeClickListener) {
        this.mListener = onTypeClickListener;
    }
}
