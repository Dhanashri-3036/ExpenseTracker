package com.expensetracker.resource;

import com.expensetracker.service.ExpenseService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

/**
 * DashboardResource - REST API endpoint for dashboard summary data.
 * 
 * Base Path: /api/dashboard
 * 
 * Returns: monthly total, expense count, recent expenses, top categories.
 */
@Path("/dashboard")
@Produces(MediaType.APPLICATION_JSON)
public class DashboardResource {

    private final ExpenseService service = new ExpenseService();

    /**
     * GET /api/dashboard
     * Returns aggregated dashboard data for the current month.
     */
    @GET
    public Response getDashboard() {
        Map<String, Object> dashboard = service.getDashboardData();
        return Response.ok(dashboard).build();
    }
}
