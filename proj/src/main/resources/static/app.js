/**
 * Client-side controller for the Rank-ea Table-List web interface.
 *
 * Manages dynamic table rendering, inline editing, sorting, filtering,
 * modal workflows, and REST communication with the Spring Boot backend
 * through the {@code /api/property-descriptors} and {@code /api/tuples}
 * endpoints.
 */

const API_PROPIEDADES = "/api/property-descriptors";
const API_TUPLAS = "/api/tuples";

/** @type {Array<{id: string, name: string, valueType: "TEXTO"|"NUMERICO", required: boolean, defaultValue: any}>} */
let propiedadesExtra = [];

/** @type {Array<{id: string, name: string, rank: number, values: Object<string, any>}>} */
let elementos = [];

/** @type {Set<string>} */
let seleccionados = new Set();

let ordenActual = { campo: "rank", asc: true };
let textoBusqueda = "";
let modoModalProp = "agregar"; // "agregar" or "editar"
let accionEliminarPendiente = null;

/** Color palette mapped to rank values from 0 (highest priority) to 9 (lowest). */
const COLORES_RANK = [
    { bg: "#dc2626", txt: "#ffffff" }, // 0
    { bg: "#ff1e00", txt: "#111827" }, // 1
    { bg: "#f97316", txt: "#111827" }, // 2
    { bg: "#facc15", txt: "#111827" }, // 3
    { bg: "#fde047", txt: "#111827" }, // 4
    { bg: "#bef264", txt: "#111827" }, // 5
    { bg: "#86efac", txt: "#111827" }, // 6
    { bg: "#4ade80", txt: "#111827" }, // 7
    { bg: "#22c55e", txt: "#ffffff" }, // 8
    { bg: "#16a34a", txt: "#ffffff" }  // 9
];

/**
 * Sends an HTTP request to the backend REST API and parses the response.
 *
 * Throws an error containing the server's message when the HTTP status
 * indicates failure. Returns {@code null} for HTTP 204 or empty responses.
 *
 * @param {string} url the target endpoint URL
 * @param {RequestInit} [opciones={}] optional fetch configuration
 * @returns {Promise<any>} the parsed JSON response body, or null if empty
 */
async function peticionAPI(url, opciones = {}) {
    const config = {
        headers: { "Content-Type": "application/json", ...(opciones.headers || {}) },
        ...opciones
    };

    const respuesta = await fetch(url, config);

    if (!respuesta.ok) {
        let mensaje = `Error ${respuesta.status} al comunicarse con el servidor.`;
        try {
            const texto = await respuesta.text();
            if (texto) {
                try {
                    const json = JSON.parse(texto);
                    mensaje = json.message || json.detail || json.error || texto;
                } catch {
                    mensaje = texto;
                }
            }
        } catch {
            // Keep the fallback error message
        }
        throw new Error(mensaje);
    }

    if (respuesta.status === 204) return null;
    const texto = await respuesta.text();
    return texto ? JSON.parse(texto) : null;
}

/**
 * Fetches all property descriptors and tuples from the backend and refreshes
 * the table view.
 *
 * Prunes any selected tuple identifiers that no longer exist in the latest
 * dataset.
 *
 * @returns {Promise<void>}
 */
async function cargarTodo() {
    try {
        ocultarAvisoAPI();
        const [props, tuplas] = await Promise.all([
            peticionAPI(API_PROPIEDADES),
            peticionAPI(API_TUPLAS)
        ]);

        propiedadesExtra = Array.isArray(props) ? props : [];
        elementos = (Array.isArray(tuplas) ? tuplas : []).map((t) => ({
            ...t,
            values: t.values || {}
        }));

        const idsExistentes = new Set(elementos.map((e) => e.id));
        seleccionados.forEach((id) => {
            if (!idsExistentes.has(id)) seleccionados.delete(id);
        });

        renderizarTabla();
    } catch (err) {
        mostrarAvisoAPI("No se pudieron cargar los datos de Spring Boot: " + err.message);
    }
}

/**
 * Normalizes a tuple's property values according to each descriptor's declared
 * value type ({@code TEXTO} or {@code NUMERICO}) before sending them to the API.
 *
 * @param {Object<string, any>} valuesObj raw property values keyed by descriptor UUID
 * @returns {Object<string, string|number|null>} normalized values map for the request payload
 */
