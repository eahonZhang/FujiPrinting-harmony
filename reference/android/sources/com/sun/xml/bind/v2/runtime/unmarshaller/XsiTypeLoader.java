package com.sun.xml.bind.v2.runtime.unmarshaller;

import com.sun.xml.bind.DatatypeConverterImpl;
import com.sun.xml.bind.v2.WellKnownNamespace;
import com.sun.xml.bind.v2.runtime.JaxBeanInfo;
import com.sun.xml.bind.v2.runtime.unmarshaller.UnmarshallingContext;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import javax.xml.namespace.QName;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

/* loaded from: classes.dex */
public class XsiTypeLoader extends Loader {
    static final QName XsiTypeQNAME = new QName(WellKnownNamespace.XML_SCHEMA_INSTANCE, "type");
    private final JaxBeanInfo defaultBeanInfo;

    public XsiTypeLoader(JaxBeanInfo jaxBeanInfo) {
        super(true);
        this.defaultBeanInfo = jaxBeanInfo;
    }

    @Override // com.sun.xml.bind.v2.runtime.unmarshaller.Loader
    public void startElement(UnmarshallingContext.State state, TagName tagName) throws SAXException {
        JaxBeanInfo parseXsiType = parseXsiType(state, tagName, this.defaultBeanInfo);
        if (parseXsiType == null) {
            parseXsiType = this.defaultBeanInfo;
        }
        Loader loader = parseXsiType.getLoader(null, false);
        state.setLoader(loader);
        loader.startElement(state, tagName);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JaxBeanInfo parseXsiType(UnmarshallingContext.State state, TagName tagName, JaxBeanInfo jaxBeanInfo) throws SAXException {
        UnmarshallingContext context = state.getContext();
        Attributes attributes = tagName.atts;
        int index = attributes.getIndex(WellKnownNamespace.XML_SCHEMA_INSTANCE, "type");
        if (index >= 0) {
            String value = attributes.getValue(index);
            QName _parseQName = DatatypeConverterImpl._parseQName(value, context);
            if (_parseQName != null) {
                if (jaxBeanInfo != null && jaxBeanInfo.getTypeNames().contains(_parseQName)) {
                    return jaxBeanInfo;
                }
                JaxBeanInfo globalType = context.getJAXBContext().getGlobalType(_parseQName);
                if (globalType != null || !context.parent.hasEventHandler() || !context.shouldErrorBeReported()) {
                    return globalType;
                }
                String nearestTypeName = context.getJAXBContext().getNearestTypeName(_parseQName);
                if (nearestTypeName != null) {
                    reportError(Messages.UNRECOGNIZED_TYPE_NAME_MAYBE.format(_parseQName, nearestTypeName), true);
                    return globalType;
                }
                reportError(Messages.UNRECOGNIZED_TYPE_NAME.format(_parseQName), true);
                return globalType;
            }
            reportError(Messages.NOT_A_QNAME.format(value), true);
        }
        return null;
    }

    @Override // com.sun.xml.bind.v2.runtime.unmarshaller.Loader
    public Collection<QName> getExpectedAttributes() {
        HashSet hashSet = new HashSet();
        hashSet.addAll(super.getExpectedAttributes());
        hashSet.add(XsiTypeQNAME);
        return Collections.unmodifiableCollection(hashSet);
    }
}
