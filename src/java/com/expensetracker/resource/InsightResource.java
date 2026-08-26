package com.expensetracker.resource;

import com.expensetracker.service.ExpenseService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

/**
 * InsightResource - REST API endpoint for spending insights.
 * 
 * Base Path: /api/insights
 * 
 * Returns: AI-style insights generated from expense data.
 */
@Path("/insights")
@Produces(MediaType.APPLICATION_JSON)
public class InsightResource {

    private final ExpenseService service = new ExpenseService();

    /**
     * GET /api/insights
     * Returns spending insights based on expense analysis.
     */
    @GET
    public Response getInsights() {
        List<?> insights = service.getInsights();
        return Response.ok(insights).build();
    }
}
