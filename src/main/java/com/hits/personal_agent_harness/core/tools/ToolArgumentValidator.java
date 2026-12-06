package com.hits.personal_agent_harness.core.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class ToolArgumentValidator {
    private final JsonSchemaFactory factory = JsonSchemaFactory.getInstance(
            SpecVersion.VersionFlag.V202012
    );

    public void validate(JsonNode arguments, JsonNode schemaNode) {
        if (arguments == null || !arguments.isObject()) {
            throw new IllegalArgumentException("Tool arguments must be a JSON object");
        }
        JsonSchema schema = factory.getSchema(schemaNode);
        Set<ValidationMessage> errors = schema.validate(arguments);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid tool arguments: " + errors);
        }
    }
}
