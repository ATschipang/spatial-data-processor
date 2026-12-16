package org.n52.kommonitor.dataloader;

import org.geotools.api.data.SimpleFeatureStore;
import org.geotools.api.data.Transaction;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.data.collection.ListFeatureCollection;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.shapefile.ShapefileDataStoreFactory;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Polygon;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShapeFileLoaderTest {

    private final ShapeFileLoader loader = new ShapeFileLoader();

    @TempDir
    Path directory;

    @Test
    void loadsTheConfiguredResidentialAreas() throws Exception {
        File shapefile = writeShapefile();
        SimpleFeatureCollection areas = loader.loadFeatureCollection(source(shapefile.getPath()));
        assertEquals(1, areas.size());
    }

    @Test
    void bindsThePathFromTheEnvironmentVariableUsedByDeployments() throws Exception {
        File shapefile = writeShapefile();
        SystemEnvironmentPropertySource environment = new SystemEnvironmentPropertySource(
                StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, Map.of(
                "KOMMONITOR_PROCESSOR_RESIDENTIALAREADATA_SHAPE_FILEPATH", shapefile.getPath(),
                "KOMMONITOR_PROCESSOR_RESIDENTIALAREADATA_SHAPE_FIELDNAME", "OBJART",
                "KOMMONITOR_PROCESSOR_RESIDENTIALAREADATA_SHAPE_FIELDVALUES", "41001"));
        ShapeFileDataSource source = new Binder(ConfigurationPropertySources.from(environment))
                .bind("kommonitor.processor.residential-area-data.shape", ShapeFileDataSource.class)
                .get();
        assertEquals(1, loader.loadFeatureCollection(source).size());
    }

    @Test
    void missingPathNamesTheProperty() {
        IOException e = assertThrows(IOException.class, () -> loader.loadFeatureCollection(source(" ")));
        assertTrue(e.getMessage().contains(ShapeFileLoader.FILE_PATH_PROPERTY));
    }

    @Test
    void missingFileIsReported() {
        String path = directory.resolve("missing.shp").toString();
        IOException e = assertThrows(IOException.class, () -> loader.loadFeatureCollection(source(path)));
        assertTrue(e.getMessage().contains("not found"));
    }

    @Test
    void fileThatIsNotAShapefileIsReported() throws Exception {
        Path text = Files.writeString(directory.resolve("areas.txt"), "not a shapefile");
        IOException e = assertThrows(IOException.class, () -> loader.loadFeatureCollection(source(text.toString())));
        assertTrue(e.getMessage().contains("not a readable shapefile"));
    }

    private static ShapeFileDataSource source(String path) {
        ShapeFileDataSource source = new ShapeFileDataSource();
        source.setFilePath(path);
        source.setFieldName("OBJART");
        source.setFieldValues(List.of("41001"));
        return source;
    }

    private File writeShapefile() throws IOException {
        SimpleFeatureTypeBuilder typeBuilder = new SimpleFeatureTypeBuilder();
        typeBuilder.setName("areas");
        typeBuilder.add("the_geom", Polygon.class);
        typeBuilder.add("OBJART", String.class);
        SimpleFeatureType type = typeBuilder.buildFeatureType();

        File file = directory.resolve("areas.shp").toFile();
        ShapefileDataStore store = (ShapefileDataStore) new ShapefileDataStoreFactory()
                .createNewDataStore(
                        Map.<String, Serializable>of("url", file.toURI().toURL()));
        try {
            store.createSchema(type);
            GeometryFactory geometries = new GeometryFactory();
            ListFeatureCollection features = new ListFeatureCollection(type);
            features.add(
                    SimpleFeatureBuilder.build(type, new Object[] {square(geometries, 0), "41001"}, "residential"));
            features.add(SimpleFeatureBuilder.build(type, new Object[] {square(geometries, 5), "12345"}, "other"));
            SimpleFeatureStore featureStore = (SimpleFeatureStore) store.getFeatureSource(store.getTypeNames()[0]);
            featureStore.setTransaction(Transaction.AUTO_COMMIT);
            featureStore.addFeatures(features);
        } finally {
            store.dispose();
        }
        return file;
    }

    private static Polygon square(GeometryFactory geometries, double offset) {
        return geometries.createPolygon(new Coordinate[] {
            new Coordinate(offset, offset),
            new Coordinate(offset + 1, offset),
            new Coordinate(offset + 1, offset + 1),
            new Coordinate(offset, offset + 1),
            new Coordinate(offset, offset)
        });
    }
}
