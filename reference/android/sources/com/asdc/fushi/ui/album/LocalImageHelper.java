package com.asdc.fushi.ui.album;

import android.content.Context;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import com.asdc.fushi.R;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.PhotoMessage;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.StringUtil;
import de.greenrobot.event.EventBus;
import java.io.EOFException;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/* loaded from: classes.dex */
public class LocalImageHelper {
    private static final String[] STORE_IMAGES = {"_id", "_data", "orientation", "width", "height", "datetaken"};
    private static LocalImageHelper instance;
    private String CameraImgPath;
    private Context context;
    private boolean isInit = false;
    private List<LocalFile> checkedItems = new ArrayList();
    private final Object lock = new Object();
    private List<LocalFile> localFileList = new ArrayList();
    private List<String> filePathList = new ArrayList();
    private CopyOnWriteArrayList<AlbumFolder> albumsList = new CopyOnWriteArrayList<>();
    private Map<String, List<LocalFile>> folderFileMap = new ConcurrentHashMap();
    private List<String> dateKeys = new ArrayList();
    private Map<String, List<LocalFile>> dateFileMap = new ConcurrentHashMap();
    private BlockingQueue<Runnable> workQueue = new LinkedBlockingQueue(20);
    private ThreadPoolExecutor executor = new ThreadPoolExecutor(5, 20, 60, TimeUnit.SECONDS, this.workQueue);
    private boolean resultOk = false;
    public boolean isRunning = false;
    private Runnable initImageTask = new Runnable() { // from class: com.asdc.fushi.ui.album.LocalImageHelper.1
        @Override // java.lang.Runnable
        public void run() {
            if (!LocalImageHelper.this.dateFileMap.isEmpty()) {
                if (LocalImageHelper.this.isInit) {
                    EventBus.getDefault().postSticky(PhotoMessage.CLOSE);
                    return;
                } else if (LocalImageHelper.this.isRunning) {
                    EventBus.getDefault().postSticky(PhotoMessage.SUCCESS);
                    return;
                }
            }
            LocalImageHelper.this.isRunning = true;
            try {
                try {
                    Log.d("bing", "initImage begin");
                    LocalImageHelper.this.contentResolverQuery(null, 200);
                    Log.d("bing", "initImage end");
                    LocalImageHelper.this.dateKeys = new ArrayList(LocalImageHelper.this.dateFileMap.keySet());
                } catch (Exception e) {
                    Log.i("bing", "initImage exception: " + e.getMessage());
                }
            } finally {
                EventBus.getDefault().postSticky(PhotoMessage.CLOSE);
                LocalImageHelper.this.isRunning = false;
            }
        }
    };
    private Runnable initAlbumsTask = new Runnable() { // from class: com.asdc.fushi.ui.album.LocalImageHelper.2
        @Override // java.lang.Runnable
        public void run() {
            Cursor query;
            Cursor query2;
            boolean z;
            LocalImageHelper.this.albumsList.clear();
            Cursor query3 = LocalImageHelper.this.context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new String[]{"bucket_id", "bucket_display_name"}, "mime_type=? or mime_type=? or mime_type=?", new String[]{"image/jpg", "image/jpeg", "image/png"}, "date_modified DESC");
            if (query3 != null) {
                while (query3.moveToNext()) {
                    String valueOf = String.valueOf(query3.getInt(0));
                    String string = query3.getString(1);
                    Log.d("bing2025", string + "-ID-" + valueOf);
                    if (string != null) {
                        if (LocalImageHelper.this.albumsList.size() > 0) {
                            synchronized (LocalImageHelper.this.albumsList) {
                                Iterator it = LocalImageHelper.this.albumsList.iterator();
                                z = false;
                                while (it.hasNext()) {
                                    AlbumFolder albumFolder = (AlbumFolder) it.next();
                                    if (albumFolder.getFolderName().equals(string)) {
                                        albumFolder.setCount(Integer.valueOf(albumFolder.getCount().intValue() + 1));
                                        if (!albumFolder.getBucketId().contains(valueOf)) {
                                            albumFolder.setBucketId(albumFolder.getBucketId() + "," + valueOf);
                                        }
                                        z = true;
                                    }
                                }
                            }
                            if (z) {
                                continue;
                            } else {
                                AlbumFolder albumFolder2 = new AlbumFolder(valueOf, string, 1);
                                synchronized (LocalImageHelper.this.albumsList) {
                                    LocalImageHelper.this.albumsList.add(albumFolder2);
                                }
                            }
                        } else {
                            AlbumFolder albumFolder3 = new AlbumFolder(valueOf, string, 1);
                            synchronized (LocalImageHelper.this.albumsList) {
                                LocalImageHelper.this.albumsList.add(albumFolder3);
                            }
                        }
                    }
                }
                synchronized (LocalImageHelper.this.albumsList) {
                    LocalImageHelper.this.albumsList.add(0, new AlbumFolder(null, LocalImageHelper.this.context.getResources().getString(R.string.all_image), Integer.valueOf(query3.getCount())));
                }
                query3.close();
            }
            if (Build.VERSION.SDK_INT >= 24) {
                LocalImageHelper.this.albumsList = new CopyOnWriteArrayList((Collection) LocalImageHelper.this.albumsList.stream().sorted(Comparator.comparing(new Function() { // from class: com.asdc.fushi.ui.album.LocalImageHelper$2$$ExternalSyntheticLambda0
                    @Override // java.util.function.Function
                    public final Object apply(Object obj) {
                        return ((AlbumFolder) obj).getCount();
                    }
                }, Comparator.reverseOrder()).thenComparing(new Function() { // from class: com.asdc.fushi.ui.album.LocalImageHelper$2$$ExternalSyntheticLambda1
                    @Override // java.util.function.Function
                    public final Object apply(Object obj) {
                        return ((AlbumFolder) obj).getFolderName();
                    }
                })).collect(Collectors.toList()));
            } else {
                ArrayList arrayList = new ArrayList(LocalImageHelper.this.albumsList);
                Collections.sort(arrayList, new Comparator<AlbumFolder>() { // from class: com.asdc.fushi.ui.album.LocalImageHelper.2.1
                    @Override // java.util.Comparator
                    public int compare(AlbumFolder albumFolder4, AlbumFolder albumFolder5) {
                        int compareTo = albumFolder5.getCount().compareTo(albumFolder4.getCount());
                        return compareTo == 0 ? albumFolder4.getFolderName().compareTo(albumFolder5.getFolderName()) : compareTo;
                    }
                });
                LocalImageHelper.this.albumsList = new CopyOnWriteArrayList(arrayList);
            }
            EventBus.getDefault().postSticky(PhotoMessage.SUCCESS);
            for (int i = 0; i < LocalImageHelper.this.albumsList.size(); i++) {
                AlbumFolder albumFolder4 = (AlbumFolder) LocalImageHelper.this.albumsList.get(i);
                Log.d("bing", "albumsList albumFolder bucket_id=" + albumFolder4.getBucketId() + ",name=" + albumFolder4.getFolderName());
                String[] strArr = {"_data", "_id"};
                if (albumFolder4.getBucketId() == null) {
                    if (Build.VERSION.SDK_INT < 26) {
                        query2 = LocalImageHelper.this.context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, strArr, null, null, "datetaken DESC LIMIT 1");
                    } else {
                        Bundle bundle = new Bundle();
                        bundle.putInt("android:query-arg-sort-direction", 1);
                        bundle.putStringArray("android:query-arg-sort-columns", new String[]{"datetaken"});
                        bundle.putInt("android:query-arg-offset", 0);
                        bundle.putInt("android:query-arg-limit", 1);
                        query2 = LocalImageHelper.this.context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, strArr, bundle, null);
                    }
                    if (query2 != null) {
                        if (query2.moveToFirst()) {
                            albumFolder4.setThumbnail(query2.getString(query2.getColumnIndexOrThrow("_data")));
                        }
                        query2.close();
                    }
                } else {
                    String bucketId = albumFolder4.getBucketId();
                    if (bucketId.contains(",")) {
                        bucketId = bucketId.substring(0, bucketId.indexOf(","));
                    }
                    String[] strArr2 = {String.valueOf(bucketId)};
                    if (Build.VERSION.SDK_INT < 26) {
                        query = LocalImageHelper.this.context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, strArr, "bucket_id = ?", strArr2, "datetaken DESC LIMIT 1");
                    } else {
                        Bundle bundle2 = new Bundle();
                        bundle2.putInt("android:query-arg-sort-direction", 1);
                        bundle2.putStringArray("android:query-arg-sort-columns", new String[]{"datetaken"});
                        bundle2.putInt("android:query-arg-offset", 0);
                        bundle2.putInt("android:query-arg-limit", 1);
                        bundle2.putString("android:query-arg-sql-selection", "bucket_id = ?");
                        bundle2.putStringArray("android:query-arg-sql-selection-args", strArr2);
                        query = LocalImageHelper.this.context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, strArr, bundle2, null);
                    }
                    if (query != null) {
                        if (query.moveToFirst()) {
                            albumFolder4.setThumbnail(query.getString(query.getColumnIndexOrThrow("_data")));
                        }
                        query.close();
                    }
                }
            }
            EventBus.getDefault().postSticky(PhotoMessage.CLOSE);
        }
    };
    private AlbumFolder selectAlbumFolder = null;
    private Runnable initAlbumImageTask = new Runnable() { // from class: com.asdc.fushi.ui.album.LocalImageHelper.3
        @Override // java.lang.Runnable
        public void run() {
            if (LocalImageHelper.this.selectAlbumFolder.getBucketId() == null) {
                LocalImageHelper.this.contentResolverQuery(null, 200);
            } else {
                for (String str : LocalImageHelper.this.selectAlbumFolder.getBucketId().split(",")) {
                    LocalImageHelper.this.contentResolverQuery(null, str, 50);
                }
            }
            EventBus.getDefault().postSticky(PhotoMessage.CLOSE);
        }
    };

    public static LocalImageHelper getInstance() {
        return instance;
    }

    public static LocalImageHelper getInstance(Context context) {
        if (instance == null) {
            instance = new LocalImageHelper(context);
        }
        return instance;
    }

    private LocalImageHelper(Context context) {
        this.context = context;
    }

    public String getCameraImgPath() {
        return this.CameraImgPath;
    }

    public String setCameraImgPath() {
        String str = AppFileManager.getInstance().getBaseFilePath(this.context) + "/fushiPicture/";
        File file = new File(str);
        if (!file.exists()) {
            file.mkdirs();
        }
        String str2 = str + (new SimpleDateFormat("yyyyMMddHHmmss", Locale.CHINESE).format(new Date()) + ".jpg");
        this.CameraImgPath = str2;
        return str2;
    }

    public List<LocalFile> getCheckedItems() {
        if (this.checkedItems == null) {
            this.checkedItems = new ArrayList();
        }
        return this.checkedItems;
    }

    public List<LocalFile> getLocalFileList() {
        List<LocalFile> list;
        synchronized (this.lock) {
            list = this.localFileList;
        }
        return list;
    }

    public List<LocalFile> getLocalFileListCopy() {
        ArrayList arrayList;
        synchronized (this.lock) {
            arrayList = new ArrayList(this.localFileList);
        }
        return arrayList;
    }

    public List<AlbumFolder> getAlbumsList() {
        return this.albumsList;
    }

    public List<String> getDateKeys() {
        return this.dateKeys;
    }

    public Map<String, List<LocalFile>> getDateFileMap() {
        return this.dateFileMap;
    }

    public static void init(Context context) {
        if (instance == null) {
            instance = new LocalImageHelper(context);
        }
        instance.albumsList.clear();
        instance.localFileList.clear();
        instance.folderFileMap.clear();
        instance.dateFileMap.clear();
        instance.filePathList.clear();
        instance.checkedItems.clear();
        LocalImageHelper localImageHelper = instance;
        localImageHelper.resultOk = false;
        localImageHelper.executor.execute(localImageHelper.initImageTask);
        instance.isInit = true;
    }

    public void destory() {
        LocalImageHelper localImageHelper = instance;
        if (localImageHelper != null) {
            CopyOnWriteArrayList<AlbumFolder> copyOnWriteArrayList = localImageHelper.albumsList;
            if (copyOnWriteArrayList != null) {
                copyOnWriteArrayList.clear();
            }
            List<LocalFile> list = instance.localFileList;
            if (list != null) {
                list.clear();
            }
            Map<String, List<LocalFile>> map = instance.folderFileMap;
            if (map != null) {
                map.clear();
            }
            Map<String, List<LocalFile>> map2 = instance.dateFileMap;
            if (map2 != null) {
                map2.clear();
            }
            List<LocalFile> list2 = instance.checkedItems;
            if (list2 != null) {
                list2.clear();
            }
            List<String> list3 = instance.filePathList;
            if (list3 != null) {
                list3.clear();
            }
            LocalImageHelper localImageHelper2 = instance;
            localImageHelper2.resultOk = false;
            localImageHelper2.isInit = false;
        }
        instance = null;
    }

    public boolean isResultOk() {
        return this.resultOk;
    }

    public void setResultOk(boolean z) {
        this.resultOk = z;
    }

    public void initAlbums() {
        this.executor.execute(this.initAlbumsTask);
    }

    public void initAlbumImage(AlbumFolder albumFolder) {
        this.selectAlbumFolder = albumFolder;
        this.executor.execute(this.initAlbumImageTask);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void contentResolverQuery(Cursor cursor, String str, int i) {
        Cursor query;
        String[] strArr = {String.valueOf(str), "image/jpg", "image/jpeg", "image/png"};
        if (Build.VERSION.SDK_INT >= 26) {
            Bundle bundle = new Bundle();
            bundle.putInt("android:query-arg-sort-direction", 1);
            bundle.putStringArray("android:query-arg-sort-columns", new String[]{"datetaken"});
            bundle.putString("android:query-arg-sql-selection", "bucket_id = ? and (mime_type=? or mime_type=? or mime_type=? )");
            bundle.putStringArray("android:query-arg-sql-selection-args", strArr);
            query = this.context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, STORE_IMAGES, bundle, null);
        } else {
            query = this.context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, STORE_IMAGES, "bucket_id = ? and (mime_type=? or mime_type=? or mime_type=? )", strArr, "datetaken DESC ");
        }
        if (query != null) {
            Log.d("bing", "cursor.count =  " + query.getCount());
            int i2 = 0;
            while (query.moveToNext()) {
                query.getInt(0);
                String string = query.getString(1);
                if (string != null) {
                    synchronized (this.lock) {
                        if (!this.filePathList.contains(string)) {
                            File file = new File(string);
                            if (file.exists()) {
                                if (file.length() == 0) {
                                    continue;
                                } else {
                                    LocalFile parseDataFromCursor = parseDataFromCursor(query);
                                    synchronized (this.lock) {
                                        this.localFileList.add(parseDataFromCursor);
                                        this.filePathList.add(string);
                                    }
                                    String name = file.getParentFile().getName();
                                    if (this.folderFileMap.containsKey(name)) {
                                        ArrayList arrayList = new ArrayList();
                                        if (this.folderFileMap.get(name) != null) {
                                            arrayList.addAll(this.folderFileMap.get(name));
                                        }
                                        arrayList.add(parseDataFromCursor);
                                        this.folderFileMap.put(name, arrayList);
                                    } else {
                                        ArrayList arrayList2 = new ArrayList();
                                        arrayList2.add(parseDataFromCursor);
                                        this.folderFileMap.put(name, arrayList2);
                                    }
                                    if (parseDataFromCursor.getDate() != null) {
                                        ArrayList arrayList3 = new ArrayList();
                                        if (this.dateFileMap.containsKey(parseDataFromCursor.getDate())) {
                                            arrayList3.addAll(this.dateFileMap.get(parseDataFromCursor.getDate()));
                                        }
                                        arrayList3.add(parseDataFromCursor);
                                        this.dateFileMap.put(parseDataFromCursor.getDate(), arrayList3);
                                    }
                                }
                            }
                            i2++;
                            if (i2 % i == 0) {
                                Log.d("bing", "initAlbumImageTask contentResolverQuery index=" + i2);
                                EventBus.getDefault().postSticky(PhotoMessage.SUCCESS);
                            }
                        }
                    }
                }
            }
            query.close();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void contentResolverQuery(Cursor cursor, int i) {
        Cursor query;
        if (Build.VERSION.SDK_INT >= 26) {
            Bundle bundle = new Bundle();
            bundle.putInt("android:query-arg-sort-direction", 1);
            bundle.putStringArray("android:query-arg-sort-columns", new String[]{"datetaken"});
            query = this.context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, STORE_IMAGES, bundle, null);
        } else {
            query = this.context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, STORE_IMAGES, "mime_type=? or mime_type=? or mime_type=?", new String[]{"image/jpg", "image/jpeg", "image/png"}, "datetaken DESC ");
        }
        if (query != null) {
            Log.d("bing", "cursor.count =  " + query.getCount());
            int i2 = 0;
            while (query.moveToNext()) {
                query.getInt(0);
                String string = query.getString(1);
                if (string != null) {
                    synchronized (this.lock) {
                        if (!this.filePathList.contains(string)) {
                            File file = new File(string);
                            if (file.exists()) {
                                if (file.length() == 0) {
                                    continue;
                                } else {
                                    LocalFile parseDataFromCursor = parseDataFromCursor(query);
                                    synchronized (this.lock) {
                                        this.localFileList.add(parseDataFromCursor);
                                        this.filePathList.add(string);
                                    }
                                    String name = file.getParentFile().getName();
                                    if (parseDataFromCursor.getDate() != null) {
                                        ArrayList arrayList = new ArrayList();
                                        if (this.dateFileMap.containsKey(parseDataFromCursor.getDate()) && this.dateFileMap.get(parseDataFromCursor.getDate()) != null) {
                                            arrayList.addAll(this.dateFileMap.get(parseDataFromCursor.getDate()));
                                        }
                                        arrayList.add(parseDataFromCursor);
                                        this.dateFileMap.put(parseDataFromCursor.getDate(), arrayList);
                                    }
                                    if (this.folderFileMap.containsKey(name)) {
                                        ArrayList arrayList2 = new ArrayList();
                                        if (this.folderFileMap.get(name) != null) {
                                            arrayList2.addAll(this.folderFileMap.get(name));
                                        }
                                        arrayList2.add(parseDataFromCursor);
                                        this.folderFileMap.put(name, arrayList2);
                                    } else {
                                        ArrayList arrayList3 = new ArrayList();
                                        arrayList3.add(parseDataFromCursor);
                                        this.folderFileMap.put(name, arrayList3);
                                    }
                                }
                            }
                            i2++;
                            if (i2 % i == 0) {
                                Log.d("bing", "initImageTask contentResolverQuery index=" + i2);
                                this.dateKeys = new ArrayList(this.dateFileMap.keySet());
                                EventBus.getDefault().postSticky(PhotoMessage.SUCCESS);
                            }
                        }
                    }
                }
            }
            query.close();
        }
    }

    private LocalFile parseDataFromCursor(Cursor cursor) {
        long j;
        cursor.getInt(0);
        String string = cursor.getString(1);
        File file = new File(string);
        String photoDateTime = getPhotoDateTime(string);
        if (StringUtil.isEmpty(photoDateTime)) {
            photoDateTime = DateUtil.getTimeString(file.lastModified());
        }
        try {
            j = cursor.getLong(5);
        } catch (Exception unused) {
            j = 0;
        }
        if (j <= 0) {
            j = getPhotoDateTimeMillis(string);
        }
        if (j <= 0) {
            j = file.lastModified();
        }
        int i = cursor.getInt(2);
        if (i != 0) {
            i += 180;
        }
        int i2 = 360 - i;
        int i3 = i2 != 360 ? i2 : 0;
        int i4 = cursor.getInt(3);
        int i5 = cursor.getInt(4);
        if (i4 == 0 || i5 == 0) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(string, options);
            i4 = options.outWidth;
            i5 = options.outHeight;
        }
        LocalFile localFile = new LocalFile();
        localFile.setOriginalData(string);
        localFile.setDate(photoDateTime);
        localFile.setDateTime(j);
        localFile.setOrientation(i3);
        localFile.setWidth(i4);
        localFile.setHeight(i5);
        return localFile;
    }

    public void initDateImage() {
        this.executor.execute(this.initImageTask);
    }

    private String getPhotoDateTime(String str) {
        String str2 = "";
        try {
            String attribute = new ExifInterface(str).getAttribute(androidx.exifinterface.media.ExifInterface.TAG_DATETIME);
            if (attribute != null) {
                try {
                    if (!"".equals(attribute)) {
                        str2 = attribute.substring(0, attribute.indexOf(" ")).replaceFirst(":", "年").replaceFirst(":", "月") + "日";
                    }
                } catch (EOFException unused) {
                    str2 = attribute;
                    Log.d("asdc1", "getPhotoDateTime has EOFException");
                    return str2;
                } catch (Exception unused2) {
                    str2 = attribute;
                    Log.d("asdc1", "getPhotoDateTime has Exception");
                    return str2;
                }
            }
            Log.d("asdc1", "path: " + str + ",datetime:" + str2);
        } catch (EOFException unused3) {
        } catch (Exception unused4) {
        }
        return str2;
    }

    private long getPhotoDateTimeMillis(String str) {
        Date parse;
        try {
            String attribute = new ExifInterface(str).getAttribute(androidx.exifinterface.media.ExifInterface.TAG_DATETIME);
            if (attribute == null || "".equals(attribute) || (parse = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).parse(attribute)) == null) {
                return 0L;
            }
            return parse.getTime();
        } catch (Exception unused) {
            Log.d("asdc1", "getPhotoDateTimeMillis has Exception");
            return 0L;
        }
    }

    private String getThumbnail(int i) {
        Cursor query = this.context.getContentResolver().query(MediaStore.Images.Thumbnails.EXTERNAL_CONTENT_URI, new String[]{"_id", "_data"}, "image_id = ?", new String[]{i + ""}, null);
        if (query.getCount() > 0) {
            query.moveToFirst();
            String uri = MediaStore.Images.Thumbnails.EXTERNAL_CONTENT_URI.buildUpon().appendPath(Integer.toString(query.getInt(0))).build().toString();
            query.close();
            return uri;
        }
        query.close();
        return null;
    }

    public List<LocalFile> getFolder(String str) {
        return this.folderFileMap.get(str);
    }

    public void addPicture(String str, String str2) {
        String currentDate = DateUtil.getCurrentDate();
        LocalFile localFile = new LocalFile();
        localFile.setOriginalData(str2);
        localFile.setDate(currentDate);
        localFile.setDateTime(System.currentTimeMillis());
        localFile.setOrientation(0);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(str2, options);
        localFile.setWidth(options.outWidth);
        localFile.setHeight(options.outHeight);
        synchronized (this.lock) {
            this.localFileList.add(localFile);
        }
        if (this.folderFileMap.containsKey(str)) {
            this.folderFileMap.get(str).add(localFile);
        } else {
            ArrayList arrayList = new ArrayList();
            arrayList.add(localFile);
            this.folderFileMap.put(str, arrayList);
        }
        if (this.dateFileMap.containsKey(currentDate)) {
            this.dateFileMap.get(currentDate).add(localFile);
            return;
        }
        ArrayList arrayList2 = new ArrayList();
        arrayList2.add(localFile);
        this.dateFileMap.put(currentDate, arrayList2);
    }

    /* loaded from: classes.dex */
    public static class DateCompartor implements Comparator<String> {
        @Override // java.util.Comparator
        public int compare(String str, String str2) {
            if (str == null && str2 == null) {
                return 0;
            }
            if (str == null) {
                return 1;
            }
            if (str2 == null) {
                return -1;
            }
            try {
                if (!str.contains("年") && !str2.contains("年")) {
                    return 0;
                }
                if (!str.contains("年")) {
                    return 1;
                }
                if (!str2.contains("年")) {
                    return -1;
                }
                long longTimeFromString = DateUtil.getLongTimeFromString(str);
                long longTimeFromString2 = DateUtil.getLongTimeFromString(str2);
                if (str == null && str2 == null) {
                    return 0;
                }
                if (str == null) {
                    return 1;
                }
                if (str2 == null) {
                    return -1;
                }
                if (longTimeFromString2 == longTimeFromString) {
                    return 0;
                }
                return longTimeFromString2 > longTimeFromString ? 1 : -1;
            } catch (Exception e) {
                Log.d("LocalImageHelper", "DateCompartor exception:" + e.getMessage());
                return 0;
            }
        }
    }

    /* loaded from: classes.dex */
    public static class LocalFileDateCompartor implements Comparator<LocalFile> {
        @Override // java.util.Comparator
        public int compare(LocalFile localFile, LocalFile localFile2) {
            if (localFile == null && localFile2 == null) {
                return 0;
            }
            if (localFile == null) {
                return -1;
            }
            if (localFile2 == null) {
                return 1;
            }
            long dateTime = localFile.getDateTime();
            long dateTime2 = localFile2.getDateTime();
            if (dateTime > 0 && dateTime2 > 0) {
                if (dateTime > dateTime2) {
                    return -1;
                }
                return dateTime < dateTime2 ? 1 : 0;
            }
            if (localFile.getDate() == null && localFile2.getDate() == null) {
                return 0;
            }
            if (localFile.getDate() == null) {
                return -1;
            }
            if (localFile2.getDate() == null) {
                return 1;
            }
            Date fileDate = DateUtil.getFileDate(localFile.getDate());
            Date fileDate2 = DateUtil.getFileDate(localFile2.getDate());
            if (fileDate == null && fileDate2 == null) {
                return 0;
            }
            if (fileDate == null) {
                return -1;
            }
            if (fileDate2 == null) {
                return 1;
            }
            if (fileDate.after(fileDate2)) {
                return -1;
            }
            return fileDate.before(fileDate2) ? 1 : 0;
        }
    }
}
