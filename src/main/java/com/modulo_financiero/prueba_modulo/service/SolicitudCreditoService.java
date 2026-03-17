package com.modulo_financiero.prueba_modulo.service;

import com.modulo_financiero.prueba_modulo.ProductoCredito;
import com.modulo_financiero.prueba_modulo.SolicitudCredito;
import com.modulo_financiero.prueba_modulo.repository.ProductoCreditoRepository;
import com.modulo_financiero.prueba_modulo.repository.SolicitudCreditoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import com.modulo_financiero.prueba_modulo.Categoria;


@Service
public class SolicitudCreditoService {

    @Autowired
    public SolicitudCreditoRepository repo;

    @Autowired
    private ProductoCreditoRepository productoRepo;


    public List<SolicitudCredito> listar() {
        return repo.findAll();
    }

    public SolicitudCredito guardar(SolicitudCredito solicitud) {
        try {
            Long clienteId = solicitud.getCliente().getId();
            Long productoId = solicitud.getProductoCredito().getId();

            // validacion categoria null
            ProductoCredito productoSolicitado = productoRepo.findById(productoId).orElse(null);
            if (productoSolicitado == null) {
                throw new RuntimeException("❌ Producto ID=" + productoId + " NO EXISTE");
            }
            if (productoSolicitado.getCategoria() == null) {
                throw new RuntimeException("❌ Producto sin categoría asignada");
            }
            String categoriaSolicitada = productoSolicitado.getCategoria().name();

            // 1. LÍMITE 3 PRODUCTOS
            long productosActivos = repo.countByClienteIdAndEstado(clienteId, "ACTIVO");
            if (productosActivos >= 3) {
                throw new RuntimeException("❌ Cliente alcanzó límite de 3 productos activos");
            }

            // 2. SOLICITUD DUPLICADA
            if (repo.existsByClienteIdAndProductoCreditoIdAndEstado(clienteId, productoId, "ACTIVO")) {
                throw new RuntimeException("❌ Cliente ya tiene solicitud activa para este producto");
            }

            // 3.REQUISITO HISTORIAL
            if ("AVANZADA".equals(categoriaSolicitada)) {
                // ✅ CAMBIO:
                boolean tieneBasicoCompletado = repo.existsByClienteIdAndProductoCreditoCategoriaAndEstado(
                        clienteId, Categoria.BASICA, "FINALIZADO");  // ← Categoria.BASICA
                if (!tieneBasicoCompletado) {
                    throw new RuntimeException("❌ Requiere historial: complete 1 producto BÁSICO antes");
                }
            }

            // 4. CUPO PRODUCTO
            ProductoCredito producto = productoRepo.findById(productoId).orElse(null);
            if (producto == null) {
                throw new RuntimeException("❌ Producto ID=" + productoId + " NO EXISTE");
            }

            if (producto.getCupoActual() >= producto.getCupoMax()) {
                throw new RuntimeException("❌ Cupo máximo: " + producto.getCupoActual() + "/" + producto.getCupoMax());
            }

            producto.setCupoActual(producto.getCupoActual() + 1);
            productoRepo.save(producto);

            return repo.save(solicitud);

        } catch (Exception e) {
            throw new RuntimeException("❌ Error: " + e.getMessage(), e);
        }
    }

    public SolicitudCredito buscarPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    public void liberarCupo(Long productoId) {
        ProductoCredito producto = productoRepo.findById(productoId).orElse(null);
        if (producto != null && producto.getCupoActual() > 0) {
            producto.setCupoActual(producto.getCupoActual() - 1);
            productoRepo.save(producto);
        }
    }

}

