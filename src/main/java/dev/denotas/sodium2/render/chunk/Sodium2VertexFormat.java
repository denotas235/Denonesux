package dev.denotas.sodium2.render.chunk;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public final class Sodium2VertexFormat {
    public static final int ATTRIB_POSITION = 0;
    public static final int ATTRIB_UV = 1;
    public static final int ATTRIB_COLOR = 2;
    public static final int ATTRIB_NORMAL = 3;

    public final int stride = 28;
    public final boolean halfFloat = false;

    public final int offsetPos = 0;
    public final int offsetUV = 12;
    public final int offsetColor = 20;
    public final int offsetNormal = 24;

    private static Sodium2VertexFormat INSTANCE;

    private Sodium2VertexFormat() {}

    public static Sodium2VertexFormat get() {
        if (INSTANCE == null) INSTANCE = new Sodium2VertexFormat();
        return INSTANCE;
    }

    public void applyToVAO() {
        GL20.glVertexAttribPointer(ATTRIB_POSITION, 3, GL11.GL_FLOAT, false, stride, offsetPos);
        GL20.glVertexAttribPointer(ATTRIB_UV, 2, GL11.GL_FLOAT, false, stride, offsetUV);
        GL20.glVertexAttribPointer(ATTRIB_COLOR, 4, GL11.GL_UNSIGNED_BYTE, true, stride, offsetColor);
        GL20.glVertexAttribPointer(ATTRIB_NORMAL, 4, GL11.GL_BYTE, true, stride, offsetNormal);

        GL20.glEnableVertexAttribArray(ATTRIB_POSITION);
        GL20.glEnableVertexAttribArray(ATTRIB_UV);
        GL20.glEnableVertexAttribArray(ATTRIB_COLOR);
        GL20.glEnableVertexAttribArray(ATTRIB_NORMAL);
    }
}
