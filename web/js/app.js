/* =============================================
   ExpenseTracker - Shared JavaScript
   Financial Clarity
   ============================================= */

// ---- API Configuration ----
const API_BASE = '/ExpenseTracker/api';

// ---- Category Configuration ----
const CATEGORIES = {
    'Food':          { icon: 'restaurant',     color: '#ef4444' },
    'Travel':        { icon: 'directions_car', color: '#3b82f6' },
    'Shopping':      { icon: 'shopping_bag',   color: '#f59e0b' },
    'Bills':         { icon: 'receipt',        color: '#8b5cf6' },
    'Utilities':     { icon: 'bolt',           color: '#06b6d4' },
    'Education':     { icon: 'school',         color: '#6366f1' },
    'Health':        { icon: 'favorite',       color: '#ec4899' },
    'Entertainment': { icon: 'movie',          color: '#f97316' },
    'Other':         { icon: 'category',       color: '#6c7a71' }
};

const PAYMENT_METHODS = ['Cash', 'Credit Card', 'Debit Card', 'UPI', 'Net Banking'];

// ---- Format Currency ----
function formatCurrency(amount) {
    return '\u20B9' + Number(amount).toLocaleString('en-IN', {
        minimumFractionDigits: 0,
        maximumFractionDigits: 2
    });
}

// ---- Format Date ----
function formatDate(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-IN', {
        year: 'numeric', month: 'short', day: 'numeric'
    });
}

// ---- Get Category Icon ----
function getCategoryIcon(category) {
    return (CATEGORIES[category] || CATEGORIES['Other']).icon;
}

// ---- Get Category Color ----
function getCategoryColor(category) {
    return (CATEGORIES[category] || CATEGORIES['Other']).color;
}

// ---- Toast Notifications ----
function showToast(message, type = 'success') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = 'toast toast-' + type;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 3000);
}

// ---- Confirmation Modal ----
function showConfirm(message, onConfirm) {
    const overlay = document.createElement('div');
    overlay.className = 'modal-overlay';
    overlay.innerHTML = `
        <div class="modal-box">
            <div style="display:flex;align-items:center;gap:12px;margin-bottom:16px;">
                <div style="width:48px;height:48px;border-radius:12px;background:rgba(186,26,26,0.1);display:flex;align-items:center;justify-content:center;">
                    <span class="material-symbols-outlined" style="color:#ba1a1a;">warning</span>
                </div>
                <div>
                    <h3 style="font-family:'Manrope';font-size:18px;font-weight:700;color:#191c1d;margin:0;">Confirm Delete</h3>
                </div>
            </div>
            <p style="font-family:'Manrope';font-size:14px;color:#3c4a42;margin-bottom:24px;">${message}</p>
            <div style="display:flex;gap:12px;justify-content:flex-end;">
                <button id="modal-cancel" style="padding:10px 20px;border-radius:8px;border:1px solid #bbcabf;background:#fff;font-family:'Manrope';font-weight:600;cursor:pointer;color:#3c4a42;">Cancel</button>
                <button id="modal-confirm" style="padding:10px 20px;border-radius:8px;border:none;background:#ba1a1a;color:#fff;font-family:'Manrope';font-weight:600;cursor:pointer;">Delete</button>
            </div>
        </div>
    `;
    document.body.appendChild(overlay);

    document.getElementById('modal-cancel').onclick = () => overlay.remove();
    document.getElementById('modal-confirm').onclick = () => {
        overlay.remove();
        onConfirm();
    };
}

// ---- API Helper ----
async function apiFetch(endpoint, options = {}) {
    try {
        const url = API_BASE + endpoint;
        const response = await fetch(url, {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            ...options
        });

        if (response.status === 204) return { success: true };

        const data = await response.json();

        if (!response.ok) {
            return { success: false, error: data.error || 'Something went wrong.', status: response.status };
        }

        return { success: true, data, status: response.status };
    } catch (err) {
        return { success: false, error: 'Unable to connect to server. Please try again.' };
    }
}

