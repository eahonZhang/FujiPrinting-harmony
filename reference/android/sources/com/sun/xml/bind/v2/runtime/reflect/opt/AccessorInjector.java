package com.sun.xml.bind.v2.runtime.reflect.opt;

import com.sun.xml.bind.Util;
import com.sun.xml.bind.v2.bytecode.ClassTailor;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class AccessorInjector {
    private static final ClassLoader CLASS_LOADER;
    private static final Logger logger;
    protected static final boolean noOptimize;

    AccessorInjector() {
    }

    static {
        Logger classLogger = Util.getClassLogger();
        logger = classLogger;
        StringBuilder sb = new StringBuilder();
        sb.append(ClassTailor.class.getName());
        sb.append(".noOptimize");
        boolean z = Util.getSystemProperty(sb.toString()) != null;
        noOptimize = z;
        if (z) {
            classLogger.info("The optimized code generation is disabled");
        }
        CLASS_LOADER = SecureLoader.getClassClassLoader(AccessorInjector.class);
    }

    public static Class<?> prepare(Class cls, String str, String str2, String... strArr) {
        if (noOptimize) {
            return null;
        }
        try {
            ClassLoader classClassLoader = SecureLoader.getClassClassLoader(cls);
            if (classClassLoader == null) {
                return null;
            }
            Class<?> find = Injector.find(classClassLoader, str2);
            if (find == null) {
                byte[] tailor = tailor(str, str2, strArr);
                if (tailor == null) {
                    return null;
                }
                find = Injector.inject(classClassLoader, str2, tailor);
                if (find == null) {
                    Injector.find(classClassLoader, str2);
                }
            }
            return find;
        } catch (SecurityException e) {
            logger.log(Level.INFO, "Unable to create an optimized TransducedAccessor ", (Throwable) e);
            return null;
        }
    }

    private static byte[] tailor(String str, String str2, String... strArr) {
        InputStream systemResourceAsStream;
        ClassLoader classLoader = CLASS_LOADER;
        if (classLoader != null) {
            systemResourceAsStream = classLoader.getResourceAsStream(str + ".class");
        } else {
            systemResourceAsStream = ClassLoader.getSystemResourceAsStream(str + ".class");
        }
        if (systemResourceAsStream == null) {
            return null;
        }
        return ClassTailor.tailor(systemResourceAsStream, str, str2, strArr);
    }
}
