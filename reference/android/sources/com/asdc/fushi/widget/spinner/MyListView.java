package com.asdc.fushi.widget.spinner;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ListAdapter;
import android.widget.ListView;

/* loaded from: classes.dex */
public class MyListView extends ListView implements View.OnTouchListener, AbsListView.OnScrollListener {
    private static final int MAXIMUM_LIST_ITEMS_VIEWABLE = 99;
    private int listViewTouchAction;

    @Override // android.widget.AbsListView.OnScrollListener
    public void onScrollStateChanged(AbsListView absListView, int i) {
    }

    public MyListView(Context context) {
        super(context);
        this.listViewTouchAction = -1;
        setOnScrollListener(this);
        setOnTouchListener(this);
    }

    public MyListView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public MyListView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
    }

    @Override // android.widget.AbsListView.OnScrollListener
    public void onScroll(AbsListView absListView, int i, int i2, int i3) {
        if (getAdapter() == null || getAdapter().getCount() <= 99 || this.listViewTouchAction != 2) {
            return;
        }
        scrollBy(0, -1);
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (getAdapter() != null && getAdapter().getCount() > 99 && this.listViewTouchAction == 2) {
            scrollBy(0, 1);
        }
        return false;
    }

    @Override // android.widget.ListView, android.widget.AbsListView, android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        int mode = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i2);
        if (mode != 1073741824) {
            ListAdapter adapter = getAdapter();
            int i3 = 0;
            if (adapter != null && !adapter.isEmpty()) {
                int i4 = 0;
                while (i3 < adapter.getCount() && i3 < 99) {
                    View view = adapter.getView(i3, null, this);
                    if (view instanceof ViewGroup) {
                        view.setLayoutParams(new AbsListView.LayoutParams(-2, -2));
                    }
                    view.measure(i, i2);
                    i4 += view.getMeasuredHeight();
                    i3++;
                }
                i3 = i4 + (getDividerHeight() * i3);
            }
            if (mode != Integer.MIN_VALUE || i3 <= size || i3 <= size) {
                size = i3;
            }
        } else {
            size = getMeasuredHeight();
        }
        setMeasuredDimension(getMeasuredWidth(), size);
    }
}
