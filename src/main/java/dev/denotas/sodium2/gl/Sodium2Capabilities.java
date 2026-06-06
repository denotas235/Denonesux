package dev.denotas.sodium2.gl;

import dev.denotas.sodium2.Sodium2Mod;

import java.util.Set;

public final class Sodium2Capabilities {
    public static boolean PERSISTENT_BUFFER_STORAGE = false;
    public static boolean MAP_BUFFER = false;
    public static boolean HALF_FLOAT_VERTEX = false;
    public static boolean EXPLICIT_ATTRIBUTE_ACCESS = false;
    public static boolean BASE_VERTEX_DRAW = false;
    public static boolean VERTEX_ARRAY_OBJECT = false;
    public static boolean NO_ERROR_CONTEXT = false;
    public static boolean DRAW_BUFFERS_INDEXED = false;
    public static boolean OCCLUSION_QUERY_BOOL = false;
    public static boolean PRIMITIVE_BOUNDING_BOX = false;
    public static boolean EXPLICIT_MEMORY_ACCESS = false;
    public static boolean MALI_PROGRAM_BINARY = false;
    public static boolean ALL_SAMPLES_EQUAL = false;
    public static boolean IS_MALI_DEVICE = false;
    public static int OPTIMIZATION_LEVEL = 0;

    private Sodium2Capabilities() {}

    public static void init(Set<String> extensions) {
        PERSISTENT_BUFFER_STORAGE = extensions.contains("GL_EXT_buffer_storage");
        MAP_BUFFER = extensions.contains("GL_OES_mapbuffer");
        HALF_FLOAT_VERTEX = false;
        EXPLICIT_ATTRIBUTE_ACCESS = extensions.contains("GL_ARM_explicit_attribute_access");
        BASE_VERTEX_DRAW = extensions.contains("GL_EXT_draw_elements_base_vertex")
                || extensions.contains("GL_OES_draw_elements_base_vertex");
        VERTEX_ARRAY_OBJECT = extensions.contains("GL_OES_vertex_array_object");
        NO_ERROR_CONTEXT = extensions.contains("GL_KHR_no_error");
        DRAW_BUFFERS_INDEXED = extensions.contains("GL_EXT_draw_buffers_indexed")
                || extensions.contains("GL_OES_draw_buffers_indexed");
        OCCLUSION_QUERY_BOOL = extensions.contains("GL_EXT_occlusion_query_boolean");
        PRIMITIVE_BOUNDING_BOX = extensions.contains("GL_OES_primitive_bounding_box")
                || extensions.contains("GL_EXT_primitive_bounding_box");
        EXPLICIT_MEMORY_ACCESS = extensions.contains("GL_ARM_explicit_memory_access");
        MALI_PROGRAM_BINARY = extensions.contains("GL_ARM_mali_program_binary");
        ALL_SAMPLES_EQUAL = extensions.contains("GL_ARM_all_samples_equal");
        IS_MALI_DEVICE = extensions.contains("GL_ARM_shader_framebuffer_fetch")
                || extensions.contains("GL_ARM_mali_program_binary")
                || extensions.contains("GL_ARM_explicit_memory_access");
        OPTIMIZATION_LEVEL = computeLevel();
        logCapabilities();
    }

    private static int computeLevel() {
        int score = 0;
        if (PERSISTENT_BUFFER_STORAGE) score++;
        if (BASE_VERTEX_DRAW) score++;
        if (VERTEX_ARRAY_OBJECT) score++;
        if (OCCLUSION_QUERY_BOOL) score++;
        if (IS_MALI_DEVICE) score++;
        if (MALI_PROGRAM_BINARY) score++;
        if (EXPLICIT_MEMORY_ACCESS) score++;
        if (score >= 6) return 3;
        if (score >= 4) return 2;
        if (score >= 2) return 1;
        return 0;
    }

    public static String summary() {
        String level = switch (OPTIMIZATION_LEVEL) {
            case 3 -> "MAX";
            case 2 -> "OPT";
            case 1 -> "STD";
            default -> "FALLBACK";
        };
        return level + " | Mali=" + IS_MALI_DEVICE
                + " | PersistentBuf=" + PERSISTENT_BUFFER_STORAGE
                + " | OcclusionQuery=" + OCCLUSION_QUERY_BOOL;
    }

    private static void logCapabilities() {
        Sodium2Mod.LOGGER.info("[Sodium2/Capabilities] IS_MALI_DEVICE={}", IS_MALI_DEVICE);
        Sodium2Mod.LOGGER.info("[Sodium2/Capabilities] OPTIMIZATION_LEVEL={}", OPTIMIZATION_LEVEL);
        Sodium2Mod.LOGGER.info("[Sodium2/Capabilities] PERSISTENT_BUFFER_STORAGE={}", PERSISTENT_BUFFER_STORAGE);
        Sodium2Mod.LOGGER.info("[Sodium2/Capabilities] MAP_BUFFER={}", MAP_BUFFER);
        Sodium2Mod.LOGGER.info("[Sodium2/Capabilities] BASE_VERTEX_DRAW={}", BASE_VERTEX_DRAW);
        Sodium2Mod.LOGGER.info("[Sodium2/Capabilities] VERTEX_ARRAY_OBJECT={}", VERTEX_ARRAY_OBJECT);
        Sodium2Mod.LOGGER.info("[Sodium2/Capabilities] NO_ERROR_CONTEXT={}", NO_ERROR_CONTEXT);
        Sodium2Mod.LOGGER.info("[Sodium2/Capabilities] OCCLUSION_QUERY_BOOL={}", OCCLUSION_QUERY_BOOL);
        Sodium2Mod.LOGGER.info("[Sodium2/Capabilities] MALI_PROGRAM_BINARY={}", MALI_PROGRAM_BINARY);
    }
}
