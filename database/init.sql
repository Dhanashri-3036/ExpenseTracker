-- =============================================
-- ExpenseTracker Database Script
-- Financial Clarity
-- Run this in MySQL Workbench or mysql CLI:
--   source database/init.sql
-- =============================================

CREATE DATABASE IF NOT EXISTS expense_tracker;
USE expense_tracker;

-- =============================================
-- Table: expenses
-- =============================================
DROP TABLE IF EXISTS expenses;

CREATE TABLE expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    category VARCHAR(50) NOT NULL,
    expense_date DATE NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- =============================================
-- Sample Data
-- =============================================
INSERT INTO expenses (title, amount, category, expense_date, payment_method, notes) VALUES
('Grocery Shopping', 1500.00, 'Food', '2026-08-01', 'UPI', 'Weekly groceries from FreshMart'),
('Electricity Bill', 2200.00, 'Utilities', '2026-08-03', 'Net Banking', 'August electricity bill'),
('Bus Pass', 800.00, 'Travel', '2026-08-05', 'Cash', 'Monthly bus pass renewal'),
('New Shirt', 1200.00, 'Shopping', '2026-08-06', 'Credit Card', 'Casual shirt from mall'),
('Lunch with Friends', 450.00, 'Food', '2026-08-07', 'UPI', 'Lunch at Spice Garden'),
('Mobile Recharge', 599.00, 'Utilities', '2026-08-08', 'UPI', 'Monthly mobile plan'),
('Movie Tickets', 600.00, 'Entertainment', '2026-08-10', 'Debit Card', '2 tickets for new release'),
('Books', 850.00, 'Education', '2026-08-12', 'Cash', 'Programming books from bookstore'),
('Medicine', 350.00, 'Health', '2026-08-14', 'Cash', 'Monthly medicines from pharmacy'),
('Dinner', 750.00, 'Food', '2026-08-15', 'Credit Card', 'Family dinner at restaurant'),
('Auto Fare', 200.00, 'Travel', '2026-08-16', 'Cash', 'Auto ride to office'),
('Water Bill', 500.00, 'Utilities', '2026-08-18', 'Net Banking', 'Monthly water supply bill'),
('Sneakers', 2500.00, 'Shopping', '2026-08-19', 'Debit Card', 'Running shoes from sports store'),
('Coffee', 150.00, 'Food', '2026-08-20', 'UPI', 'Morning coffee at cafe'),
('Internet Bill', 999.00, 'Utilities', '2026-08-21', 'UPI', 'Monthly broadband connection'),
('Train Ticket', 650.00, 'Travel', '2026-08-22', 'Net Banking', 'Train ticket to hometown'),
('Gym Fee', 1500.00, 'Health', '2026-08-23', 'UPI', 'Monthly gym membership'),
('Stationery', 300.00, 'Education', '2026-08-24', 'Cash', 'Notebooks and pens'),
('Pizza Night', 550.00, 'Food', '2026-08-25', 'Credit Card', 'Pizza delivery for family'),
('Cab Ride', 350.00, 'Travel', '2026-08-26', 'UPI', 'Cab to airport');
