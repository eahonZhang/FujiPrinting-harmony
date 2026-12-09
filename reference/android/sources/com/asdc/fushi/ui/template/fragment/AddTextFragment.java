package com.asdc.fushi.ui.template.fragment;

import android.os.Bundle;
import android.text.InputFilter;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.asdc.fushi.R;
import com.asdc.fushi.bean.TextColorBean;
import com.asdc.fushi.contans.ColorsResouceUtils;
import com.asdc.fushi.contans.EventMessage;
import com.asdc.fushi.contans.FontsResouceUtils;
import com.asdc.fushi.operate.TextObject;
import com.asdc.fushi.operate.colorpicker.ColorPickerDialog;
import com.asdc.fushi.ui.adapter.CropBottomAdapter;
import com.asdc.fushi.ui.adapter.TextColorAdapter;
import com.asdc.fushi.ui.adapter.TextFontAdapter;
import de.greenrobot.event.EventBus;
import java.util.List;

/* loaded from: classes.dex */
public class AddTextFragment extends BaseEditTempFragment implements CropBottomAdapter.MyItemClickListener, TextColorAdapter.TextColorClickListener, TextFontAdapter.TextFontClickListener, ColorPickerDialog.OnColorChangedListener {
    static AddTextFragment fragment;
    AddTextListener addTextListener;
    private AlertDialog alertDialog;
    FontTextListener fontTextListener;
    private List<TextColorBean> mColorList;
    public ColorPickerDialog mDialog;
    public EditText mEtContent;
    private String[] mFontList;
    ImageView mImageViewHorizontal;
    ImageView mImageViewVertical;
    LinearLayout mLayoutTextAlign;
    RecyclerView mRecycleColor;
    RecyclerView mRecycleFont;
    View mTextFragment;
    public String mTypeface;
    TextColorAdapter textColorAdapter;
    TextFontAdapter textFontAdapter;
    UpdateTextListener updateTextListener;
    public int mTextAlign = 0;
    public int mColor = -1;

    /* loaded from: classes.dex */
    public interface AddTextListener {
        void addText(String str);
    }

    /* loaded from: classes.dex */
    public interface FontTextListener {
        void showFonts();
    }

    /* loaded from: classes.dex */
    public interface UpdateTextListener {
        boolean isExistOperateView();

        void updateText(String str);

        void updateTextAndRerotation(String str);
    }

    @Override // com.asdc.fushi.ui.adapter.CropBottomAdapter.MyItemClickListener
    public void onItemClick(View view, int i) {
    }

    @Override // com.asdc.fushi.ui.template.fragment.BaseEditTempFragment
    public void onShow() {
    }

    public static AddTextFragment newInstance() {
        if (fragment == null) {
            fragment = new AddTextFragment();
        }
        return fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Log.d("AddTextFragment", "onCreateView");
        View inflate = layoutInflater.inflate(R.layout.activity_template_edit_addtext2, (ViewGroup) null);
        this.mTextFragment = inflate;
        this.mEtContent = (EditText) inflate.findViewById(R.id.addtext_ed);
        this.mLayoutTextAlign = (LinearLayout) this.mTextFragment.findViewById(R.id.layout_align);
        this.mImageViewHorizontal = (ImageView) this.mTextFragment.findViewById(R.id.imageview_align_horizontal);
        this.mImageViewVertical = (ImageView) this.mTextFragment.findViewById(R.id.imageview_align_vertical);
        this.mRecycleColor = (RecyclerView) this.mTextFragment.findViewById(R.id.text_color_recycle);
        this.mRecycleFont = (RecyclerView) this.mTextFragment.findViewById(R.id.text_font_recycle);
        return this.mTextFragment;
    }

    public void setAddTextListener(AddTextListener addTextListener) {
        this.addTextListener = addTextListener;
    }

    public void setUpdateTextListener(UpdateTextListener updateTextListener) {
        this.updateTextListener = updateTextListener;
    }

    public void setFontTextListener(FontTextListener fontTextListener) {
        this.fontTextListener = fontTextListener;
    }

