package com.example.carrito_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.carrito_service.model.ItemCarrito;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemCarritoRepository extends JpaRepository<ItemCarrito, Long> {
    
    // Buscar un item específico en el carrito de un cliente
    @Query("SELECT i FROM ItemCarrito i WHERE i.carrito.clienteId = :clienteId AND i.productoId = :productoId")
    Optional<ItemCarrito> findByClienteIdAndProductoId(@Param("clienteId") Long clienteId, 
                                                       @Param("productoId") Long productoId);
    
    // Buscar todos los items de un carrito
    List<ItemCarrito> findByCarritoId(Long carritoId);
    
    // Buscar todos los items de un cliente
    @Query("SELECT i FROM ItemCarrito i WHERE i.carrito.clienteId = :clienteId")
    List<ItemCarrito> findAllByClienteId(@Param("clienteId") Long clienteId);
    
    // Eliminar todos los items de un carrito
    @Modifying
    @Transactional
    @Query("DELETE FROM ItemCarrito i WHERE i.carrito.id = :carritoId")
    void deleteByCarritoId(@Param("carritoId") Long carritoId);
    
    // Eliminar un item específico por cliente y producto
    @Modifying
    @Transactional
    @Query("DELETE FROM ItemCarrito i WHERE i.carrito.clienteId = :clienteId AND i.productoId = :productoId")
    void deleteByClienteIdAndProductoId(@Param("clienteId") Long clienteId, 
                                        @Param("productoId") Long productoId);
    
    // Actualizar cantidad de un item
    @Modifying
    @Transactional
    @Query("UPDATE ItemCarrito i SET i.cantidad = :cantidad WHERE i.id = :itemId")
    int updateCantidad(@Param("itemId") Long itemId, @Param("cantidad") int cantidad);
    
    // Sumar el total del carrito
    @Query("SELECT SUM(i.productoPrecio * i.cantidad) FROM ItemCarrito i WHERE i.carrito.clienteId = :clienteId")
    Double sumTotalByClienteId(@Param("clienteId") Long clienteId);
    
    // Contar items de un producto en carritos (para reportes)
    @Query("SELECT SUM(i.cantidad) FROM ItemCarrito i WHERE i.productoId = :productoId")
    Integer countTotalCantidadByProductoId(@Param("productoId") Long productoId);
}