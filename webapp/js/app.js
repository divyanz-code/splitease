/* =============================================
   SplitEase — Web App JavaScript
   ============================================= */

const API_BASE = 'http://localhost:5001/api';
let authToken = localStorage.getItem('splitease_token');
let currentUser = JSON.parse(localStorage.getItem('splitease_user') || 'null');
let currentGroupId = null;
let currentGroupMembers = [];

// ============ API HELPER ============
async function api(endpoint, options = {}) {
    const headers = { 'Content-Type': 'application/json' };
    if (authToken) headers['Authorization'] = `Bearer ${authToken}`;

    const response = await fetch(`${API_BASE}${endpoint}`, {
        ...options,
        headers: { ...headers, ...options.headers }
    });

    const data = await response.json().catch(() => null);
    if (!response.ok) {
        const msg = data?.error || data?.msg || `Request failed (${response.status})`;
        throw new Error(msg);
    }
    return data;
}

// ============ TOAST ============
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type}`;
    setTimeout(() => { toast.className = 'toast hidden'; }, 3000);
}

// ============ SCREEN MANAGEMENT ============
function showScreen(screenId) {
    document.querySelectorAll('.screen').forEach(s => s.classList.remove('active'));
    document.getElementById(screenId).classList.add('active');
}

function showView(viewId) {
    document.querySelectorAll('.view').forEach(v => v.classList.remove('active'));
    document.getElementById(viewId).classList.add('active');
}

function goToDashboard() {
    document.getElementById('page-title').textContent = 'Dashboard';
    showView('view-dashboard');
    loadDashboard();
}

// ============ AUTH ============
function showLogin() {
    document.getElementById('login-form').classList.remove('hidden');
    document.getElementById('register-form').classList.add('hidden');
}

function showRegister() {
    document.getElementById('login-form').classList.add('hidden');
    document.getElementById('register-form').classList.remove('hidden');
}

async function handleLogin() {
    const email = document.getElementById('login-email').value.trim();
    const password = document.getElementById('login-password').value;

    if (!email || !password) { showToast('Please fill all fields', 'error'); return; }

    const btn = document.getElementById('btn-login');
    setLoading(btn, true);

    try {
        const data = await api('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ email, password })
        });

        authToken = data.access_token;
        currentUser = data.user;
        localStorage.setItem('splitease_token', authToken);
        localStorage.setItem('splitease_user', JSON.stringify(currentUser));

        showToast('Welcome back! 👋', 'success');
        enterApp();
    } catch (err) {
        showToast(err.message, 'error');
    } finally {
        setLoading(btn, false);
    }
}

async function handleRegister() {
    const username = document.getElementById('reg-username').value.trim();
    const displayName = document.getElementById('reg-displayname').value.trim();
    const email = document.getElementById('reg-email').value.trim();
    const password = document.getElementById('reg-password').value;
    const confirm = document.getElementById('reg-confirm').value;

    if (!username || !email || !password) {
        showToast('Please fill all required fields', 'error'); return;
    }
    if (username.length < 3) {
        showToast('Username must be at least 3 characters', 'error'); return;
    }
    if (password.length < 6) {
        showToast('Password must be at least 6 characters', 'error'); return;
    }
    if (password !== confirm) {
        showToast('Passwords don\'t match', 'error'); return;
    }

    const btn = document.getElementById('btn-register');
    setLoading(btn, true);

    try {
        const data = await api('/auth/register', {
            method: 'POST',
            body: JSON.stringify({ username, email, password, display_name: displayName || username })
        });

        authToken = data.access_token;
        currentUser = data.user;
        localStorage.setItem('splitease_token', authToken);
        localStorage.setItem('splitease_user', JSON.stringify(currentUser));

        showToast('Account created! 🎉', 'success');
        enterApp();
    } catch (err) {
        showToast(err.message, 'error');
    } finally {
        setLoading(btn, false);
    }
}

function handleLogout() {
    authToken = null;
    currentUser = null;
    localStorage.removeItem('splitease_token');
    localStorage.removeItem('splitease_user');
    showScreen('auth-screen');
    showToast('Logged out');
}

function setLoading(btn, loading) {
    const text = btn.querySelector('.btn-text');
    const loader = btn.querySelector('.btn-loader');
    if (loading) {
        if (text) text.style.display = 'none';
        if (loader) loader.classList.remove('hidden');
        btn.disabled = true;
    } else {
        if (text) text.style.display = '';
        if (loader) loader.classList.add('hidden');
        btn.disabled = false;
    }
}

// ============ ENTER APP ============
function enterApp() {
    showScreen('app-screen');
    document.getElementById('user-greeting').textContent =
        `Hi, ${currentUser?.display_name || currentUser?.username || 'User'}`;
    goToDashboard();
}

// ============ DASHBOARD ============
async function loadDashboard() {
    try {
        // Load groups
        const groupsData = await api('/groups');
        renderGroups(groupsData.groups);

        // Load overall balances
        const balances = await api('/balances');
        renderOverallBalances(balances);
    } catch (err) {
        console.error('Dashboard load error:', err);
    }
}

function renderGroups(groups) {
    const container = document.getElementById('groups-list');
    const emptyState = document.getElementById('no-groups');

    if (!groups || groups.length === 0) {
        container.innerHTML = '';
        container.appendChild(emptyState);
        emptyState.style.display = '';
        return;
    }

    const categoryConfig = {
        travel: { icon: 'flight', color: 'var(--cat-travel)', bg: 'rgba(236,64,122,0.12)' },
        home: { icon: 'home', color: 'var(--cat-rent)', bg: 'rgba(38,198,218,0.12)' },
        couple: { icon: 'favorite', color: 'var(--cat-entertainment)', bg: 'rgba(255,230,109,0.12)' },
        work: { icon: 'work', color: 'var(--cat-utilities)', bg: 'rgba(124,77,255,0.12)' },
        general: { icon: 'group', color: 'var(--primary)', bg: 'rgba(29,185,84,0.12)' },
        other: { icon: 'more_horiz', color: 'var(--cat-general)', bg: 'rgba(120,144,156,0.12)' }
    };

    container.innerHTML = groups.map(g => {
        const cat = categoryConfig[g.category] || categoryConfig.general;
        return `
            <div class="group-card glass-card" onclick="showGroupDetail(${g.id})">
                <div class="group-icon" style="background:${cat.bg}; color:${cat.color}">
                    <span class="material-icons-round">${cat.icon}</span>
                </div>
                <div class="group-info">
                    <div class="group-name">${escapeHtml(g.name)}</div>
                    <div class="group-desc">${escapeHtml(g.description || 'No description')}</div>
                    <div class="group-members-count">${g.member_count} member${g.member_count !== 1 ? 's' : ''}</div>
                </div>
                <span class="material-icons-round group-arrow">chevron_right</span>
            </div>`;
    }).join('');
}

function renderOverallBalances(data) {
    const fmt = n => '$' + Math.abs(n).toFixed(2);

    document.getElementById('total-owed').textContent = fmt(data.total_owed_to_you);
    document.getElementById('total-owe').textContent = fmt(data.total_you_owe);

    const net = data.net_balance;
    const netEl = document.getElementById('net-balance');
    const labelEl = document.getElementById('net-label');

    netEl.textContent = fmt(net);
    if (net > 0.01) {
        labelEl.textContent = 'You are owed overall';
        netEl.style.background = 'linear-gradient(135deg, #4ADE80, #06B6D4)';
    } else if (net < -0.01) {
        labelEl.textContent = 'You owe overall';
        netEl.style.background = 'linear-gradient(135deg, #EF4444, #F59E0B)';
    } else {
        labelEl.textContent = 'All settled up ✓';
        netEl.style.background = 'linear-gradient(135deg, #4ADE80, #06B6D4)';
    }
    netEl.style.webkitBackgroundClip = 'text';
    netEl.style.webkitTextFillColor = 'transparent';
    netEl.style.backgroundClip = 'text';
}

// ============ CREATE GROUP ============
function showCreateGroup() {
    document.getElementById('page-title').textContent = 'New Group';
    showView('view-create-group');
    document.getElementById('group-name').value = '';
    document.getElementById('group-desc').value = '';
}

async function handleCreateGroup() {
    const name = document.getElementById('group-name').value.trim();
    const desc = document.getElementById('group-desc').value.trim();
    const category = document.getElementById('group-category').value;

    if (!name) { showToast('Group name is required', 'error'); return; }

    try {
        await api('/groups', {
            method: 'POST',
            body: JSON.stringify({ name, description: desc || null, category })
        });
        showToast(`Group "${name}" created! 🎉`, 'success');
        goToDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ============ GROUP DETAIL ============
async function showGroupDetail(groupId) {
    currentGroupId = groupId;
    document.getElementById('page-title').textContent = 'Group';
    showView('view-group-detail');

    try {
        // Load group details
        const groupData = await api(`/groups/${groupId}`);
        const group = groupData.group;
        currentGroupMembers = group.members || [];

        document.getElementById('detail-group-name').textContent = group.name;
        document.getElementById('detail-members-text').textContent =
            `${group.member_count} member${group.member_count !== 1 ? 's' : ''} · ${
                currentGroupMembers.map(m => m.display_name || m.username).join(', ')
            }`;
        document.getElementById('page-title').textContent = group.name;

        // Load expenses
        const expData = await api(`/groups/${groupId}/expenses`);
        renderExpenses(expData.expenses);

        // Load balances
        const balData = await api(`/groups/${groupId}/balances`);
        renderGroupBalances(balData);

    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderExpenses(expenses) {
    const container = document.getElementById('expenses-list');
    const emptyEl = document.getElementById('no-expenses');

    if (!expenses || expenses.length === 0) {
        container.innerHTML = '';
        container.appendChild(emptyEl);
        emptyEl.style.display = '';
        return;
    }

    const catColors = {
        food: 'var(--cat-food)', transport: 'var(--cat-transport)',
        entertainment: 'var(--cat-entertainment)', shopping: 'var(--cat-shopping)',
        utilities: 'var(--cat-utilities)', rent: 'var(--cat-rent)',
        travel: 'var(--cat-travel)', general: 'var(--cat-general)'
    };

    container.innerHTML = expenses.map(e => `
        <div class="expense-card glass-card">
            <div class="expense-indicator" style="background:${catColors[e.category] || catColors.general}"></div>
            <div class="expense-info">
                <div class="expense-desc">${escapeHtml(e.description)}</div>
                <div class="expense-meta">
                    <span>Paid by ${escapeHtml(e.payer_name || 'Unknown')}</span>
                    <span class="expense-dot"></span>
                    <span>${capitalize(e.category)}</span>
                </div>
            </div>
            <div style="text-align:right">
                <div class="expense-amount">$${e.amount.toFixed(2)}</div>
                <span class="expense-split-badge">${e.split_type}</span>
            </div>
        </div>
    `).join('');
}

function renderGroupBalances(data) {
    document.getElementById('group-total-expenses').textContent = '$' + data.total_expenses.toFixed(2);

    const debtsContainer = document.getElementById('debts-list');
    if (data.simplified_debts.length === 0) {
        debtsContainer.innerHTML = `
            <div class="settled-text">
                <span class="material-icons-round">check_circle</span>
                All settled up!
            </div>`;
    } else {
        debtsContainer.innerHTML = data.simplified_debts.map(d => `
            <div class="debt-item">
                <span class="material-icons-round">swap_horiz</span>
                <span>${escapeHtml(d.from_user_name)} owes ${escapeHtml(d.to_user_name)} <strong>$${d.amount.toFixed(2)}</strong></span>
            </div>
        `).join('');
    }
}

// ============ ADD EXPENSE ============
function showAddExpense() {
    document.getElementById('page-title').textContent = 'Add Expense';
    showView('view-add-expense');
    document.getElementById('expense-amount').value = '';
    document.getElementById('expense-desc').value = '';
    document.getElementById('expense-notes').value = '';
}

async function handleAddExpense() {
    const amount = parseFloat(document.getElementById('expense-amount').value);
    const desc = document.getElementById('expense-desc').value.trim();
    const category = document.getElementById('expense-category').value;
    const splitType = document.getElementById('expense-split-type').value;
    const notes = document.getElementById('expense-notes').value.trim();

    if (!amount || amount <= 0) { showToast('Enter a valid amount', 'error'); return; }
    if (!desc) { showToast('Description is required', 'error'); return; }

    try {
        await api(`/groups/${currentGroupId}/expenses`, {
            method: 'POST',
            body: JSON.stringify({
                amount, description: desc, category,
                split_type: splitType,
                notes: notes || null
            })
        });
        showToast('Expense added! 💰', 'success');
        showGroupDetail(currentGroupId);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ============ ADD MEMBER MODAL ============
function showAddMemberModal() {
    document.getElementById('modal-overlay').classList.remove('hidden');
    document.getElementById('member-username').value = '';
    document.getElementById('member-username').focus();
}

function closeModal() {
    document.getElementById('modal-overlay').classList.add('hidden');
}

async function handleAddMember() {
    const username = document.getElementById('member-username').value.trim();
    if (!username) { showToast('Enter a username', 'error'); return; }

    try {
        await api(`/groups/${currentGroupId}/members`, {
            method: 'POST',
            body: JSON.stringify({ username })
        });
        closeModal();
        showToast('Member added! 👤', 'success');
        showGroupDetail(currentGroupId);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ============ UTILS ============
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function capitalize(s) {
    return s ? s.charAt(0).toUpperCase() + s.slice(1) : '';
}

// ============ INIT ============
document.addEventListener('DOMContentLoaded', () => {
    if (authToken && currentUser) {
        enterApp();
    } else {
        showScreen('auth-screen');
    }
});

// Enter key support for forms
document.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
        const loginForm = document.getElementById('login-form');
        const registerForm = document.getElementById('register-form');
        if (!loginForm.classList.contains('hidden')) handleLogin();
        else if (!registerForm.classList.contains('hidden')) handleRegister();
    }
});
