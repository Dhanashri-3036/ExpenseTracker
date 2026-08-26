package com.expensetracker.resource;

import com.expensetracker.service.ExpenseService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Map;

/**
 * ReportResource - REST API endpoint for reports and analytics.
 * 
 * Base Path: /api/reports
 * 
 * Returns: category breakdown, monthly trends, payment method stats, daily spending.
 */
@Path("/reports")
@Produces(MediaType.APPLICATION_JSON)
public class ReportResource {

    private final ExpenseService service = new ExpenseService();

    /**
     * GET /api/reports
     * Returns aggregated report data for charts and analytics.
     */
    @GET
    public Response getReports() {
        Map<String, Object> reports = service.getReportsData();
        return Response.ok(reports).build();
    }
}
