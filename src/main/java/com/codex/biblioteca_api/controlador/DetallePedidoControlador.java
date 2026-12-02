package com.codex.biblioteca_api.controlador;

import com.codex.biblioteca_api.modelo.DetallePedido;
import com.codex.biblioteca_api.repositorio.DetallePedidoRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/detalles-pedido")
@CrossOrigin(origins = "*")
public class DetallePedidoControlador {

    private final DetallePedidoRepositorio detallePedidoRepositorio;

    public DetallePedidoControlador(DetallePedidoRepositorio detallePedidoRepositorio) {
        this.detallePedidoRepositorio = detallePedidoRepositorio;
    }

    // Consultar todos los detalles de pedido
    @GetMapping
    public ResponseEntity<List<DetallePedido>> listarDetalles() {
        List<DetallePedido> detalles = detallePedidoRepositorio.findAll();
        return ResponseEntity.ok(detalles);
    }

    // Consultar un detalle por su ID
    @GetMapping("/{id}")
    public ResponseEntity<DetallePedido> obtenerDetalle(@PathVariable Integer id) {
        return detallePedidoRepositorio.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Registrar un nuevo detalle de pedido
    @PostMapping
    public ResponseEntity<DetallePedido> crearDetalle(@RequestBody DetallePedido detallePedido) {
        detallePedido.setIdDetalle(null);
        DetallePedido nuevoDetalle = detallePedidoRepositorio.save(detallePedido);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoDetalle);
    }

    // Actualizar un detalle de pedido
    @PutMapping("/{id}")
    public ResponseEntity<DetallePedido> actualizarDetalle(
            @PathVariable Integer id,
            @RequestBody DetallePedido datos) {

        return detallePedidoRepositorio.findById(id)
                .map(detalleExistente -> {
                    detalleExistente.setIdPedido(datos.getIdPedido());
                    detalleExistente.setIdProducto(datos.getIdProducto());
                    detalleExistente.setCantidad(datos.getCantidad());
                    detalleExistente.setPrecioUnitario(datos.getPrecioUnitario());

                    DetallePedido actualizado = detallePedidoRepositorio.save(detalleExistente);
                    return ResponseEntity.ok(actualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar un detalle de pedido
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDetalle(@PathVariable Integer id) {
        if (!detallePedidoRepositorio.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        detallePedidoRepositorio.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}