// ---- Sidebar Navigation ----
function renderSidebar(activePage) {
    const navItems = [
        { id: 'dashboard',    label: 'Dashboard',    icon: 'dashboard',    href: 'dashboard.html' },
        { id: 'add-expense',  label: 'Add Expense',  icon: 'add_circle',   href: 'add-expense.html' },
        { id: 'expenses',     label: 'Expenses',     icon: 'receipt_long', href: 'expenses.html' },
        { id: 'reports',      label: 'Reports',      icon: 'bar_chart',    href: 'reports.html' },
        { id: 'insights',     label: 'Insights',     icon: 'insights',     href: 'insights.html' }
    ];

    const sidebar = document.getElementById('sidebar');
    if (!sidebar) return;

    let html = `
        <div style="padding:32px;">
            <h1 style="font-family:'Manrope';font-size:24px;font-weight:800;color:#006c49;">ExpenseTracker</h1>
            <p style="font-family:'JetBrains Mono';font-size:13px;color:#3c4a42;margin-top:4px;letter-spacing:0.05em;">Financial Clarity</p>
        </div>
        <nav style="flex:1;padding:0 16px;display:flex;flex-direction:column;gap:8px;">
    `;

    navItems.forEach(item => {
        const isActive = item.id === activePage;
        const activeClass = isActive ? 'nav-item-active' : '';
        const activeStyle = isActive
            ? 'color:#006c49;font-weight:700;'
            : 'color:#3c4a42;';
        const iconFill = isActive ? "font-variation-settings:'FILL' 1;" : '';

        html += `
            <a href="${item.href}" class="${activeClass}" style="display:flex;align-items:center;gap:12px;padding:12px 16px;border-radius:12px;text-decoration:none;transition:all 0.2s;${activeStyle}">
                <span class="material-symbols-outlined" style="${iconFill}">${item.icon}</span>
                <span style="font-family:'Manrope';font-size:18px;font-weight:${isActive ? '700' : '600'};">${item.label}</span>
            </a>
        `;
    });

    html += `</nav>`;
    sidebar.innerHTML = html;
}

// ---- Show Loading ----
function showLoading(containerId) {
    const el = document.getElementById(containerId);
    if (el) {
        el.innerHTML = `
            <div class="loading-overlay">
                <div class="spinner"></div>
                <span style="font-family:'Manrope';color:#6c7a71;font-size:14px;">Loading...</span>
            </div>
        `;
    }
}

// ---- Show Empty State ----
function showEmptyState(containerId, message, actionLabel, actionHref) {
    const el = document.getElementById(containerId);
    if (el) {
        let actionHtml = '';
        if (actionLabel && actionHref) {
            actionHtml = `<a href="${actionHref}" style="display:inline-block;margin-top:16px;padding:12px 24px;background:#10b981;color:#fff;border-radius:8px;text-decoration:none;font-family:'Manrope';font-weight:600;font-size:14px;">${actionLabel}</a>`;
        }
        el.innerHTML = `
            <div class="empty-state">
                <span class="material-symbols-outlined">inbox</span>
                <p style="font-family:'Manrope';font-size:16px;font-weight:600;color:#3c4a42;">${message}</p>
                ${actionHtml}
            </div>
        `;
    }
}

// ---- Populate Category Dropdown ----
function populateCategoryDropdown(selectId, selectedValue) {
    const select = document.getElementById(selectId);
    if (!select) return;
    select.innerHTML = '<option value="">Select Category</option>';
    Object.keys(CATEGORIES).forEach(cat => {
        const selected = cat === selectedValue ? 'selected' : '';
        select.innerHTML += `<option value="${cat}" ${selected}>${cat}</option>`;
    });
}

// ---- Populate Payment Method Dropdown ----
function populatePaymentDropdown(selectId, selectedValue) {
    const select = document.getElementById(selectId);
    if (!select) return;
    select.innerHTML = '<option value="">Select Payment Method</option>';
    PAYMENT_METHODS.forEach(method => {
        const selected = method === selectedValue ? 'selected' : '';
        select.innerHTML += `<option value="${method}" ${selected}>${method}</option>`;
    });
}
