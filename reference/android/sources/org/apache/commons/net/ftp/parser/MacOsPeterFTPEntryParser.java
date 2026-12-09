package org.apache.commons.net.ftp.parser;

import java.text.ParseException;
import org.apache.commons.net.ftp.FTPClientConfig;
import org.apache.commons.net.ftp.FTPFile;

/* loaded from: classes2.dex */
public class MacOsPeterFTPEntryParser extends ConfigurableFTPFileEntryParserImpl {
    static final String DEFAULT_DATE_FORMAT = "MMM d yyyy";
    static final String DEFAULT_RECENT_DATE_FORMAT = "MMM d HH:mm";
    private static final String REGEX = "([bcdelfmpSs-])(((r|-)(w|-)([xsStTL-]))((r|-)(w|-)([xsStTL-]))((r|-)(w|-)([xsStTL-])))\\+?\\s+((folder\\s+)|((\\d+)\\s+(\\d+)\\s+))(\\d+)\\s+((?:\\d+[-/]\\d+[-/]\\d+)|(?:\\S{3}\\s+\\d{1,2})|(?:\\d{1,2}\\s+\\S{3}))\\s+(\\d+(?::\\d+)?)\\s+(\\S*)(\\s*.*)";

    public MacOsPeterFTPEntryParser() {
        this(null);
    }

    public MacOsPeterFTPEntryParser(FTPClientConfig fTPClientConfig) {
        super(REGEX);
        configure(fTPClientConfig);
    }

    /* JADX WARN: Can't wrap try/catch for region: R(16:3|4|5|6|(13:8|(10:10|13|(3:15|(2:22|23)(2:19|20)|21)|24|(2:42|43)|26|27|28|(1:30)(2:33|(2:35|(1:37)(1:38))(1:39))|31)|48|12|13|(0)|24|(0)|26|27|28|(0)(0)|31)|49|12|13|(0)|24|(0)|26|27|28|(0)(0)|31) */
    /* JADX WARN: Removed duplicated region for block: B:15:0x0077  */
    /* JADX WARN: Removed duplicated region for block: B:30:0x00d0  */
    /* JADX WARN: Removed duplicated region for block: B:33:0x00d4  */
    /* JADX WARN: Removed duplicated region for block: B:42:0x00b8 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    @Override // org.apache.commons.net.ftp.FTPFileEntryParser
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public FTPFile parseFTPEntry(String str) {
        int i;
        boolean z;
        int i2;
        FTPFile fTPFile = new FTPFile();
        fTPFile.setRawListing(str);
        if (!matches(str)) {
            return null;
        }
        String group = group(1);
        String group2 = group(20);
        String str2 = group(21) + " " + group(22);
        String group3 = group(23);
        String group4 = group(24);
        try {
            fTPFile.setTimestamp(super.parseTimestamp(str2));
        } catch (ParseException unused) {
        }
        char charAt = group.charAt(0);
        if (charAt != '-') {
            if (charAt != 'l') {
                switch (charAt) {
                    case 'b':
                    case 'c':
                        i = 0;
                        z = true;
                        break;
                    case 'd':
                        i = 1;
                        z = false;
                        break;
                    case 'e':
                        break;
                    case 'f':
                        break;
                    default:
                        i = 3;
                        z = false;
                        break;
                }
                fTPFile.setType(i);
                i2 = 0;
                int i3 = 4;
                for (int i4 = 3; i2 < i4; i4 = 3) {
                    fTPFile.setPermission(i2, 0, !group(i3).equals("-"));
                    fTPFile.setPermission(i2, 1, !group(i3 + 1).equals("-"));
                    String group5 = group(i3 + 2);
                    if (!group5.equals("-") && !Character.isUpperCase(group5.charAt(0))) {
                        fTPFile.setPermission(i2, 2, true);
                    } else {
                        fTPFile.setPermission(i2, 2, false);
                    }
                    i2++;
                    i3 += 4;
                }
                if (!z) {
                    try {
                        fTPFile.setHardLinkCount(Integer.parseInt("0"));
                    } catch (NumberFormatException unused2) {
                    }
                }
                fTPFile.setUser(null);
                fTPFile.setGroup(null);
                fTPFile.setSize(Long.parseLong(group2));
                if (group4 == null) {
                    fTPFile.setName(group3);
                } else {
                    String str3 = group3 + group4;
                    if (i == 2) {
                        int indexOf = str3.indexOf(" -> ");
                        if (indexOf == -1) {
                            fTPFile.setName(str3);
                        } else {
                            fTPFile.setName(str3.substring(0, indexOf));
                            fTPFile.setLink(str3.substring(indexOf + 4));
                        }
                    } else {
                        fTPFile.setName(str3);
                    }
                }
                return fTPFile;
            }
            i = 2;
            z = false;
            fTPFile.setType(i);
            i2 = 0;
            int i32 = 4;
            while (i2 < i4) {
            }
            if (!z) {
            }
            fTPFile.setUser(null);
            fTPFile.setGroup(null);
            fTPFile.setSize(Long.parseLong(group2));
            if (group4 == null) {
            }
            return fTPFile;
        }
        i = 0;
        z = false;
        fTPFile.setType(i);
        i2 = 0;
        int i322 = 4;
        while (i2 < i4) {
        }
        if (!z) {
        }
        fTPFile.setUser(null);
        fTPFile.setGroup(null);
        fTPFile.setSize(Long.parseLong(group2));
        if (group4 == null) {
        }
        return fTPFile;
    }

    @Override // org.apache.commons.net.ftp.parser.ConfigurableFTPFileEntryParserImpl
    protected FTPClientConfig getDefaultConfiguration() {
        return new FTPClientConfig(FTPClientConfig.SYST_UNIX, "MMM d yyyy", "MMM d HH:mm", null, null, null);
    }
}
