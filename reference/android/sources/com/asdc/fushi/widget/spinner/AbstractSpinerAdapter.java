package com.asdc.fushi.widget.spinner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.asdc.fushi.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class AbstractSpinerAdapter<T> extends BaseAdapter {
    private Context mContext;
    private LayoutInflater mInflater;
    private List<T> mObjects = new ArrayList();
    private int mSelectItem = 0;

    /* loaded from: classes.dex */
    public interface IOnItemSelectListener {
        void onItemClick(int i);
    }

    /* loaded from: classes.dex */
    public static class ViewHolder {
        public TextView mTextView;
        public TextView mTextView2;
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public AbstractSpinerAdapter(Context context) {
        init(context);
    }

    public void refreshData(List<T> list, int i) {
        this.mObjects = list;
        if (i < 0) {
            i = 0;
        }
        if (i >= list.size()) {
            i = this.mObjects.size() - 1;
        }
        this.mSelectItem = i;
    }

    private void init(Context context) {
        this.mContext = context;
        this.mInflater = (LayoutInflater) context.getSystemService("layout_inflater");
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mObjects.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.mObjects.get(i).toString();
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        if (view == null) {
            view = this.mInflater.inflate(R.layout.spiner_item_layout, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.mTextView = (TextView) view.findViewById(R.id.textView);
            viewHolder.mTextView2 = (TextView) view.findViewById(R.id.textView2);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        String str = (String) getItem(i);
        if (str.contains(";")) {
            String[] split = str.split(";");
            if (split.length > 1) {
                viewHolder.mTextView2.setText(split[1]);
            }
            viewHolder.mTextView.setText(split[0]);
        } else {
            viewHolder.mTextView2.setVisibility(8);
            viewHolder.mTextView.setText(str);
        }
        return view;
    }
}
