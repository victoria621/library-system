'use strict';

const state = { user: null, tab: 'dashboard', sort: {}, page: {} };
const $ = (selector) => document.querySelector(selector);

/** Экранирование пользовательских данных перед вставкой в HTML. */
function esc(value) {
    return String(value ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

async function api(method, url, body) {
    const options = { method, headers: {}, credentials: 'same-origin' };
    if (body !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }
    const response = await fetch(url, options);
    if (response.status === 204) return null;
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        if (response.status === 401 && state.user) { showLogin(); }
        const details = (data.details || []).length > 1 ? data.details.join('\n') : data.error;
        throw new Error(details || 'Ошибка ' + response.status);
    }
    return data;
}

function flash(text, ok = true) {
    const box = $('#message');
    box.textContent = text;
    box.className = 'message ' + (ok ? 'ok' : 'err');
    box.hidden = false;
    clearTimeout(flash.timer);
    flash.timer = setTimeout(() => { box.hidden = true; }, 5000);
}

function money(value) { return Number(value).toFixed(2) + ' BYN'; }
const STATUS = { ISSUED: 'Выдана', OVERDUE: 'Просрочена', RETURNED: 'Возвращена' };
const badge = (status) => `<span class="badge ${esc(status)}">${esc(STATUS[status] || status)}</span>`;

/* ---------- авторизация ---------- */
function showLogin() {
    state.user = null;
    $('#app-view').hidden = true;
    $('#login-view').hidden = false;
}

async function showApp(user) {
    state.user = user;
    $('#login-view').hidden = true;
    $('#app-view').hidden = false;
    $('#who').textContent = user.username + ' (' + (user.role === 'ADMIN' ? 'администратор' : 'библиотекарь') + ')';
    $('#nav-users').hidden = user.role !== 'ADMIN';
    switchTab('dashboard');
}

$('#login-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    const form = new FormData(event.target);
    try {
        const user = await api('POST', '/api/auth/login', { username: form.get('username'), password: form.get('password') });
        $('#login-error').textContent = '';
        event.target.reset();
        await showApp(user);
    } catch (e) {
        $('#login-error').textContent = e.message;
    }
});

$('#logout').addEventListener('click', async () => {
    await api('POST', '/api/auth/logout').catch(() => {});
    showLogin();
});

$('#nav').addEventListener('click', (event) => {
    if (event.target.dataset.tab) switchTab(event.target.dataset.tab);
});

function switchTab(tab) {
    state.tab = tab;
    document.querySelectorAll('#nav button').forEach((b) => b.classList.toggle('active', b.dataset.tab === tab));
    ({ dashboard: renderDashboard, books: renderBooks, readers: renderReaders, loans: renderLoans, reports: renderReports, users: renderUsers })[tab]();
}

/* ---------- диалог формы ---------- */
function openForm(title, fields, values, onSubmit) {
    $('#dialog-title').textContent = title;
    $('#dialog-fields').innerHTML = fields.map((f) => {
        const value = values[f.name] ?? '';
        const input = f.options
            ? `<select name="${f.name}">${f.options.map((o) => `<option value="${esc(o.value)}" ${String(o.value) === String(value) ? 'selected' : ''}>${esc(o.label)}</option>`).join('')}</select>`
            : `<input name="${f.name}" type="${f.type || 'text'}" value="${esc(value)}" ${f.required === false ? '' : 'required'}>`;
        return `<label>${esc(f.label)}${input}</label>`;
    }).join('');
    $('#dialog-error').textContent = '';
    const dialog = $('#dialog');
    const form = $('#dialog-form');
    form.onsubmit = async (event) => {
        event.preventDefault();
        const data = {};
        fields.forEach((f) => {
            const raw = form.elements[f.name].value;
            data[f.name] = f.type === 'number' ? Number(raw) : raw;
        });
        try {
            await onSubmit(data);
            dialog.close();
        } catch (e) {
            $('#dialog-error').textContent = e.message;
        }
    };
    $('#dialog-cancel').onclick = () => dialog.close();
    dialog.showModal();
}

function pager(key, result, rerender) {
    const pages = Math.max(1, Math.ceil(result.total / result.size));
    const box = document.createElement('div');
    box.className = 'pager';
    box.innerHTML = `<button ${result.page <= 1 ? 'disabled' : ''} data-d="-1">←</button>
        <span>Страница ${result.page} из ${pages} (всего: ${result.total})</span>
        <button ${result.page >= pages ? 'disabled' : ''} data-d="1">→</button>`;
    box.onclick = (event) => {
        const d = Number(event.target.dataset.d);
        if (d) { state.page[key] = result.page + d; rerender(); }
    };
    return box;
}

