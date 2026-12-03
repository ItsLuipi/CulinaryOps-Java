/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.culinaryops.domain.model;

import com.culinaryops.domain.exception.InsufficientStockException;
import com.culinaryops.domain.model.enums.StockMovementType;
import com.culinaryops.domain.model.enums.UnitType;
import com.culinaryops.domain.model.enums.WasteLevel;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


public class Ingredient extends BaseEntity {

    public static final double MAX_PURCHASE_PRICE = 10_000.0;
    public static final double MAX_PURCHASE_QUANTITY = 1_000_000.0;

    private String name;
    private String category;
    private UnitType unit;
    private double purchasePrice;
    private double purchaseQuantity;
    private double unitPrice;
    private double stockQuantity;
    private double wastePercentage;
    private boolean isPerishable;
    private LocalDate expirationDate;

    public Ingredient(
            String id,
            String name,
            String category,
            UnitType unit,
            double unitPrice,
            double wastePercentage,
            boolean isPerishable) {
        this(id, name, category, unit, unitPrice, 1.0, wastePercentage, isPerishable);
    }

    public Ingredient(
            String id,
            String name,
            String category,
            UnitType unit,
            double purchasePrice,
            double purchaseQuantity,
            double wastePercentage,
            boolean isPerishable) {
        this(id, name, category, unit, purchasePrice, purchaseQuantity, 0.0,
                wastePercentage, isPerishable, null, LocalDateTime.now(), LocalDateTime.now());
    }

    public Ingredient(
            String id,
            String name,
            String category,
            UnitType unit,
            double unitPrice,
            double stockQuantity,
            double wastePercentage,
            boolean isPerishable,
            LocalDate expirationDate,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this(id, name, category, unit, unitPrice, 1.0, stockQuantity,
                wastePercentage, isPerishable, expirationDate, createdAt, updatedAt);
    }

