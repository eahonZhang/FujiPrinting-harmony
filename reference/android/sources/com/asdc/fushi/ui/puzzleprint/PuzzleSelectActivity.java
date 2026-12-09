package com.asdc.fushi.ui.puzzleprint;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListAdapter;
import androidx.databinding.DataBindingUtil;
import androidx.exifinterface.media.ExifInterface;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.bean.PuzzleItemBean;
import com.asdc.fushi.databinding.PuzzlePhotoselectLayoutBinding;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.ui.adapter.PuzzleAdapter;
import com.asdc.fushi.ui.album.LocalAlbumActivity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class PuzzleSelectActivity extends BaseActivity {
    List<String> Mapkey;
    PuzzlePhotoselectLayoutBinding binding;
    private boolean isHalfSize = false;
    private PuzzleAdapter mAdapter;
    private String mClass;
    Map<String, List<PuzzleItemBean>> map;

    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (PuzzlePhotoselectLayoutBinding) DataBindingUtil.setContentView(this, R.layout.puzzle_photoselect_layout);
        this.mClass = getIntent().getStringExtra("classType");
        initView();
    }

    private void initView() {
        this.binding.puzzleTopView.topNext.setVisibility(8);
        this.binding.puzzleTopView.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.puzzleprint.PuzzleSelectActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PuzzleSelectActivity.this.mBackClick(view);
            }
        });
        this.binding.puzzleTopView.topTitle.setText(R.string.puzzle_printing);
        if (PSPrinterManager.getInstance() != null) {
            this.isHalfSize = PSPrinterManager.getInstance().isPaperSizeHalf();
        }
        initPuzzleData();
        this.mAdapter = new PuzzleAdapter(this.isHalfSize, this.map, this.Mapkey, this);
        this.binding.puzzleRecycle.setAdapter((ListAdapter) this.mAdapter);
    }

    private void initPuzzleData() {
        this.map = new HashMap();
        this.Mapkey = new ArrayList();
        if (this.isHalfSize) {
            ArrayList arrayList = new ArrayList();
            arrayList.add(addTemplate(getString(R.string.two_pieces) + "1", R.drawable.icon2_num_2_1_200));
            arrayList.add(addTemplate(getString(R.string.two_pieces) + ExifInterface.GPS_MEASUREMENT_2D, R.drawable.icon2_num_2_2_200));
            this.map.put(getString(R.string.two_pieces), arrayList);
            this.Mapkey.add(getString(R.string.two_pieces));
            return;
        }
        ArrayList arrayList2 = new ArrayList();
        arrayList2.add(addTemplate(getString(R.string.two_pieces) + "1", R.drawable.icon_num_2_1));
        arrayList2.add(addTemplate(getString(R.string.two_pieces) + ExifInterface.GPS_MEASUREMENT_2D, R.drawable.icon_num_2_2));
        this.map.put(getString(R.string.two_pieces), arrayList2);
        this.Mapkey.add(getString(R.string.two_pieces));
        ArrayList arrayList3 = new ArrayList();
        arrayList3.add(addTemplate(getString(R.string.three_pieces) + "1", R.drawable.icon_num_3_1));
        arrayList3.add(addTemplate(getString(R.string.three_pieces) + ExifInterface.GPS_MEASUREMENT_2D, R.drawable.icon_num_3_2));
        arrayList3.add(addTemplate(getString(R.string.three_pieces) + ExifInterface.GPS_MEASUREMENT_3D, R.drawable.icon_num_3_3));
        arrayList3.add(addTemplate(getString(R.string.three_pieces) + "4", R.drawable.icon_num_3_4));
        this.map.put(getString(R.string.three_pieces), arrayList3);
        this.Mapkey.add(getString(R.string.three_pieces));
        ArrayList arrayList4 = new ArrayList();
        arrayList4.add(addTemplate(getString(R.string.four_pieces) + "1", R.drawable.icon_num_4_1));
        arrayList4.add(addTemplate(getString(R.string.four_pieces) + ExifInterface.GPS_MEASUREMENT_2D, R.drawable.icon_num_4_2));
        arrayList4.add(addTemplate(getString(R.string.four_pieces) + ExifInterface.GPS_MEASUREMENT_3D, R.drawable.icon_num_4_3));
        this.map.put(getString(R.string.four_pieces), arrayList4);
        this.Mapkey.add(getString(R.string.four_pieces));
        ArrayList arrayList5 = new ArrayList();
        arrayList5.add(addTemplate(getString(R.string.five_pieces) + "1", R.drawable.icon_num_5_1));
        arrayList5.add(addTemplate(getString(R.string.five_pieces) + ExifInterface.GPS_MEASUREMENT_2D, R.drawable.icon_num_5_2));
        arrayList5.add(addTemplate(getString(R.string.five_pieces) + ExifInterface.GPS_MEASUREMENT_3D, R.drawable.icon_num_5_3));
        arrayList5.add(addTemplate(getString(R.string.five_pieces) + "4", R.drawable.icon_num_5_4));
        this.map.put(getString(R.string.five_pieces), arrayList5);
        this.Mapkey.add(getString(R.string.five_pieces));
        ArrayList arrayList6 = new ArrayList();
        arrayList6.add(addTemplate(getString(R.string.six_pieces) + "1", R.drawable.icon_num_6_1));
        arrayList6.add(addTemplate(getString(R.string.six_pieces) + ExifInterface.GPS_MEASUREMENT_2D, R.drawable.icon_num_6_2));
        arrayList6.add(addTemplate(getString(R.string.six_pieces) + ExifInterface.GPS_MEASUREMENT_3D, R.drawable.icon_num_6_3));
        arrayList6.add(addTemplate(getString(R.string.six_pieces) + "4", R.drawable.icon_num_6_4));
        this.map.put(getString(R.string.six_pieces), arrayList6);
        this.Mapkey.add(getString(R.string.six_pieces));
        ArrayList arrayList7 = new ArrayList();
        arrayList7.add(addTemplate(getString(R.string.seven_pieces) + "1", R.drawable.icon_num_7_1));
        arrayList7.add(addTemplate(getString(R.string.seven_pieces) + ExifInterface.GPS_MEASUREMENT_2D, R.drawable.icon_num_7_2));
        arrayList7.add(addTemplate(getString(R.string.seven_pieces) + ExifInterface.GPS_MEASUREMENT_3D, R.drawable.icon_num_7_3));
        arrayList7.add(addTemplate(getString(R.string.seven_pieces) + "4", R.drawable.icon_num_7_4));
        arrayList7.add(addTemplate(getString(R.string.seven_pieces) + "5", R.drawable.icon_num_7_5));
        arrayList7.add(addTemplate(getString(R.string.seven_pieces) + "6", R.drawable.icon_num_7_6));
        this.map.put(getString(R.string.seven_pieces), arrayList7);
        this.Mapkey.add(getString(R.string.seven_pieces));
        ArrayList arrayList8 = new ArrayList();
        arrayList8.add(addTemplate(getString(R.string.eight_pieces) + "1", R.drawable.icon_num_8_1));
        arrayList8.add(addTemplate(getString(R.string.eight_pieces) + ExifInterface.GPS_MEASUREMENT_2D, R.drawable.icon_num_8_2));
        arrayList8.add(addTemplate(getString(R.string.eight_pieces) + ExifInterface.GPS_MEASUREMENT_3D, R.drawable.icon_num_8_3));
        arrayList8.add(addTemplate(getString(R.string.eight_pieces) + "4", R.drawable.icon_num_8_4));
        arrayList8.add(addTemplate(getString(R.string.eight_pieces) + "5", R.drawable.icon_num_8_5));
        this.map.put(getString(R.string.eight_pieces), arrayList8);
        this.Mapkey.add(getString(R.string.eight_pieces));
        ArrayList arrayList9 = new ArrayList();
        arrayList9.add(addTemplate(getString(R.string.nine_pieces) + "1", R.drawable.icon_num_9_1));
        arrayList9.add(addTemplate(getString(R.string.nine_pieces) + ExifInterface.GPS_MEASUREMENT_2D, R.drawable.icon_num_9_2));
        arrayList9.add(addTemplate(getString(R.string.nine_pieces) + ExifInterface.GPS_MEASUREMENT_3D, R.drawable.icon_num_9_3));
        arrayList9.add(addTemplate(getString(R.string.nine_pieces) + "4", R.drawable.icon_num_9_4));
        this.map.put(getString(R.string.nine_pieces), arrayList9);
        this.Mapkey.add(getString(R.string.nine_pieces));
    }

    private PuzzleItemBean addTemplate(String str, int i) {
        PuzzleItemBean puzzleItemBean = new PuzzleItemBean();
        puzzleItemBean.setDrawableid(i);
        puzzleItemBean.setName(str);
        return puzzleItemBean;
    }

    public void mBackClick(View view) {
        finish();
    }

    public List<PuzzleItemBean> getInchesPuzzle() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(addTemplate(getString(R.string.three_inch), R.drawable.icon_num_1_3));
        arrayList.add(addTemplate(getString(R.string.four_inch), R.drawable.icon_num_1_4));
        arrayList.add(addTemplate(getString(R.string.five_inch), R.drawable.icon_num_1_5));
        arrayList.add(addTemplate(getString(R.string.person_four_piece), R.drawable.icon_life_fourfold));
        return arrayList;
    }

    private String getName(int i, String str) {
        return getString(i) + str;
    }

    public void gotoNextActivity(String str) {
        Intent intent = new Intent(this, (Class<?>) LocalAlbumActivity.class);
        intent.putExtra("classType", this.mClass);
        if (str.equals(getName(R.string.two_pieces, "1"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "二拼1");
            intent.putExtra("puzzlenum", 2);
            intent.putExtra("themeId", 0);
        } else if (str.equals(getName(R.string.two_pieces, ExifInterface.GPS_MEASUREMENT_2D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "二拼2");
            intent.putExtra("puzzlenum", 2);
            intent.putExtra("themeId", 1);
        } else if (str.equals(getName(R.string.three_pieces, "1"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "三拼1");
            intent.putExtra("puzzlenum", 3);
            intent.putExtra("themeId", 3);
        } else if (str.equals(getName(R.string.three_pieces, ExifInterface.GPS_MEASUREMENT_2D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "三拼2");
            intent.putExtra("puzzlenum", 3);
            intent.putExtra("themeId", 5);
        } else if (str.equals(getName(R.string.three_pieces, ExifInterface.GPS_MEASUREMENT_3D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "三拼3");
            intent.putExtra("puzzlenum", 3);
            intent.putExtra("themeId", 0);
        } else if (str.equals(getName(R.string.three_pieces, "4"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "三拼4");
            intent.putExtra("puzzlenum", 3);
            intent.putExtra("themeId", 1);
        } else if (str.equals(getName(R.string.four_pieces, "1"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "四拼1");
            intent.putExtra("puzzlenum", 4);
            intent.putExtra("themeId", 2);
        } else if (str.equals(getName(R.string.four_pieces, ExifInterface.GPS_MEASUREMENT_2D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "四拼2");
            intent.putExtra("puzzlenum", 4);
            intent.putExtra("themeId", 8);
        } else if (str.equals(getName(R.string.four_pieces, ExifInterface.GPS_MEASUREMENT_3D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "四拼3");
            intent.putExtra("puzzlenum", 4);
            intent.putExtra("themeId", 9);
        } else if (str.equals(getName(R.string.five_pieces, "1"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "五拼1");
            intent.putExtra("puzzlenum", 5);
            intent.putExtra("themeId", 17);
        } else if (str.equals(getName(R.string.five_pieces, ExifInterface.GPS_MEASUREMENT_2D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "五拼2");
            intent.putExtra("puzzlenum", 5);
            intent.putExtra("themeId", 18);
        } else if (str.equals(getName(R.string.five_pieces, ExifInterface.GPS_MEASUREMENT_3D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "五拼3");
            intent.putExtra("puzzlenum", 5);
            intent.putExtra("themeId", 19);
        } else if (str.equals(getName(R.string.five_pieces, "4"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "五拼4");
            intent.putExtra("puzzlenum", 5);
            intent.putExtra("themeId", 20);
        } else if (str.equals(getName(R.string.six_pieces, "1"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "六拼1");
            intent.putExtra("puzzlenum", 6);
            intent.putExtra("themeId", 0);
        } else if (str.equals(getName(R.string.six_pieces, ExifInterface.GPS_MEASUREMENT_2D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "六拼2");
            intent.putExtra("puzzlenum", 6);
            intent.putExtra("themeId", 13);
        } else if (str.equals(getName(R.string.six_pieces, ExifInterface.GPS_MEASUREMENT_3D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "六拼3");
            intent.putExtra("puzzlenum", 6);
            intent.putExtra("themeId", 1);
        } else if (str.equals(getName(R.string.six_pieces, "4"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "六拼4");
            intent.putExtra("puzzlenum", 6);
            intent.putExtra("themeId", 14);
        } else if (str.equals(getName(R.string.seven_pieces, "1"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "七拼1");
            intent.putExtra("puzzlenum", 7);
            intent.putExtra("themeId", 9);
        } else if (str.equals(getName(R.string.seven_pieces, ExifInterface.GPS_MEASUREMENT_2D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "七拼2");
            intent.putExtra("puzzlenum", 7);
            intent.putExtra("themeId", 10);
        } else if (str.equals(getName(R.string.seven_pieces, ExifInterface.GPS_MEASUREMENT_3D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "七拼3");
            intent.putExtra("puzzlenum", 7);
            intent.putExtra("themeId", 11);
        } else if (str.equals(getName(R.string.seven_pieces, "4"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "七拼4");
            intent.putExtra("puzzlenum", 7);
            intent.putExtra("themeId", 12);
        } else if (str.equals(getName(R.string.seven_pieces, "5"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "七拼5");
            intent.putExtra("puzzlenum", 7);
            intent.putExtra("themeId", 0);
        } else if (str.equals(getName(R.string.seven_pieces, "6"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "七拼6");
            intent.putExtra("puzzlenum", 7);
            intent.putExtra("themeId", 4);
        } else if (str.equals(getName(R.string.eight_pieces, "1"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "八拼1");
            intent.putExtra("puzzlenum", 8);
            intent.putExtra("themeId", 11);
        } else if (str.equals(getName(R.string.eight_pieces, ExifInterface.GPS_MEASUREMENT_2D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "八拼2");
            intent.putExtra("puzzlenum", 8);
            intent.putExtra("themeId", 6);
        } else if (str.equals(getName(R.string.eight_pieces, ExifInterface.GPS_MEASUREMENT_3D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "八拼3");
            intent.putExtra("puzzlenum", 8);
            intent.putExtra("themeId", 7);
        } else if (str.equals(getName(R.string.eight_pieces, "4"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "八拼4");
            intent.putExtra("puzzlenum", 8);
            intent.putExtra("themeId", 1);
        } else if (str.equals(getName(R.string.eight_pieces, "5"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "八拼5");
            intent.putExtra("puzzlenum", 8);
            intent.putExtra("themeId", 12);
        } else if (str.equals(getName(R.string.nine_pieces, "1"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "九拼1");
            intent.putExtra("puzzlenum", 9);
            intent.putExtra("themeId", 0);
        } else if (str.equals(getName(R.string.nine_pieces, ExifInterface.GPS_MEASUREMENT_2D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "九拼2");
            intent.putExtra("puzzlenum", 9);
            intent.putExtra("themeId", 8);
        } else if (str.equals(getName(R.string.nine_pieces, ExifInterface.GPS_MEASUREMENT_3D))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "九拼3");
            intent.putExtra("puzzlenum", 9);
            intent.putExtra("themeId", 9);
        } else if (str.equals(getName(R.string.nine_pieces, "4"))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "九拼4");
            intent.putExtra("puzzlenum", 9);
            intent.putExtra("themeId", 10);
        } else if (str.equals(getString(R.string.three_inch))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "3寸");
            intent.putExtra("puzzlenum", 1);
            intent.putExtra("themeId", 8);
        } else if (str.equals(getString(R.string.four_inch))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "4寸");
            intent.putExtra("puzzlenum", 1);
            intent.putExtra("themeId", 10);
        } else if (str.equals(getString(R.string.five_inch))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "5寸");
            intent.putExtra("puzzlenum", 1);
            intent.putExtra("themeId", 9);
        } else if (str.equals(getString(R.string.person_four_piece))) {
            SubmitMTAKVEvent("puzzleprint_model", "name", "5寸");
            intent.putExtra("puzzlenum", 8);
            intent.putExtra("themeId", 15);
        }
        startActivity(intent);
    }
}