    @Override // com.asdc.fushi.ui.template.fragment.BaseEditTempFragment, androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        Log.d("AddTextFragment", "onActivityCreated");
        super.onActivityCreated(bundle);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        initView();
    }

    /* renamed from: com.asdc.fushi.ui.template.fragment.AddTextFragment$3, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$com$asdc$fushi$contans$EventMessage;

        static {
            int[] iArr = new int[EventMessage.values().length];
            $SwitchMap$com$asdc$fushi$contans$EventMessage = iArr;
            try {
                iArr[EventMessage.SUCESS.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
        }
    }

    public void onEventMainThread(EventMessage eventMessage) {
        if (AnonymousClass3.$SwitchMap$com$asdc$fushi$contans$EventMessage[eventMessage.ordinal()] != 1) {
            return;
        }
        Log.i("jia", "AddTextFragment====SUCCSE");
        initData();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    private void initView() {
        this.mEtContent.setFilters(new InputFilter[]{new EmojiFilter()});
        this.mEtContent.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.asdc.fushi.ui.template.fragment.AddTextFragment.1
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i != 4) {
                    return false;
                }
                AddTextFragment.this.mEtContent.post(new Runnable() { // from class: com.asdc.fushi.ui.template.fragment.AddTextFragment.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        AddTextFragment.this.activity.setMode(3);
                        AddTextFragment.this.updateTextListener.updateText(AddTextFragment.this.mEtContent.getText().toString());
                        ((InputMethodManager) AddTextFragment.this.getActivity().getSystemService("input_method")).hideSoftInputFromWindow(AddTextFragment.this.mEtContent.getWindowToken(), 0);
                    }
                });
                return false;
            }
        });
        this.mLayoutTextAlign.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.fragment.AddTextFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (AddTextFragment.this.mTextAlign == 0) {
                    AddTextFragment.this.mTextAlign = 1;
                } else {
                    AddTextFragment.this.mTextAlign = 0;
                }
                AddTextFragment.this.mImageViewHorizontal.setSelected(!AddTextFragment.this.mImageViewHorizontal.isSelected());
                AddTextFragment.this.mImageViewVertical.setSelected(true ^ AddTextFragment.this.mImageViewVertical.isSelected());
                if (AddTextFragment.this.updateTextListener.isExistOperateView()) {
                    AddTextFragment.this.updateTextListener.updateTextAndRerotation(AddTextFragment.this.mEtContent.getText().toString());
                }
            }
        });
        this.mFontList = FontsResouceUtils.mFontFileList;
        this.mRecycleFont.setHasFixedSize(true);
        this.mRecycleFont.setLayoutManager(new StaggeredGridLayoutManager(1, 0));
        TextFontAdapter textFontAdapter = new TextFontAdapter(getContext(), this.mFontList);
        this.textFontAdapter = textFontAdapter;
        this.mRecycleFont.setAdapter(textFontAdapter);
        this.textFontAdapter.setItemClickListener(this);
        this.mColorList = ColorsResouceUtils.getColors(getContext());
        this.mRecycleColor.setHasFixedSize(true);
        this.mRecycleColor.setLayoutManager(new StaggeredGridLayoutManager(1, 0));
        TextColorAdapter textColorAdapter = new TextColorAdapter(this.mColorList);
        this.textColorAdapter = textColorAdapter;
        this.mRecycleColor.setAdapter(textColorAdapter);
        this.textColorAdapter.setItemClickListener(this);
        initData();
    }

    protected void showDialog(Bundle bundle) {
        ColorPickerDialog colorPickerDialog = new ColorPickerDialog(this.activity, this.mColor);
        this.mDialog = colorPickerDialog;
        colorPickerDialog.setOnColorChangedListener(this);
        this.mDialog.show();
    }

    private void initData() {
        this.mTypeface = this.mFontList[0];
        this.mColor = -1;
        this.mTextAlign = 0;
        this.mImageViewHorizontal.setSelected(true);
        this.mImageViewVertical.setSelected(false);
    }

    @Override // com.asdc.fushi.ui.adapter.TextColorAdapter.TextColorClickListener
    public void onTextColorItemClick(View view, int i) {
        this.mColor = this.mColorList.get(i).getColor();
        this.textColorAdapter.setPosition(i);
        this.updateTextListener.updateText(this.mEtContent.getText().toString());
    }

    @Override // com.asdc.fushi.ui.adapter.TextFontAdapter.TextFontClickListener
    public void onTextFontItemClick(View view, int i) {
        this.mTypeface = this.mFontList[i];
        this.textFontAdapter.setPosition(i);
        this.updateTextListener.updateText(this.mEtContent.getText().toString());
    }

    @Override // com.asdc.fushi.ui.template.fragment.BaseEditTempFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
    }

    @Override // com.asdc.fushi.ui.template.fragment.BaseEditTempFragment, androidx.fragment.app.Fragment
    public void onPause() {
        super.onPause();
    }

    @Override // com.asdc.fushi.operate.colorpicker.ColorPickerDialog.OnColorChangedListener
    public void onColorChanged(int i) {
        this.mColor = i;
        this.textColorAdapter.setColor(i);
        this.updateTextListener.updateText(this.mEtContent.getText().toString());
    }

    public void clearEditText() {
        this.mEtContent.setText("");
        this.mTextAlign = 0;
        this.mImageViewHorizontal.setSelected(true);
        this.mImageViewVertical.setSelected(false);
    }

    public void setColor(int i) {
        this.mColor = i;
        this.textColorAdapter.setColor(i);
    }

    public void setTypeface(String str) {
        int i = 0;
        while (true) {
            String[] strArr = this.mFontList;
            if (i >= strArr.length) {
                return;
            }
            if (str.equals(strArr[i])) {
                this.mTypeface = str;
                this.textFontAdapter.setPosition(i);
                return;
            }
            i++;
        }
    }

    public void setTextAlign(int i) {
        this.mTextAlign = i;
        if (i == 0) {
            this.mImageViewHorizontal.setSelected(true);
            this.mImageViewVertical.setSelected(false);
        } else {
            this.mImageViewHorizontal.setSelected(false);
            this.mImageViewVertical.setSelected(true);
        }
    }

    public void setTextObject(TextObject textObject) {
        if (this.mColor != textObject.getColor()) {
            setColor(textObject.getColor());
        }
        if (!this.mTypeface.equals(textObject.getTypeface())) {
            setTypeface(textObject.getTypeface());
        }
        if (this.mTextAlign != textObject.getTextAlign()) {
            setTextAlign(textObject.getTextAlign());
        }
        if (this.mEtContent.getText().toString().trim().equals(textObject.getText())) {
            return;
        }
        this.mEtContent.setText(textObject.getText());
    }

    public void setEditText(String str) {
        this.mEtContent.setText(str);
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
    }
}
