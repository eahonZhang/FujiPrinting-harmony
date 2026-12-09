package com.sun.istack;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.xml.sax.Attributes;
import org.xml.sax.ContentHandler;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.AttributesImpl;

/* loaded from: classes.dex */
public class XMLStreamReaderToContentHandler {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private final boolean eagerQuit;
    private final boolean fragment;
    private final String[] inscopeNamespaces;
    private final ContentHandler saxHandler;
    private final XMLStreamReader staxStreamReader;

    private static String fixNull(String str) {
        return str == null ? "" : str;
    }

    private void handleAttribute() {
    }

    private void handleCDATA() {
    }

    private void handleComment() {
    }

    private void handleDTD() {
    }

    private void handleEntityDecl() {
    }

    private void handleEntityReference() {
    }

    private void handleNamespace() {
    }

    private void handleNotationDecl() {
    }

    private void handleSpace() {
    }

    public XMLStreamReaderToContentHandler(XMLStreamReader xMLStreamReader, ContentHandler contentHandler, boolean z, boolean z2) {
        this(xMLStreamReader, contentHandler, z, z2, new String[0]);
    }

    public XMLStreamReaderToContentHandler(XMLStreamReader xMLStreamReader, ContentHandler contentHandler, boolean z, boolean z2, String[] strArr) {
        this.staxStreamReader = xMLStreamReader;
        this.saxHandler = contentHandler;
        this.eagerQuit = z;
        this.fragment = z2;
        this.inscopeNamespaces = (String[]) strArr.clone();
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:16:0x0034. Please report as an issue. */
    /* JADX WARN: Removed duplicated region for block: B:24:0x0084 A[Catch: SAXException -> 0x00be, LOOP:3: B:22:0x007f->B:24:0x0084, LOOP_END, TryCatch #0 {SAXException -> 0x00be, blocks: (B:2:0x0000, B:4:0x0009, B:6:0x0011, B:10:0x001b, B:11:0x0020, B:13:0x0025, B:16:0x0034, B:48:0x0037, B:49:0x0092, B:50:0x00a6, B:17:0x003a, B:18:0x0077, B:22:0x007f, B:24:0x0084, B:26:0x008e, B:30:0x003e, B:31:0x0042, B:32:0x0046, B:33:0x004a, B:34:0x004e, B:35:0x0052, B:36:0x0056, B:37:0x005a, B:38:0x005e, B:39:0x0062, B:40:0x0066, B:42:0x006d, B:46:0x0072, B:51:0x00a7, B:52:0x00bd), top: B:1:0x0000 }] */
    /* JADX WARN: Removed duplicated region for block: B:25:0x008e A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void bridge() throws XMLStreamException {
        String[] strArr;
        try {
            int eventType = this.staxStreamReader.getEventType();
            if (eventType == 7) {
                while (!this.staxStreamReader.isStartElement()) {
                    eventType = this.staxStreamReader.next();
                }
            }
            if (eventType != 1) {
                throw new IllegalStateException("The current event is not START_ELEMENT\n but " + eventType);
            }
            handleStartDocument();
            int i = 0;
            int i2 = 0;
            while (true) {
                String[] strArr2 = this.inscopeNamespaces;
                if (i2 >= strArr2.length) {
                    break;
                }
                this.saxHandler.startPrefixMapping(strArr2[i2], strArr2[i2 + 1]);
                i2 += 2;
            }
            int i3 = 0;
            do {
                switch (eventType) {
                    case 1:
                        i3++;
                        handleStartElement();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 2:
                        handleEndElement();
                        i3--;
                        if (i3 == 0 && this.eagerQuit) {
                            while (true) {
                                strArr = this.inscopeNamespaces;
                                if (i >= strArr.length) {
                                    this.saxHandler.endPrefixMapping(strArr[i]);
                                    i += 2;
                                } else {
                                    handleEndDocument();
                                    return;
                                }
                            }
                        }
                        eventType = this.staxStreamReader.next();
                        break;
                    case 3:
                        handlePI();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 4:
                        handleCharacters();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 5:
                        handleComment();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 6:
                        handleSpace();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 7:
                    case 8:
                    default:
                        throw new InternalError("processing event: " + eventType);
                    case 9:
                        handleEntityReference();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 10:
                        handleAttribute();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 11:
                        handleDTD();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 12:
                        handleCDATA();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 13:
                        handleNamespace();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 14:
                        handleNotationDecl();
                        eventType = this.staxStreamReader.next();
                        break;
                    case 15:
                        handleEntityDecl();
                        eventType = this.staxStreamReader.next();
                        break;
                }
            } while (i3 != 0);
            while (true) {
                strArr = this.inscopeNamespaces;
                if (i >= strArr.length) {
                }
                this.saxHandler.endPrefixMapping(strArr[i]);
                i += 2;
            }
        } catch (SAXException e) {
            throw new XMLStreamException2(e);
        }
    }

    private void handleEndDocument() throws SAXException {
        if (this.fragment) {
            return;
        }
        this.saxHandler.endDocument();
    }

    private void handleStartDocument() throws SAXException {
        if (this.fragment) {
            return;
        }
        this.saxHandler.setDocumentLocator(new Locator() { // from class: com.sun.istack.XMLStreamReaderToContentHandler.1
            @Override // org.xml.sax.Locator
            public int getColumnNumber() {
                return XMLStreamReaderToContentHandler.this.staxStreamReader.getLocation().getColumnNumber();
            }

            @Override // org.xml.sax.Locator
            public int getLineNumber() {
                return XMLStreamReaderToContentHandler.this.staxStreamReader.getLocation().getLineNumber();
            }

            @Override // org.xml.sax.Locator
            public String getPublicId() {
                return XMLStreamReaderToContentHandler.this.staxStreamReader.getLocation().getPublicId();
            }

            @Override // org.xml.sax.Locator
            public String getSystemId() {
                return XMLStreamReaderToContentHandler.this.staxStreamReader.getLocation().getSystemId();
            }
        });
        this.saxHandler.startDocument();
    }

    private void handlePI() throws XMLStreamException {
        try {
            this.saxHandler.processingInstruction(this.staxStreamReader.getPITarget(), this.staxStreamReader.getPIData());
        } catch (SAXException e) {
            throw new XMLStreamException2(e);
        }
    }

    private void handleCharacters() throws XMLStreamException {
        try {
            this.saxHandler.characters(this.staxStreamReader.getTextCharacters(), this.staxStreamReader.getTextStart(), this.staxStreamReader.getTextLength());
        } catch (SAXException e) {
            throw new XMLStreamException2(e);
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x0047 A[Catch: SAXException -> 0x005a, TryCatch #0 {SAXException -> 0x005a, blocks: (B:3:0x0006, B:5:0x000c, B:8:0x0013, B:9:0x0030, B:11:0x0047, B:14:0x0051, B:20:0x002c), top: B:2:0x0006 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void handleEndElement() throws XMLStreamException {
        String localPart;
        int namespaceCount;
        QName name = this.staxStreamReader.getName();
        try {
            String prefix = name.getPrefix();
            if (prefix != null && prefix.length() != 0) {
                localPart = prefix + ':' + name.getLocalPart();
                this.saxHandler.endElement(name.getNamespaceURI(), name.getLocalPart(), localPart);
                for (namespaceCount = this.staxStreamReader.getNamespaceCount() - 1; namespaceCount >= 0; namespaceCount--) {
                    String namespacePrefix = this.staxStreamReader.getNamespacePrefix(namespaceCount);
                    if (namespacePrefix == null) {
                        namespacePrefix = "";
                    }
                    this.saxHandler.endPrefixMapping(namespacePrefix);
                }
            }
            localPart = name.getLocalPart();
            this.saxHandler.endElement(name.getNamespaceURI(), name.getLocalPart(), localPart);
            while (namespaceCount >= 0) {
            }
        } catch (SAXException e) {
            throw new XMLStreamException2(e);
        }
    }

    private void handleStartElement() throws XMLStreamException {
        String localPart;
        try {
            int namespaceCount = this.staxStreamReader.getNamespaceCount();
            for (int i = 0; i < namespaceCount; i++) {
                this.saxHandler.startPrefixMapping(fixNull(this.staxStreamReader.getNamespacePrefix(i)), fixNull(this.staxStreamReader.getNamespaceURI(i)));
            }
            QName name = this.staxStreamReader.getName();
            String prefix = name.getPrefix();
            if (prefix != null && prefix.length() != 0) {
                localPart = prefix + ':' + name.getLocalPart();
                this.saxHandler.startElement(name.getNamespaceURI(), name.getLocalPart(), localPart, getAttributes());
            }
            localPart = name.getLocalPart();
            this.saxHandler.startElement(name.getNamespaceURI(), name.getLocalPart(), localPart, getAttributes());
        } catch (SAXException e) {
            throw new XMLStreamException2(e);
        }
    }

    private Attributes getAttributes() {
        AttributesImpl attributesImpl = new AttributesImpl();
        int eventType = this.staxStreamReader.getEventType();
        if (eventType != 10 && eventType != 1) {
            throw new InternalError("getAttributes() attempting to process: " + eventType);
        }
        for (int i = 0; i < this.staxStreamReader.getAttributeCount(); i++) {
            String attributeNamespace = this.staxStreamReader.getAttributeNamespace(i);
            if (attributeNamespace == null) {
                attributeNamespace = "";
            }
            String str = attributeNamespace;
            String attributeLocalName = this.staxStreamReader.getAttributeLocalName(i);
            String attributePrefix = this.staxStreamReader.getAttributePrefix(i);
            attributesImpl.addAttribute(str, attributeLocalName, (attributePrefix == null || attributePrefix.length() == 0) ? attributeLocalName : attributePrefix + ':' + attributeLocalName, this.staxStreamReader.getAttributeType(i), this.staxStreamReader.getAttributeValue(i));
        }
        return attributesImpl;
    }
}
