package com.siberanka.itemsengine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

class ItemsAdderAbiTest {
    @Test
    void implementsEveryPublishedMemberForSupportedClasses() throws IOException {
        Path reference = Path.of(System.getProperty("itemsadder.reference.jar"));
        try (JarFile jar = new JarFile(reference.toFile())) {
            var classes = jar.stream()
                    .map(entry -> entry.getName())
                    .filter(name -> name.startsWith("dev/lone/itemsadder/api/"))
                    .filter(name -> name.endsWith(".class"))
                    .map(name -> name.substring(0, name.length() - 6).replace('/', '.'))
                    .sorted()
                    .toList();
            for (String className : classes) {
                String resource = className.replace('.', '/') + ".class";
                var referenceEntry = jar.getJarEntry(resource);
                assertNotNull(referenceEntry, "Reference class missing: " + className);
                Abi referenceAbi;
                try (InputStream input = jar.getInputStream(referenceEntry)) {
                    referenceAbi = readAbi(input);
                }
                Abi implementationAbi;
                var implementationUrl = getClass().getClassLoader().getResource(resource);
                assertNotNull(implementationUrl, "Implementation class missing: " + className);
                try (InputStream input = implementationUrl.openStream()) {
                    implementationAbi = readAbi(input);
                }
                assertEquals(referenceAbi.superName(), implementationAbi.superName(), className + " superclass");
                assertTrue(
                        implementationAbi.methods().containsAll(referenceAbi.methods()),
                        () -> className + " missing " + difference(referenceAbi.methods(), implementationAbi.methods())
                                + " from " + implementationUrl);
            }
        }
    }

    private static Abi readAbi(InputStream input) throws IOException {
        Set<String> methods = new LinkedHashSet<>();
        String[] superName = new String[1];
        ClassReader reader = new ClassReader(input);
        reader.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public void visit(
                    int version,
                    int access,
                    String name,
                    String signature,
                    String parent,
                    String[] interfaces) {
                superName[0] = parent;
            }

            @Override
            public MethodVisitor visitMethod(
                    int access, String name, String descriptor, String signature, String[] exceptions) {
                int visible = Opcodes.ACC_PUBLIC | Opcodes.ACC_PROTECTED;
                if ((access & visible) != 0 && (access & Opcodes.ACC_SYNTHETIC) == 0) {
                    methods.add(name + descriptor);
                }
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return new Abi(superName[0], Set.copyOf(methods));
    }

    private static Set<String> difference(Set<String> expected, Set<String> actual) {
        LinkedHashSet<String> missing = new LinkedHashSet<>(expected);
        missing.removeAll(actual);
        return missing;
    }

    private record Abi(String superName, Set<String> methods) {}
}
