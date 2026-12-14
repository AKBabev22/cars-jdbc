package org.example.config;

import java.util.List;
import java.util.Scanner;

import org.example.model.Car;
import org.example.service.CarService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CarDemoRunner implements CommandLineRunner {
    private final CarService service;
    private final ConfigurableApplicationContext applicationContext;
    private final Scanner scanner = new Scanner(System.in);

    public CarDemoRunner(CarService service, ConfigurableApplicationContext applicationContext) {
        this.service = service;
        this.applicationContext = applicationContext;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n==============================================================");
        System.out.println("                 АВТОМОБИЛИ | JDBC + H2");
        System.out.println("==============================================================");

        while (true) {
            printMenu();
            try {
                switch (readInteger("Изберете операция: ", 0, 6)) {
                    case 1 -> printCars("АВТОМОБИЛИ В БАЗАТА", service.findAll());
                    case 2 -> findCar();
                    case 3 -> addCar();
                    case 4 -> updateCar();
                    case 5 -> deleteCar();
                    case 6 -> searchByMileage();
                    case 0 -> {
                        System.out.println("Програмата приключи. Довиждане!");
                        applicationContext.close();
                        return;
                    }
                    default -> throw new IllegalStateException("Непозната операция.");
                }
            } catch (InputClosedException exception) {
                System.out.println("\nВходът е приключил. Програмата затваря менюто.");
                applicationContext.close();
                return;
            } catch (ResponseStatusException exception) {
                System.out.println("\nГрешка: " + exception.getReason());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n---------------------- ГЛАВНО МЕНЮ ---------------------------");
        System.out.println("1. Покажи всички автомобили");
        System.out.println("2. Намери автомобил по номер");
        System.out.println("3. Добави автомобил");
        System.out.println("4. Промени автомобил");
        System.out.println("5. Изтрий автомобил");
        System.out.println("6. Търси по максимален пробег");
        System.out.println("0. Изход");
    }

    private void findCar() {
        long id = readLong("Въведете номер на автомобила: ", 1);
        Car car = service.findById(id);
        System.out.println("\nНамерен автомобил:");
        printCar(car);
    }

    private void addCar() {
        System.out.println("\n--- ДОБАВЯНЕ НА АВТОМОБИЛ ---");
        Car car = readCarDetails();
        Car addedCar = service.create(car);
        System.out.println("\nАвтомобилът е добавен успешно:");
        printCar(addedCar);
    }

    private void updateCar() {
        System.out.println("\n--- ПРОМЯНА НА АВТОМОБИЛ ---");
        long id = readLong("Въведете номер на автомобила за промяна: ", 1);
        Car updatedCar = service.update(id, readCarDetails());
        System.out.println("\nАвтомобилът е променен успешно:");
        printCar(updatedCar);
    }

    private void deleteCar() {
        System.out.println("\n--- ИЗТРИВАНЕ НА АВТОМОБИЛ ---");
        long id = readLong("Въведете номер на автомобила за изтриване: ", 1);
        service.deleteById(id);
        System.out.println("Автомобилът с номер " + id + " е изтрит.");
    }

    private void searchByMileage() {
        System.out.println("\n--- ТЪРСЕНЕ ПО ПРОБЕГ ---");
        long maximumMileage = readLong("Въведете максимален пробег в километри: ", 0);
        printCars("АВТОМОБИЛИ С ПРОБЕГ ДО " + maximumMileage + " КМ",
                service.findWithMileageAtMost(maximumMileage));
    }

    private Car readCarDetails() {
        String brand = readNonBlank("Марка: ");
        String model = readNonBlank("Модел: ");
        int year = readInteger("Година (1886–2100): ", 1886, 2100);
        long mileage = readLong("Пробег в километри: ", 0);
        return new Car(brand, model, year, mileage);
    }

    private String readNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = readLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Моля, въведете стойност.");
        }
    }

    private int readInteger(String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(readLine().trim());
                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                // Show the same guidance for non-numeric and out-of-range values.
            }
            System.out.printf("Моля, въведете цяло число от %d до %d.%n", minimum, maximum);
        }
    }

    private long readLong(String prompt, long minimum) {
        while (true) {
            System.out.print(prompt);
            try {
                long value = Long.parseLong(readLine().trim());
                if (value >= minimum) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                // Show the same guidance for non-numeric and negative values.
            }
            System.out.printf("Моля, въведете цяло число не по-малко от %d.%n", minimum);
        }
    }

    private String readLine() {
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine();
    }

    private void printCars(String title, List<Car> cars) {
        System.out.println("\n" + title);
        System.out.println("--------------------------------------------------------------");
        System.out.printf("%-5s | %-14s | %-16s | %6s | %14s%n",
                "№", "МАРКА", "МОДЕЛ", "ГОД.", "ПРОБЕГ (км)");
        System.out.println("--------------------------------------------------------------");
        if (cars.isEmpty()) {
            System.out.println("Няма намерени автомобили.");
        } else {
            cars.forEach(this::printCarRow);
        }
        System.out.printf("Общо записи: %d%n", cars.size());
    }

    private void printCar(Car car) {
        System.out.printf("  № %d | %s %s | %d г. | пробег: %d км%n",
                car.getId(), car.getBrand(), car.getModel(),
                car.getYear(), car.getMileage());
    }

    private void printCarRow(Car car) {
        System.out.printf("%-5d | %-14s | %-16s | %6d | %14d%n",
                car.getId(), car.getBrand(), car.getModel(),
                car.getYear(), car.getMileage());
    }

    private static class InputClosedException extends RuntimeException {
    }
}
