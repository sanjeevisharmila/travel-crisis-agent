package com.example.travel_crisis_agent.config;

import org.springframework.ai.tool.execution.ToolCallResultConverter;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Type;
import java.util.Map;

public class JsonObjectToolResultConverter implements ToolCallResultConverter {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    @Override
    public String convert(Object result, Type returnType) {
        try {
            if (result == null) {
                return "{\"result\": null}";
            }
            String json = MAPPER.writeValueAsString(result);
            if (!json.trim().startsWith("{")) {
                return MAPPER.writeValueAsString(Map.of("result", result));
            }
            return json;
        } catch (Exception e) {
            return "{\"error\": \"" + e.getMessage().replace("\"", "'") + "\"}";
        }
    }
}