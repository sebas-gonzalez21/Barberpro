package com.barberpro.dtos;

import java.util.List;

/**
 * Respuesta paginada generica para listados de la API.
 * Evita devolver miles de registros de una sola vez en produccion.
 */
public record PaginaResponse<T>(
        List<T> contenido,
        Integer totalElementos,
        Integer totalPaginas,
        Integer numeroPagina,
        Integer tamanoPagina,
        Boolean hayPrimera,
        Boolean hayUltima
) {
}
