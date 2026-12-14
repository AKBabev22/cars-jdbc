package org.example.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.example.model.Car;
import org.example.service.CarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cars")
public class CarController {
    private final CarService service;

    public CarController(CarService service) {
        this.service = service;
    }

    @GetMapping
    public List<Car> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Car findById(@PathVariable long id) {
        return service.findById(id);
    }

    @GetMapping("/search")
    public List<Car> findWithMileageAtMost(@RequestParam long maxMileage) {
        return service.findWithMileageAtMost(maxMileage);
    }

    @PostMapping
    public ResponseEntity<Car> create(@Valid @RequestBody Car car) {
        Car created = service.create(car);
        return ResponseEntity
                .created(URI.create("/api/cars/" + created.getId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public Car update(@PathVariable long id, @Valid @RequestBody Car car) {
        return service.update(id, car);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
