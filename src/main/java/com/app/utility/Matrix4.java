package com.app.utility;

import java.nio.FloatBuffer;

public class Matrix4 {
    private final float[] m = new float[16];

    public Matrix4() {
        m[0] = m[5] = m[10] = m[15] = 1.0f;
    }

    private Matrix4(float[] values) {
        System.arraycopy(values, 0, m, 0, 16);
    }

    public static Matrix4 identity() {
        return new Matrix4();
    }

    public static Matrix4 perspective(float fovY, float aspect, float near, float far) {
        float f = (float) (1.0 / Math.tan(fovY / 2.0));
        float[] out = new float[16];
        out[0] = f / aspect;
        out[5] = f;
        out[10] = (far + near) / (near - far);
        out[11] = -1.0f;
        out[14] = (2.0f * far * near) / (near - far);
        return new Matrix4(out);
    }

    public static Matrix4 lookAt(Vector3D eye, Vector3D target, Vector3D up) {
        float[] f = normalize(sub(target, eye));
        float[] s = normalize(cross(f, toFloatArray(up)));
        float[] u = cross(s, f);

        float[] out = new float[16];
        out[0] = s[0];
        out[1] = u[0];
        out[2] = -f[0];
        out[4] = s[1];
        out[5] = u[1];
        out[6] = -f[1];
        out[8] = s[2];
        out[9] = u[2];
        out[10] = -f[2];
        out[12] = (float) -(s[0] * eye.getX() + s[1] * eye.getY() + s[2] * eye.getZ());
        out[13] = (float) -(u[0] * eye.getX() + u[1] * eye.getY() + u[2] * eye.getZ());
        out[14] = (float) (f[0] * eye.getX() + f[1] * eye.getY() + f[2] * eye.getZ());
        out[15] = 1.0f;
        return new Matrix4(out);
    }

    public Matrix4 multiply(Matrix4 other) {
        float[] out = new float[16];
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                float sum = 0.0f;
                for (int k = 0; k < 4; k++) {
                    sum += m[k * 4 + row] * other.m[col * 4 + k];
                }
                out[col * 4 + row] = sum;
            }
        }
        return new Matrix4(out);
    }

    public Matrix4 translate(float x, float y, float z) {
        float[] out = m.clone();
        out[12] += m[0] * x + m[4] * y + m[8] * z;
        out[13] += m[1] * x + m[5] * y + m[9] * z;
        out[14] += m[2] * x + m[6] * y + m[10] * z;
        return new Matrix4(out);
    }

    public Matrix4 scale(float factor) {
        float[] out = m.clone();
        for (int i = 0; i < 12; i++) {
            out[i] *= factor;
        }
        return new Matrix4(out);
    }

    public void writeTo(FloatBuffer buffer) {
        buffer.clear();
        buffer.put(m);
        buffer.flip();
    }

    private static float[] toFloatArray(Vector3D v) {
        return new float[]{(float) v.getX(), (float) v.getY(), (float) v.getZ()};
    }

    private static float[] sub(Vector3D a, Vector3D b) {
        return new float[]{
                (float) (a.getX() - b.getX()),
                (float) (a.getY() - b.getY()),
                (float) (a.getZ() - b.getZ())
        };
    }

    private static float[] cross(float[] a, float[] b) {
        return new float[]{
                a[1] * b[2] - a[2] * b[1],
                a[2] * b[0] - a[0] * b[2],
                a[0] * b[1] - a[1] * b[0]
        };
    }

    private static float[] normalize(float[] v) {
        float length = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (length == 0.0f) {
            return new float[]{0.0f, 0.0f, 0.0f};
        }
        return new float[]{v[0] / length, v[1] / length, v[2] / length};
    }
}
