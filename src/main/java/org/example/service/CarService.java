package org.example.service;

import java.util.List;

import org.example.model.Car;
import org.example.repository.CarRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CarService {
    private final CarRepository repository;

    public CarService(CarRepository repository) {
        this.repository = repository;
    }

    public List<Car> findAll() {
        return repository.findAll();
    }

    public Car findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Не е намерен автомобил с номер " + id + "."));
    }

    public Car create(Car car) {
        car.setId(null);
        return repository.save(car);
    }

    public Car update(long id, Car car) {
        if (repository.update(id, car) == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Не е намерен автомобил с номер " + id + ".");
        }
        return findById(id);
    }

    public void deleteById(long id) {
        if (repository.deleteById(id) == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Не е намерен автомобил с номер " + id + ".");
        }
    }

    public List<Car> findWithMileageAtMost(long maximumMileage) {
        if (maximumMileage < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Пробегът не може да бъде отрицателно число.");
        }
        return repository.findWithMileageAtMost(maximumMileage);
    }
}


