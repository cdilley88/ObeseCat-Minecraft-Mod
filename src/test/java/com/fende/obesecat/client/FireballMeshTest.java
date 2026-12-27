package com.fende.obesecat.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FireballMeshTest {
    @Test
    void allRendererMeshesHaveUnitRadiusClosedSeamsAndBothPoles() {
        checkMesh(16, 32);
        checkMesh(18, 36);
        checkMesh(20, 38);
    }

    private static void checkMesh(int rings, int sectors) {
        var mesh = FireballMesh.unitSphere(rings, sectors);
        assertEquals(rings + 1, mesh.length);
        assertEquals(1F, mesh[0][0].y);
        assertEquals(-1F, mesh[rings][0].y);
        assertEquals(1F, mesh[rings / 2][0].x);
        for (var row : mesh) {
            assertEquals(sectors + 1, row.length);
            assertEquals(0F, row[0].distance(row[sectors]), 1e-6F);
            for (var vertex : row) assertEquals(1F, vertex.length(), 1e-6F);
        }
    }
}
