package com.parking.parkinglot.ejb;

import com.parking.parkinglot.common.CarDto;
import com.parking.parkinglot.common.CarPhotoDto;
import de.hilling.junit.cdi.CdiTestJunitExtension;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * C. Integration test - the CRUD for cars (lab 7) and the car photos (lab 9), run against the in-memory
 * H2 database. The database is shared by all tests of the run, so every test uses its own license plates,
 * parking spots and owners.
 */
@ExtendWith(CdiTestJunitExtension.class)
class CarsBeanTest {

    @Inject
    CarsBean carsBean;

    @Inject
    UsersBean usersBean;

    @Test
    void createCar_thenFindAllCars_containsTheCarWithItsOwner() {
        Long ownerId = createUser("owner1");

        carsBean.createCar("TST01AAA", "Spot T1", ownerId);

        CarDto car = findByPlate("TST01AAA").orElseThrow();
        assertEquals("Spot T1", car.getParkingSpot());
        assertEquals("owner1", car.getOwnerName());
    }

    @Test
    void findById_existingAndMissingCar() {
        Long ownerId = createUser("owner2");
        carsBean.createCar("TST02AAA", "Spot T2", ownerId);
        Long carId = findByPlate("TST02AAA").orElseThrow().getId();

        CarDto found = carsBean.findById(carId);

        assertEquals("TST02AAA", found.getLicensePlate());
        assertNull(carsBean.findById(-12345L));
    }

    @Test
    void updateCar_changesPlateSpotAndOwner_withoutDeletingTheCar() {
        // regression test: with orphanRemoval = true on User.cars, removing the car from the old owner's
        // collection used to delete the car instead of moving it to the new owner
        Long oldOwnerId = createUser("owner3");
        Long newOwnerId = createUser("owner4");
        carsBean.createCar("TST03AAA", "Spot T3", oldOwnerId);
        Long carId = findByPlate("TST03AAA").orElseThrow().getId();

        carsBean.updateCar(carId, "TST03BBB", "Spot T3b", newOwnerId);

        CarDto updated = carsBean.findById(carId);
        assertNotNull(updated, "the car must still exist after changing its owner");
        assertEquals("TST03BBB", updated.getLicensePlate());
        assertEquals("Spot T3b", updated.getParkingSpot());
        assertEquals("owner4", updated.getOwnerName());
    }

    @Test
    void deleteCarsByIds_removesOnlyTheSelectedCars() {
        Long ownerId = createUser("owner5");
        carsBean.createCar("TST05AAA", "Spot T5a", ownerId);
        carsBean.createCar("TST05BBB", "Spot T5b", ownerId);
        Long toDelete = findByPlate("TST05AAA").orElseThrow().getId();

        carsBean.deleteCarsByIds(List.of(toDelete));

        assertTrue(findByPlate("TST05AAA").isEmpty());
        assertTrue(findByPlate("TST05BBB").isPresent());
    }

    @Test
    void addPhotoToCar_thenFindPhotoByCarId_returnsThePhoto_andANewPhotoReplacesTheOldOne() {
        Long ownerId = createUser("owner6");
        carsBean.createCar("TST06AAA", "Spot T6", ownerId);
        Long carId = findByPlate("TST06AAA").orElseThrow().getId();
        assertNull(carsBean.findPhotoByCarId(carId));

        carsBean.addPhotoToCar(carId, "first.png", "image/png", new byte[]{1, 2, 3});
        carsBean.addPhotoToCar(carId, "second.jpg", "image/jpeg", new byte[]{4, 5});

        CarPhotoDto photo = carsBean.findPhotoByCarId(carId);
        assertEquals("second.jpg", photo.getFilename());
        assertEquals("image/jpeg", photo.getFileType());
        assertArrayEquals(new byte[]{4, 5}, photo.getFileContent());
    }

    @Test
    void deletingACar_alsoDeletesItsPhoto() {
        Long ownerId = createUser("owner7");
        carsBean.createCar("TST07AAA", "Spot T7", ownerId);
        Long carId = findByPlate("TST07AAA").orElseThrow().getId();
        carsBean.addPhotoToCar(carId, "car.png", "image/png", new byte[]{9});

        carsBean.deleteCarsByIds(List.of(carId));

        assertNull(carsBean.findPhotoByCarId(carId));
    }

    private Long createUser(String username) {
        usersBean.createUser(username, username + "@test.com", "password", List.of());
        return usersBean.findAllUsers().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private Optional<CarDto> findByPlate(String licensePlate) {
        return carsBean.findAllCars().stream()
                .filter(c -> c.getLicensePlate().equals(licensePlate))
                .findFirst();
    }
}
