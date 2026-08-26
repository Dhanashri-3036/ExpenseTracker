package com.expensetracker.resource;

import com.expensetracker.model.Expense;
import com.expensetracker.service.ExpenseService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ExpenseResource - REST API endpoints for Expense CRUD operations.
 * 
 * Base Path: /api/expenses
 * 
 * Endpoints:
 *   GET    /api/expenses          - List all expenses (with filters)
 *   GET    /api/expenses/{id}     - Get single expense
 *   POST   /api/expenses          - Create new expense
 *   PUT    /api/expenses/{id}     - Update expense
 *   DELETE /api/expenses/{id}     - Delete expense
 */
@Path("/expenses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ExpenseResource {

    private final ExpenseService service = new ExpenseService();

    /**
     * GET /api/expenses
     * Returns paginated, filterable list of expenses.
     */
    @GET
    public Response getExpenses(
            @QueryParam("search") String search,
            @QueryParam("category") String category,
            @QueryParam("dateFrom") String dateFrom,
            @QueryParam("dateTo") String dateTo,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("pageSize") @DefaultValue("10") int pageSize) {

        Map<String, Object> result = service.getExpenses(search, category, dateFrom, dateTo, page, pageSize);
        return Response.ok(result).build();
    }

    /**
     * GET /api/expenses/{id}
     * Returns a single expense by ID.
     */
    @GET
    @Path("/{id}")
    public Response getExpenseById(@PathParam("id") int id) {
        Expense expense = service.getExpenseById(id);
        if (expense == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Expense not found.");
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(error)
                    .build();
        }
        return Response.ok(expense).build();
    }

    /**
     * POST /api/expenses
     * Creates a new expense. Returns 201 Created on success.
     */
    @POST
    public Response createExpense(Expense expense) {
        Map<String, Object> result = service.createExpense(expense);
        boolean success = (boolean) result.get("success");

        if (success) {
            return Response.status(Response.Status.CREATED)
                    .entity(result)
                    .build();
        } else {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(result)
                    .build();
        }
    }

    /**
     * PUT /api/expenses/{id}
     * Updates an existing expense.
     */
    @PUT
    @Path("/{id}")
    public Response updateExpense(@PathParam("id") int id, Expense expense) {
        Map<String, Object> result = service.updateExpense(id, expense);
        boolean success = (boolean) result.get("success");

        if (success) {
            return Response.ok(result).build();
        } else {
            String error = (String) result.get("error");
            if (error != null && error.contains("not found")) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(result)
                        .build();
            }
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(result)
                    .build();
        }
    }

    /**
     * DELETE /api/expenses/{id}
     * Deletes an expense. Returns 204 No Content on success.
     */
    @DELETE
    @Path("/{id}")
    public Response deleteExpense(@PathParam("id") int id) {
        Map<String, Object> result = service.deleteExpense(id);
        boolean success = (boolean) result.get("success");

        if (success) {
            return Response.status(Response.Status.NO_CONTENT).build();
        } else {
            String error = (String) result.get("error");
            if (error != null && error.contains("not found")) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(result)
                        .build();
            }
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(result)
                    .build();
        }
    }
}
