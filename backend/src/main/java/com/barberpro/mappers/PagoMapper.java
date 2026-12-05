package com.barberpro.mappers;

import org.springframework.stereotype.Component;

import com.barberpro.dtos.PagoResponse;
import com.barberpro.entities.Cita;
import com.barberpro.entities.Pago;

/** Convierte la entidad Pago a su DTO de respuesta. */
@Component
public class PagoMapper {

    public PagoResponse aRespuesta(Pago pago) {
        Cita cita = pago.getCita();
        return new PagoResponse(
                pago.getId(),
                cita.getId(),
                cita.getFecha(),
                cita.getCliente().getNombreCompleto(),
                cita.getBarbero().getUsuario().getNombreCompleto(),
                pago.getMonto(),
                pago.getMetodoPago(),
                pago.getEstado(),
                pago.getFechaPago());
    }
}
