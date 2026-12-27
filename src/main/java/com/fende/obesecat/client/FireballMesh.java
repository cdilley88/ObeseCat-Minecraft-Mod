package com.fende.obesecat.client;

import org.joml.Vector3f;

final class FireballMesh {
    private FireballMesh() {}

    // Include both poles and the closing seam so callers can index the next vertex.
    static Vector3f[][] unitSphere(int rings, int sectors) {
        Vector3f[][] vertices = new Vector3f[rings + 1][sectors + 1];
        for (int r = 0; r <= rings; r++) {
            double v = (double) r / (double) rings;
            double phi = v * Math.PI;
            double sinPhi = Math.sin(phi);
            double cosPhi = Math.cos(phi);

            for (int s = 0; s <= sectors; s++) {
                double u = (double) s / (double) sectors;
                double theta = u * (Math.PI * 2.0D);
                double sinTheta = Math.sin(theta);
                double cosTheta = Math.cos(theta);

                vertices[r][s] = new Vector3f(
                        (float) (sinPhi * cosTheta),
                        (float) cosPhi,
                        (float) (sinPhi * sinTheta)
                );
            }
        }
        return vertices;
    }
}
