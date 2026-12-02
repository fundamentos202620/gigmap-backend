package com.staybits.gigmapapi.communities.interfaces.rest.transform;

import com.staybits.gigmapapi.communities.domain.model.commands.ReportContentCommand;
import com.staybits.gigmapapi.communities.interfaces.rest.resources.CreateReportResource;

public class CreateReportCommandFromResourceAssembler {
    public static ReportContentCommand toCommandFromResource(Long threadId, Long commentId, CreateReportResource resource) {
        return new ReportContentCommand(threadId, commentId, resource.reporterId(), resource.reason());
    }
}
