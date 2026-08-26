package com.expensetracker.resource;

import com.expensetracker.service.ExpenseService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

/**
 * CategoryResource - REST API endpoint for available categories.
 * 
 * Base Path: /api/categories
 * 
 * Returns the list of valid expense categories.
 */
@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
public class CategoryResource {

    private final ExpenseService service = new ExpenseService();

    /**
     * GET /api/categories
     * Returns the list of valid expense categories.
     */
    @GET
    public Response getCategories() {
        List<String> categories = service.getCategories();
        return Response.ok(categories).build();
    }
}
