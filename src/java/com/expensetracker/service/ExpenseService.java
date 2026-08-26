package com.expensetracker.service;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.model.Expense;

import java.util.*;

/**
 * ExpenseService - Business logic layer between REST resources and DAO.
 * Validates data and prepares responses.
 */
public class ExpenseService {

    private final ExpenseDAO dao = new ExpenseDAO();

    private static final List<String> VALID_CATEGORIES = Arrays.asList(
        "Food", "Travel", "Shopping", "Bills", "Utilities",
        "Education", "Health", "Entertainment", "Other"
    );

    private static final List<String> VALID_PAYMENT_METHODS = Arrays.asList(
        "Cash", "Credit Card", "Debit Card", "UPI", "Net Banking"
    );

    // ============ CRUD Operations ============

    public List<Expense> getAllExpenses() {
        return dao.getAllExpenses();
    }

    public Map<String, Object> getExpenses(String search, String category,
                                            String dateFrom, String dateTo,
                                            int page, int pageSize) {
        Map<String, Object> result = new HashMap<>();
        List<Expense> expenses = dao.getExpenses(search, category, dateFrom, dateTo, page, pageSize);
        int total = dao.countExpenses(search, category, dateFrom, dateTo);
        int totalPages = (int) Math.ceil((double) total / pageSize);

        result.put("data", expenses);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", totalPages);
        return result;
    }

    public Expense getExpenseById(int id) {
        return dao.getExpenseById(id);
    }

    public Map<String, Object> createExpense(Expense expense) {
        Map<String, Object> response = new HashMap<>();

        // Validation
        String error = validateExpense(expense);
        if (error != null) {
            response.put("success", false);
            response.put("error", error);
            return response;
        }

        int id = dao.createExpense(expense);
        if (id > 0) {
            expense.setId(id);
            response.put("success", true);
            response.put("message", "Expense added successfully.");
            response.put("expense", expense);
        } else {
            response.put("success", false);
            response.put("error", "Unable to save expense. Please try again.");
        }
        return response;
    }

    public Map<String, Object> updateExpense(int id, Expense expense) {
        Map<String, Object> response = new HashMap<>();

        // Check if exists
        Expense existing = dao.getExpenseById(id);
        if (existing == null) {
            response.put("success", false);
            response.put("error", "Expense not found.");
            return response;
        }

        // Validation
        String error = validateExpense(expense);
        if (error != null) {
            response.put("success", false);
            response.put("error", error);
            return response;
        }

        boolean updated = dao.updateExpense(id, expense);
        if (updated) {
            response.put("success", true);
            response.put("message", "Expense updated successfully.");
            response.put("expense", dao.getExpenseById(id));
        } else {
            response.put("success", false);
            response.put("error", "Unable to update expense.");
        }
        return response;
    }

    public Map<String, Object> deleteExpense(int id) {
        Map<String, Object> response = new HashMap<>();

        Expense existing = dao.getExpenseById(id);
        if (existing == null) {
            response.put("success", false);
            response.put("error", "Expense not found.");
            return response;
        }

        boolean deleted = dao.deleteExpense(id);
        if (deleted) {
            response.put("success", true);
            response.put("message", "Expense deleted successfully.");
        } else {
            response.put("success", false);
            response.put("error", "Unable to delete expense.");
        }
        return response;
    }