function sortHeader(key, column, label) {
    const current = state.sort[key] || {};
    const arrow = current.column === column ? (current.asc ? ' ▲' : ' ▼') : '';
    return `<th class="sortable" data-sort="${column}">${esc(label)}${arrow}</th>`;
}

function bindSort(key, root, rerender) {
    root.querySelectorAll('th.sortable').forEach((th) => th.addEventListener('click', () => {
        const cur = state.sort[key] || {};
        state.sort[key] = { column: th.dataset.sort, asc: cur.column === th.dataset.sort ? !cur.asc : true };
        rerender();
    }));
}

function sortQuery(key) {
    const s = state.sort[key];
    return s ? `&sort=${s.column}&dir=${s.asc ? 'asc' : 'desc'}` : '';
}

const isAdmin = () => state.user.role === 'ADMIN';

/* ---------- обзор ---------- */
async function renderDashboard() {
    const s = await api('GET', '/api/reports/dashboard');
    $('#content').innerHTML = `<h2>Обзор фонда</h2><div class="stats">
        <div class="card stat"><b>${s.titles}</b>наименований книг</div>
        <div class="card stat"><b>${s.availableCopies} / ${s.totalCopies}</b>экземпляров в наличии</div>
        <div class="card stat"><b>${s.activeLoans}</b>книг на руках</div>
        <div class="card stat"><b style="color:var(--danger)">${s.overdueLoans}</b>просроченных выдач</div>
        <div class="card stat"><b>${s.readers}</b>читателей в картотеке</div></div>`;
}

/* ---------- книги ---------- */
async function renderBooks() {
    const genres = await api('GET', '/api/books/genres');
    const root = $('#content');
    const filters = state.filters?.books || { q: '', genre: '', available: false };
    root.innerHTML = `<h2>Каталог книг</h2>
        <div class="toolbar">
            <input class="grow" id="b-q" placeholder="Поиск: название, автор, ISBN" value="${esc(filters.q)}">
            <select id="b-genre"><option value="">Все жанры</option>${genres.map((g) => `<option ${g === filters.genre ? 'selected' : ''}>${esc(g)}</option>`).join('')}</select>
            <label style="margin:0"><input type="checkbox" id="b-av" style="width:auto" ${filters.available ? 'checked' : ''}> только в наличии</label>
            <button id="b-add" class="primary">+ Добавить книгу</button>
        </div><div id="b-table"></div>`;
    const reload = () => {
        state.filters = { ...state.filters, books: { q: $('#b-q').value, genre: $('#b-genre').value, available: $('#b-av').checked } };
        loadBooks();
    };
    $('#b-q').addEventListener('input', () => { state.page.books = 1; debounce(reload); });
    $('#b-genre').addEventListener('change', () => { state.page.books = 1; reload(); });
    $('#b-av').addEventListener('change', () => { state.page.books = 1; reload(); });
    $('#b-add').addEventListener('click', () => bookForm(null));
    loadBooks();
}

let debounceTimer;
function debounce(fn) { clearTimeout(debounceTimer); debounceTimer = setTimeout(fn, 300); }

async function loadBooks() {
    const f = state.filters?.books || { q: '', genre: '', available: false };
    const page = state.page.books || 1;
    const result = await api('GET', `/api/books?q=${encodeURIComponent(f.q)}&genre=${encodeURIComponent(f.genre)}&available=${f.available}&page=${page}&size=10${sortQuery('books')}`);
    const holder = $('#b-table');
    holder.innerHTML = `<table><thead><tr>
        ${sortHeader('books', 'title', 'Название')}${sortHeader('books', 'author', 'Автор')}
        ${sortHeader('books', 'genre', 'Жанр')}${sortHeader('books', 'year', 'Год')}<th>ISBN</th>
        ${sortHeader('books', 'available', 'В наличии')}<th></th></tr></thead><tbody>
        ${result.items.map((b) => `<tr><td>${esc(b.title)}</td><td>${esc(b.authorName)}</td><td>${esc(b.genre)}</td>
            <td>${b.publishYear}</td><td>${esc(b.isbn)}</td><td>${b.availableCopies} / ${b.totalCopies}</td>
            <td class="actions"><button data-edit="${b.id}">Изменить</button>
            ${isAdmin() ? `<button class="danger" data-del="${b.id}">Удалить</button>` : ''}</td></tr>`).join('')
            || '<tr><td colspan="7" class="muted">Ничего не найдено</td></tr>'}</tbody></table>`;
    holder.appendChild(pager('books', result, loadBooks));
    bindSort('books', holder, loadBooks);
    holder.querySelectorAll('[data-edit]').forEach((btn) => btn.addEventListener('click', () => bookForm(result.items.find((b) => b.id == btn.dataset.edit))));
    holder.querySelectorAll('[data-del]').forEach((btn) => btn.addEventListener('click', async () => {
        if (!confirm('Удалить книгу?')) return;
        try { await api('DELETE', '/api/books/' + btn.dataset.del); flash('Книга удалена'); loadBooks(); } catch (e) { flash(e.message, false); }
    }));
}

