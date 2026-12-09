package com.sun.xml.txw2;

import com.sun.xml.txw2.output.XmlSerializer;
import io.netty.handler.codec.http.HttpConstants;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* loaded from: classes.dex */
public final class Document {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    static final char MAGIC = 0;
    private NamespaceDecl activeNamespaces;
    private final XmlSerializer out;
    private boolean started = false;
    private Content current = null;
    private final Map<Class, DatatypeWriter> datatypeWriters = new HashMap();
    private int iota = 1;
    private final NamespaceSupport inscopeNamespace = new NamespaceSupport();
    private final ContentVisitor visitor = new ContentVisitor() { // from class: com.sun.xml.txw2.Document.1
        static final /* synthetic */ boolean $assertionsDisabled = false;

        @Override // com.sun.xml.txw2.ContentVisitor
        public void onStartDocument() {
            throw new IllegalStateException();
        }

        @Override // com.sun.xml.txw2.ContentVisitor
        public void onEndDocument() {
            Document.this.out.endDocument();
        }

        @Override // com.sun.xml.txw2.ContentVisitor
        public void onEndTag() {
            Document.this.out.endTag();
            Document.this.inscopeNamespace.popContext();
            Document.this.activeNamespaces = null;
        }

        @Override // com.sun.xml.txw2.ContentVisitor
        public void onPcdata(StringBuilder sb) {
            if (Document.this.activeNamespaces != null) {
                sb = Document.this.fixPrefix(sb);
            }
            Document.this.out.text(sb);
        }

        @Override // com.sun.xml.txw2.ContentVisitor
        public void onCdata(StringBuilder sb) {
            if (Document.this.activeNamespaces != null) {
                sb = Document.this.fixPrefix(sb);
            }
            Document.this.out.cdata(sb);
        }

        @Override // com.sun.xml.txw2.ContentVisitor
        public void onComment(StringBuilder sb) {
            if (Document.this.activeNamespaces != null) {
                sb = Document.this.fixPrefix(sb);
            }
            Document.this.out.comment(sb);
        }

        /* JADX WARN: Code restructure failed: missing block: B:29:0x0082, code lost:
        
            if (r2 == null) goto L26;
         */
        /* JADX WARN: Code restructure failed: missing block: B:30:0x0084, code lost:
        
            r2 = r7.this$0.inscopeNamespace;
            r3 = r7.this$0.newPrefix();
         */
        /* JADX WARN: Code restructure failed: missing block: B:31:0x0094, code lost:
        
            if (r2.getURI(r3) == null) goto L54;
         */
        /* JADX WARN: Code restructure failed: missing block: B:33:0x0097, code lost:
        
            r0.declared = true;
            r7.this$0.inscopeNamespace.declarePrefix(r3, r0.uri);
            r2 = r3;
         */
        /* JADX WARN: Code restructure failed: missing block: B:35:0x00a5, code lost:
        
            r0.prefix = r2;
         */
        @Override // com.sun.xml.txw2.ContentVisitor
        /*
            Code decompiled incorrectly, please refer to instructions dump.
        */
        public void onStartTag(String str, String str2, Attribute attribute, NamespaceDecl namespaceDecl) {
            String uri;
            Document.this.activeNamespaces = namespaceDecl;
            if (!Document.this.started) {
                Document.this.started = true;
                Document.this.out.startDocument();
            }
            Document.this.inscopeNamespace.pushContext();
            for (NamespaceDecl namespaceDecl2 = namespaceDecl; namespaceDecl2 != null; namespaceDecl2 = namespaceDecl2.next) {
                namespaceDecl2.declared = false;
                if (namespaceDecl2.prefix != null && ((uri = Document.this.inscopeNamespace.getURI(namespaceDecl2.prefix)) == null || !uri.equals(namespaceDecl2.uri))) {
                    Document.this.inscopeNamespace.declarePrefix(namespaceDecl2.prefix, namespaceDecl2.uri);
                    namespaceDecl2.declared = true;
                }
            }
            NamespaceDecl namespaceDecl3 = namespaceDecl;
            while (namespaceDecl3 != null) {
                if (namespaceDecl3.prefix == null) {
                    if (!Document.this.inscopeNamespace.getURI("").equals(namespaceDecl3.uri)) {
                        String prefix = Document.this.inscopeNamespace.getPrefix(namespaceDecl3.uri);
                    } else {
                        namespaceDecl3.prefix = "";
                    }
                }
                namespaceDecl3 = namespaceDecl3.next;
            }
            Document.this.out.beginStartTag(str, str2, namespaceDecl.prefix);
            for (NamespaceDecl namespaceDecl4 = namespaceDecl; namespaceDecl4 != null; namespaceDecl4 = namespaceDecl4.next) {
                if (namespaceDecl4.declared) {
                    Document.this.out.writeXmlns(namespaceDecl4.prefix, namespaceDecl4.uri);
                }
            }
            while (attribute != null) {
                Document.this.out.writeAttribute(attribute.nsUri, attribute.localName, attribute.nsUri.length() == 0 ? "" : Document.this.inscopeNamespace.getPrefix(attribute.nsUri), Document.this.fixPrefix(attribute.value));
                attribute = attribute.next;
            }
            Document.this.out.endStartTag(str, str2, namespaceDecl.prefix);
        }
    };
    private final StringBuilder prefixSeed = new StringBuilder("ns");
    private int prefixIota = 0;

