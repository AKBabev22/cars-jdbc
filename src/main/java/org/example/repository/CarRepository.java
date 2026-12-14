package org.example.repository;

import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.example.model.Car;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class CarRepository {
    private static final RowMapper<Car> ROW_MAPPER = (resultSet, rowNumber) ->
            new Car(
                    resultSet.getLong("id"),
                    resultSet.getString("brand"),
                    resultSet.getString("model"),
                    resultSet.getInt("model_year"),
                    resultSet.getLong("mileage"));

    private final JdbcTemplate jdbcTemplate;

    public CarRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Car> findAll() {
        return jdbcTemplate.query(
                "SELECT id, brand, model, model_year, mileage FROM cars ORDER BY id",
                ROW_MAPPER);
    }

    public Optional<Car> findById(long id) {
        return jdbcTemplate.query(
                        "SELECT id, brand, model, model_year, mileage FROM cars WHERE id = ?",
                        ROW_MAPPER,
                        id)
                .stream()
                .findFirst();
    }

    public Car save(Car car) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO cars (brand, model, model_year, mileage) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, car.getBrand());
            statement.setString(2, car.getModel());
            statement.setInt(3, car.getYear());
            statement.setLong(4, car.getMileage());
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("Database did not return an ID for the new car.");
        }
        car.setId(generatedId.longValue());
        return car;
    }

    public int update(long id, Car car) {
        return jdbcTemplate.update(
                "UPDATE cars SET brand = ?, model = ?, model_year = ?, mileage = ? WHERE id = ?",
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getMileage(),
                id);
    }

    public int deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM cars WHERE id = ?", id);
    }

    public List<Car> findWithMileageAtMost(long maximumMileage) {
        return jdbcTemplate.query(
                "SELECT id, brand, model, model_year, mileage FROM cars WHERE mileage <= ? ORDER BY mileage",
                ROW_MAPPER,
                maximumMileage);
    }
}