function prepararValoresParaAPI(valuesObj) {
    const resultado = {};
    for (const prop of propiedadesExtra) {
        const crudo = valuesObj?.[prop.id];
        if (crudo === undefined || crudo === null || String(crudo).trim() === "") {
            resultado[prop.id] = null;
        } else if (prop.valueType === "NUMERICO") {
            resultado[prop.id] = Number(crudo);
        } else {
            resultado[prop.id] = String(crudo);
        }
    }
    return resultado;
}

/**
 * Renders the table header, rows, selection states, and menu availability
 * based on the current state, search filter, and sort order.
 */
function renderizarTabla() {
    const thead = document.getElementById("tablaHead");
    const tbody = document.getElementById("tablaBody");

    const visibles = elementos
        .filter((el) => el.name.toLowerCase().includes(textoBusqueda.toLowerCase()))
        .sort((a, b) => {
            const valA = ordenActual.campo === "name" ? a.name.toLowerCase() : a.rank;
            const valB = ordenActual.campo === "name" ? b.name.toLowerCase() : b.rank;
            if (valA < valB) return ordenActual.asc ? -1 : 1;
            if (valA > valB) return ordenActual.asc ? 1 : -1;
            return 0;
        });

    const todosMarcados =
        visibles.length > 0 && visibles.every((el) => seleccionados.has(el.id));

    let headHTML = `
    <tr>
      <th class="col-check">
        <input type="checkbox" id="checkTodos" class="check-figma" ${todosMarcados ? "checked" : ""} />
      </th>
      <th class="ordenable" onclick="cambiarOrden('name')">
        Nombre ${ordenActual.campo === "name" ? (ordenActual.asc ? "▲" : "▼") : ""}
      </th>
  `;

    propiedadesExtra.forEach((prop) => {
        headHTML += `<th>${escaparHTML(prop.name)}</th>`;
    });

    headHTML += `
      <th class="col-rank ordenable" onclick="cambiarOrden('rank')">
        Rango ${ordenActual.campo === "rank" ? (ordenActual.asc ? "▲" : "▼") : ""}
      </th>
      <th class="col-borrar">
        <button
          class="btn-basura-header"
          title="Eliminar seleccionados"
          onclick="pedirEliminarSeleccionados()"
          ${seleccionados.size === 0 ? "disabled" : ""}
        >🗑</button>
      </th>
    </tr>
  `;
    thead.innerHTML = headHTML;

    document.getElementById("checkTodos").addEventListener("change", (e) => {
        if (e.target.checked) {
            visibles.forEach((el) => seleccionados.add(el.id));
        } else {
            visibles.forEach((el) => seleccionados.delete(el.id));
        }
        renderizarTabla();
    });

    const totalColumnas = 4 + propiedadesExtra.length;

    if (visibles.length === 0) {
        tbody.innerHTML = `
      <tr>
        <td colspan="${totalColumnas}" class="fila-vacia">
          No hay elementos. Haz clic en ＋ para agregar uno.
        </td>
      </tr>
    `;
    } else {
        tbody.innerHTML = visibles
            .map((el) => {
                const marcado = seleccionados.has(el.id);
                const estiloRank = COLORES_RANK[el.rank] || COLORES_RANK[0];

                const celdasExtra = propiedadesExtra
                    .map((prop) => {
                        const val = el.values?.[prop.id] ?? "";
                        return `
              <td class="celda-editable" onclick="activarEdicionCelda(this, '${el.id}', '${prop.id}')">
                ${escaparHTML(val)}
              </td>
            `;
                    })
                    .join("");

                return `
          <tr class="${marcado ? "fila-seleccionada" : ""}">
            <td class="col-check">
              <input
                type="checkbox"
                class="check-figma"
                ${marcado ? "checked" : ""}
                onchange="alternarSeleccion('${el.id}')"
              />
            </td>
            <td class="celda-editable" onclick="activarEdicionCelda(this, '${el.id}', 'name')">
              ${escaparHTML(el.name)}
            </td>
            ${celdasExtra}
            <td class="col-rank">
              <button
                class="badge-rank"
                style="background:${estiloRank.bg}; color:${estiloRank.txt}"
                onclick="abrirSelectorRank(event, '${el.id}')"
                title="Cambiar rango (0-9)"
              >${el.rank}</button>
            </td>
            <td class="col-borrar">
              <button
                class="btn-x-fila"
                title="Eliminar elemento"
                onclick="pedirEliminarUno('${el.id}')"
              >✕</button>
            </td>
          </tr>
        `;
            })
            .join("");
    }

    const sinProps = propiedadesExtra.length === 0;
    document.getElementById("opcionEditarProp").disabled = sinProps;
    document.getElementById("opcionEliminarProp").disabled = sinProps;
}

