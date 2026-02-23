// carrito-service/src/main/java/com/bobax/carrito_service/service/CarritoService.java
package com.example.carrito_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.carrito_service.dto.CarritoDTO;
import com.example.carrito_service.dto.ItemCarritoDTO;
import com.example.carrito_service.model.Carrito;
import com.example.carrito_service.model.ItemCarrito;
import com.example.carrito_service.repository.CarritoRepository;
import com.example.carrito_service.repository.ItemCarritoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CarritoService {
    
    @Autowired
    private CarritoRepository carritoRepository;
    
    @Autowired
    private ItemCarritoRepository itemCarritoRepository;
    
    // Obtener carrito por cliente (si no existe, lo crea)
    @Transactional
    public CarritoDTO obtenerCarritoPorCliente(Long clienteId) {
        Carrito carrito = carritoRepository.findByClienteId(clienteId)
            .orElseGet(() -> {
                Carrito nuevo = new Carrito();
                nuevo.setClienteId(clienteId);
                return carritoRepository.save(nuevo);
            });
        
        return convertToDTO(carrito);
    }
    
    // Agregar item al carrito
    @Transactional
    public CarritoDTO agregarItem(Long clienteId, ItemCarritoDTO itemDTO) {
        // Obtener o crear carrito
        Carrito carrito = carritoRepository.findByClienteId(clienteId)
            .orElseGet(() -> {
                Carrito nuevo = new Carrito();
                nuevo.setClienteId(clienteId);
                return carritoRepository.save(nuevo);
            });
        
        // Buscar si el producto ya existe en el carrito
        Optional<ItemCarrito> itemExistente = itemCarritoRepository
            .findByClienteIdAndProductoId(clienteId, itemDTO.getProductoId());
        
        if (itemExistente.isPresent()) {
            // Actualizar cantidad
            ItemCarrito item = itemExistente.get();
            item.setCantidad(item.getCantidad() + itemDTO.getCantidad());
            itemCarritoRepository.save(item);
        } else {
            // Crear nuevo item
            ItemCarrito nuevoItem = new ItemCarrito();
            nuevoItem.setCarrito(carrito);
            nuevoItem.setProductoId(itemDTO.getProductoId());
            nuevoItem.setProductoNombre(itemDTO.getProductoNombre());
            nuevoItem.setProductoPrecio(itemDTO.getProductoPrecio());
            nuevoItem.setCantidad(itemDTO.getCantidad());
            nuevoItem.setTamaño(itemDTO.getTamaño());
            nuevoItem.setToppings(itemDTO.getToppings());
            nuevoItem.setImagenUrl(itemDTO.getImagenUrl());
            
            itemCarritoRepository.save(nuevoItem);
        }
        
        // Recargar carrito actualizado
        Carrito carritoActualizado = carritoRepository.findByClienteIdWithItems(clienteId)
            .orElseThrow(() -> new RuntimeException("Carrito no encontrado"));
        
        return convertToDTO(carritoActualizado);
    }
    
    // Actualizar cantidad de un item
    @Transactional
    public CarritoDTO actualizarCantidad(Long clienteId, Long productoId, Integer cantidad) {
        if (cantidad <= 0) {
            // Si cantidad es 0 o negativa, eliminar el item
            return eliminarItem(clienteId, productoId);
        }
        
        ItemCarrito item = itemCarritoRepository
            .findByClienteIdAndProductoId(clienteId, productoId)
            .orElseThrow(() -> new RuntimeException("Item no encontrado"));
        
        item.setCantidad(cantidad);
        itemCarritoRepository.save(item);
        
        return obtenerCarritoPorCliente(clienteId);
    }
    
    // Eliminar un item del carrito
    @Transactional
    public CarritoDTO eliminarItem(Long clienteId, Long productoId) {
        itemCarritoRepository.deleteByClienteIdAndProductoId(clienteId, productoId);
        
        // Si el carrito se queda vacío, lo podemos mantener o eliminar
        return obtenerCarritoPorCliente(clienteId);
    }
    
    // Vaciar carrito completo
    @Transactional
    public void vaciarCarrito(Long clienteId) {
    	Carrito carrito = carritoRepository.findByClienteId(clienteId)
    		    .orElseThrow(() -> new RuntimeException("Carrito no encontrado"));
        
        itemCarritoRepository.deleteByCarritoId(carrito.getId());
    }
    
    // Eliminar carrito (y todos sus items)
    @Transactional
    public void eliminarCarrito(Long clienteId) {
        carritoRepository.deleteByClienteId(clienteId);
    }
    
    // Obtener total del carrito
    @Transactional(readOnly = true)
    public Double obtenerTotalCarrito(Long clienteId) {
        return itemCarritoRepository.sumTotalByClienteId(clienteId);
    }
    
    // Contar items en carrito
    @Transactional(readOnly = true)
    public int contarItems(Long clienteId) {
        return carritoRepository.countItemsByClienteId(clienteId);
    }
    
    // Métodos de conversión
    private CarritoDTO convertToDTO(Carrito carrito) {
        CarritoDTO dto = new CarritoDTO();
        dto.setId(carrito.getId());
        dto.setClienteId(carrito.getClienteId());
        
        List<ItemCarritoDTO> itemsDTO = carrito.getItems().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        dto.setItems(itemsDTO);
        dto.setTotal(carrito.getTotal());
        dto.setFechaCreacion(carrito.getFechaCreacion());
        dto.setFechaActualizacion(carrito.getFechaActualizacion());
        
        return dto;
    }
    
    private ItemCarritoDTO convertToDTO(ItemCarrito item) {
        ItemCarritoDTO dto = new ItemCarritoDTO();
        dto.setId(item.getId());
        dto.setProductoId(item.getProductoId());
        dto.setProductoNombre(item.getProductoNombre());
        dto.setProductoPrecio(item.getProductoPrecio());
        dto.setCantidad(item.getCantidad());
        dto.setTamaño(item.getTamaño());
        dto.setToppings(item.getToppings());
        dto.setImagenUrl(item.getImagenUrl());
        return dto;
    }
}