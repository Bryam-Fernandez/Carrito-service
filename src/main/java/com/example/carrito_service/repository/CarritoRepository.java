package com.example.carrito_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.carrito_service.model.Carrito;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    
    // Buscar carrito por ID de cliente (cada cliente tiene UN carrito)
    Optional<Carrito> findByClienteId(Long clienteId);
    
    // Verificar si un cliente ya tiene carrito
    boolean existsByClienteId(Long clienteId);
    
    // Eliminar carrito por ID de cliente
    @Modifying
    @Transactional
    @Query("DELETE FROM Carrito c WHERE c.clienteId = :clienteId")
    void deleteByClienteId(@Param("clienteId") Long clienteId);
    
    // Buscar carritos activos (con items)
    @Query("SELECT c FROM Carrito c WHERE SIZE(c.items) > 0")
    List<Carrito> findCarritosConItems();
    
    // Buscar carrito con sus items (fetch eager)
    @Query("SELECT c FROM Carrito c LEFT JOIN FETCH c.items WHERE c.clienteId = :clienteId")
    Optional<Carrito> findByClienteIdWithItems(@Param("clienteId") Long clienteId);
    
    // Contar items en carrito
    @Query("SELECT COUNT(i) FROM Carrito c JOIN c.items i WHERE c.clienteId = :clienteId")
    int countItemsByClienteId(@Param("clienteId") Long clienteId);
}