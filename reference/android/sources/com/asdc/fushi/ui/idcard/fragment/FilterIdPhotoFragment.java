package com.asdc.fushi.ui.idcard.fragment;

import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.asdc.fushi.R;
import com.asdc.fushi.bean.PhotoEditBean;
import com.asdc.fushi.contans.EventMessage;
import com.asdc.fushi.contans.ImageResouceUtils;
import com.asdc.fushi.ui.adapter.PhotoBottomAdapter;
import com.asdc.fushi.utils.AppLanguageUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.xinlan.imageeditlibrary.editimage.fliter.PhotoProcessing;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class FilterIdPhotoFragment extends BaseIdPhotoEditFragment implements PhotoBottomAdapter.MyItemClickListener {
    public static final int INDEX = 1;
    private PhotoBottomAdapter mBottomAdapter;
    private List<PhotoEditBean> mEditList;
    private List<PhotoEditBean> mEditListMta;
    RecyclerView mFilter_recycle;
    private View mainView;
    private PhotoEditBean mBeanEditMta = null;
    private PhotoEditBean mBeanEdit = null;
    private Bitmap mOrigBitmap = null;
    private Bitmap fliterBit = null;

    @Override // com.asdc.fushi.ui.idcard.fragment.BaseIdPhotoEditFragment
    public void onShow() {
    }

    public static FilterIdPhotoFragment newInstance() {
        return new FilterIdPhotoFragment();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Log.d("FilterIdPhotoFragment", "onCreateView");
        View inflate = layoutInflater.inflate(R.layout.activity_filter_fragment_layout, (ViewGroup) null);
        this.mainView = inflate;
        this.mFilter_recycle = (RecyclerView) inflate.findViewById(R.id.filter_recycle);
        return this.mainView;
    }

    @Override // com.asdc.fushi.ui.idcard.fragment.BaseIdPhotoEditFragment, androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        Log.d("FilterIdPhotoFragment", "onActivityCreated");
        super.onActivityCreated(bundle);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        initView();
    }

    private void initView() {
        this.mEditList = new ArrayList();
        this.mEditListMta = new ArrayList();
        this.mFilter_recycle.setHasFixedSize(true);
        this.mFilter_recycle.setLayoutManager(new StaggeredGridLayoutManager(1, 0));
        PhotoBottomAdapter photoBottomAdapter = new PhotoBottomAdapter(this.mEditList);
        this.mBottomAdapter = photoBottomAdapter;
        this.mFilter_recycle.setAdapter(photoBottomAdapter);
        this.mBottomAdapter.setItemClickListener(this);
    }

    private void initData() {
        String[] strArr;
        this.mOrigBitmap = this.activity.getMainBitmap();
        String appLanguage = AppLanguageUtils.getAppLanguage(this.activity.getApplicationContext());
        if (AppLanguageUtils.Language_SimplifiedChinese.equals(appLanguage)) {
            strArr = ImageResouceUtils.mNameList;
        } else if (AppLanguageUtils.Language_TraditionalChinese.equals(appLanguage)) {
            strArr = ImageResouceUtils.nNameList_TW;
        } else {
            strArr = ImageResouceUtils.nNameList_en;
        }
        for (int i = 0; i < 9; i++) {
            this.mBeanEdit = new PhotoEditBean();
            this.mBeanEditMta = new PhotoEditBean();
            this.mBeanEdit.setmName(strArr[i]);
            this.mBeanEditMta.setmName(ImageResouceUtils.mNameList[i]);
            this.mBeanEdit.setResourceId(ImageResouceUtils.mImage[i].intValue());
            this.mEditList.add(this.mBeanEdit);
            this.mEditListMta.add(this.mBeanEditMta);
            this.mBottomAdapter.setData(this.mEditList);
        }
    }

    @Override // com.asdc.fushi.ui.adapter.PhotoBottomAdapter.MyItemClickListener
    public void onItemClick(View view, int i) {
        new ProcessingImage(i).execute(Integer.valueOf(i));
        this.activity.setMode(2);
        this.activity.setIsBeenSaved(true);
        if (i < 9) {
            this.activity.normalprint_edit_filter = this.mEditListMta.get(i).getmName();
        }
    }

    /* loaded from: classes.dex */
    private final class ProcessingImage extends AsyncTask<Integer, Void, Bitmap> {
        private int position;
        private Bitmap srcBitmap;

        public ProcessingImage(int i) {
            this.position = i;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(Integer... numArr) {
            int intValue = numArr[0].intValue();
            if (FilterIdPhotoFragment.this.mOrigBitmap != null) {
                Bitmap createBitmap = Bitmap.createBitmap(FilterIdPhotoFragment.this.mOrigBitmap.copy(Bitmap.Config.ARGB_8888, true));
                this.srcBitmap = createBitmap;
                return PhotoProcessing.filterPhoto(createBitmap, intValue);
            }
            Log.e("FilterIdPhotoFragment", "mOrigBitmap = null");
            return null;
        }

        @Override // android.os.AsyncTask
        protected void onCancelled() {
            super.onCancelled();
            MyProgressUtil.hideProgress();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onCancelled(Bitmap bitmap) {
            super.onCancelled((ProcessingImage) bitmap);
            MyProgressUtil.hideProgress();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            super.onPostExecute((ProcessingImage) bitmap);
            MyProgressUtil.hideProgress();
            if (bitmap == null) {
                return;
            }
            FilterIdPhotoFragment.this.fliterBit = bitmap;
            FilterIdPhotoFragment.this.activity.setMainBitmap(FilterIdPhotoFragment.this.fliterBit);
            FilterIdPhotoFragment.this.activity.getCustomVp().setImageBitmap(FilterIdPhotoFragment.this.fliterBit);
            FilterIdPhotoFragment.this.fliterBit = null;
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            MyProgressUtil.showProgress(FilterIdPhotoFragment.this.getActivity());
        }
    }

    /* renamed from: com.asdc.fushi.ui.idcard.fragment.FilterIdPhotoFragment$1, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass1 {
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
        if (AnonymousClass1.$SwitchMap$com$asdc$fushi$contans$EventMessage[eventMessage.ordinal()] != 1) {
            return;
        }
        Log.i("jia", "FilterIdPhotoFragment====SUCCSE");
        this.mEditList.clear();
        initData();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }

    @Override // com.asdc.fushi.ui.idcard.fragment.BaseIdPhotoEditFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
    }

    @Override // com.asdc.fushi.ui.idcard.fragment.BaseIdPhotoEditFragment, androidx.fragment.app.Fragment
    public void onPause() {
        super.onPause();
    }
}
