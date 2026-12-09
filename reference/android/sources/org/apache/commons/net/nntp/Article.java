package org.apache.commons.net.nntp;

import java.util.ArrayList;

/* loaded from: classes2.dex */
public class Article implements Threadable {
    private String articleId;
    private String date;
    private String from;
    public Article kid;
    public Article next;
    private ArrayList<String> references;
    private String simplifiedSubject;
    private String subject;
    private boolean isReply = false;
    private long articleNumber = -1;

    @Deprecated
    public void addHeaderField(String str, String str2) {
    }

    public void addReference(String str) {
        if (str == null || str.length() == 0) {
            return;
        }
        if (this.references == null) {
            this.references = new ArrayList<>();
        }
        this.isReply = true;
        for (String str2 : str.split(" ")) {
            this.references.add(str2);
        }
    }

    public String[] getReferences() {
        ArrayList<String> arrayList = this.references;
        return arrayList == null ? new String[0] : (String[]) arrayList.toArray(new String[arrayList.size()]);
    }

    /* JADX WARN: Removed duplicated region for block: B:25:0x00a2  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void simplifySubject() {
        boolean z;
        int i;
        String subject = getSubject();
        int length = subject.length();
        int i2 = 0;
        for (boolean z2 = false; !z2; z2 = z) {
            while (i2 < length && subject.charAt(i2) == ' ') {
                i2++;
            }
            int i3 = length - 2;
            if (i2 < i3 && (subject.charAt(i2) == 'r' || subject.charAt(i2) == 'R')) {
                int i4 = i2 + 1;
                if (subject.charAt(i4) == 'e' || subject.charAt(i4) == 'E') {
                    int i5 = i2 + 2;
                    if (subject.charAt(i5) == ':') {
                        i2 += 3;
                    } else if (i2 < i3 && (subject.charAt(i5) == '[' || subject.charAt(i5) == '(')) {
                        int i6 = i2 + 3;
                        while (i6 < length && subject.charAt(i6) >= '0' && subject.charAt(i6) <= '9') {
                            i6++;
                        }
                        if (i6 < length - 1 && ((subject.charAt(i6) == ']' || subject.charAt(i6) == ')') && subject.charAt(i6 + 1) == ':')) {
                            i2 = i6 + 2;
                        }
                    }
                    z = false;
                    if ("(no subject)".equals(this.simplifiedSubject)) {
                        this.simplifiedSubject = "";
                    }
                    i = length;
                    while (i > i2 && subject.charAt(i - 1) < ' ') {
                        i--;
                    }
                    if (i2 != 0 && i == length) {
                        this.simplifiedSubject = subject;
                    } else {
                        this.simplifiedSubject = subject.substring(i2, i);
                    }
                }
            }
            z = true;
            if ("(no subject)".equals(this.simplifiedSubject)) {
            }
            i = length;
            while (i > i2) {
                i--;
            }
            if (i2 != 0) {
            }
            this.simplifiedSubject = subject.substring(i2, i);
        }
    }

    public static void printThread(Article article, int i) {
        for (int i2 = 0; i2 < i; i2++) {
            System.out.print("==>");
        }
        System.out.println(article.getSubject() + "\t" + article.getFrom() + "\t" + article.getArticleId());
        Article article2 = article.kid;
        if (article2 != null) {
            printThread(article2, i + 1);
        }
        Article article3 = article.next;
        if (article3 != null) {
            printThread(article3, i);
        }
    }

    public String getArticleId() {
        return this.articleId;
    }

    public long getArticleNumberLong() {
        return this.articleNumber;
    }

    public String getDate() {
        return this.date;
    }

    public String getFrom() {
        return this.from;
    }

    public String getSubject() {
        return this.subject;
    }

    public void setArticleId(String str) {
        this.articleId = str;
    }

    public void setArticleNumber(long j) {
        this.articleNumber = j;
    }

    public void setDate(String str) {
        this.date = str;
    }

    public void setFrom(String str) {
        this.from = str;
    }

    public void setSubject(String str) {
        this.subject = str;
    }

    @Override // org.apache.commons.net.nntp.Threadable
    public boolean isDummy() {
        return this.articleNumber == -1;
    }

    @Override // org.apache.commons.net.nntp.Threadable
    public String messageThreadId() {
        return this.articleId;
    }

    @Override // org.apache.commons.net.nntp.Threadable
    public String[] messageThreadReferences() {
        return getReferences();
    }

    @Override // org.apache.commons.net.nntp.Threadable
    public String simplifiedSubject() {
        if (this.simplifiedSubject == null) {
            simplifySubject();
        }
        return this.simplifiedSubject;
    }

    @Override // org.apache.commons.net.nntp.Threadable
    public boolean subjectIsReply() {
        return this.isReply;
    }

    @Override // org.apache.commons.net.nntp.Threadable
    public void setChild(Threadable threadable) {
        this.kid = (Article) threadable;
        flushSubjectCache();
    }

    private void flushSubjectCache() {
        this.simplifiedSubject = null;
    }

    @Override // org.apache.commons.net.nntp.Threadable
    public void setNext(Threadable threadable) {
        this.next = (Article) threadable;
        flushSubjectCache();
    }

    @Override // org.apache.commons.net.nntp.Threadable
    public Threadable makeDummy() {
        return new Article();
    }

    public String toString() {
        return this.articleNumber + " " + this.articleId + " " + this.subject;
    }

    @Deprecated
    public int getArticleNumber() {
        return (int) this.articleNumber;
    }

    @Deprecated
    public void setArticleNumber(int i) {
        this.articleNumber = i;
    }
}
