package com.asdc.fushi.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.asdc.fushi.R;
import com.asdc.fushi.contans.FunctionConstant;
import com.bumptech.glide.Glide;
import java.util.List;

/* loaded from: classes.dex */
public class Print2Adapter extends BaseAdapter {
    private List<Integer> Intergerlist;
    HolderView holder;
    private List<String> list;
    private String mClass;
    private Context mContext;
    private OnItemClickListener mOnItemClickListener;
    public boolean isUriPath = true;
    private boolean isEdit = true;

    /* loaded from: classes.dex */
    public interface OnItemClickListener {
        void onItemClick(int i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public Print2Adapter(Context context, List<String> list, List<Integer> list2, String str) {
        this.mContext = context;
        this.list = list;
        this.Intergerlist = list2;
        this.mClass = str;
    }

    public void setEdit(boolean z) {
        this.isEdit = z;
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
            view = LayoutInflater.from(this.mContext).inflate(R.layout.item_print_list, (ViewGroup) null);
            this.holder.photo = (ImageView) view.findViewById(R.id.print_image);
            this.holder.uncheck = (ImageView) view.findViewById(R.id.uncheck);
            this.holder.sheets = (TextView) view.findViewById(R.id.photo_sheets);
            view.setTag(this.holder);
        } else {
            this.holder = (HolderView) view.getTag();
        }
        this.holder.uncheck.setVisibility(0);
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            this.holder.sheets.setVisibility(0);
        }
        Glide.with(this.mContext).load("file://" + this.list.get(i)).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(this.holder.photo);
        List<Integer> list = this.Intergerlist;
        if (list != null && list.size() > 0 && i < this.Intergerlist.size()) {
            this.holder.sheets.setText(String.valueOf(this.Intergerlist.get(i)));
        }
        this.holder.sheets.getBackground().setAlpha(60);
        this.holder.uncheck.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.Print2Adapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (Print2Adapter.this.isEdit && Print2Adapter.this.mOnItemClickListener != null) {
                    Print2Adapter.this.mOnItemClickListener.onItemClick(i);
                }
            }
        });
        return view;
    }

    /* loaded from: classes.dex */
    private class HolderView {
        private ImageView photo;
        private TextView sheets;
        private ImageView uncheck;

        private HolderView() {
        }
    }

    public void setData(List<String> list, List<Integer> list2) {
        this.list = list;
        this.Intergerlist = list2;
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.mOnItemClickListener = onItemClickListener;
    }
}
