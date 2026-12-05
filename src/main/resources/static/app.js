// Einfaches Frontend für die Web-Shop-API.
// Das JWT wird im localStorage gespeichert und bei geschützten Anfragen mitgeschickt.

const TOKEN_KEY = 'webshop.token';
const USER_KEY = 'webshop.user';

const $ = (id) => document.getElementById(id);
const priceFormat = new Intl.NumberFormat('de-DE', { style: 'currency', currency: 'EUR' });

function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

function getUser() {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
}

function isAdmin() {
    const user = getUser();
    return user !== null && user.role === 'ADMIN';
}

function showMessage(text, isError = false) {
    const box = $('message');
    box.textContent = text;
    box.className = 'message ' + (isError ? 'error' : 'success');
    clearTimeout(showMessage.timer);
    showMessage.timer = setTimeout(() => box.classList.add('hidden'), 4000);
}

// Zentrale Funktion für alle API-Aufrufe
async function api(path, options = {}) {
    const headers = { ...(options.headers || {}) };
    if (options.body !== undefined) {
        headers['Content-Type'] = 'application/json';
    }
    const token = getToken();
    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    const response = await fetch(path, {
        ...options,
        headers,
        body: options.body !== undefined ? JSON.stringify(options.body) : undefined
    });

    if (response.status === 401 && token) {
        // Token abgelaufen oder ungültig
        logout(false);
    }

    const text = await response.text();
    const data = text ? JSON.parse(text) : null;

    if (!response.ok) {
        const errors = data && data.errors ? data.errors.join(' ') : 'Fehler ' + response.status;
        throw new Error(errors);
    }
    return data;
}

function updateUi() {
    const user = getUser();
    $('userInfo').textContent = user ? `Eingeloggt als ${user.username} (${user.role})` : 'Nicht eingeloggt';
    $('logoutBtn').classList.toggle('hidden', !user);
    $('authSection').classList.toggle('hidden', !!user);
    document.querySelectorAll('.admin-only').forEach((el) => el.classList.toggle('hidden', !isAdmin()));
}

function logout(showInfo = true) {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    resetProductForm();
    updateUi();
    loadProducts();
    if (showInfo) {
        showMessage('Du bist ausgeloggt.');
    }
}

async function loadProducts(query = '') {
    const path = query ? '/api/products/search?name=' + encodeURIComponent(query) : '/api/products';
    try {
        const products = await api(path);
        renderProducts(products);
    } catch (e) {
        showMessage(e.message, true);
    }
}

function renderProducts(products) {
    const tbody = $('productTable');
    tbody.innerHTML = '';
    $('emptyHint').classList.toggle('hidden', products.length > 0);

    products.forEach((p) => {
        const tr = document.createElement('tr');

        const name = document.createElement('td');
        name.textContent = p.name;
        const desc = document.createElement('td');
        desc.textContent = p.description || '–';
        const price = document.createElement('td');
        price.className = 'num';
        price.textContent = priceFormat.format(p.price);
        tr.append(name, desc, price);

        if (isAdmin()) {
            const actions = document.createElement('td');
            const edit = document.createElement('button');
            edit.type = 'button';
            edit.className = 'small secondary';
            edit.textContent = 'Bearbeiten';
            edit.addEventListener('click', () => startEdit(p));
            const del = document.createElement('button');
            del.type = 'button';
            del.className = 'small danger';
            del.textContent = 'Löschen';
            del.addEventListener('click', () => deleteProduct(p));
            actions.append(edit, del);
            tr.append(actions);
        }
        tbody.append(tr);
    });
}

function startEdit(product) {
    $('prodId').value = product.id;
    $('prodName').value = product.name;
    $('prodDesc').value = product.description || '';
    $('prodPrice').value = product.price;
    $('productFormTitle').textContent = 'Produkt bearbeiten';
    $('cancelEdit').classList.remove('hidden');
    $('productSection').scrollIntoView({ behavior: 'smooth' });
}

function resetProductForm() {
    $('productForm').reset();
    $('prodId').value = '';
    $('productFormTitle').textContent = 'Neues Produkt';
    $('cancelEdit').classList.add('hidden');
}

async function deleteProduct(product) {
    // Bewusst ohne Browser-Dialog: zweiter Klick innerhalb von 3 Sekunden bestätigt das Löschen.
    if (deleteProduct.pending !== product.id) {
        deleteProduct.pending = product.id;
        showMessage(`Zum Löschen von "${product.name}" noch einmal auf „Löschen“ klicken.`);
        setTimeout(() => { deleteProduct.pending = null; }, 3000);
        return;
    }
    deleteProduct.pending = null;
    try {
        await api('/api/products/' + product.id, { method: 'DELETE' });
        showMessage('Produkt gelöscht.');
        loadProducts($('searchInput').value.trim());
    } catch (e) {
        showMessage(e.message, true);
    }
}

// ---------- Event-Handler ----------

document.querySelectorAll('.tab').forEach((tab) => {
    tab.addEventListener('click', () => {
        document.querySelectorAll('.tab').forEach((t) => t.classList.toggle('active', t === tab));
        $('loginForm').classList.toggle('hidden', tab.dataset.tab !== 'loginForm');
        $('registerForm').classList.toggle('hidden', tab.dataset.tab !== 'registerForm');
    });
});

$('registerForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
        await api('/api/register', {
            method: 'POST',
            body: { username: $('regUser').value.trim(), password: $('regPass').value }
        });
        showMessage('Registrierung erfolgreich – bitte jetzt einloggen.');
        $('logUser').value = $('regUser').value.trim();
        $('registerForm').reset();
        document.querySelector('[data-tab="loginForm"]').click();
    } catch (err) {
        showMessage(err.message, true);
    }
});

$('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
        const res = await api('/api/login', {
            method: 'POST',
            body: { username: $('logUser').value.trim(), password: $('logPass').value }
        });
        localStorage.setItem(TOKEN_KEY, res.token);
        localStorage.setItem(USER_KEY, JSON.stringify({ username: res.username, role: res.role }));
        $('loginForm').reset();
        updateUi();
        loadProducts();
        showMessage(`Willkommen, ${res.username}!`);
    } catch (err) {
        showMessage(err.message, true);
    }
});

$('logoutBtn').addEventListener('click', () => logout());

$('searchForm').addEventListener('submit', (e) => {
    e.preventDefault();
    loadProducts($('searchInput').value.trim());
});

$('productForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = $('prodId').value;
    const body = {
        name: $('prodName').value.trim(),
        description: $('prodDesc').value.trim(),
        price: parseFloat($('prodPrice').value)
    };
    try {
        if (id) {
            await api('/api/products/' + id, { method: 'PUT', body });
            showMessage('Produkt aktualisiert.');
        } else {
            await api('/api/products', { method: 'POST', body });
            showMessage('Produkt gespeichert.');
        }
        resetProductForm();
        loadProducts($('searchInput').value.trim());
    } catch (err) {
        showMessage(err.message, true);
    }
});

$('cancelEdit').addEventListener('click', resetProductForm);

// Start
updateUi();
loadProducts();
