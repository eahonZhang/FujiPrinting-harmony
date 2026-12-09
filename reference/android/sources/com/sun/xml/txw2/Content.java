package com.sun.xml.txw2;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public abstract class Content {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private Content next;

    /* JADX INFO: Access modifiers changed from: package-private */
    public abstract void accept(ContentVisitor contentVisitor);

    /* JADX INFO: Access modifiers changed from: package-private */
    public abstract boolean concludesPendingStartTag();

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean isReadyToCommit() {
        return true;
    }

    public void written() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public final Content getNext() {
        return this.next;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public final void setNext(Document document, Content content) {
        this.next = content;
        document.run();
    }
}
