package com.cardosos.integrations.web.dto;

import java.util.List;

public record SystemStatusResponse(List<SourceStatusDto> sources) {
}
