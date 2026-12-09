package javax.jmdns.impl;

import com.asdc.fushi.widget.wheelView.MessageHandler;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.jmdns.impl.constants.DNSRecordClass;
import javax.jmdns.impl.constants.DNSRecordType;

/* loaded from: classes2.dex */
public class DNSCache extends AbstractMap<String, List<? extends DNSEntry>> {
    public static final DNSCache EmptyCache = new _EmptyCache();
    private transient Set<Map.Entry<String, List<? extends DNSEntry>>> _entrySet;

    /* loaded from: classes2.dex */
    static final class _EmptyCache extends DNSCache {
        @Override // java.util.AbstractMap, java.util.Map
        public boolean containsKey(Object obj) {
            return false;
        }

        @Override // java.util.AbstractMap, java.util.Map
        public boolean containsValue(Object obj) {
            return false;
        }

        @Override // java.util.AbstractMap, java.util.Map
        public List<DNSEntry> get(Object obj) {
            return null;
        }

        @Override // java.util.AbstractMap, java.util.Map
        public int hashCode() {
            return 0;
        }

        @Override // java.util.AbstractMap, java.util.Map
        public boolean isEmpty() {
            return true;
        }

        @Override // javax.jmdns.impl.DNSCache, java.util.AbstractMap, java.util.Map
        public List<? extends DNSEntry> put(String str, List<? extends DNSEntry> list) {
            return null;
        }

        @Override // java.util.AbstractMap, java.util.Map
        public int size() {
            return 0;
        }

        _EmptyCache() {
        }

        @Override // java.util.AbstractMap, java.util.Map
        public Set<String> keySet() {
            return Collections.emptySet();
        }

        @Override // java.util.AbstractMap, java.util.Map
        public Collection<List<? extends DNSEntry>> values() {
            return Collections.emptySet();
        }

        @Override // javax.jmdns.impl.DNSCache, java.util.AbstractMap, java.util.Map
        public Set<Map.Entry<String, List<? extends DNSEntry>>> entrySet() {
            return Collections.emptySet();
        }

