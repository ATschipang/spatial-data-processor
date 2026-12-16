package org.n52.kommonitor.spatialdataprocessor.util.datamanagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.util.function.Function;

public final class DataManagementFixture {

    private DataManagementFixture() {}

    public static DataManagementClient client(ObjectMapper mapper, Function<Request, Response> responder) {
        return new DataManagementClient("http://example.invalid/", mapper, chain -> responder.apply(chain.request()));
    }

    public static Response.Builder response(Request request, int status, String body) {
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(status)
                .message("Fixture response")
                .body(ResponseBody.create(MediaType.get("application/json"), body));
    }
}