function bookForm(book) {
    openForm(book ? 'Изменить книгу' : 'Новая книга', [
        { name: 'isbn', label: 'ISBN-13 (например, 978-985-001-037-7)' },
        { name: 'title', label: 'Название' },
        { name: 'authorName', label: 'Автор (ФИО)' },
        { name: 'genre', label: 'Жанр' },
        { name: 'publishYear', label: 'Год издания', type: 'number' },
        { name: 'totalCopies', label: 'Количество экземпляров', type: 'number' },
    ], book || { publishYear: new Date().getFullYear(), totalCopies: 1 }, async (data) => {
        await api(book ? 'PUT' : 'POST', '/api/books' + (book ? '/' + book.id : ''), data);
        flash(book ? 'Книга обновлена' : 'Книга добавлена');
        loadBooks();
    });
}

/* ---------- читатели ---------- */
async function renderReaders() {
    const root = $('#content');
    root.innerHTML = `<h2>Картотека читателей</h2>
        <div class="toolbar">
            <input class="grow" id="r-q" placeholder="Поиск: ФИО, номер билета, телефон">
            <input id="r-group" placeholder="Группа">
            <button id="r-add" class="primary">+ Добавить читателя</button>
        </div><div id="r-table"></div>`;
    const reload = () => { state.page.readers = 1; loadReaders(); };
    $('#r-q').addEventListener('input', () => debounce(reload));
    $('#r-group').addEventListener('input', () => debounce(reload));
    $('#r-add').addEventListener('click', () => readerForm(null));
    loadReaders();
}

async function loadReaders() {
    const page = state.page.readers || 1;
    const result = await api('GET', `/api/readers?q=${encodeURIComponent($('#r-q').value)}&group=${encodeURIComponent($('#r-group').value)}&page=${page}&size=10${sortQuery('readers')}`);
    const holder = $('#r-table');
    holder.innerHTML = `<table><thead><tr>${sortHeader('readers', 'name', 'ФИО')}${sortHeader('readers', 'card', '№ билета')}
        ${sortHeader('readers', 'group', 'Группа')}<th>Телефон</th>${sortHeader('readers', 'registered', 'Регистрация')}<th></th></tr></thead><tbody>
        ${result.items.map((r) => `<tr><td>${esc(r.fullName)}</td><td>${esc(r.cardNumber)}</td><td>${esc(r.studentGroup)}</td>
            <td>${esc(r.phone)}</td><td>${esc(r.registeredAt)}</td>
            <td class="actions"><button data-hist="${r.id}">Выдачи</button><button data-edit="${r.id}">Изменить</button>
            ${isAdmin() ? `<button class="danger" data-del="${r.id}">Удалить</button>` : ''}</td></tr>`).join('')
            || '<tr><td colspan="6" class="muted">Ничего не найдено</td></tr>'}</tbody></table>`;
    holder.appendChild(pager('readers', result, loadReaders));
    bindSort('readers', holder, loadReaders);
    holder.querySelectorAll('[data-edit]').forEach((btn) => btn.addEventListener('click', () => readerForm(result.items.find((r) => r.id == btn.dataset.edit))));
    holder.querySelectorAll('[data-hist]').forEach((btn) => btn.addEventListener('click', () => { state.loanReader = btn.dataset.hist; switchTab('loans'); }));
    holder.querySelectorAll('[data-del]').forEach((btn) => btn.addEventListener('click', async () => {
        if (!confirm('Удалить читателя?')) return;
        try { await api('DELETE', '/api/readers/' + btn.dataset.del); flash('Читатель удалён'); loadReaders(); } catch (e) { flash(e.message, false); }
    }));
}

