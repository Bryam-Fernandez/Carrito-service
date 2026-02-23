package com.example.carrito_service.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "items_carrito")
public class ItemCarrito {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "carrito_id", nullable = false)
    private Carrito carrito;
    
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    
    @Column(name = "producto_nombre")
    private String productoNombre;
    
    @Column(name = "producto_precio", nullable = false)
    private BigDecimal productoPrecio;
    
    @Column(nullable = false)
    private int cantidad;
    
    private String tamaño;
    
    @Column(length = 500)
    private String toppings; // Guardamos como String igual que en tu modelo
    
    @Column(name = "imagen_url")
    private String imagenUrl;
    
    // Constructor vacío
    public ItemCarrito() {}
    
    // Constructor similar al tuyo
    public ItemCarrito(Long productoId, String productoNombre, BigDecimal productoPrecio, 
                       int cantidad, String tamaño, String toppings, String imagenUrl) {
        this.productoId = productoId;
        this.productoNombre = productoNombre;
        this.productoPrecio = productoPrecio;
        this.cantidad = cantidad;
        this.tamaño = tamaño;
        this.toppings = toppings;
        this.imagenUrl = imagenUrl;
    }
    
    // Método getSubtotal() igual que en tu modelo
    public BigDecimal getSubtotal() {
        if (productoPrecio != null) {
            return productoPrecio.multiply(BigDecimal.valueOf(cantidad));
        }
        return BigDecimal.ZERO;
    }
    
    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Carrito getCarrito() { return carrito; }
    public void setCarrito(Carrito carrito) { this.carrito = carrito; }
    
    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }
    
    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    
    public BigDecimal getProductoPrecio() { return productoPrecio; }
    public void setProductoPrecio(BigDecimal productoPrecio) { this.productoPrecio = productoPrecio; }
    
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    
    public String getTamaño() { return tamaño; }
    public void setTamaño(String tamaño) { this.tamaño = tamaño; }
    
    public String getToppings() { return toppings; }
    public void setToppings(String toppings) { this.toppings = toppings; }
    
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
}