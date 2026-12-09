package com.asdc.fushi.ui.adapter;

import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import java.util.List;

/* loaded from: classes.dex */
public class PrinterTypeViewPagerAdapter extends RecyclerView.Adapter<ViewHolder> {
    private PrinterTypeListener listener;
    private List<View> views;

    /* loaded from: classes.dex */
    public interface PrinterTypeListener {
        void onPageSelected(int i);

        void onPrinterSelect(int i);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return i;
    }

    public PrinterTypeViewPagerAdapter(List<View> list, PrinterTypeListener printerTypeListener) {
        this.views = list;
        this.listener = printerTypeListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View view = this.views.get(i);
        if (view.getLayoutParams() == null) {
            view.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        } else {
            view.getLayoutParams().width = -1;
            view.getLayoutParams().height = -1;
        }
        return new ViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        View view = this.views.get(i);
        if (i == 0) {
            view.findViewById(R.id.layout_second_pro_printer).setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    PrinterTypeViewPagerAdapter.this.m9x4f689358(view2);
                }
            });
            view.findViewById(R.id.layout_second_printer).setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    PrinterTypeViewPagerAdapter.this.m10x78bce899(view2);
                }
            });
            view.findViewById(R.id.imageview_arrow_right).setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    PrinterTypeViewPagerAdapter.this.m11xa2113dda(view2);
                }
            });
        } else {
            view.findViewById(R.id.layout_first_printer).setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter$$ExternalSyntheticLambda3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    PrinterTypeViewPagerAdapter.this.m12xcb65931b(view2);
                }
            });
            view.findViewById(R.id.imageview_arrow_left).setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.adapter.PrinterTypeViewPagerAdapter$$ExternalSyntheticLambda4
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    PrinterTypeViewPagerAdapter.this.m13xf4b9e85c(view2);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$0$com-asdc-fushi-ui-adapter-PrinterTypeViewPagerAdapter, reason: not valid java name */
    public /* synthetic */ void m9x4f689358(View view) {
        PrinterTypeListener printerTypeListener = this.listener;
        if (printerTypeListener != null) {
            printerTypeListener.onPrinterSelect(21);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$1$com-asdc-fushi-ui-adapter-PrinterTypeViewPagerAdapter, reason: not valid java name */
    public /* synthetic */ void m10x78bce899(View view) {
        PrinterTypeListener printerTypeListener = this.listener;
        if (printerTypeListener != null) {
            printerTypeListener.onPrinterSelect(2);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$2$com-asdc-fushi-ui-adapter-PrinterTypeViewPagerAdapter, reason: not valid java name */
    public /* synthetic */ void m11xa2113dda(View view) {
        PrinterTypeListener printerTypeListener = this.listener;
        if (printerTypeListener != null) {
            printerTypeListener.onPageSelected(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$3$com-asdc-fushi-ui-adapter-PrinterTypeViewPagerAdapter, reason: not valid java name */
    public /* synthetic */ void m12xcb65931b(View view) {
        PrinterTypeListener printerTypeListener = this.listener;
        if (printerTypeListener != null) {
            printerTypeListener.onPrinterSelect(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$4$com-asdc-fushi-ui-adapter-PrinterTypeViewPagerAdapter, reason: not valid java name */
    public /* synthetic */ void m13xf4b9e85c(View view) {
        PrinterTypeListener printerTypeListener = this.listener;
        if (printerTypeListener != null) {
            printerTypeListener.onPageSelected(0);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.views.size();
    }

    /* loaded from: classes.dex */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ViewHolder(View view) {
            super(view);
        }
    }
}
