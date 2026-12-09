package com.asdc.fushi.ui.setting;

import android.os.Bundle;
import android.view.View;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityAddDateBinding;
import com.asdc.fushi.utils.ShareDataLocal;
import com.asdc.fushi.widget.spinner.AbstractSpinerAdapter;
import com.asdc.fushi.widget.spinner.SpinerPopWindow;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class AddDateActivity extends BaseActivity implements View.OnClickListener, AbstractSpinerAdapter.IOnItemSelectListener {
    private List<String> List1;
    private List<Integer> List2;
    private List<Integer> List3;
    ActivityAddDateBinding binding;
    private ShareDataLocal local;
    private List<String> mList;
    private SpinerPopWindow mSpinerPopWindow;
    private String window;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityAddDateBinding) DataBindingUtil.setContentView(this, R.layout.activity_add_date);
        this.local = ShareDataLocal.getInstance(this);
        initView();
        initData();
    }

    private void initView() {
        this.binding.addDateTop.topTitle.setText(R.string.add_date_setting);
        this.binding.addDateTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.setting.AddDateActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AddDateActivity.this.mBackClick(view);
            }
        });
        this.binding.dateTypeText.setOnClickListener(this);
        this.binding.displayPosition.setOnClickListener(this);
        this.binding.dateColor.setOnClickListener(this);
        this.mList = new ArrayList();
        this.List1 = new ArrayList();
        this.List2 = new ArrayList();
        this.List3 = new ArrayList();
        this.List2.add(Integer.valueOf(R.string.bottom_left));
        this.List2.add(Integer.valueOf(R.string.bottom_right));
        this.List3.add(Integer.valueOf(R.string.White));
        this.List3.add(Integer.valueOf(R.string.Black));
        this.List3.add(Integer.valueOf(R.string.Orange));
        this.List3.add(Integer.valueOf(R.string.Yellow));
        this.List1.add("dd/mm/yy");
        this.List1.add("dd/mm/yyyy");
        this.List1.add("dd.mm.yyyy");
        this.List1.add("yyyy-mm-dd");
        this.List1.add("dd-mm-yy");
        this.List1.add("mm-dd-yy");
        this.binding.dateColor.setText(this.List3.get(0).intValue());
        this.binding.displayPosition.setText(this.List2.get(0).intValue());
    }

    private void initData() {
        try {
            String dateFormat = this.local.getDateFormat();
            int dateTextPosition = this.local.getDateTextPosition();
            this.binding.dateColor.setText(String.valueOf(getResources().getText(this.local.getDateTextColor())));
            this.binding.displayPosition.setText(String.valueOf(getResources().getText(dateTextPosition)));
            this.binding.dateTypeText.setText(dateFormat);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initSpinnerPopWindow() {
        SpinerPopWindow spinerPopWindow = new SpinerPopWindow(this);
        this.mSpinerPopWindow = spinerPopWindow;
        spinerPopWindow.setItemListener(this);
        this.mSpinerPopWindow.refreshData(this.mList, 0);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.date_color /* 2131296420 */:
                this.mList.clear();
                Iterator<Integer> it = this.List3.iterator();
                while (it.hasNext()) {
                    this.mList.add(getString(it.next().intValue()));
                }
                initSpinnerPopWindow();
                this.mSpinerPopWindow.setWidth(this.binding.dateColor.getWidth());
                this.mSpinerPopWindow.showAsDropDown(this.binding.dateColor);
                this.window = "color";
                return;
            case R.id.date_type_text /* 2131296421 */:
                this.mList.clear();
                this.mList.addAll(this.List1);
                initSpinnerPopWindow();
                this.mSpinerPopWindow.setWidth(this.binding.dateTypeText.getWidth());
                this.mSpinerPopWindow.showAsDropDown(this.binding.dateTypeText);
                this.window = "type";
                return;
            case R.id.display_position /* 2131296444 */:
                this.mList.clear();
                Iterator<Integer> it2 = this.List2.iterator();
                while (it2.hasNext()) {
                    this.mList.add(getString(it2.next().intValue()));
                }
                initSpinnerPopWindow();
                this.mSpinerPopWindow.setWidth(this.binding.displayPosition.getWidth());
                this.mSpinerPopWindow.showAsDropDown(this.binding.displayPosition);
                this.window = "position";
                return;
            default:
                return;
        }
    }

    @Override // com.asdc.fushi.widget.spinner.AbstractSpinerAdapter.IOnItemSelectListener
    public void onItemClick(int i) {
        String str = this.mList.get(i);
        if (this.window.equals("type")) {
            this.binding.dateTypeText.setText(str);
            this.local.setDateFormat(str);
        } else if (this.window.equals("position")) {
            this.binding.displayPosition.setText(str);
            this.local.setDateTextPosition(this.List2.get(i).intValue());
        } else if (this.window.equals("color")) {
            this.binding.dateColor.setText(str);
            this.local.setDateTextColor(this.List3.get(i).intValue());
        }
    }

    public void mBackClick(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }
}
