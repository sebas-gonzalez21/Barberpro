package com.barberpro.mappers;

import org.springframework.stereotype.Component;

import com.barberpro.dtos.ServicioRequest;
import com.barberpro.dtos.ServicioResponse;
import com.barberpro.entities.Servicio;

/** Convierte entre la entidad Servicio y sus DTOs. */
@Component
public class ServicioMapper {

    public Servicio aEntidad(ServicioRequest solicitud) {
        Servicio servicio = new Servicio();
        aplicarCambios(servicio, solicitud);
        if (solicitud.activo() == null) {
            servicio.setActivo(Boolean.TRUE);
        }
        return servicio;
    }

    public void aplicarCambios(Servicio servicio, ServicioRequest solicitud) {
        servicio.setNombre(solicitud.nombre().trim());
        servicio.setDescripcion(limpiar(solicitud.descripcion()));
        servicio.setPrecio(solicitud.precio());
        servicio.setDuracionMinutos(solicitud.duracionMinutos());
        if (solicitud.activo() != null) {
            servicio.setActivo(solicitud.activo());
        }
    }

    public ServicioResponse aRespuesta(Servicio servicio) {
        return new ServicioResponse(
                servicio.getId(),
                servicio.getNombre(),
                servicio.getDescripcion(),
                servicio.getPrecio(),
                servicio.getDuracionMinutos(),
                servicio.getActivo());
    }

    private String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