function readerForm(reader) {
    openForm(reader ? 'Изменить читателя' : 'Новый читатель', [
        { name: 'fullName', label: 'ФИО' },
        { name: 'cardNumber', label: 'Номер читательского билета (8 цифр)' },
        { name: 'studentGroup', label: 'Группа' },
        { name: 'phone', label: 'Телефон (+375291234567)' },
    ], reader || {}, async (data) => {
        await api(reader ? 'PUT' : 'POST', '/api/readers' + (reader ? '/' + reader.id : ''), data);
        flash(reader ? 'Данные читателя обновлены' : 'Читатель зарегистрирован');
        loadReaders();
    });
}

/* ---------- журнал выдачи ---------- */
async function renderLoans() {
    const root = $('#content');
    const readerFilter = state.loanReader ? `&readerId=${state.loanReader}` : '';
    root.innerHTML = `<h2>Журнал выдачи</h2>
        <div class="toolbar">
            <input class="grow" id="l-q" placeholder="Поиск: книга, читатель, № билета">
            <select id="l-status"><option value="">Все статусы</option><option value="ISSUED">Выданные</option>
                <option value="OVERDUE">Просроченные</option><option value="RETURNED">Возвращённые</option></select>
            <label style="margin:0">с <input type="date" id="l-from"></label>
            <label style="margin:0">по <input type="date" id="l-to"></label>
            <button id="l-issue" class="primary">+ Выдать книгу</button>
        </div>${state.loanReader ? '<p class="muted">Фильтр по читателю включён. <button id="l-clear">Сбросить</button></p>' : ''}
        <div id="l-table"></div>`;
    const reload = () => { state.page.loans = 1; loadLoans(); };
    $('#l-q').addEventListener('input', () => debounce(reload));
    ['#l-status', '#l-from', '#l-to'].forEach((s) => $(s).addEventListener('change', reload));
    $('#l-issue').addEventListener('click', issueForm);
    if ($('#l-clear')) $('#l-clear').addEventListener('click', () => { state.loanReader = null; renderLoans(); });
    loadLoans();
}

async function loadLoans() {
    const page = state.page.loans || 1;
    let url = `/api/loans?q=${encodeURIComponent($('#l-q').value)}&status=${$('#l-status').value}&page=${page}&size=10${sortQuery('loans')}`;
    if ($('#l-from').value) url += '&from=' + $('#l-from').value;
    if ($('#l-to').value) url += '&to=' + $('#l-to').value;
    if (state.loanReader) url += '&readerId=' + state.loanReader;
    const result = await api('GET', url);
    const holder = $('#l-table');
    holder.innerHTML = `<table><thead><tr>${sortHeader('loans', 'book', 'Книга')}${sortHeader('loans', 'reader', 'Читатель')}
        ${sortHeader('loans', 'issue', 'Выдана')}${sortHeader('loans', 'due', 'Вернуть до')}<th>Возвращена</th>
        ${sortHeader('loans', 'status', 'Статус')}<th>Штраф</th><th></th></tr></thead><tbody>
        ${result.items.map((l) => `<tr><td>${esc(l.bookTitle)}</td><td>${esc(l.readerName)}<br><small class="muted">${esc(l.cardNumber)}</small></td>
            <td>${esc(l.issueDate)}</td><td>${esc(l.dueDate)}${l.overdueDays > 0 ? `<br><small class="error">просрочка ${l.overdueDays} дн.</small>` : ''}</td>
            <td>${esc(l.returnDate || '—')}</td><td>${badge(l.status)}</td><td>${money(l.currentFine)}</td>
            <td class="actions">${l.status !== 'RETURNED' ? `<button data-ret="${l.id}">Принять</button>` : ''}</td></tr>`).join('')
            || '<tr><td colspan="8" class="muted">Записей нет</td></tr>'}</tbody></table>`;
    holder.appendChild(pager('loans', result, loadLoans));
    bindSort('loans', holder, loadLoans);
    holder.querySelectorAll('[data-ret]').forEach((btn) => btn.addEventListener('click', async () => {
        try {
            const loan = await api('POST', `/api/loans/${btn.dataset.ret}/return`);
            flash('Книга принята. Штраф: ' + money(loan.fine));
            loadLoans();
        } catch (e) { flash(e.message, false); }
    }));
}

async function issueForm() {
    const [books, readers] = await Promise.all([
        api('GET', '/api/books?available=true&size=200&sort=title'),
        api('GET', '/api/readers?size=200&sort=name'),
    ]);
    openForm('Выдача книги', [
        { name: 'bookId', label: 'Книга', options: books.items.map((b) => ({ value: b.id, label: `${b.title} (${b.authorName}), в наличии: ${b.availableCopies}` })) },
        { name: 'readerId', label: 'Читатель', options: readers.items.map((r) => ({ value: r.id, label: `${r.fullName} (${r.cardNumber})` })) },
        { name: 'days', label: 'Срок выдачи, дней (0 — по умолчанию)', type: 'number' },
    ], { days: 0 }, async (data) => {
        data.bookId = Number(data.bookId);
        data.readerId = Number(data.readerId);
        const loan = await api('POST', '/api/loans', data);
        flash('Книга выдана. Вернуть до ' + loan.dueDate);
        loadLoans();
    });
}

