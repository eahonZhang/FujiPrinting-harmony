package com.sun.xml.bind.api.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import javax.lang.model.SourceVersion;
import org.apache.http.HttpHost;

/* loaded from: classes.dex */
public interface NameConverter {
    public static final NameConverter standard = new Standard();
    public static final NameConverter jaxrpcCompatible = new Standard() { // from class: com.sun.xml.bind.api.impl.NameConverter.1
        @Override // com.sun.xml.bind.api.impl.NameUtil
        protected boolean isPunct(char c) {
            return c == '.' || c == '-' || c == ';' || c == 183 || c == 903 || c == 1757 || c == 1758;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.sun.xml.bind.api.impl.NameUtil
        public boolean isLetter(char c) {
            return super.isLetter(c) || c == '_';
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.sun.xml.bind.api.impl.NameUtil
        public int classify(char c) {
            if (c == '_') {
                return 2;
            }
            return super.classify(c);
        }
    };
    public static final NameConverter smart = new Standard() { // from class: com.sun.xml.bind.api.impl.NameConverter.2
        @Override // com.sun.xml.bind.api.impl.NameConverter.Standard, com.sun.xml.bind.api.impl.NameUtil, com.sun.xml.bind.api.impl.NameConverter
        public String toConstantName(String str) {
            String constantName = super.toConstantName(str);
            if (!SourceVersion.isKeyword(constantName)) {
                return constantName;
            }
            return "_" + constantName;
        }
    };

    String toClassName(String str);

    String toConstantName(String str);

    String toInterfaceName(String str);

    String toPackageName(String str);

    String toPropertyName(String str);

    String toVariableName(String str);

    /* loaded from: classes.dex */
    public static class Standard extends NameUtil implements NameConverter {
        @Override // com.sun.xml.bind.api.impl.NameUtil
        public /* bridge */ /* synthetic */ String capitalize(String str) {
            return super.capitalize(str);
        }

        @Override // com.sun.xml.bind.api.impl.NameUtil
        public /* bridge */ /* synthetic */ String toConstantName(List list) {
            return super.toConstantName((List<String>) list);
        }

        @Override // com.sun.xml.bind.api.impl.NameUtil
        public /* bridge */ /* synthetic */ List toWordList(String str) {
            return super.toWordList(str);
        }

        @Override // com.sun.xml.bind.api.impl.NameConverter
        public String toClassName(String str) {
            return toMixedCaseName(toWordList(str), true);
        }

        @Override // com.sun.xml.bind.api.impl.NameConverter
        public String toVariableName(String str) {
            return toMixedCaseName(toWordList(str), false);
        }

        @Override // com.sun.xml.bind.api.impl.NameConverter
        public String toInterfaceName(String str) {
            return toClassName(str);
        }

        @Override // com.sun.xml.bind.api.impl.NameConverter
        public String toPropertyName(String str) {
            String className = toClassName(str);
            return className.equals("Class") ? "Clazz" : className;
        }

        @Override // com.sun.xml.bind.api.impl.NameUtil, com.sun.xml.bind.api.impl.NameConverter
        public String toConstantName(String str) {
            return super.toConstantName(str);
        }

        @Override // com.sun.xml.bind.api.impl.NameConverter
        public String toPackageName(String str) {
            String str2;
            String str3;
            int lastIndexOf;
            int indexOf = str.indexOf(58);
            if (indexOf >= 0) {
                str2 = str.substring(0, indexOf);
                if (str2.equalsIgnoreCase(HttpHost.DEFAULT_SCHEME_NAME) || str2.equalsIgnoreCase("urn")) {
                    str = str.substring(indexOf + 1);
                }
            } else {
                str2 = "";
            }
            ArrayList<String> arrayList = tokenize(str, "/: ");
            if (arrayList.size() == 0) {
                return null;
            }
            if (arrayList.size() > 1 && (lastIndexOf = (str3 = arrayList.get(arrayList.size() - 1)).lastIndexOf(46)) > 0) {
                arrayList.set(arrayList.size() - 1, str3.substring(0, lastIndexOf));
            }
            String str4 = arrayList.get(0);
            int indexOf2 = str4.indexOf(58);
            if (indexOf2 >= 0) {
                str4 = str4.substring(0, indexOf2);
            }
            ArrayList reverse = reverse(tokenize(str4, str2.equals("urn") ? ".-" : "."));
            if (((String) reverse.get(reverse.size() - 1)).equalsIgnoreCase("www")) {
                reverse.remove(reverse.size() - 1);
            }
            arrayList.addAll(1, reverse);
            arrayList.remove(0);
            for (int i = 0; i < arrayList.size(); i++) {
                String removeIllegalIdentifierChars = removeIllegalIdentifierChars(arrayList.get(i));
                if (SourceVersion.isKeyword(removeIllegalIdentifierChars.toLowerCase())) {
                    removeIllegalIdentifierChars = "_" + removeIllegalIdentifierChars;
                }
                arrayList.set(i, removeIllegalIdentifierChars.toLowerCase());
            }
            return combine(arrayList, '.');
        }

        private static String removeIllegalIdentifierChars(String str) {
            StringBuilder sb = new StringBuilder(str.length() + 1);
            for (int i = 0; i < str.length(); i++) {
                char charAt = str.charAt(i);
                if (i == 0 && !Character.isJavaIdentifierStart(charAt)) {
                    sb.append('_');
                }
                if (!Character.isJavaIdentifierPart(charAt)) {
                    sb.append('_');
                } else {
                    sb.append(charAt);
                }
            }
            return sb.toString();
        }

        private static ArrayList<String> tokenize(String str, String str2) {
            StringTokenizer stringTokenizer = new StringTokenizer(str, str2);
            ArrayList<String> arrayList = new ArrayList<>();
            while (stringTokenizer.hasMoreTokens()) {
                arrayList.add(stringTokenizer.nextToken());
            }
            return arrayList;
        }

        private static <T> ArrayList<T> reverse(List<T> list) {
            ArrayList<T> arrayList = new ArrayList<>();
            for (int size = list.size() - 1; size >= 0; size--) {
                arrayList.add(list.get(size));
            }
            return arrayList;
        }

        private static String combine(List list, char c) {
            StringBuilder sb = new StringBuilder(list.get(0).toString());
            for (int i = 1; i < list.size(); i++) {
                sb.append(c);
                sb.append(list.get(i));
            }
            return sb.toString();
        }
    }
}
