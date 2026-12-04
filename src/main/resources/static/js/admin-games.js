/*
 * Pantalla CRUD de juegos (admin/games-admin.html).
 * Habla con la API REST /api/admin/games mediante fetch (AJAX), sin recargar la página:
 *   READ   → GET    /api/admin/games?q=&genreId=&plataforma=&sort=&dir=&page=&size=
 *   CREATE → POST   /api/admin/games
 *   UPDATE → PUT    /api/admin/games/{id}
 *   DELETE → DELETE /api/admin/games/{id}
 * Todo el texto que llega del servidor se pinta con textContent (nunca innerHTML) para evitar XSS.
 */
(() => {
    'use strict';

    const root = document.getElementById('admin-games');
    if (!root) return;

    const API = root.dataset.api;
    const DETAIL_URL = root.dataset.detailUrl;
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

    // ------------------------------------------------------------------
    // Estado del listado (se refleja en la URL para poder recargar o compartir el enlace)
    // ------------------------------------------------------------------
    const params = new URLSearchParams(location.search);
    const state = {
        q: params.get('q') || '',
        genreId: params.get('genreId') || '',
        plataforma: params.get('plataforma') || '',
        sort: params.get('sort') || 'titulo',
        dir: params.get('dir') === 'desc' ? 'desc' : 'asc',
        page: Math.max(parseInt(params.get('page') || '0', 10) || 0, 0),
        size: parseInt(params.get('size') || '10', 10) || 10
    };

    // Elementos de la página
    const $ = (sel, ctx = document) => ctx.querySelector(sel);
    const tbody = $('#games-body');
    const totalLabel = $('#total-label');
    const rangeLabel = $('#range-label');
    const pagination = $('#pagination');
    const filters = $('#filters');
    const fQ = $('#f-q');
    const fGenre = $('#f-genre');
    const fPlatform = $('#f-platform');
    const fSize = $('#f-size');

    const gameModalEl = $('#game-modal');
    const gameModal = new bootstrap.Modal(gameModalEl);
    const form = $('#game-form');
    const formAlert = $('#form-alert');
    const btnSave = $('#btn-save');
    const coverPreview = $('#cover-preview');
    const descCount = $('#g-descripcion-count');

    const deleteModal = new bootstrap.Modal($('#delete-modal'));
    const btnConfirmDelete = $('#btn-confirm-delete');

    let currentPage = null;       // última respuesta del listado
    let gameToDelete = null;      // juego pendiente de confirmar el borrado
    let highlightId = null;       // fila a resaltar tras guardar
    let listRequest = 0;          // para descartar respuestas antiguas si llegan desordenadas

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    /** fetch con JSON y token CSRF. Lanza ApiError si la respuesta no es 2xx. */
    async function api(url, options = {}) {
        const headers = { 'Accept': 'application/json', ...(options.headers || {}) };
        if (options.body !== undefined) headers['Content-Type'] = 'application/json';
        if (csrfToken && csrfHeader && options.method && options.method !== 'GET') {
            headers[csrfHeader] = csrfToken;
        }
        const response = await fetch(url, {
            ...options,
            headers,
            body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
            credentials: 'same-origin'
        });
        if (response.status === 204) return null;

        let data = null;
        const type = response.headers.get('Content-Type') || '';
        if (type.includes('application/json')) data = await response.json();

        if (!response.ok) {
            let message = data?.message;
            if (response.status === 401) message = 'Tu sesión ha caducado. Vuelve a iniciar sesión.';
            if (response.status === 403) message = 'No tienes permiso para hacer esto (o la sesión ha caducado). Recarga la página.';
            throw new ApiError(response.status, message || 'Error inesperado del servidor.', data?.errors || {});
        }
        return data;
    }

    class ApiError extends Error {
        constructor(status, message, errors) {
            super(message);
            this.status = status;
            this.errors = errors;
        }
    }

    /** Crea un elemento con clases y texto. */
    function el(tag, className, text) {
        const node = document.createElement(tag);
        if (className) node.className = className;
        if (text !== undefined && text !== null) node.textContent = text;
        return node;
    }

    function debounce(fn, ms) {
        let t;
        return (...args) => {
            clearTimeout(t);
            t = setTimeout(() => fn(...args), ms);
        };
    }

    const dateFormat = new Intl.DateTimeFormat('es-ES', { day: '2-digit', month: '2-digit', year: 'numeric' });
    function formatDate(iso) {
        if (!iso) return '—';
        const [y, m, d] = iso.split('-').map(Number);
        return dateFormat.format(new Date(y, m - 1, d));
    }

    /** Mensaje flotante de confirmación (success) o error (danger). */
    function toast(message, type = 'success') {
        const box = el('div', `toast align-items-center text-bg-${type} border-0`);
        box.setAttribute('role', type === 'danger' ? 'alert' : 'status');
        const flex = el('div', 'd-flex');
        flex.append(el('div', 'toast-body', message));
        const close = el('button', 'btn-close btn-close-white me-2 m-auto');
        close.type = 'button';
        close.setAttribute('data-bs-dismiss', 'toast');
        close.setAttribute('aria-label', 'Cerrar');
        flex.append(close);
        box.append(flex);
        $('#toasts').append(box);
        const t = new bootstrap.Toast(box, { delay: type === 'danger' ? 6000 : 3500 });
        box.addEventListener('hidden.bs.toast', () => box.remove());
        t.show();
    }

    function setLoading(button, loading) {
        button.disabled = loading;
        button.querySelector('.spinner-border')?.classList.toggle('d-none', !loading);
    }

    // ------------------------------------------------------------------
    // READ: listado
    // ------------------------------------------------------------------

    function syncUrl() {
        const p = new URLSearchParams();
        if (state.q) p.set('q', state.q);
        if (state.genreId) p.set('genreId', state.genreId);
        if (state.plataforma) p.set('plataforma', state.plataforma);
        if (state.sort !== 'titulo') p.set('sort', state.sort);
        if (state.dir !== 'asc') p.set('dir', state.dir);
        if (state.page > 0) p.set('page', state.page);
        if (state.size !== 10) p.set('size', state.size);
        const qs = p.toString();
        history.replaceState(null, '', location.pathname + (qs ? '?' + qs : ''));
    }

    async function loadGames() {
        const requestId = ++listRequest;
        syncUrl();
        tbody.setAttribute('aria-busy', 'true');
        const p = new URLSearchParams({
            q: state.q, sort: state.sort, dir: state.dir, page: state.page, size: state.size
        });
        if (state.genreId) p.set('genreId', state.genreId);
        if (state.plataforma) p.set('plataforma', state.plataforma);

        try {
            const data = await api(`${API}?${p}`);
            if (requestId !== listRequest) return;  // llegó otra respuesta más reciente

            // Si se borró el último juego de la última página, volver a la anterior
            if (data.content.length === 0 && data.page > 0 && data.totalPages > 0) {
                state.page = data.totalPages - 1;
                return loadGames();
            }
            currentPage = data;
            renderTable(data);
            renderPagination(data);
            renderSortHeaders();
        } catch (e) {
            if (requestId !== listRequest) return;
            tbody.replaceChildren(messageRow(e.message, 'text-danger'));
            totalLabel.textContent = 'Error al cargar';
            rangeLabel.textContent = '';
            pagination.replaceChildren();
        } finally {
            tbody.removeAttribute('aria-busy');
        }
    }

    function messageRow(text, className = 'text-secondary') {
        const tr = el('tr');
        const td = el('td', `text-center py-5 ${className}`, text);
        td.colSpan = 6;
        tr.append(td);
        return tr;
    }

    function hasFilters() {
        return Boolean(state.q || state.genreId || state.plataforma);
    }

    function renderTable(data) {
        const n = data.totalElements;
        totalLabel.textContent = n === 1 ? '1 juego' : `${n} juegos`;
        if (hasFilters()) totalLabel.textContent += ' con los filtros aplicados';

        if (data.content.length === 0) {
            tbody.replaceChildren(messageRow(hasFilters()
                ? 'Ningún juego coincide con la búsqueda. Prueba a cambiar los filtros.'
                : 'Todavía no hay juegos. Pulsa «Nuevo juego» para añadir el primero.'));
            rangeLabel.textContent = '';
            return;
        }

        const rows = data.content.map(game => {
            const tr = el('tr');
            tr.dataset.id = game.id;
            if (game.id === highlightId) tr.classList.add('row-flash');

            // Portada
            const tdCover = el('td', 'd-none d-lg-table-cell');
            if (game.portadaUrl) {
                const img = el('img', 'cover-thumb');
                img.src = game.portadaUrl;
                img.alt = '';
                img.loading = 'lazy';
                img.addEventListener('error', () => img.replaceWith(el('div', 'cover-thumb cover-empty', '—')));
                tdCover.append(img);
            } else {
                tdCover.append(el('div', 'cover-thumb cover-empty', '—'));
            }

            // Título + géneros
            const tdTitle = el('td');
            const link = el('a', 'fw-semibold text-decoration-none', game.titulo);
            link.href = DETAIL_URL + game.id;
            link.title = 'Ver ficha pública';
            tdTitle.append(link);
            const badges = el('div', 'd-flex flex-wrap gap-1 mt-1');
            game.generos.forEach(g => badges.append(el('span', 'badge rounded-pill text-bg-light border', g.nombre)));
            tdTitle.append(badges);
            // En móvil, el desarrollador va debajo del título
            tdTitle.append(el('div', 'small text-secondary d-md-none', game.desarrollador || ''));

            const tdDev = el('td', 'd-none d-md-table-cell', game.desarrollador || '—');
            const tdPlat = el('td', null, game.plataforma || '—');
            const tdDate = el('td', 'd-none d-sm-table-cell text-nowrap', formatDate(game.fechaLanzamiento));

            // Acciones
            const tdActions = el('td', 'text-end text-nowrap');
            const btnEdit = el('button', 'btn btn-sm btn-outline-primary me-1', 'Editar');
            btnEdit.type = 'button';
            btnEdit.dataset.action = 'edit';
            btnEdit.setAttribute('aria-label', `Editar ${game.titulo}`);
            const btnDel = el('button', 'btn btn-sm btn-outline-danger', 'Eliminar');
            btnDel.type = 'button';
            btnDel.dataset.action = 'delete';
            btnDel.setAttribute('aria-label', `Eliminar ${game.titulo}`);
            tdActions.append(btnEdit, btnDel);

            tr.append(tdCover, tdTitle, tdDev, tdPlat, tdDate, tdActions);
            return tr;
        });
        tbody.replaceChildren(...rows);
        highlightId = null;

        const from = data.page * data.size + 1;
        const to = from + data.content.length - 1;
        rangeLabel.textContent = `Mostrando ${from}–${to} de ${data.totalElements}`;
    }

    function renderPagination(data) {
        pagination.replaceChildren();
        if (data.totalPages <= 1) return;

        const add = (label, page, { disabled = false, active = false, aria } = {}) => {
            const li = el('li', `page-item${disabled ? ' disabled' : ''}${active ? ' active' : ''}`);
            const b = el('button', 'page-link', label);
            b.type = 'button';
            if (aria) b.setAttribute('aria-label', aria);
            if (active) b.setAttribute('aria-current', 'page');
            if (disabled || active) b.tabIndex = -1;
            else b.dataset.page = page;
            li.append(b);
            pagination.append(li);
        };

        const last = data.totalPages - 1;
        add('«', data.page - 1, { disabled: data.page === 0, aria: 'Página anterior' });
        // Como mucho 5 números alrededor de la página actual, con la primera y la última siempre visibles
        const start = Math.max(0, Math.min(data.page - 2, last - 4));
        const end = Math.min(last, start + 4);
        if (start > 0) {
            add('1', 0);
            if (start > 1) add('…', null, { disabled: true });
        }
        for (let i = start; i <= end; i++) add(String(i + 1), i, { active: i === data.page, aria: `Página ${i + 1}` });
        if (end < last) {
            if (end < last - 1) add('…', null, { disabled: true });
            add(String(last + 1), last);
        }
        add('»', data.page + 1, { disabled: data.page === last, aria: 'Página siguiente' });
    }

    function renderSortHeaders() {
        document.querySelectorAll('th[data-sort]').forEach(th => {
            const active = th.dataset.sort === state.sort;
            th.setAttribute('aria-sort', active ? (state.dir === 'asc' ? 'ascending' : 'descending') : 'none');
            th.classList.toggle('sorted', active);
        });
    }

    async function loadPlatforms() {
        try {
            const list = await api(`${API}/plataformas`);
            // Filtro
            const selected = state.plataforma;
            fPlatform.replaceChildren(new Option('Todas', ''));
            list.forEach(p => fPlatform.append(new Option(p, p)));
            if (selected && !list.includes(selected)) fPlatform.append(new Option(selected, selected));
            fPlatform.value = selected;
            // Sugerencias del formulario
            const datalist = $('#platform-options');
            datalist.replaceChildren(...list.map(p => new Option(p)));
        } catch {
            // El filtro de plataforma es opcional: si falla, la pantalla sigue funcionando
        }
    }

    // Eventos del listado
    const onSearch = debounce(() => {
        state.q = fQ.value.trim();
        state.page = 0;
        loadGames();
    }, 300);
    fQ.addEventListener('input', onSearch);

    filters.addEventListener('submit', e => e.preventDefault());

    fGenre.addEventListener('change', () => { state.genreId = fGenre.value; state.page = 0; loadGames(); });
    fPlatform.addEventListener('change', () => { state.plataforma = fPlatform.value; state.page = 0; loadGames(); });
    fSize.addEventListener('change', () => { state.size = parseInt(fSize.value, 10); state.page = 0; loadGames(); });

    filters.addEventListener('reset', () => {
        Object.assign(state, { q: '', genreId: '', plataforma: '', page: 0 });
        // Tras el reset del navegador, el tamaño de página vuelve al que había
        setTimeout(() => { fSize.value = String(state.size); loadGames(); });
    });

    document.querySelectorAll('th[data-sort] .sort-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const field = btn.closest('th').dataset.sort;
            state.dir = state.sort === field && state.dir === 'asc' ? 'desc' : 'asc';
            state.sort = field;
            state.page = 0;
            loadGames();
        });
    });

    pagination.addEventListener('click', e => {
        const b = e.target.closest('button[data-page]');
        if (!b) return;
        state.page = parseInt(b.dataset.page, 10);
        loadGames();
        root.scrollIntoView({ behavior: 'smooth', block: 'start' });
    });

    tbody.addEventListener('click', e => {
        const b = e.target.closest('button[data-action]');
        if (!b) return;
        const id = Number(b.closest('tr').dataset.id);
        if (b.dataset.action === 'edit') openEdit(id, b);
        if (b.dataset.action === 'delete') openDelete(id);
    });

    // ------------------------------------------------------------------
    // CREATE / UPDATE: formulario en ventana modal
    // ------------------------------------------------------------------

    const FIELDS = ['titulo', 'plataforma', 'desarrollador', 'fechaLanzamiento', 'portadaUrl', 'descripcion', 'generoIds'];
    // Id del <input> de cada campo; su mensaje de error está en el elemento "<id>-error"
    const FIELD_IDS = {
        titulo: 'g-titulo', plataforma: 'g-plataforma', desarrollador: 'g-desarrollador',
        fechaLanzamiento: 'g-fecha', portadaUrl: 'g-portada', descripcion: 'g-descripcion', generoIds: 'g-generos'
    };
    const inputOf = name => document.getElementById(FIELD_IDS[name]);
    const errorOf = name => document.getElementById(`${FIELD_IDS[name]}-error`);

    function clearErrors() {
        formAlert.classList.add('d-none');
        FIELDS.forEach(name => {
            const input = inputOf(name);
            input.classList.remove('is-invalid');
            input.removeAttribute('aria-invalid');
            errorOf(name).textContent = '';
            errorOf(name).classList.remove('d-block');
        });
    }

    function showErrors(errors, message) {
        let first = null;
        Object.entries(errors).forEach(([name, msg]) => {
            if (!FIELDS.includes(name)) return;
            const input = inputOf(name);
            input.classList.add('is-invalid');
            input.setAttribute('aria-invalid', 'true');
            errorOf(name).textContent = msg;
            errorOf(name).classList.add('d-block');
            first = first || input;
        });
        if (message) {
            formAlert.textContent = message;
            formAlert.classList.remove('d-none');
        }
        (first?.matches('input, textarea') ? first : first?.querySelector('input'))?.focus();
    }

    /** Lee el formulario y lo convierte en el JSON que espera GameForm. */
    function readForm() {
        const value = name => form.elements[name].value.trim();
        return {
            titulo: value('titulo'),
            plataforma: value('plataforma'),
            desarrollador: value('desarrollador'),
            fechaLanzamiento: value('fechaLanzamiento') || null,
            portadaUrl: value('portadaUrl') || null,
            descripcion: value('descripcion') || null,
            generoIds: [...form.querySelectorAll('input[name="generoIds"]:checked')].map(c => Number(c.value))
        };
    }

    /**
     * Validación en el navegador: mismas reglas que GameForm en el servidor, para avisar
     * antes de enviar. El servidor vuelve a validar siempre.
     */
    const COVER_REGEX = /^https?:\/\/\S+\.(jpg|jpeg|png|webp|gif)(\?\S*)?$/i;
    function validate(data) {
        const errors = {};
        const fecha = form.elements.fechaLanzamiento;

        if (!data.titulo) errors.titulo = 'El título es obligatorio.';
        else if (data.titulo.length < 2 || data.titulo.length > 150) errors.titulo = 'El título debe tener entre 2 y 150 caracteres.';

        if (!data.plataforma) errors.plataforma = 'La plataforma es obligatoria.';
        else if (data.plataforma.length > 100) errors.plataforma = 'La plataforma no puede superar los 100 caracteres.';

        if (!data.desarrollador) errors.desarrollador = 'El desarrollador es obligatorio.';
        else if (data.desarrollador.length < 2 || data.desarrollador.length > 100) errors.desarrollador = 'El desarrollador debe tener entre 2 y 100 caracteres.';

        if (fecha.validity.badInput) {
            errors.fechaLanzamiento = 'La fecha no es válida.';
        } else if (data.fechaLanzamiento && (data.fechaLanzamiento < fecha.min || data.fechaLanzamiento > fecha.max)) {
            errors.fechaLanzamiento = 'La fecha de lanzamiento debe estar entre 1970 y los próximos 5 años.';
        }

        if (data.portadaUrl && (data.portadaUrl.length > 255 || !COVER_REGEX.test(data.portadaUrl))) {
            errors.portadaUrl = 'La portada debe ser una URL http(s) que termine en .jpg, .png, .webp o .gif.';
        }

        if (data.descripcion && data.descripcion.length > 2000) errors.descripcion = 'La descripción no puede superar los 2000 caracteres.';

        if (data.generoIds.length === 0) errors.generoIds = 'Elige al menos un género.';
        return errors;
    }

    function fillForm(game) {
        form.reset();
        form.elements.id.value = game?.id ?? '';
        form.elements.titulo.value = game?.titulo ?? '';
        form.elements.plataforma.value = game?.plataforma ?? '';
        form.elements.desarrollador.value = game?.desarrollador ?? '';
        form.elements.fechaLanzamiento.value = game?.fechaLanzamiento ?? '';
        form.elements.portadaUrl.value = game?.portadaUrl ?? '';
        form.elements.descripcion.value = game?.descripcion ?? '';
        const ids = new Set((game?.generos ?? []).map(g => g.id));
        form.querySelectorAll('input[name="generoIds"]').forEach(c => { c.checked = ids.has(Number(c.value)); });
        updateCounter();
        updatePreview();
        clearErrors();
    }

    function openCreate() {
        fillForm(null);
        $('#game-modal-title').textContent = 'Nuevo juego';
        btnSave.querySelector('.label').textContent = 'Crear juego';
        gameModal.show();
    }

    async function openEdit(id, button) {
        button.disabled = true;
        try {
            // Se piden los datos actuales al servidor (pueden haber cambiado desde que se pintó la tabla)
            const game = await api(`${API}/${id}`);
            fillForm(game);
            $('#game-modal-title').textContent = `Editar «${game.titulo}»`;
            btnSave.querySelector('.label').textContent = 'Guardar cambios';
            gameModal.show();
        } catch (e) {
            toast(e.message, 'danger');
            if (e.status === 404) loadGames();
        } finally {
            button.disabled = false;
        }
    }

    gameModalEl.addEventListener('shown.bs.modal', () => form.elements.titulo.focus());

    form.addEventListener('submit', async e => {
        e.preventDefault();
        clearErrors();
        const data = readForm();
        const errors = validate(data);
        if (Object.keys(errors).length) {
            showErrors(errors, 'Revisa los campos marcados.');
            return;
        }

        const id = form.elements.id.value;
        setLoading(btnSave, true);
        try {
            const saved = await api(id ? `${API}/${id}` : API, { method: id ? 'PUT' : 'POST', body: data });
            gameModal.hide();
            highlightId = saved.id;
            toast(id ? `Se han guardado los cambios de «${saved.titulo}».` : `Se ha creado «${saved.titulo}».`);
            if (!id) {
                // Al crear, mostrar el juego nuevo: se quitan los filtros que podrían ocultarlo
                Object.assign(state, { q: '', genreId: '', plataforma: '', sort: 'id', dir: 'desc', page: 0 });
                fQ.value = '';
                fGenre.value = '';
            }
            await loadPlatforms();
            await loadGames();
        } catch (err) {
            if (err.status === 404) {
                gameModal.hide();
                toast(err.message, 'danger');
                loadGames();
            } else {
                showErrors(err.errors || {}, err.message);
            }
        } finally {
            setLoading(btnSave, false);
        }
    });

    // Contador de caracteres de la descripción
    function updateCounter() {
        const len = form.elements.descripcion.value.length;
        descCount.textContent = `${len} / 2000`;
        descCount.classList.toggle('text-danger', len > 1900);
    }
    form.elements.descripcion.addEventListener('input', updateCounter);

    // Vista previa de la portada
    function updatePreview() {
        const url = form.elements.portadaUrl.value.trim();
        if (COVER_REGEX.test(url)) {
            coverPreview.src = url;
            coverPreview.classList.remove('d-none');
        } else {
            coverPreview.removeAttribute('src');
            coverPreview.classList.add('d-none');
        }
    }
    form.elements.portadaUrl.addEventListener('input', debounce(updatePreview, 400));
    coverPreview.addEventListener('error', () => coverPreview.classList.add('d-none'));

    // Al corregir un campo, quitar su marca de error
    form.addEventListener('input', e => {
        const name = e.target.name;
        if (!name || !FIELDS.includes(name)) return;
        const input = inputOf(name);
        if (input.classList.contains('is-invalid')) {
            input.classList.remove('is-invalid');
            input.removeAttribute('aria-invalid');
            errorOf(name).classList.remove('d-block');
        }
    });

    $('#btn-new').addEventListener('click', openCreate);

    // ------------------------------------------------------------------
    // DELETE: confirmación en ventana modal
    // ------------------------------------------------------------------

    function openDelete(id) {
        gameToDelete = currentPage?.content.find(g => g.id === id) || { id, titulo: 'este juego' };
        $('#delete-name').textContent = `«${gameToDelete.titulo}»`;
        deleteModal.show();
    }

    btnConfirmDelete.addEventListener('click', async () => {
        if (!gameToDelete) return;
        setLoading(btnConfirmDelete, true);
        try {
            await api(`${API}/${gameToDelete.id}`, { method: 'DELETE' });
            toast(`Se ha eliminado «${gameToDelete.titulo}».`);
        } catch (e) {
            toast(e.message, 'danger');
        } finally {
            setLoading(btnConfirmDelete, false);
            deleteModal.hide();
            gameToDelete = null;
            await loadPlatforms();
            await loadGames();
        }
    });

    // ------------------------------------------------------------------
    // Arranque
    // ------------------------------------------------------------------
    fQ.value = state.q;
    fGenre.value = state.genreId;
    if (![...fSize.options].some(o => o.value === String(state.size))) state.size = 10;
    fSize.value = String(state.size);
    loadPlatforms();
    loadGames();
})();
