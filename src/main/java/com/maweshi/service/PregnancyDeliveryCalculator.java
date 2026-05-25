package com.maweshi.service;

import com.maweshi.entity.AnimalType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

@Component
public class PregnancyDeliveryCalculator {

    private static final int DEFAULT_GESTATION_DAYS = 280;

    private static final Map<AnimalType, Integer> GESTATION_DAYS = new EnumMap<>(AnimalType.class);

    static {
        GESTATION_DAYS.put(AnimalType.COW, 283);
        GESTATION_DAYS.put(AnimalType.BUFFALO, 310);
        GESTATION_DAYS.put(AnimalType.GOAT, 150);
        GESTATION_DAYS.put(AnimalType.SHEEP, 147);
        GESTATION_DAYS.put(AnimalType.CAMEL, 390);
        GESTATION_DAYS.put(AnimalType.OTHER, DEFAULT_GESTATION_DAYS);
    }

    public LocalDate calculateExpectedDeliveryDate(LocalDate pregnancyDate, AnimalType animalType) {
        int gestationDays = GESTATION_DAYS.getOrDefault(animalType, DEFAULT_GESTATION_DAYS);
        return pregnancyDate.plusDays(gestationDays);
    }
}
