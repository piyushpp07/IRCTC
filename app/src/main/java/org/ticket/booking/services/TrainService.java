package org.ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ticket.booking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TrainService {

    private final List<Train> trainList;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String TRAIN_DB_PATH = "app/src/main/java/org/ticket/booking/localDB/trains.json";

    public TrainService() throws IOException {
        File trains = new File(TRAIN_DB_PATH);
        trainList = objectMapper.readValue(trains, new TypeReference<List<Train>>() {});
        System.out.println("Loaded trains from JSON: " + trainList.size());
        for (Train t : trainList) {
            System.out.println("Train: " + t.getTrainId() + " | Stations: " + t.getStations());
        }
    }

    /**
     * Returns all trains that go from source to destination (case-insensitive, in order).
     * If source or destination is null/empty, returns an empty list.
     */
    public List<Train> searchTrains(String source, String destination) {
        if (source == null || destination == null || source.isEmpty() || destination.isEmpty()) {
            System.out.println("Source or destination is empty/null. Returning no trains.");
            return new ArrayList<>();
        }
        String src = source.trim().toLowerCase();
        String dst = destination.trim().toLowerCase();
        List<Train> result = trainList.stream()
                .filter(train -> isValidRoute(train, src, dst))
                .collect(Collectors.toList());
        System.out.println("Searched for trains from '" + src + "' to '" + dst + "'. Found: " + result.size());
        for (Train t : result) {
            System.out.println("Matched Train: " + t.getTrainId() + " | Stations: " + t.getStations());
        }
        return result;
    }

    /**
     * Returns true if the train goes from source to destination (case-insensitive, in order).
     */
    private boolean isValidRoute(Train train, String source, String destination) {
        List<String> stations = train.getStations();
        System.out.println("Checking train: " + train.getTrainId());
        if (stations == null || stations.isEmpty()) {
            System.out.println("  [WARN] Train has null or empty stations list!");
            return false;
        }
        System.out.println("  Original stations: " + stations);
        List<String> lowerStations = stations.stream().map(s -> s == null ? "" : s.toLowerCase()).collect(Collectors.toList());
        System.out.println("  Lowercased stations: " + lowerStations);
        int srcIdx = lowerStations.indexOf(source);
        int dstIdx = lowerStations.indexOf(destination);
        System.out.println("  Source: '" + source + "' at index " + srcIdx + ", Destination: '" + destination + "' at index " + dstIdx);
        boolean match = srcIdx != -1 && dstIdx != -1 && srcIdx < dstIdx;
        System.out.println("  Match: " + match);
        return match;
    }

    public void addTrain(Train newTrain) {
        Optional<Train> existingTrain = trainList.stream()
                .filter(train -> train.getTrainId().equalsIgnoreCase(newTrain.getTrainId()))
                .findFirst();
        if (existingTrain.isPresent()) {
            updateTrain(newTrain);
        } else {
            trainList.add(newTrain);
            saveTrainListToFile();
        }
    }

    public void updateTrain(Train updatedTrain) {
        OptionalInt index = IntStream.range(0, trainList.size())
                .filter(i -> trainList.get(i).getTrainId().equalsIgnoreCase(updatedTrain.getTrainId()))
                .findFirst();
        if (index.isPresent()) {
            trainList.set(index.getAsInt(), updatedTrain);
            saveTrainListToFile();
        } else {
            addTrain(updatedTrain);
        }
    }

    private void saveTrainListToFile() {
        try {
            objectMapper.writeValue(new File(TRAIN_DB_PATH), trainList);
        } catch (IOException e) {
            System.err.println("Failed to save train list: " + e.getMessage());
        }
    }

    public List<Train> getAllTrains() {
        return new ArrayList<>(trainList);
    }
}