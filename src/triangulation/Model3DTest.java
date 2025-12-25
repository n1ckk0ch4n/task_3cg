package triangulation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

class Model3DTest {

    private Model3D model;

    @BeforeEach
    void setUp() {
        model = new Model3D("Тестовая модель");
    }

    @Test
    void testModelCreation() {
        assertNotNull(model);
        assertEquals("Тестовая модель", model.getName());
        assertEquals(0, model.getVertexCount());
        assertEquals(0, model.getEdgeCount());
    }
    @Test
    void testTriangulateHeptagon() {
        Model3D heptagon = new Model3D("");

        double radius = 1.0;
        int sides = 7;
        for (int i = 0; i < sides; i++) {
            double angle = 2 * Math.PI * i / sides;
            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);
            heptagon.addVertex(new Point3D(x, y, 0));
        }

        SimpleTriangulator triangulator = new SimpleTriangulator();
        TriangulatedModel result = triangulator.triangulate(heptagon);

        assertNotNull(result);
        assertEquals(7, result.getVertexCount());
        assertEquals(5, result.getTriangleCount());
    }


    @Test
    void testAddVertex() {
        Point3D vertex = new Point3D(1, 2, 3);
        model.addVertex(vertex);

        assertEquals(1, model.getVertexCount());
        assertEquals(vertex, model.getVertices().get(0));
    }

    @Test
    void testAddEdge() {
        Point3D v1 = new Point3D(0, 0, 0);
        Point3D v2 = new Point3D(1, 0, 0);
        model.addVertex(v1);
        model.addVertex(v2);

        model.addEdge(0, 1);

        assertEquals(1, model.getEdgeCount());
        Edge edge = model.getEdges().get(0);
        assertEquals(0, edge.getFromVertex());
        assertEquals(1, edge.getToVertex());
    }

    @Test
    void testAddEdgeWithInvalidIndices() {
        model.addVertex(new Point3D(0, 0, 0));

        assertThrows(IllegalArgumentException.class, () -> {
            model.addEdge(0, 1);
        });
    }

    @Test
    void testClear() {
        model.addVertex(new Point3D(0, 0, 0));
        model.addVertex(new Point3D(1, 0, 0));
        model.addEdge(0, 1);

        model.clear();

        assertEquals(0, model.getVertexCount());
        assertEquals(0, model.getEdgeCount());
    }
}

class Point3DTest {

    @Test
    void testPointCreation() {
        Point3D point = new Point3D(1.5, 2.5, 3.5);

        assertEquals(1.5, point.getX(), 0.001);
        assertEquals(2.5, point.getY(), 0.001);
        assertEquals(3.5, point.getZ(), 0.001);
    }

    @Test
    void testDistance() {
        Point3D p1 = new Point3D(0, 0, 0);
        Point3D p2 = new Point3D(3, 4, 0);

        assertEquals(5.0, p1.distanceTo(p2), 0.001);
    }

    @Test
    void testEquality() {
        Point3D p1 = new Point3D(1, 2, 3);
        Point3D p2 = new Point3D(1, 2, 3);
        Point3D p3 = new Point3D(1, 2, 4);

        assertEquals(p1, p2);
        assertNotEquals(p1, p3);
        assertEquals(p1.hashCode(), p2.hashCode());
    }
}

class EdgeTest {

    @Test
    void testEdgeCreation() {
        Edge edge = new Edge(0, 1);

        assertEquals(0, edge.getFromVertex());
        assertEquals(1, edge.getToVertex());
    }

    @Test
    void testEdgeWithNegativeIndices() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Edge(-1, 0);
        });
    }

    @Test
    void testEdgeEquality() {
        Edge e1 = new Edge(0, 1);
        Edge e2 = new Edge(1, 0);
        Edge e3 = new Edge(0, 2);

        assertEquals(e1, e2);
        assertNotEquals(e1, e3);
        assertEquals(e1.hashCode(), e2.hashCode());
    }
}

class TriangleTest {

    @Test
    void testTriangleCreation() {
        Triangle triangle = new Triangle(0, 1, 2);

        assertEquals(0, triangle.getVertex1());
        assertEquals(1, triangle.getVertex2());
        assertEquals(2, triangle.getVertex3());
    }

    @Test
    void testTriangleWithNegativeIndices() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Triangle(-1, 0, 1);
        });
    }

    @Test
    void testTriangleWithDuplicateVertices() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Triangle(0, 0, 1);
        });
    }

    @Test
    void testTriangleEquality() {
        Triangle t1 = new Triangle(0, 1, 2);
        Triangle t2 = new Triangle(2, 0, 1);
        Triangle t3 = new Triangle(0, 1, 3);

        assertEquals(t1, t2);
        assertNotEquals(t1, t3);
        assertEquals(t1.hashCode(), t2.hashCode());
    }
}