/**
 * Enables inline editing on a table cell and persists changes to
 * {@code PUT /api/tuples/{id}} on confirmation or blur.
 *
 * @param {HTMLTableCellElement} td the clicked table cell element
 * @param {string} idElemento the UUID of the tuple being edited
 * @param {string} campo {@code "name"} or the UUID of a property descriptor
 */
function activarEdicionCelda(td, idElemento, campo) {
    if (td.querySelector("input")) return;

    const el = elementos.find((item) => item.id === idElemento);
    if (!el) return;

    const esNombre = campo === "name";
    const prop = esNombre ? null : propiedadesExtra.find((p) => p.id === campo);
    const valorActual = esNombre ? el.name : (el.values?.[campo] ?? "");
    const esNumerico = prop && prop.valueType === "NUMERICO";

    td.innerHTML = `
    <input
      type="${esNumerico ? "number" : "text"}"
      step="any"
      class="input-inline"
      value="${escaparHTML(valorActual)}"
    />
    <span class="error-inline oculto"></span>
  `;

    const input = td.querySelector("input");
    const spanError = td.querySelector(".error-inline");
    input.focus();
    input.select();

    let guardando = false;

    /**
     * Validates the inline input value and submits the updated tuple to the API.
     */
    async function guardarCambio() {
        if (guardando) return;
        const nuevoValor = input.value.trim();

        if (String(nuevoValor) === String(valorActual ?? "").trim()) {
            renderizarTabla();
            return;
        }

        if (esNombre && !nuevoValor) {
            spanError.textContent = "Error: el nombre es obligatorio.";
            spanError.classList.remove("oculto");
            input.focus();
            return;
        }

        if (prop) {
            if (prop.required && !nuevoValor) {
                spanError.textContent = "Error: este campo es obligatorio.";
                spanError.classList.remove("oculto");
                input.focus();
                return;
            }
            if (esNumerico && nuevoValor !== "" && Number.isNaN(Number(nuevoValor))) {
                spanError.textContent = "Error: debe ser un número válido.";
                spanError.classList.remove("oculto");
                input.focus();
                return;
            }
        }

        guardando = true;
        const nombreEnviar = esNombre ? nuevoValor : el.name;
        const valoresActualizados = { ...(el.values || {}) };
        if (!esNombre) {
            valoresActualizados[campo] =
                nuevoValor === "" ? null : (esNumerico ? Number(nuevoValor) : nuevoValor);
        }

        try {
            ocultarAvisoAPI();
            await peticionAPI(`${API_TUPLAS}/${el.id}`, {
                method: "PUT",
                body: JSON.stringify({
                    name: nombreEnviar,
                    rank: el.rank,
                    values: prepararValoresParaAPI(valoresActualizados)
                })
            });
            await cargarTodo();
        } catch (err) {
            guardando = false;
            spanError.textContent = "Error: " + err.message;
            spanError.classList.remove("oculto");
            input.focus();
        }
    }

    input.addEventListener("keydown", (e) => {
        if (e.key === "Enter") {
            e.preventDefault();
            guardarCambio();
        }
        if (e.key === "Escape") {
            guardando = true;
            renderizarTabla();
        }
    });

    input.addEventListener("blur", guardarCambio);
}

/**
 * Displays the floating rank picker (0–9) anchored below the clicked badge.
 *
 * @param {MouseEvent} evento the click event on the rank badge
 * @param {string} idElemento the UUID of the target tuple
 */
function abrirSelectorRank(evento, idElemento) {
    evento.stopPropagation();
    const selector = document.getElementById("selectorRankFlotante");
    const rect = evento.target.getBoundingClientRect();

    selector.innerHTML = COLORES_RANK.map(
        (estilo, num) => `
      <button
        class="badge-rank"
        style="background:${estilo.bg}; color:${estilo.txt}"
        onclick="asignarRank('${idElemento}', ${num})"
      >${num}</button>
    `
    ).join("");

    selector.style.top = `${window.scrollY + rect.bottom + 6}px`;
    selector.style.left = `${window.scrollX + rect.left - 5}px`;
    selector.classList.remove("oculto");
}

/**
 * Updates a tuple's rank value via {@code PUT /api/tuples/{id}}.
 *
 * @param {string} idElemento the UUID of the tuple to update
 * @param {number} nuevoRank the selected rank value (0 to 9)
 * @returns {Promise<void>}
 */
