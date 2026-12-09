package com.sun.xml.txw2;

/* loaded from: classes.dex */
final class Pcdata extends Text {
    /* JADX INFO: Access modifiers changed from: package-private */
    public Pcdata(Document document, NamespaceResolver namespaceResolver, Object obj) {
        super(document, namespaceResolver, obj);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // com.sun.xml.txw2.Content
    public void accept(ContentVisitor contentVisitor) {
        contentVisitor.onPcdata(this.buffer);
    }
}
