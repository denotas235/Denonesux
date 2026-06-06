package dev.denotas.sodium2.render.buffer;

import dev.denotas.sodium2.Sodium2Mod;
import dev.denotas.sodium2.gl.Sodium2Capabilities;
import org.lwjgl.opengl.GL15;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public final class Sodium2ChunkBuffer {
    private final int vboId;
    private final int capacity;
    private final boolean persistent;
    private ByteBuffer persistentPtr;

    public Sodium2ChunkBuffer(int capacityBytes) {
        this.capacity = capacityBytes;
        this.vboId = GL15.glGenBuffers();
        this.persistent = Sodium2Capabilities.PERSISTENT_BUFFER_STORAGE
                && Sodium2Capabilities.OPTIMIZATION_LEVEL >= 3;

        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vboId);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, capacityBytes, GL15.GL_DYNAMIC_DRAW);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);

        if (persistent) {
            Sodium2Mod.LOGGER.info("[Sodium2/ChunkBuffer] persistent mode requested, using safe dynamic buffer fallback");
        }
    }

    public void upload(ByteBuffer data, int offsetBytes) {
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vboId);
        GL15.glBufferSubData(GL15.GL_ARRAY_BUFFER, offsetBytes, data);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
    }

    public void bind() {
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vboId);
    }

    public void unbind() {
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
    }

    public int id() {
        return vboId;
    }

    public int capacity() {
        return capacity;
    }

    public void free() {
        GL15.glDeleteBuffers(vboId);
        persistentPtr = null;
    }
}