async function asignarRank(idElemento, nuevoRank) {
    document.getElementById("selectorRankFlotante").classList.add("oculto");
    const el = elementos.find((item) => item.id === idElemento);
    if (!el || el.rank === nuevoRank) return;

    try {
        ocultarAvisoAPI();
        await peticionAPI(`${API_TUPLAS}/${el.id}`, {
            method: "PUT",
            body: JSON.stringify({
                name: el.name,
                rank: nuevoRank,
                values: prepararValoresParaAPI(el.values)
            })
        });
        await cargarTodo();
    } catch (err) {
        mostrarAvisoAPI("No se pudo actualizar el rango: " + err.message);
    }
}

/**
 * Generates a unique default name for newly created tuples to satisfy the
 * unique name constraint per table.
 *
 * @returns {string} a unique default tuple name
 */
function generarNombreUnico() {
    const existentes = new Set(elementos.map((e) => e.name.toLowerCase()));
    let num = elementos.length + 1;
    while (existentes.has(`nuevo elemento ${num}`)) {
        num++;
    }
    return `Nuevo elemento ${num}`;
}

// Create a new tuple via POST /api/tuples and focus its name cell for editing
document.getElementById("btnAgregarFila").addEventListener("click", async () => {
    const valoresIniciales = {};
    propiedadesExtra.forEach((prop) => {
        if (prop.defaultValue !== null && prop.defaultValue !== undefined && String(prop.defaultValue).trim() !== "") {
            valoresIniciales[prop.id] =
                prop.valueType === "NUMERICO" ? Number(prop.defaultValue) : String(prop.defaultValue);
        } else {
            valoresIniciales[prop.id] = null;
        }
    });

    try {
        ocultarAvisoAPI();
        const creado = await peticionAPI(API_TUPLAS, {
            method: "POST",
            body: JSON.stringify({
                name: generarNombreUnico(),
                rank: 0,
                values: valoresIniciales
            })
        });

        await cargarTodo();

        if (creado && creado.id) {
            const filas = document.querySelectorAll("#tablaBody tr");
            filas.forEach((tr) => {
                const celdaNombre = tr.querySelectorAll("td")[1];
                if (celdaNombre && celdaNombre.getAttribute("onclick")?.includes(`'${creado.id}', 'name'`)) {
                    activarEdicionCelda(celdaNombre, creado.id, "name");
                }
            });
        }
    } catch (err) {
        mostrarAvisoAPI("No se pudo crear el elemento: " + err.message);
    }
});

/**
 * Toggles the selection state of a tuple row.
 *
 * @param {string} id the UUID of the tuple
 */
function alternarSeleccion(id) {
    if (seleccionados.has(id)) {
        seleccionados.delete(id);
    } else {
        seleccionados.add(id);
    }
    renderizarTabla();
}

/**
 * Prompts confirmation to delete a single tuple via {@code DELETE /api/tuples?ids=...}.
 *
 * @param {string} id the UUID of the tuple to delete
 */
function pedirEliminarUno(id) {
    const el = elementos.find((item) => item.id === id);
    if (!el) return;

    document.getElementById("textoPreguntaEliminar").textContent =
        `¿Seguro que quieres eliminar "${el.name}"?`;

    accionEliminarPendiente = async () => {
        const params = new URLSearchParams();
        params.append("ids", id);
        await peticionAPI(`${API_TUPLAS}?${params.toString()}`, { method: "DELETE" });
        seleccionados.delete(id);
    };
    abrirModal("modalConfirmarEliminar");
}

/**
 * Prompts confirmation to delete all currently selected tuples in bulk.
 */
function pedirEliminarSeleccionados() {
    if (seleccionados.size === 0) return;

    document.getElementById("textoPreguntaEliminar").textContent =
        `¿Seguro que quieres eliminar los ${seleccionados.size} elementos seleccionados?`;

    accionEliminarPendiente = async () => {
        const params = new URLSearchParams();
        seleccionados.forEach((id) => params.append("ids", id));
        await peticionAPI(`${API_TUPLAS}?${params.toString()}`, { method: "DELETE" });
        seleccionados.clear();
    };
    abrirModal("modalConfirmarEliminar");
}

// Execute the pending delete operation upon confirmation
document.getElementById("btnEjecutarEliminar").addEventListener("click", async () => {
    if (!accionEliminarPendiente) return;
    try {
        ocultarAvisoAPI();
        await accionEliminarPendiente();
        accionEliminarPendiente = null;
        cerrarModal("modalConfirmarEliminar");
        await cargarTodo();
    } catch (err) {
        cerrarModal("modalConfirmarEliminar");
        mostrarAvisoAPI("No se pudo completar la eliminación: " + err.message);
    }
});

