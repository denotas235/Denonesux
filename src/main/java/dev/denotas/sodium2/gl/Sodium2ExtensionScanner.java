package dev.denotas.sodium2.gl;

import dev.denotas.sodium2.Sodium2Mod;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

public final class Sodium2ExtensionScanner {
    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);
    private static final AtomicBoolean SCANNED = new AtomicBoolean(false);
    private static final Pattern EXT_PATTERN = Pattern.compile("^(GL_|EGL_|VK_)[A-Za-z0-9_]+$");

    private static final String[] GL_LIBS = {
            "/vendor/lib64/egl/libGLES_mali.so",
            "/vendor/lib64/egl/libGLESv2.so",
            "/vendor/lib64/egl/libGLESv3.so",
            "/system/lib64/libGLESv2.so",
            "/system/lib64/libGLESv3.so",
            "/system/lib64/egl/libGLES_mali.so",
            "/system/lib64/egl/libGLESv2.so",
            "/system/lib64/egl/libGLESv3.so"
    };

    private static final String[] EGL_LIBS = {
            "/vendor/lib64/egl/libEGL.so",
            "/system/lib64/libEGL.so",
            "/system/lib64/egl/libEGL.so",
            "/vendor/lib64/egl/libegl.so",
            "/system/lib64/egl/libegl.so"
    };

    private static final String[] VK_LIBS = {
            "/vendor/lib64/hw/vulkan.mt6768.so",
            "/system/lib64/libvulkan.so",
            "/vendor/lib64/libvulkan.so",
            "/system/lib64/hw/vulkan.so",
            "/vendor/lib64/hw/vulkan.so"
    };

    private Sodium2ExtensionScanner() {}

    public static void register() {
        if (!REGISTERED.compareAndSet(false, true)) return;
        ClientTickEvents.END_CLIENT_TICK.register(Sodium2ExtensionScanner::onClientTick);
        Sodium2Mod.LOGGER.info("[Sodium2] ExtensionScanner registrado. Aguardando contexto GL...");
    }

    private static void onClientTick(Minecraft client) {
        if (SCANNED.get() || client == null) return;
        if (!isGlReady()) return;
        if (SCANNED.compareAndSet(false, true)) scanAndReport();
    }

    private static boolean isGlReady() {
        try {
            return GL.getCapabilities() != null;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void scanAndReport() {
        Map<String, LinkedHashSet<String>> bySource = new LinkedHashMap<>();
        LinkedHashSet<String> global = new LinkedHashSet<>();
        Map<String, LinkedHashSet<String>> origins = new LinkedHashMap<>();

        log("═══════════════════════════════════════════");
        log("  SODIUM2 — EXTENSION SCAN INICIADO");
        log("═══════════════════════════════════════════");

        addSource("GL runtime", collectRuntimeGLExtensions(), bySource, global, origins);
        addSource("EGL libs", collectFromSystemLibs(EGL_LIBS), bySource, global, origins);
        addSource("Vulkan libs", collectFromSystemLibs(VK_LIBS), bySource, global, origins);
        addSource("GL libs", collectFromSystemLibs(GL_LIBS), bySource, global, origins);

        log("═══════════════════════════════════════════");
        log("  TOTAL ÚNICO: " + global.size() + " extensões");
        log("═══════════════════════════════════════════");

        writeReport(bySource, global, origins);
        Sodium2Capabilities.init(global);

        log("═══════════════════════════════════════════");
        log("  SODIUM2 — EXTENSION SCAN FINALIZADO");
        log("  Chunk renderer: " + Sodium2Capabilities.summary());
        log("═══════════════════════════════════════════");
    }

    private static LinkedHashSet<String> collectRuntimeGLExtensions() {
        LinkedHashSet<String> exts = new LinkedHashSet<>();
        try {
            int count = GL11.glGetInteger(GL30.GL_NUM_EXTENSIONS);
            for (int i = 0; i < count; i++) {
                String ext = GL30.glGetStringi(GL11.GL_EXTENSIONS, i);
                if (ext != null) {
                    ext = normalize(ext);
                    if (!ext.isEmpty()) exts.add(ext);
                }
            }
        } catch (Throwable t) {
            Sodium2Mod.LOGGER.debug("[Sodium2] glGetStringi falhou: {}", t.getMessage());
        }

        if (exts.isEmpty()) {
            try {
                String flat = GL11.glGetString(GL11.GL_EXTENSIONS);
                if (flat != null && !flat.isBlank()) {
                    for (String part : flat.split("\\s+")) {
                        part = normalize(part);
                        if (!part.isEmpty()) exts.add(part);
                    }
                }
            } catch (Throwable t) {
                Sodium2Mod.LOGGER.debug("[Sodium2] glGetString falhou: {}", t.getMessage());
            }
        }

        return exts;
    }

    private static LinkedHashSet<String> collectFromSystemLibs(String[] libs) {
        LinkedHashSet<String> exts = new LinkedHashSet<>();
        for (String libPath : libs) {
            if (!new File(libPath).exists()) continue;
            log("  Lendo lib: " + libPath);
            try {
                Process p = new ProcessBuilder("strings", libPath).redirectErrorStream(true).start();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        line = normalize(line);
                        if (looksLikeExtension(line)) exts.add(line);
                    }
                }
                p.waitFor();
            } catch (Throwable t) {
                Sodium2Mod.LOGGER.debug("[Sodium2] Falha ao ler {}: {}", libPath, t.getMessage());
            }
        }
        return exts;
    }

    private static boolean looksLikeExtension(String s) {
        return s != null && s.length() >= 4 && EXT_PATTERN.matcher(s.trim()).matches();
    }

    private static void addSource(String source, LinkedHashSet<String> found, Map<String, LinkedHashSet<String>> bySource, Set<String> global, Map<String, LinkedHashSet<String>> origins) {
        bySource.put(source, found);
        int fresh = 0, dup = 0;
        for (String ext : found) {
            boolean firstTime = global.add(ext);
            if (firstTime) fresh++; else dup++;
            origins.computeIfAbsent(ext, k -> new LinkedHashSet<>()).add(source);
            Sodium2Mod.LOGGER.info("[Sodium2/Scanner] {} [{}] {}", firstTime ? "✅" : "↺", source, ext);
        }
        log(source + " → total=" + found.size() + " | novas=" + fresh + " | dup=" + dup);
    }

    private static void writeReport(Map<String, LinkedHashSet<String>> bySource, LinkedHashSet<String> global, Map<String, LinkedHashSet<String>> origins) {
        Path out = Paths.get(System.getProperty("user.dir"), "sodium2_extensions_report.txt");
        try (BufferedWriter w = Files.newBufferedWriter(out, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            w.write("Sodium2 Extension Report
");
            w.write("Generated: " + Instant.now() + "

");
            w.write("Unique extensions: " + global.size() + "

");
            for (var e : bySource.entrySet()) {
                w.write("[" + e.getKey() + "] " + e.getValue().size() + "
");
            }
            w.write("
Extensions:
");
            for (String ext : global) {
                var srcs = origins.getOrDefault(ext, new LinkedHashSet<>());
                w.write(ext + " | sources=" + String.join(", ", srcs) + "
");
            }
            log("Relatório salvo: " + out.toAbsolutePath());
        } catch (Throwable t) {
            Sodium2Mod.LOGGER.warn("[Sodium2] Falha ao salvar relatório: {}", t.getMessage());
        }
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().replace("", "");
    }

    private static void log(String msg) {
        Sodium2Mod.LOGGER.info("[Sodium2/Scanner] {}", msg);
    }
}
