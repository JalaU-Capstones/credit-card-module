package org.jala.university.domain.service;

import org.jala.university.application.dto.PurchaseRequest;
import org.jala.university.application.dto.PurchaseResponse;

/**
 * Interfaz del servicio de compras.
 * Define las operaciones de negocio para procesar compras con tarjeta de débito.
 */
public interface IPurchaseService {

    /**
     * Procesa una compra con tarjeta de débito
     *
     * @param request Datos de la compra a procesar
     * @return Respuesta con el resultado de la operación
     * @throws Exception si ocurre un error durante el procesamiento
     */
    PurchaseResponse processPurchase(PurchaseRequest request) throws Exception;
}