class TriangulatedModelTest {

    private TriangulatedModel model;

    @BeforeEach
    void setUp() {
        model = new TriangulatedModel("Test Triangulated Model");
    }

    @Test
    void testInheritance() {
        assertTrue(model instanceof Model3D);
    }

    @Test
    void testAddTriangle() {
        model.addVertex(new Point3D(0, 0, 0));
        model.addVertex(new Point3D(1, 0, 0));
        model.addVertex(new Point3D(0, 1, 0));

        Triangle triangle = new Triangle(0, 1, 2);
        model.addTriangle(triangle);

        assertEquals(1, model.getTriangleCount());
        assertEquals(triangle, model.getTriangles().get(0));
    }

    @Test
    void testAddTriangleWithIndices() {
        model.addVertex(new Point3D(0, 0, 0));
        model.addVertex(new Point3D(1, 0, 0));
        model.addVertex(new Point3D(0, 1, 0));

        model.addTriangle(0, 1, 2);

        assertEquals(1, model.getTriangleCount());
    }

    @Test
    void testAddTriangleWithInvalidIndices() {
        model.addVertex(new Point3D(0, 0, 0));
        model.addVertex(new Point3D(1, 0, 0));

        assertThrows(IllegalArgumentException.class, () -> {
            model.addTriangle(0, 1, 2);
        });
    }

    @Test
    void testClear() {
        model.addVertex(new Point3D(0, 0, 0));
        model.addVertex(new Point3D(1, 0, 0));
        model.addVertex(new Point3D(0, 1, 0));
        model.addTriangle(0, 1, 2);

        model.clear();

        assertEquals(0, model.getVertexCount());
        assertEquals(0, model.getTriangleCount());
    }
}

class SimpleTriangulatorTest {

    private SimpleTriangulator triangulator;
    private Model3D model;

    @BeforeEach
    void setUp() {
        triangulator = new SimpleTriangulator();
        model = new Model3D("Тестовая модель");
    }

    @Test
    void testTriangulateNullModel() {
        assertThrows(IllegalArgumentException.class, () -> {
            triangulator.triangulate(null);
        });
    }

    @Test
    void testTriangulateWithInsufficientVertices() {
        model.addVertex(new Point3D(0, 0, 0));
        model.addVertex(new Point3D(1, 0, 0));

        assertThrows(IllegalArgumentException.class, () -> {
            triangulator.triangulate(model);
        });
    }

    @Test
    void testTriangulateSquare() {
        model.addVertex(new Point3D(0, 0, 0));
        model.addVertex(new Point3D(1, 0, 0));
        model.addVertex(new Point3D(1, 1, 0));
        model.addVertex(new Point3D(0, 1, 0));

        TriangulatedModel result = triangulator.triangulate(model);

        assertNotNull(result);
        assertEquals(4, result.getVertexCount());
        assertTrue(result.getTriangleCount() >= 2);

        for (Triangle triangle : result.getTriangles()) {
            int[] vertices = triangle.getVertices();
            for (int vertex : vertices) {
                assertTrue(vertex >= 0 && vertex < result.getVertexCount());
            }
        }
    }

    @Test
    void testTriangulatePolygon() {
        List<Point3D> polygon = Arrays.asList(
                new Point3D(0, 0, 0),
                new Point3D(1, 0, 0),
                new Point3D(1, 1, 0),
                new Point3D(0, 1, 0)
        );

        TriangulatedModel result = triangulator.triangulatePolygon(polygon);

        assertNotNull(result);
        assertEquals(4, result.getVertexCount());
        assertEquals(2, result.getTriangleCount());

        List<Triangle> triangles = result.getTriangles();
        assertEquals(2, triangles.size());

        Triangle t1 = new Triangle(0, 1, 2);
        Triangle t2 = new Triangle(0, 2, 3);

        assertTrue(triangles.contains(t1));
        assertTrue(triangles.contains(t2));
    }

    @Test
    void testTriangulatePolygonWithInsufficientVertices() {
        List<Point3D> polygon = Arrays.asList(
                new Point3D(0, 0, 0),
                new Point3D(1, 0, 0)
        );

        assertThrows(IllegalArgumentException.class, () -> {
            triangulator.triangulatePolygon(polygon);
        });
    }

    @Test
    void testTriangulatePreservesOriginalData() {
        model.addVertex(new Point3D(0, 0, 0));
        model.addVertex(new Point3D(1, 0, 0));
        model.addVertex(new Point3D(1, 1, 0));
        model.addVertex(new Point3D(0, 1, 0));

        model.addEdge(0, 1);

        TriangulatedModel result = triangulator.triangulate(model);

        assertEquals(4, result.getVertexCount());
        assertTrue(result.getEdgeCount() >= 1);
    }
}