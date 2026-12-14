package org.example.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class Car {
    private Long id;

    @NotBlank(message = "Марката е задължителна.")
    @Size(max = 60, message = "Марката може да бъде най-много 60 символа.")
    private String brand;

    @NotBlank(message = "Моделът е задължителен.")
    @Size(max = 60, message = "Моделът може да бъде най-много 60 символа.")
    private String model;

    @Min(value = 1886, message = "Годината трябва да е 1886 или по-късна.")
    @Max(value = 2100, message = "Годината не може да е след 2100.")
    private int year;

    @PositiveOrZero(message = "Пробегът не може да бъде отрицателен.")
    private long mileage;

    public Car() {
    }

    public Car(Long id, String brand, String model, int year, long mileage) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.mileage = mileage;
    }

    public Car(String brand, String model, int year, long mileage) {
        this(null, brand, model, year, mileage);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public long getMileage() {
        return mileage;
    }

    public void setMileage(long mileage) {
        this.mileage = mileage;
    }

    @Override
    public String toString() {
        return "Автомобил{" +
                "id=" + id +
                ", марка='" + brand + '\'' +
                ", модел='" + model + '\'' +
                ", година=" + year +
                ", пробег=" + mileage + " км" +
                '}';
    }
}
