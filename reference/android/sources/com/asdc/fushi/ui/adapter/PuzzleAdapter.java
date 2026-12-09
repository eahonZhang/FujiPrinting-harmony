package com.asdc.fushi.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.TextView;
import com.asdc.fushi.R;
import com.asdc.fushi.bean.PuzzleItemBean;
import com.asdc.fushi.ui.puzzleprint.PuzzleSelectActivity;
import com.asdc.fushi.widget.MyGridview;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class PuzzleAdapter extends BaseAdapter {
    private List<String> Mapkey;
    private PuzzleSelectActivity context;
    private boolean isHalfSize;
    private PuzzleNestingAdapter mPuzzleNestingAdapter;
    private Map<String, List<PuzzleItemBean>> map;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public PuzzleAdapter(boolean z, Map<String, List<PuzzleItemBean>> map, List<String> list, PuzzleSelectActivity puzzleSelectActivity) {
        this.isHalfSize = z;
        this.Mapkey = list;
        this.map = map;
        this.context = puzzleSelectActivity;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        if (this.Mapkey.size() == 0) {
            return 0;
        }
        if (this.isHalfSize) {
            return this.Mapkey.size();
        }
        return this.Mapkey.size() + 1;
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return Integer.valueOf(i);
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        View view2;
        ViewHolder viewHolder;
        if (view == null) {
            viewHolder = new ViewHolder();
            view2 = LayoutInflater.from(this.context).inflate(R.layout.puzzleselect_title_items_layout, (ViewGroup) null);
            viewHolder.tpyename = (TextView) view2.findViewById(R.id.puzzle_title_item_tv);
            viewHolder.puzzle_title_item_tv_list = (MyGridview) view2.findViewById(R.id.puzzle_title_item_tv_list);
            view2.setTag(viewHolder);
        } else {
            view2 = view;
            viewHolder = (ViewHolder) view.getTag();
        }
        if (this.isHalfSize) {
            viewHolder.tpyename.setVisibility(0);
            String str = this.Mapkey.get(i);
            viewHolder.tpyename.setText(str);
            this.mPuzzleNestingAdapter = new PuzzleNestingAdapter(this.context, this.map.get(str), 1);
        } else if (i != 0) {
            viewHolder.tpyename.setVisibility(0);
            String str2 = this.Mapkey.get(i - 1);
            viewHolder.tpyename.setText(str2);
            this.mPuzzleNestingAdapter = new PuzzleNestingAdapter(this.context, this.map.get(str2), 1);
        } else {
            viewHolder.tpyename.setVisibility(8);
            PuzzleSelectActivity puzzleSelectActivity = this.context;
            this.mPuzzleNestingAdapter = new PuzzleNestingAdapter(puzzleSelectActivity, puzzleSelectActivity.getInchesPuzzle(), 0);
        }
        viewHolder.puzzle_title_item_tv_list.setAdapter((ListAdapter) this.mPuzzleNestingAdapter);
        return view2;
    }

    /* loaded from: classes.dex */
    public class ViewHolder {
        private MyGridview puzzle_title_item_tv_list;
        private TextView tpyename;

        public ViewHolder() {
        }
    }
}