    public Ingredient(
            String id,
            String name,
            String category,
            UnitType unit,
            double purchasePrice,
            double purchaseQuantity,
            double stockQuantity,
            double wastePercentage,
            boolean isPerishable,
            LocalDate expirationDate,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        super(id, createdAt, updatedAt);
        this.name = validateName(name);
        this.category = normalizeCategory(category);
        this.unit = validateUnit(unit);
        this.purchasePrice = validatePurchasePrice(purchasePrice);
        this.purchaseQuantity = validatePositiveQuantity(purchaseQuantity);
        this.unitPrice = this.purchasePrice / this.purchaseQuantity;
        this.stockQuantity = validateNonNegative(stockQuantity, "La cantidad en el inventario no puede ser menor a 0.");
        this.wastePercentage = validateWastePercentage(wastePercentage);
        this.isPerishable = isPerishable;
        this.expirationDate = isPerishable ? validateExpirationDate(expirationDate) : null;
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("No puede estar vacío el nombre.");
        }
        return name.trim();
    }

    private static String normalizeCategory(String category) {
        return (category == null || category.isBlank()) ? "General" : category.trim();
    }

    private static UnitType validateUnit(UnitType unit) {
        if (unit == null) {
            throw new IllegalArgumentException("La unidad es obligatoria.");
        }
        return unit;
    }

    private static double validateNonNegative(double value, String message) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static double validatePurchasePrice(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new IllegalArgumentException("El precio no puede ser menor a 0.");
        }
        if (value > MAX_PURCHASE_PRICE) {
            throw new IllegalArgumentException(
                    "El precio de compra no puede superar $" + (int) MAX_PURCHASE_PRICE + " USD.");
        }
        return value;
    }

    private static double validatePositiveQuantity(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            throw new IllegalArgumentException("La cantidad por compra debe ser mayor a 0.");
        }
        if (value > MAX_PURCHASE_QUANTITY) {
            throw new IllegalArgumentException(
                    "La presentación por compra no puede superar " + (long) MAX_PURCHASE_QUANTITY + ".");
        }
        return value;
    }

    private static LocalDate validateExpirationDate(LocalDate date) {
        if (date != null && date.getYear() < LocalDate.now().getYear()) {
            throw new IllegalArgumentException(
                    "La fecha de vencimiento no puede ser menor al año actual (" + LocalDate.now().getYear() + ").");
        }
        return date;
    }

    private static double validateWastePercentage(double wastePercentage) {
        if (wastePercentage < 0 || wastePercentage >= 100) {
            throw new IllegalArgumentException("El porcentaje no puede ser menor a 0 o mayor/igual a 100.");
        }
        return wastePercentage;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public UnitType getUnit() {
        return unit;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public double getPurchaseQuantity() {
        return purchaseQuantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getStockQuantity() {
        return stockQuantity;
    }

    public double getWastePercentage() {
        return wastePercentage;
    }

    public boolean isPerishable() {
        return isPerishable;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void updateTechnicalSheet(
            String name,
            String category,
            UnitType unit,
            double unitPrice,
            double wastePercentage,
            boolean isPerishable) {
        updateTechnicalSheet(name, category, unit, unitPrice, 1.0, wastePercentage, isPerishable);
    }

    public void updateTechnicalSheet(
            String name,
            String category,
            UnitType unit,
            double purchasePrice,
            double purchaseQuantity,
            double wastePercentage,
            boolean isPerishable) {
        this.name = validateName(name);
        this.category = normalizeCategory(category);
        UnitType nextUnit = validateUnit(unit);
        if (this.unit != nextUnit) {
            this.stockQuantity = 0.0; // Evita multiplicar stock antiguo (ej. gramos) como la nueva unidad
        }
        this.unit = nextUnit;
        this.purchasePrice = validatePurchasePrice(purchasePrice);
        this.purchaseQuantity = validatePositiveQuantity(purchaseQuantity);
        this.unitPrice = this.purchasePrice / this.purchaseQuantity;
        this.wastePercentage = validateWastePercentage(wastePercentage);
        this.isPerishable = isPerishable;
        if (!isPerishable) {
            this.expirationDate = null;
        }
        markUpdated();
    }


    public void applyStockMovement(StockMovementType mode, double quantity) {
        applyStockMovement(mode, quantity, null, null);
    }

    public void applyStockMovement(
            StockMovementType mode,
            double quantity,
            Double updatedUnitPrice,
            LocalDate newExpirationDate) {
        if (mode == null) {
            throw new IllegalArgumentException("El tipo de movimiento es obligatorio.");
        }
        validateNonNegative(quantity, "La cantidad del movimiento no puede ser negativa.");
        if (updatedUnitPrice != null) {
            validatePurchasePrice(updatedUnitPrice);
        }
        if (this.isPerishable && newExpirationDate != null) {
            validateExpirationDate(newExpirationDate);
        }

        double nextStock = switch (mode) {
            case ADD -> this.stockQuantity + quantity;
            case SUBTRACT -> this.stockQuantity - quantity;
            case SET -> quantity;
        };

        if (nextStock < 0) {
            throw new InsufficientStockException(
                    "Stock insuficiente para '" + this.name + "'. Disponible: "
                            + this.stockQuantity + " " + this.unit.getSymbol());
        }

        this.stockQuantity = nextStock;
        if (updatedUnitPrice != null) {
            this.purchasePrice = updatedUnitPrice;
            this.purchaseQuantity = 1.0;
            this.unitPrice = updatedUnitPrice;
        }
        if (this.isPerishable && newExpirationDate != null) {
            this.expirationDate = newExpirationDate;
        }
        markUpdated();
    }

    public double getEffectiveUnitPrice() {
        double yieldFactor = 1.0 - (wastePercentage / 100.0);
        if (yieldFactor <= 0) {
            return unitPrice;
        }
        return unitPrice / yieldFactor;
    }


    public double getTotalStockValue() {
        return stockQuantity * unitPrice;
    }

    public double getTotalEffectiveStockValue() {
        double usefulQuantity = stockQuantity * (1.0 - (wastePercentage / 100.0));
        return usefulQuantity * getEffectiveUnitPrice();
    }

    public WasteLevel getWasteLevel() {
        if (wastePercentage < 3.0) {
            return WasteLevel.LOW;
        }
        if (wastePercentage <= 10.0) {
            return WasteLevel.MEDIUM;
        }
        return WasteLevel.HIGH;
    }

    public boolean isLowStock() {
        return isLowStock(2.0);
    }

    public boolean isLowStock(double threshold) {
        return this.stockQuantity <= threshold;
    }

    public Long getDaysUntilExpiration() {
        if (expirationDate == null) {
            return null;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
    }

    public boolean isExpiringSoon() {
        return isExpiringSoon(7);
    }

    public boolean isExpiringSoon(int daysThreshold) {
        Long days = getDaysUntilExpiration();
        return days != null && days <= daysThreshold;
    }
}
