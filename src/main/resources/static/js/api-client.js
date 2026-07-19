// GearShop API helper - dùng chung cho toàn bộ frontend Thymeleaf
const API_BASE = window.API_BASE || '';

function getJwtToken() {
    return localStorage.getItem('jwtToken') || localStorage.getItem('token') || '';
}

function authHeaders(extra = {}) {
    const token = getJwtToken();
    return {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': 'Bearer ' + token } : {}),
        ...extra
    };
}

async function apiRequest(path, options = {}) {
    const response = await fetch(API_BASE + path, {
        ...options,
        headers: authHeaders(options.headers || {})
    });

    const contentType = response.headers.get('content-type') || '';
    const body = contentType.includes('application/json')
        ? await response.json().catch(() => null)
        : await response.text().catch(() => '');

    if (!response.ok) {
        const message = (body && (body.message || body.error)) || body || ('HTTP ' + response.status);
        throw new Error(message);
    }
    return body;
}

function requireLogin() {
    if (!getJwtToken()) {
        if (typeof showToast === 'function') showToast('⚠️ Vui lòng đăng nhập trước!', 'warning');
        setTimeout(() => window.location.href = '/login', 600);
        return false;
    }
    return true;
}

function getCurrentUserId() {
    const id = Number(localStorage.getItem('userId') || '0');
    return id > 0 ? id : 1; // fallback cho dữ liệu test cũ của WebController
}

function saveLoginData(data) {
    const token = typeof data === 'string' ? data : (data.token || data.accessToken || data.jwt);
    if (!token) throw new Error('Backend chưa trả token/accessToken/jwt');

    localStorage.setItem('jwtToken', token);

    if (typeof data === 'object') {
        if (data.userId) localStorage.setItem('userId', data.userId);
        if (data.username) localStorage.setItem('username', data.username);
        if (data.role) localStorage.setItem('role', data.role);
        localStorage.setItem('currentUser', JSON.stringify(data.user || data));
    }
    
}