/* ---------- отчёты ---------- */
async function renderReports() {
    const [popular, overdue, readers] = await Promise.all([
        api('GET', '/api/reports/popular?days=365&limit=10'),
        api('GET', '/api/reports/overdue'),
        api('GET', '/api/reports/readers?min=1'),
    ]);
    $('#content').innerHTML = `<h2>Аналитические отчёты</h2>
        <h3>Самые популярные книги за год <a href="/api/reports/popular?format=csv&days=365&limit=10"><button>Экспорт CSV</button></a></h3>
        <table><thead><tr><th>Название</th><th>Автор</th><th>Выдач</th></tr></thead><tbody>
        ${popular.map((r) => `<tr><td>${esc(r.title)}</td><td>${esc(r.authorName)}</td><td>${r.loansCount}</td></tr>`).join('') || '<tr><td colspan="3" class="muted">Нет данных</td></tr>'}</tbody></table>
        <h3>Должники (просроченные книги) <a href="/api/reports/overdue?format=csv"><button>Экспорт CSV</button></a></h3>
        <table><thead><tr><th>Книга</th><th>Читатель</th><th>Телефон</th><th>Срок</th><th>Дней</th><th>Штраф</th></tr></thead><tbody>
        ${overdue.map((r) => `<tr><td>${esc(r.bookTitle)}</td><td>${esc(r.readerName)} (${esc(r.cardNumber)})</td><td>${esc(r.phone)}</td><td>${esc(r.dueDate)}</td><td>${r.overdueDays}</td><td>${money(r.estimatedFine)}</td></tr>`).join('') || '<tr><td colspan="6" class="muted">Должников нет</td></tr>'}</tbody></table>
        <h3>Активность читателей <a href="/api/reports/readers?format=csv&min=1"><button>Экспорт CSV</button></a></h3>
        <table><thead><tr><th>Читатель</th><th>Группа</th><th>Всего выдач</th><th>На руках</th><th>Штрафы</th></tr></thead><tbody>
        ${readers.map((r) => `<tr><td>${esc(r.fullName)} (${esc(r.cardNumber)})</td><td>${esc(r.studentGroup)}</td><td>${r.totalLoans}</td><td>${r.activeLoans}</td><td>${money(r.totalFines)}</td></tr>`).join('') || '<tr><td colspan="5" class="muted">Нет данных</td></tr>'}</tbody></table>`;
}

/* ---------- пользователи ---------- */
async function renderUsers() {
    const users = await api('GET', '/api/users');
    $('#content').innerHTML = `<h2>Пользователи системы</h2>
        <div class="toolbar"><button id="u-add" class="primary">+ Добавить пользователя</button></div>
        <table><thead><tr><th>Логин</th><th>Роль</th><th>Создан</th><th></th></tr></thead><tbody>
        ${users.map((u) => `<tr><td>${esc(u.username)}</td><td>${u.role === 'ADMIN' ? 'Администратор' : 'Библиотекарь'}</td><td>${esc(u.createdAt)}</td>
            <td class="actions"><button class="danger" data-del="${u.id}">Удалить</button></td></tr>`).join('')}</tbody></table>`;
    $('#u-add').addEventListener('click', () => openForm('Новый пользователь', [
        { name: 'username', label: 'Логин' },
        { name: 'password', label: 'Пароль (от 8 символов, буквы и цифры)', type: 'password' },
        { name: 'role', label: 'Роль', options: [{ value: 'LIBRARIAN', label: 'Библиотекарь' }, { value: 'ADMIN', label: 'Администратор' }] },
    ], { role: 'LIBRARIAN' }, async (data) => { await api('POST', '/api/users', data); flash('Пользователь создан'); renderUsers(); }));
    document.querySelectorAll('[data-del]').forEach((btn) => btn.addEventListener('click', async () => {
        if (!confirm('Удалить пользователя?')) return;
        try { await api('DELETE', '/api/users/' + btn.dataset.del); flash('Пользователь удалён'); renderUsers(); } catch (e) { flash(e.message, false); }
    }));
}

/* ---------- запуск ---------- */
(async () => {
    try { await showApp(await api('GET', '/api/auth/me')); } catch (e) { showLogin(); }
})();
