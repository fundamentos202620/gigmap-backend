package com.staybits.gigmapapi.iam.domain.model.queries;

import java.util.List;

public record GetUsersByIdsQuery(List<Long> userIds) {
}
