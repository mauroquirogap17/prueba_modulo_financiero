package com.modulo_financiero.prueba_modulo.service;

import com.modulo_financiero.prueba_modulo.ProductoCredito;
import com.modulo_financiero.prueba_modulo.repository.ProductoCreditoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductoCreditoService {

    @Autowired
    private ProductoCreditoRepository repository;

    public List<ProductoCredito> listar() {
        return repository.findAll();
    }

    public ProductoCredito guardar(ProductoCredito producto) {
        if (producto.getCategoria() == null) {
            throw new RuntimeException("❌ Categoría requerida");
        }

        // Validar que sea BASICA o AVANZADA
        if (!"BASICA".equals(producto.getCategoria().name()) &&
                !"AVANZADA".equals(producto.getCategoria().name())) {
            throw new RuntimeException("❌ Categoría inválida. Use: BASICA o AVANZADA");
        }

        return repository.save(producto);
    }

    public ProductoCredito buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}
