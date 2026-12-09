package com.asdc.fushi.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.albumtime.FileListActivity;
import com.asdc.fushi.utils.AppLanguageUtils;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.widget.MyGridview;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class PhotoDateListAdapter extends RecyclerView.Adapter<ViewHolder> {
    private Map<String, List<LocalFile>> dateFilesMap;
    public CompositePhotoAdapter mAdapter;
    private FileListActivity mContext;
    private List<String> phototime;

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int i) {
        return i;
    }

    public PhotoDateListAdapter(FileListActivity fileListActivity, List<String> list, Map<String, List<LocalFile>> map) {
        this.mContext = fileListActivity;
        this.phototime = list;
        this.dateFilesMap = map;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(this.mContext).inflate(R.layout.item_file_list, viewGroup, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        List<String> list = this.phototime;
        if (list == null || list.isEmpty() || i >= this.phototime.size()) {
            return;
        }
        String str = this.phototime.get(i);
        if (AppLanguageUtils.isAppLanguageEnglish(this.mContext)) {
            viewHolder.photoTime.setText(DateUtil.getEnglishFileDateString(DateUtil.getFileDate(str)));
        } else {
            viewHolder.photoTime.setText(str);
        }
        List<LocalFile> list2 = this.dateFilesMap.get(str);
        if (list2 == null) {
            list2 = new ArrayList<>();
        }
        this.mAdapter = new CompositePhotoAdapter(this.mContext, list2);
        viewHolder.photoList.setAdapter((ListAdapter) this.mAdapter);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        List<String> list = this.phototime;
        if (list != null) {
            return list.size();
        }
        return 0;
    }

    /* loaded from: classes.dex */
    public class ViewHolder extends RecyclerView.ViewHolder {
        private MyGridview photoList;
        private TextView photoTime;

        public ViewHolder(View view) {
            super(view);
            this.photoTime = (TextView) view.findViewById(R.id.file_time);
            this.photoList = (MyGridview) view.findViewById(R.id.photo_list);
        }
    }

    public void setDateKeys(List<String> list, Map<String, List<LocalFile>> map) {
        this.phototime = list;
        this.dateFilesMap = map;
        notifyDataSetChanged();
    }
}
