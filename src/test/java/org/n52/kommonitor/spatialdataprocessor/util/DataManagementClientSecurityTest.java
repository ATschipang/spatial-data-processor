package org.n52.kommonitor.spatialdataprocessor.util;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.n52.kommonitor.spatialdataprocessor.util.datamanagement.DataManagementClient;
import org.n52.kommonitor.spatialdataprocessor.util.datamanagement.DataManagementFixture;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataManagementClientSecurityTest {
    @Test
    void datedPrivateAndPublicRequestsPreserveBearerWithoutBodyOrHeaderLogs() throws Exception {
        List<String> paths = new CopyOnWriteArrayList<>();
        List<String> headers = new CopyOnWriteArrayList<>();
        DataManagementClient client = DataManagementFixture.client(new ObjectMapper(), request -> {
            String path = request.url().encodedPath();
            paths.add(path);
            headers.add(Objects.toString(request.header("Authorization"), "absent"));
            String body = path.endsWith("without-geometry")
                    ? "[{\"ID\":\"CONTROLLED_PRIVATE_MARKER\",\"DATE_2026-01-01\":100}]"
                    : "{\"type\":\"FeatureCollection\",\"features\":[],\"marker\":\"CONTROLLED_PRIVATE_MARKER\"}";
            return DataManagementFixture.response(request, 200, body).build();
        });
        Logger logger = (Logger) LoggerFactory.getLogger(DataManagementClient.class);
        Level oldLevel = logger.getLevel();
        ListAppender<ILoggingEvent> logs = new ListAppender<>();
        logs.start();
        logger.addAppender(logs);
        logger.setLevel(Level.DEBUG);
        try {
            UUID space = UUID.fromString("00000000-0000-0000-0000-000000000001");
            UUID indicator = UUID.fromString("00000000-0000-0000-0000-000000000002");
            client.getSpatialUnitGeoJSON_forDate(space, 2026, 1, 1, Optional.of("Bearer controlled-current-token"));
            client.getIndicatorTimeseries_forDate(
                    indicator, space, 2026, 1, 1, Optional.of("Bearer controlled-current-token"));
            client.getSpatialUnitGeoJSON_forDate(space, 2026, 1, 1, Optional.empty());
            client.getIndicatorTimeseries_forDate(indicator, space, 2026, 1, 1, Optional.empty());
            assertEquals(
                    List.of("Bearer controlled-current-token", "Bearer controlled-current-token", "absent", "absent"),
                    headers);
            assertEquals(
                    List.of(
                            "/spatial-units/" + space + "/2026/1/1",
                            "/indicators/" + indicator + "/" + space + "/2026/1/1/without-geometry",
                            "/public/spatial-units/" + space + "/2026/1/1",
                            "/public/indicators/" + indicator + "/" + space + "/2026/1/1/without-geometry"),
                    paths);
            assertEquals(
                    paths.stream().map(p -> "Data-management GET " + p + " HTTP status 200").toList(),
                    logs.list.stream().map(ILoggingEvent::getFormattedMessage).toList());
        } finally {
            logger.detachAppender(logs);
            logger.setLevel(oldLevel);
            logs.stop();
        }
    }
}