// Toggle the properties dropdown menu
document.getElementById("btnMenu").addEventListener("click", (e) => {
    e.stopPropagation();
    document.getElementById("menuDesplegable").classList.toggle("oculto");
});

/**
 * Opens the property descriptor modal configured for creating a new property.
 */
function abrirModalAgregarPropiedad() {
    modoModalProp = "agregar";
    cerrarMenu();
    document.getElementById("tituloModalProp").textContent = "Agregar propiedad";
    document.getElementById("bloqueSelectorProp").classList.add("oculto");
    document.getElementById("inputNombreProp").value = "";
    document.getElementById("selectTipoProp").value = "text";
    document.getElementById("checkRequeridaProp").checked = false;
    document.getElementById("inputDefaultProp").value = "";
    limpiarErroresProp();
    abrirModal("modalPropiedad");
}

/**
 * Opens the property descriptor modal configured for editing an existing property.
 */
function abrirModalEditarPropiedad() {
    if (propiedadesExtra.length === 0) return;
    modoModalProp = "editar";
    cerrarMenu();
    document.getElementById("tituloModalProp").textContent = "Editar propiedad";
    document.getElementById("bloqueSelectorProp").classList.remove("oculto");

    const select = document.getElementById("selectPropEditar");
    select.innerHTML = propiedadesExtra
        .map((p) => `<option value="${p.id}">${escaparHTML(p.name)}</option>`)
        .join("");

    cargarDatosPropEnFormulario(select.value);
    limpiarErroresProp();
    abrirModal("modalPropiedad");
}

document.getElementById("selectPropEditar").addEventListener("change", (e) => {
    cargarDatosPropEnFormulario(e.target.value);
});

/**
 * Populates the property descriptor form inputs with the values of the selected
 * descriptor.
 *
 * @param {string} propId the UUID of the property descriptor to load
 */
function cargarDatosPropEnFormulario(propId) {
    const prop = propiedadesExtra.find((p) => p.id === propId);
    if (!prop) return;
    document.getElementById("inputNombreProp").value = prop.name;
    document.getElementById("selectTipoProp").value =
        prop.valueType === "NUMERICO" ? "number" : "text";
    document.getElementById("checkRequeridaProp").checked = Boolean(prop.required);
    document.getElementById("inputDefaultProp").value = prop.defaultValue ?? "";
}

// Handle creation (POST) or update (PUT) of a property descriptor
document.getElementById("formPropiedad").addEventListener("submit", async (e) => {
    e.preventDefault();
    limpiarErroresProp();

    const nombre = document.getElementById("inputNombreProp").value.trim();
    const tipoSelect = document.getElementById("selectTipoProp").value;
    const valueType = tipoSelect === "number" || tipoSelect === "NUMERICO" ? "NUMERICO" : "TEXTO";
    const required = document.getElementById("checkRequeridaProp").checked;
    const defaultTexto = document.getElementById("inputDefaultProp").value.trim();

    let hayError = false;
    if (!nombre) {
        mostrarErrorInline("errorNombreProp", "Error: escribe un nombre.");
        hayError = true;
    }
    if (required && !defaultTexto) {
        mostrarErrorInline("errorDefaultProp", "Error: si es obligatoria, requiere valor por defecto.");
        hayError = true;
    }
    if (valueType === "NUMERICO" && defaultTexto !== "" && Number.isNaN(Number(defaultTexto))) {
        mostrarErrorInline("errorDefaultProp", "Error: el valor por defecto debe ser numérico.");
        hayError = true;
    }
    if (hayError) return;

    const defaultValue =
        defaultTexto === ""
            ? null
            : valueType === "NUMERICO"
                ? Number(defaultTexto)
                : defaultTexto;

    const payload = {
        name: nombre,
        valueType,
        required,
        defaultValue
    };

    try {
        ocultarAvisoAPI();
        if (modoModalProp === "agregar") {
            await peticionAPI(API_PROPIEDADES, {
                method: "POST",
                body: JSON.stringify(payload)
            });
        } else {
            const idEditar = document.getElementById("selectPropEditar").value;
            await peticionAPI(`${API_PROPIEDADES}/${idEditar}`, {
                method: "PUT",
                body: JSON.stringify(payload)
            });
        }

        cerrarModal("modalPropiedad");
        await cargarTodo();
    } catch (err) {
        mostrarErrorInline("errorNombreProp", "Error: " + err.message);
    }
});