    // ============ Dashboard ============

    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalThisMonth", dao.getMonthlyTotal());
        dashboard.put("totalLastMonth", dao.getPreviousMonthTotal());
        dashboard.put("expenseCount", dao.getMonthlyCount());
        dashboard.put("recentExpenses", dao.getRecentExpenses(5));
        dashboard.put("topCategories", dao.getCategoryBreakdown());
        return dashboard;
    }

    // ============ Reports ============

    public Map<String, Object> getReportsData() {
        Map<String, Object> reports = new HashMap<>();
        reports.put("categoryBreakdown", dao.getCategoryBreakdown());
        reports.put("monthlyTrend", dao.getMonthlyTrend());
        reports.put("paymentMethods", dao.getPaymentMethodBreakdown());
        reports.put("dailySpending", dao.getDailySpending());
        reports.put("totalThisMonth", dao.getMonthlyTotal());
        reports.put("totalLastMonth", dao.getPreviousMonthTotal());
        return reports;
    }

    // ============ Categories ============

    public List<String> getCategories() {
        return VALID_CATEGORIES;
    }

    // ============ Insights ============

    public List<Map<String, Object>> getInsights() {
        List<Map<String, Object>> insights = new ArrayList<>();
        List<Map<String, Object>> categories = dao.getCategoryBreakdown();
        double currentMonth = dao.getMonthlyTotal();
        double lastMonth = dao.getPreviousMonthTotal();

        // Highest category insight
        if (!categories.isEmpty()) {
            Map<String, Object> top = categories.get(0);
            Map<String, Object> insight = new HashMap<>();
            insight.put("type", "info");
            insight.put("icon", "trending_up");
            insight.put("title", "Highest Spending Category");
            insight.put("message", top.get("category") + " is your highest spending category this month with \u20B9" + formatAmount((double) top.get("total")) + ".");
            insights.add(insight);
        }

        // Month comparison insight
        if (lastMonth > 0) {
            double change = ((currentMonth - lastMonth) / lastMonth) * 100;
            Map<String, Object> insight = new HashMap<>();
            insight.put("type", change > 0 ? "warning" : "success");
            insight.put("icon", change > 0 ? "trending_up" : "trending_down");
            insight.put("title", change > 0 ? "Spending Increased" : "Spending Decreased");
            insight.put("message", "You spent " + Math.abs(Math.round(change)) + "% " + (change > 0 ? "more" : "less") + " this month compared to last month.");
            insights.add(insight);
        }

        // Average per expense
        int count = dao.getMonthlyCount();
        if (count > 0) {
            double avg = currentMonth / count;
            Map<String, Object> insight = new HashMap<>();
            insight.put("type", "info");
            insight.put("icon", "analytics");
            insight.put("title", "Average Expense");
            insight.put("message", "Your average expense is \u20B9" + formatAmount(avg) + " across " + count + " expenses this month.");
            insights.add(insight);
        }

        // Low spending tip
        if (currentMonth < lastMonth * 0.8) {
            Map<String, Object> insight = new HashMap<>();
            insight.put("type", "success");
            insight.put("icon", "celebration");
            insight.put("title", "Great Job!");
            insight.put("message", "You're spending significantly less this month. Keep up the financial discipline!");
            insights.add(insight);
        }

        // Default insight if none generated
        if (insights.isEmpty()) {
            Map<String, Object> insight = new HashMap<>();
            insight.put("type", "info");
            insight.put("icon", "lightbulb");
            insight.put("title", "Start Tracking");
            insight.put("message", "Add more expenses to see personalized insights about your spending habits.");
            insights.add(insight);
        }

        return insights;
    }

    // ============ Validation ============

    private String validateExpense(Expense expense) {
        if (expense.getTitle() == null || expense.getTitle().trim().isEmpty()) {
            return "Title is required.";
        }
        if (expense.getTitle().length() > 200) {
            return "Title must be less than 200 characters.";
        }
        if (expense.getAmount() <= 0) {
            return "Amount must be greater than 0.";
        }
        if (expense.getCategory() == null || expense.getCategory().trim().isEmpty()) {
            return "Category is required.";
        }
        if (!VALID_CATEGORIES.contains(expense.getCategory())) {
            return "Invalid category selected.";
        }
        if (expense.getExpenseDate() == null) {
            return "Date is required.";
        }
        if (expense.getPaymentMethod() == null || expense.getPaymentMethod().trim().isEmpty()) {
            return "Payment method is required.";
        }
        if (!VALID_PAYMENT_METHODS.contains(expense.getPaymentMethod())) {
            return "Invalid payment method.";
        }
        return null;
    }

    private String formatAmount(double amount) {
        return String.format("%,.0f", amount);
    }
}
