package com.asdc.fushi.ui.adapter;

import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.asdc.fushi.R;
import com.asdc.fushi.bean.PuzzleItemBean;
import com.asdc.fushi.ui.puzzleprint.PuzzleSelectActivity;
import java.util.List;

/* loaded from: classes.dex */
public class PuzzleNestingAdapter extends BaseAdapter {
    private List<PuzzleItemBean> list;
    private PuzzleSelectActivity mContext;
    private int showType;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public PuzzleNestingAdapter(PuzzleSelectActivity puzzleSelectActivity, List<PuzzleItemBean> list, int i) {
        this.mContext = puzzleSelectActivity;
        this.list = list;
        this.showType = i;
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
        ViewHolder viewHolder;
        if (view == null || view.getTag() == null) {
            viewHolder = new ViewHolder();
            view = this.mContext.getLayoutInflater().inflate(R.layout.puzzleselect_items_layout, (ViewGroup) null);
            viewHolder.puzzle_item_tv = (TextView) view.findViewById(R.id.puzzle_item_tv);
            viewHolder.imageView = (ImageView) view.findViewById(R.id.puzzle_item_img);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        if (this.showType == 0) {
            viewHolder.puzzle_item_tv.setVisibility(0);
            viewHolder.puzzle_item_tv.setText(this.list.get(i).getName());
        } else {
            viewHolder.puzzle_item_tv.setVisibility(8);
        }
        viewHolder.imageView.setImageDrawable(this.mContext.getResources().getDrawable(this.list.get(i).getDrawableid()));
        viewHolder.imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.PuzzleNestingAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                PuzzleNestingAdapter.this.mContext.gotoNextActivity(((PuzzleItemBean) PuzzleNestingAdapter.this.list.get(i)).getName());
            }
        });
        return view;
    }

    /* loaded from: classes.dex */
    private class ViewHolder {
        ImageView imageView;
        TextView puzzle_item_tv;

        private ViewHolder() {
        }
    }
}