/**
 * Opens the modal allowing the user to select a property descriptor to delete.
 */
function abrirModalEliminarPropiedad() {
    if (propiedadesExtra.length === 0) return;
    cerrarMenu();
    const select = document.getElementById("selectPropEliminar");
    select.innerHTML = propiedadesExtra
        .map((p) => `<option value="${p.id}">${escaparHTML(p.name)}</option>`)
        .join("");
    abrirModal("modalEliminarProp");
}

/**
 * Transitions from property selection to the deletion confirmation dialog for
 * {@code DELETE /api/property-descriptors/{id}}.
 */
function confirmarEliminarPropiedad() {
    const idProp = document.getElementById("selectPropEliminar").value;
    const prop = propiedadesExtra.find((p) => p.id === idProp);
    if (!prop) return;

    cerrarModal("modalEliminarProp");
    document.getElementById("textoPreguntaEliminar").textContent =
        `¿Seguro que quieres eliminar la propiedad "${prop.name}"?`;

    accionEliminarPendiente = async () => {
        await peticionAPI(`${API_PROPIEDADES}/${idProp}`, { method: "DELETE" });
    };
    abrirModal("modalConfirmarEliminar");
}

/**
 * Displays an error banner above the table when an API call fails.
 *
 * @param {string} mensaje the error message to display
 */
function mostrarAvisoAPI(mensaje) {
    let banner = document.getElementById("avisoApiBanner");
    if (!banner) {
        banner = document.createElement("div");
        banner.id = "avisoApiBanner";
        banner.style.cssText =
            "margin: 0 0 12px 34px; padding: 10px 14px; border-radius: 8px; " +
            "background: #fee2e2; color: #991b1b; border: 1px solid #fca5a5; font-size: 13px;";
        const zonaTabla = document.querySelector(".zona-tabla");
        zonaTabla.parentNode.insertBefore(banner, zonaTabla);
    }
    banner.textContent = mensaje;
    banner.style.display = "block";
}

/**
 * Hides the API error banner if currently visible.
 */
function ocultarAvisoAPI() {
    const banner = document.getElementById("avisoApiBanner");
    if (banner) banner.style.display = "none";
}

/**
 * Updates the active sort column and toggles ascending/descending direction.
 *
 * @param {"name"|"rank"} campo the column field to sort by
 */
function cambiarOrden(campo) {
    if (ordenActual.campo === campo) {
        ordenActual.asc = !ordenActual.asc;
    } else {
        ordenActual = { campo, asc: true };
    }
    renderizarTabla();
}

// Filter rows in real time by tuple name
document.getElementById("buscador").addEventListener("input", (e) => {
    textoBusqueda = e.target.value;
    renderizarTabla();
});

// Close dropdown menu and floating rank selector when clicking outside
document.addEventListener("click", () => {
    cerrarMenu();
    document.getElementById("selectorRankFlotante").classList.add("oculto");
});

/**
 * Closes the properties dropdown menu.
 */
function cerrarMenu() {
    document.getElementById("menuDesplegable").classList.add("oculto");
}

/**
 * Displays a modal dialog by its DOM identifier.
 *
 * @param {string} id the element ID of the modal container
 */
function abrirModal(id) {
    document.getElementById(id).classList.remove("oculto");
}

/**
 * Hides a modal dialog by its DOM identifier.
 *
 * @param {string} id the element ID of the modal container
 */
function cerrarModal(id) {
    document.getElementById(id).classList.add("oculto");
}

/**
 * Displays an inline validation error message inside a form.
 *
 * @param {string} id the element ID of the error label
 * @param {string} mensaje the validation message to render
 */
function mostrarErrorInline(id, mensaje) {
    const el = document.getElementById(id);
    el.textContent = mensaje;
    el.classList.remove("oculto");
}

/**
 * Clears all inline validation errors in the property descriptor modal.
 */
function limpiarErroresProp() {
    document.getElementById("errorNombreProp").classList.add("oculto");
    document.getElementById("errorDefaultProp").classList.add("oculto");
}

/**
 * Escapes HTML special characters to prevent markup injection when rendering
 * user-provided values.
 *
 * @param {any} texto the raw value to escape
 * @returns {string} the HTML-safe string
 */
function escaparHTML(texto) {
    return String(texto)
        .replace(/&/g, "&")
        .replace(/</g, "<")
        .replace(/>/g, ">")
        .replace(/"/g, "");
}

// Initial load from the Spring Boot backend
cargarTodo();