    /* JADX INFO: Access modifiers changed from: package-private */
    public Document(XmlSerializer xmlSerializer) {
        this.out = xmlSerializer;
        for (DatatypeWriter<?> datatypeWriter : DatatypeWriter.BUILTIN) {
            this.datatypeWriters.put(datatypeWriter.getType(), datatypeWriter);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void flush() {
        this.out.flush();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setFirstContent(Content content) {
        StartDocument startDocument = new StartDocument();
        this.current = startDocument;
        startDocument.setNext(this, content);
    }

    public void addDatatypeWriter(DatatypeWriter<?> datatypeWriter) {
        this.datatypeWriters.put(datatypeWriter.getType(), datatypeWriter);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void run() {
        while (true) {
            Content next = this.current.getNext();
            if (next == null || !next.isReadyToCommit()) {
                return;
            }
            next.accept(this.visitor);
            next.written();
            this.current = next;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void writeValue(Object obj, NamespaceResolver namespaceResolver, StringBuilder sb) {
        if (obj == null) {
            throw new IllegalArgumentException("argument contains null");
        }
        if (obj instanceof Object[]) {
            for (Object obj2 : (Object[]) obj) {
                writeValue(obj2, namespaceResolver, sb);
            }
            return;
        }
        if (obj instanceof Iterable) {
            Iterator it = ((Iterable) obj).iterator();
            while (it.hasNext()) {
                writeValue(it.next(), namespaceResolver, sb);
            }
            return;
        }
        if (sb.length() > 0) {
            sb.append(HttpConstants.SP_CHAR);
        }
        for (Class<?> cls = obj.getClass(); cls != null; cls = cls.getSuperclass()) {
            DatatypeWriter datatypeWriter = this.datatypeWriters.get(cls);
            if (datatypeWriter != null) {
                datatypeWriter.print(obj, namespaceResolver, sb);
                return;
            }
        }
        sb.append(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String newPrefix() {
        this.prefixSeed.setLength(2);
        StringBuilder sb = this.prefixSeed;
        int i = this.prefixIota + 1;
        this.prefixIota = i;
        sb.append(i);
        return this.prefixSeed.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public StringBuilder fixPrefix(StringBuilder sb) {
        int i;
        int length = sb.length();
        int i2 = 0;
        while (i2 < length && sb.charAt(i2) != 0) {
            i2++;
        }
        if (i2 == length) {
            return sb;
        }
        while (i2 < length) {
            char charAt = sb.charAt(i2 + 1);
            NamespaceDecl namespaceDecl = this.activeNamespaces;
            while (namespaceDecl != null && namespaceDecl.uniqueId != charAt) {
                namespaceDecl = namespaceDecl.next;
            }
            if (namespaceDecl == null) {
                throw new IllegalStateException("Unexpected use of prefixes " + ((Object) sb));
            }
            String str = namespaceDecl.prefix;
            if (str.length() == 0) {
                int i3 = i2 + 2;
                if (sb.length() <= i3 || sb.charAt(i3) != ':') {
                    throw new IllegalStateException("Unexpected use of prefixes " + ((Object) sb));
                }
                i = 3;
            } else {
                i = 2;
            }
            sb.replace(i2, i2 + i, str);
            length += str.length() - i;
            while (i2 < length && sb.charAt(i2) != 0) {
                i2++;
            }
        }
        return sb;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public char assignNewId() {
        int i = this.iota;
        this.iota = i + 1;
        return (char) i;
    }
}
