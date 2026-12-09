package com.sun.xml.bind.v2.model.impl;

import com.sun.xml.bind.v2.model.annotation.AnnotationReader;
import com.sun.xml.bind.v2.model.core.ClassInfo;
import com.sun.xml.bind.v2.model.core.Element;
import com.sun.xml.bind.v2.model.core.ElementInfo;
import com.sun.xml.bind.v2.model.core.NonElement;
import com.sun.xml.bind.v2.model.core.PropertyKind;
import com.sun.xml.bind.v2.model.core.ReferencePropertyInfo;
import com.sun.xml.bind.v2.model.core.TypeInfoSet;
import com.sun.xml.bind.v2.model.core.WildcardMode;
import com.sun.xml.bind.v2.model.nav.Navigator;
import com.sun.xml.bind.v2.runtime.IllegalAnnotationException;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlAnyElement;
import javax.xml.bind.annotation.XmlElementRef;
import javax.xml.bind.annotation.XmlElementRefs;
import javax.xml.bind.annotation.XmlMixed;
import javax.xml.bind.annotation.XmlNsForm;
import javax.xml.bind.annotation.XmlSchema;
import javax.xml.namespace.QName;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class ReferencePropertyInfoImpl<T, C, F, M> extends ERPropertyInfoImpl<T, C, F, M> implements ReferencePropertyInfo<T, C>, DummyPropertyInfo<T, C, F, M> {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static boolean is2_2 = true;
    private final C domHandler;
    private final boolean isMixed;
    private Boolean isRequired;
    private Set<ReferencePropertyInfoImpl<T, C, F, M>> subTypes;
    private Set<Element<T, C>> types;
    private final WildcardMode wildcard;

    public ReferencePropertyInfoImpl(ClassInfoImpl<T, C, F, M> classInfoImpl, PropertySeed<T, C, F, M> propertySeed) {
        super(classInfoImpl, propertySeed);
        this.subTypes = new LinkedHashSet();
        this.isMixed = propertySeed.readAnnotation(XmlMixed.class) != null;
        XmlAnyElement xmlAnyElement = (XmlAnyElement) propertySeed.readAnnotation(XmlAnyElement.class);
        if (xmlAnyElement == null) {
            this.wildcard = null;
            this.domHandler = null;
        } else {
            this.wildcard = xmlAnyElement.lax() ? WildcardMode.LAX : WildcardMode.SKIP;
            this.domHandler = nav().asDecl((Navigator<T, C, F, M>) reader().getClassValue2(xmlAnyElement, "value"));
        }
    }

    @Override // com.sun.xml.bind.v2.model.core.PropertyInfo
    public Set<? extends Element<T, C>> ref() {
        return getElements();
    }

    @Override // com.sun.xml.bind.v2.model.core.PropertyInfo
    public PropertyKind kind() {
        return PropertyKind.REFERENCE;
    }

    @Override // com.sun.xml.bind.v2.model.core.ReferencePropertyInfo
    public Set<? extends Element<T, C>> getElements() {
        if (this.types == null) {
            calcTypes(false);
        }
        return this.types;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void calcTypes(boolean z) {
        XmlElementRef[] xmlElementRefArr;
        XmlElementRef[] xmlElementRefArr2;
        boolean addAllSubtypes;
        boolean addAllSubtypes2;
        this.types = new LinkedHashSet();
        XmlElementRefs xmlElementRefs = (XmlElementRefs) this.seed.readAnnotation(XmlElementRefs.class);
        XmlElementRef xmlElementRef = (XmlElementRef) this.seed.readAnnotation(XmlElementRef.class);
        int i = 1;
        if (xmlElementRefs != null && xmlElementRef != null) {
            this.parent.builder.reportError(new IllegalAnnotationException(Messages.MUTUALLY_EXCLUSIVE_ANNOTATIONS.format(nav().getClassName(this.parent.getClazz()) + '#' + this.seed.getName(), xmlElementRef.annotationType().getName(), xmlElementRefs.annotationType().getName()), xmlElementRef, xmlElementRefs));
        }
        if (xmlElementRefs != null) {
            xmlElementRefArr = xmlElementRefs.value();
        } else {
            xmlElementRefArr = xmlElementRef != null ? new XmlElementRef[]{xmlElementRef} : null;
        }
        this.isRequired = Boolean.valueOf(!isCollection());
        if (xmlElementRefArr != null) {
            Navigator nav = nav();
            AnnotationReader reader = reader();
            Object ref2 = nav.ref2(XmlElementRef.DEFAULT.class);
            Object asDecl = nav.asDecl(JAXBElement.class);
            for (XmlElementRef xmlElementRef2 : xmlElementRefArr) {
                Object classValue2 = reader.getClassValue2(xmlElementRef2, "type");
                if (nav().isSameType(classValue2, ref2)) {
                    classValue2 = nav.erasure(getIndividualType());
                }
                if (nav.getBaseClass(classValue2, asDecl) != null) {
                    addAllSubtypes2 = addGenericElement(xmlElementRef2);
                } else {
                    addAllSubtypes2 = addAllSubtypes(classValue2);
                }
                if (this.isRequired.booleanValue() && !isRequired(xmlElementRef2)) {
                    this.isRequired = false;
                }
                if (z && !addAllSubtypes2) {
                    if (nav().isSameType(classValue2, nav.ref2(JAXBElement.class))) {
                        this.parent.builder.reportError(new IllegalAnnotationException(Messages.NO_XML_ELEMENT_DECL.format(getEffectiveNamespaceFor(xmlElementRef2), xmlElementRef2.name()), this));
                        return;
                    } else {
                        this.parent.builder.reportError(new IllegalAnnotationException(Messages.INVALID_XML_ELEMENT_REF.format(classValue2), this));
                        return;
                    }
                }
            }
        }
        for (ReferencePropertyInfoImpl<T, C, F, M> referencePropertyInfoImpl : this.subTypes) {
            PropertySeed<T, C, F, M> propertySeed = referencePropertyInfoImpl.seed;
            XmlElementRefs xmlElementRefs2 = (XmlElementRefs) propertySeed.readAnnotation(XmlElementRefs.class);
            XmlElementRef xmlElementRef3 = (XmlElementRef) propertySeed.readAnnotation(XmlElementRef.class);
            if (xmlElementRefs2 != null && xmlElementRef3 != null) {
                ModelBuilder<TypeT, ClassDeclT, FieldT, MethodT> modelBuilder = this.parent.builder;
                Messages messages = Messages.MUTUALLY_EXCLUSIVE_ANNOTATIONS;
                Object[] objArr = new Object[3];
                objArr[0] = nav().getClassName(this.parent.getClazz()) + '#' + this.seed.getName();
                objArr[i] = xmlElementRef3.annotationType().getName();
                objArr[2] = xmlElementRefs2.annotationType().getName();
                modelBuilder.reportError(new IllegalAnnotationException(messages.format(objArr), xmlElementRef3, xmlElementRefs2));
            }
            if (xmlElementRefs2 != null) {
                xmlElementRefArr2 = xmlElementRefs2.value();
            } else if (xmlElementRef3 != null) {
                XmlElementRef[] xmlElementRefArr3 = new XmlElementRef[i];
                xmlElementRefArr3[0] = xmlElementRef3;
                xmlElementRefArr2 = xmlElementRefArr3;
            } else {
                xmlElementRefArr2 = null;
            }
            if (xmlElementRefArr2 != null) {
                Navigator nav2 = nav();
                AnnotationReader reader2 = reader();
                Object ref22 = nav2.ref2(XmlElementRef.DEFAULT.class);
                Object asDecl2 = nav2.asDecl(JAXBElement.class);
                for (XmlElementRef xmlElementRef4 : xmlElementRefArr2) {
                    Object classValue22 = reader2.getClassValue2(xmlElementRef4, "type");
                    if (nav().isSameType(classValue22, ref22)) {
                        classValue22 = nav2.erasure(getIndividualType());
                    }
                    if (nav2.getBaseClass(classValue22, asDecl2) != null) {
                        addAllSubtypes = addGenericElement(xmlElementRef4, referencePropertyInfoImpl);
                    } else {
                        addAllSubtypes = addAllSubtypes(classValue22);
                    }
                    if (z && !addAllSubtypes) {
                        if (nav().isSameType(classValue22, nav2.ref2(JAXBElement.class))) {
                            this.parent.builder.reportError(new IllegalAnnotationException(Messages.NO_XML_ELEMENT_DECL.format(getEffectiveNamespaceFor(xmlElementRef4), xmlElementRef4.name()), this));
                            return;
                        } else {
                            this.parent.builder.reportError(new IllegalAnnotationException(Messages.INVALID_XML_ELEMENT_REF.format(new Object[0]), this));
                            return;
                        }
                    }
                    i = 1;
                }
            }
        }
        this.types = Collections.unmodifiableSet(this.types);
    }

    @Override // com.sun.xml.bind.v2.model.core.ReferencePropertyInfo
    public boolean isRequired() {
        if (this.isRequired == null) {
            calcTypes(false);
        }
        return this.isRequired.booleanValue();
    }

    private boolean isRequired(XmlElementRef xmlElementRef) {
        if (!is2_2) {
            return true;
        }
        try {
            return xmlElementRef.required();
        } catch (LinkageError unused) {
            is2_2 = false;
            return true;
        }
    }

    private boolean addGenericElement(XmlElementRef xmlElementRef) {
        return addGenericElement(this.parent.owner.getElementInfo((TypeInfoSet) this.parent.getClazz(), new QName(getEffectiveNamespaceFor(xmlElementRef), xmlElementRef.name())));
    }

    private boolean addGenericElement(XmlElementRef xmlElementRef, ReferencePropertyInfoImpl<T, C, F, M> referencePropertyInfoImpl) {
        this.types.add(this.parent.owner.getElementInfo((TypeInfoSet) referencePropertyInfoImpl.parent.getClazz(), new QName(referencePropertyInfoImpl.getEffectiveNamespaceFor(xmlElementRef), xmlElementRef.name())));
        return true;
    }

    private String getEffectiveNamespaceFor(XmlElementRef xmlElementRef) {
        String namespace = xmlElementRef.namespace();
        XmlSchema xmlSchema = (XmlSchema) reader().getPackageAnnotation(XmlSchema.class, this.parent.getClazz(), this);
        return (xmlSchema != null && xmlSchema.attributeFormDefault() == XmlNsForm.QUALIFIED && namespace.length() == 0) ? this.parent.builder.defaultNsUri : namespace;
    }

    private boolean addGenericElement(ElementInfo<T, C> elementInfo) {
        if (elementInfo == null) {
            return false;
        }
        this.types.add(elementInfo);
        Iterator<? extends ElementInfo<T, C>> it = elementInfo.getSubstitutionMembers().iterator();
        while (it.hasNext()) {
            addGenericElement(it.next());
        }
        return true;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private boolean addAllSubtypes(T t) {
        Navigator<T, C, F, M> nav = nav();
        NonElement classInfo = this.parent.builder.getClassInfo(nav.asDecl((Navigator<T, C, F, M>) t), this);
        boolean z = false;
        if (!(classInfo instanceof ClassInfo)) {
            return false;
        }
        ClassInfo classInfo2 = (ClassInfo) classInfo;
        if (classInfo2.isElement()) {
            this.types.add(classInfo2.asElement());
            z = true;
        }
        for (ClassInfo classInfo3 : this.parent.owner.beans().values()) {
            if (classInfo3.isElement() && nav.isSubClassOf(classInfo3.getType2(), t)) {
                this.types.add(classInfo3.asElement());
                z = true;
            }
        }
        for (ElementInfo elementInfo : this.parent.owner.getElementMappings(null).values()) {
            if (nav.isSubClassOf(elementInfo.getType2(), t)) {
                this.types.add(elementInfo);
                z = true;
            }
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.sun.xml.bind.v2.model.impl.PropertyInfoImpl
    public void link() {
        super.link();
        calcTypes(true);
    }

    @Override // com.sun.xml.bind.v2.model.impl.DummyPropertyInfo
    public final void addType(PropertyInfoImpl<T, C, F, M> propertyInfoImpl) {
        this.subTypes.add((ReferencePropertyInfoImpl) propertyInfoImpl);
    }

    @Override // com.sun.xml.bind.v2.model.core.ReferencePropertyInfo
    public final boolean isMixed() {
        return this.isMixed;
    }

    @Override // com.sun.xml.bind.v2.model.core.ReferencePropertyInfo
    public final WildcardMode getWildcard() {
        return this.wildcard;
    }

    @Override // com.sun.xml.bind.v2.model.core.ReferencePropertyInfo
    public final C getDOMHandler() {
        return this.domHandler;
    }
}
