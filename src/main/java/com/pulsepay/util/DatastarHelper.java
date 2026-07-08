package com.pulsepay.util;

import jakarta.servlet.http.HttpServletResponse;
import starfederation.datastar.adapters.response.HttpServletResponseAdapter;
import starfederation.datastar.events.PatchElements;
import starfederation.datastar.utils.ServerSentEventGenerator;

public final class DatastarHelper {

    private DatastarHelper() {}

    public static ServerSentEventGenerator createGenerator(HttpServletResponse response) {
        response.setContentType("text/event-stream");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");
        try {
            return new ServerSentEventGenerator(new HttpServletResponseAdapter(response));
        } catch (Exception e) {
            throw new RuntimeException("Failed to create SSE generator", e);
        }
    }

    public static void patchElement(ServerSentEventGenerator gen, String selector, String html) {
        var event = PatchElements.builder()
                .selector(selector)
                .data(html)
                .build();
        gen.send(event);
    }

    public static void patchElementById(ServerSentEventGenerator gen, String elementId, String html) {
        var event = PatchElements.builder()
                .selector("#" + elementId)
                .data(html)
                .build();
        gen.send(event);
    }
}