        @Override // java.util.AbstractMap, java.util.Map
        public boolean equals(Object obj) {
            return (obj instanceof Map) && ((Map) obj).size() == 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes2.dex */
    public static class _CacheEntry implements Map.Entry<String, List<? extends DNSEntry>> {
        private String _key;
        private List<? extends DNSEntry> _value;

        protected _CacheEntry(String str, List<? extends DNSEntry> list) {
            this._key = str != null ? str.trim().toLowerCase() : null;
            this._value = list;
        }

        protected _CacheEntry(Map.Entry<String, List<? extends DNSEntry>> entry) {
            if (entry instanceof _CacheEntry) {
                _CacheEntry _cacheentry = (_CacheEntry) entry;
                this._key = _cacheentry.getKey();
                this._value = _cacheentry.getValue();
            }
        }

        @Override // java.util.Map.Entry
        public String getKey() {
            String str = this._key;
            return str != null ? str : "";
        }

        @Override // java.util.Map.Entry
        public List<? extends DNSEntry> getValue() {
            return this._value;
        }

        @Override // java.util.Map.Entry
        public List<? extends DNSEntry> setValue(List<? extends DNSEntry> list) {
            List<? extends DNSEntry> list2 = this._value;
            this._value = list;
            return list2;
        }

        public boolean isEmpty() {
            return getValue().isEmpty();
        }

        @Override // java.util.Map.Entry
        public boolean equals(Object obj) {
            if (!(obj instanceof Map.Entry)) {
                return false;
            }
            Map.Entry entry = (Map.Entry) obj;
            return getKey().equals(entry.getKey()) && getValue().equals(entry.getValue());
        }

        @Override // java.util.Map.Entry
        public int hashCode() {
            String str = this._key;
            if (str == null) {
                return 0;
            }
            return str.hashCode();
        }

        public synchronized String toString() {
            StringBuffer stringBuffer;
            stringBuffer = new StringBuffer(200);
            stringBuffer.append("\n\t\tname '");
            stringBuffer.append(this._key);
            stringBuffer.append("' ");
            List<? extends DNSEntry> list = this._value;
            if (list != null && !list.isEmpty()) {
                for (DNSEntry dNSEntry : this._value) {
                    stringBuffer.append("\n\t\t\t");
                    stringBuffer.append(dNSEntry.toString());
                }
            } else {
                stringBuffer.append(" no entries");
            }
            return stringBuffer.toString();
        }
    }

    public DNSCache() {
        this(1024);
    }

    public DNSCache(DNSCache dNSCache) {
        this(dNSCache != null ? dNSCache.size() : 1024);
        if (dNSCache != null) {
            putAll(dNSCache);
        }
    }

    public DNSCache(int i) {
        this._entrySet = null;
        this._entrySet = new HashSet(i);
    }

    @Override // java.util.AbstractMap, java.util.Map
    public Set<Map.Entry<String, List<? extends DNSEntry>>> entrySet() {
        if (this._entrySet == null) {
            this._entrySet = new HashSet();
        }
        return this._entrySet;
    }

    protected Map.Entry<String, List<? extends DNSEntry>> getEntry(String str) {
        String lowerCase = str != null ? str.trim().toLowerCase() : null;
        for (Map.Entry<String, List<? extends DNSEntry>> entry : entrySet()) {
            if (lowerCase != null) {
                if (lowerCase.equals(entry.getKey())) {
                    return entry;
                }
            } else if (entry.getKey() == null) {
                return entry;
            }
        }
        return null;
    }

    @Override // java.util.AbstractMap, java.util.Map
    public List<? extends DNSEntry> put(String str, List<? extends DNSEntry> list) {
        List<? extends DNSEntry> list2;
        synchronized (this) {
            Map.Entry<String, List<? extends DNSEntry>> entry = getEntry(str);
            if (entry != null) {
                list2 = entry.setValue(list);
            } else {
                entrySet().add(new _CacheEntry(str, list));
                list2 = null;
            }
        }
        return list2;
    }

    @Override // java.util.AbstractMap
    protected Object clone() throws CloneNotSupportedException {
        return new DNSCache(this);
    }

    public synchronized Collection<DNSEntry> allValues() {
        ArrayList arrayList;
        arrayList = new ArrayList();
        for (List<? extends DNSEntry> list : values()) {
            if (list != null) {
                arrayList.addAll(list);
            }
        }
        return arrayList;
    }

    public synchronized Collection<? extends DNSEntry> getDNSEntryList(String str) {
        Collection<? extends DNSEntry> emptyList;
        Collection<? extends DNSEntry> _getDNSEntryList = _getDNSEntryList(str);
        if (_getDNSEntryList != null) {
            emptyList = new ArrayList<>(_getDNSEntryList);
        } else {
            emptyList = Collections.emptyList();
        }
        return emptyList;
    }

    private Collection<? extends DNSEntry> _getDNSEntryList(String str) {
        return get(str != null ? str.toLowerCase() : null);
    }

    public synchronized DNSEntry getDNSEntry(DNSEntry dNSEntry) {
        DNSEntry next;
        if (dNSEntry != null) {
            Collection<? extends DNSEntry> _getDNSEntryList = _getDNSEntryList(dNSEntry.getKey());
            if (_getDNSEntryList != null) {
                Iterator<? extends DNSEntry> it = _getDNSEntryList.iterator();
                while (it.hasNext()) {
                    next = it.next();
                    if (next.isSameEntry(dNSEntry)) {
                        break;
                    }
                }
            }
        }
        next = null;
        return next;
    }

    public synchronized DNSEntry getDNSEntry(String str, DNSRecordType dNSRecordType, DNSRecordClass dNSRecordClass) {
        DNSEntry dNSEntry;
        Collection<? extends DNSEntry> _getDNSEntryList = _getDNSEntryList(str);
        if (_getDNSEntryList != null) {
            Iterator<? extends DNSEntry> it = _getDNSEntryList.iterator();
            while (it.hasNext()) {
                dNSEntry = it.next();
                if (dNSEntry.getRecordType().equals(dNSRecordType) && (DNSRecordClass.CLASS_ANY == dNSRecordClass || dNSEntry.getRecordClass().equals(dNSRecordClass))) {
                    break;
                }
            }
        }
        dNSEntry = null;
        return dNSEntry;
    }

    public synchronized Collection<? extends DNSEntry> getDNSEntryList(String str, DNSRecordType dNSRecordType, DNSRecordClass dNSRecordClass) {
        Collection<? extends DNSEntry> emptyList;
        Collection<? extends DNSEntry> _getDNSEntryList = _getDNSEntryList(str);
        if (_getDNSEntryList != null) {
            emptyList = new ArrayList<>(_getDNSEntryList);
            Iterator<? extends DNSEntry> it = emptyList.iterator();
            while (it.hasNext()) {
                DNSEntry next = it.next();
                if (!next.getRecordType().equals(dNSRecordType) || (DNSRecordClass.CLASS_ANY != dNSRecordClass && !next.getRecordClass().equals(dNSRecordClass))) {
                    it.remove();
                }
            }
        } else {
            emptyList = Collections.emptyList();
        }
        return emptyList;
    }

    public synchronized boolean addDNSEntry(DNSEntry dNSEntry) {
        ArrayList arrayList;
        boolean z;
        if (dNSEntry != null) {
            Map.Entry<String, List<? extends DNSEntry>> entry = getEntry(dNSEntry.getKey());
            if (entry != null) {
                arrayList = new ArrayList(entry.getValue());
            } else {
                arrayList = new ArrayList();
            }
            arrayList.add(dNSEntry);
            if (entry != null) {
                entry.setValue(arrayList);
            } else {
                entrySet().add(new _CacheEntry(dNSEntry.getKey(), arrayList));
            }
            z = true;
        } else {
            z = false;
        }
        return z;
    }

    public synchronized boolean removeDNSEntry(DNSEntry dNSEntry) {
        boolean remove;
        if (dNSEntry != null) {
            Map.Entry<String, List<? extends DNSEntry>> entry = getEntry(dNSEntry.getKey());
            if (entry != null) {
                remove = entry.getValue().remove(dNSEntry);
                if (entry.getValue().isEmpty()) {
                    entrySet().remove(entry);
                }
            }
        }
        remove = false;
        return remove;
    }

    public synchronized boolean replaceDNSEntry(DNSEntry dNSEntry, DNSEntry dNSEntry2) {
        boolean z;
        ArrayList arrayList;
        if (dNSEntry != null && dNSEntry2 != null) {
            if (dNSEntry.getKey().equals(dNSEntry2.getKey())) {
                Map.Entry<String, List<? extends DNSEntry>> entry = getEntry(dNSEntry.getKey());
                if (entry != null) {
                    arrayList = new ArrayList(entry.getValue());
                } else {
                    arrayList = new ArrayList();
                }
                arrayList.remove(dNSEntry2);
                arrayList.add(dNSEntry);
                if (entry != null) {
                    entry.setValue(arrayList);
                } else {
                    entrySet().add(new _CacheEntry(dNSEntry.getKey(), arrayList));
                }
                z = true;
            }
        }
        z = false;
        return z;
    }

    @Override // java.util.AbstractMap
    public synchronized String toString() {
        StringBuffer stringBuffer;
        stringBuffer = new StringBuffer(MessageHandler.WHAT_SMOOTH_SCROLL);
        stringBuffer.append("\t---- cache ----");
        for (Map.Entry<String, List<? extends DNSEntry>> entry : entrySet()) {
            stringBuffer.append("\n\t\t");
            stringBuffer.append(entry.toString());
        }
        return stringBuffer.toString();
    }
}
