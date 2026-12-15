package com.kisanvalue.dto;

import java.util.List;

public record MandiRatesResponse(String dataNote, List<MandiRate> rates) {
}
