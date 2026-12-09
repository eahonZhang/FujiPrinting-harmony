package com.sun.xml.txw2;

/* loaded from: classes.dex */
abstract class Text extends Content {
    protected final StringBuilder buffer;

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // com.sun.xml.txw2.Content
    public boolean concludesPendingStartTag() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Text(Document document, NamespaceResolver namespaceResolver, Object obj) {
        StringBuilder sb = new StringBuilder();
        this.buffer = sb;
        document.writeValue(obj, namespaceResolver, sb);
    }
}
