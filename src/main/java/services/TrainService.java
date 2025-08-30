package services;

import Entites.Train;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TrainService {
    private List<Train> trainList;
    private ObjectMapper objectMapper = new ObjectMapper();
    private static final String TRAIN_FILE_PATH = "../localDb/train.json";

    public TrainService() throws IOException {
        File trainFile = new File(TRAIN_FILE_PATH);
        if (trainFile.exists()) {
            trainList = objectMapper.readValue(trainFile, new TypeReference<List<Train>>() {});
        } else {
            throw new IOException("Train file not found at: " + TRAIN_FILE_PATH);
        }
    }

    // Source aur Destination ke basis pe train search
    public List<Train> searchTrains(String source, String destination) {
        return trainList.stream()
                .filter(train -> validTrain(train, source, destination))
                .collect(Collectors.toList());
    }

    // Nayi train add ya update karna
    public void addTrain(Train newTrain) {
        Optional<Train> existingTrain = trainList.stream()
                .filter(train -> train.getTrainId().equalsIgnoreCase(newTrain.getTrainId()))
                .findFirst();

        if (existingTrain.isPresent()) {
            updateTrain(newTrain);  // Agar already exist karta hai to update
        } else {
            trainList.add(newTrain); // Otherwise add new
        }
        saveTrainListToFile();
    }

    // Train list ko JSON file me save karna
    private void saveTrainListToFile() {
        try {
            objectMapper.writeValue(new File(TRAIN_FILE_PATH), trainList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Train valid hai ya nahi (source se destination tak exist karta hai)
    private boolean validTrain(Train train, String source, String destination) {
        List<String> stationOrder = train.getStations();

        int sourceIndex = -1;
        int destinationIndex = -1;

        for (int i = 0; i < stationOrder.size(); i++) {
            if (stationOrder.get(i).equalsIgnoreCase(source)) {
                sourceIndex = i;
            }
            if (stationOrder.get(i).equalsIgnoreCase(destination)) {
                destinationIndex = i;
            }
        }

        return sourceIndex != -1 && destinationIndex != -1 && sourceIndex < destinationIndex;
    }

    // Update train (agar already present hai)
    private void updateTrain(Train updatedTrain) {
        for (int i = 0; i < trainList.size(); i++) {
            if (trainList.get(i).getTrainId().equalsIgnoreCase(updatedTrain.getTrainId())) {
                trainList.set(i, updatedTrain);
                break;
            }
        }
    }

    public List<Train> getTrain(String source, String destination) {
        return trainList.stream()
                .filter(t -> t.getSource().equalsIgnoreCase(source)
                        && t.getDestination().equalsIgnoreCase(destination))
                .collect(Collectors.toList());
    }
}
