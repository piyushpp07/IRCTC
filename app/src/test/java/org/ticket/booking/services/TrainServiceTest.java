package org.ticket.booking.services;

import org.junit.Test;
import org.ticket.booking.entities.Train;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

public class TrainServiceTest {
    @Test
    public void testSearchTrains_KolkataToChennai() throws IOException {
        TrainService service = new TrainService();
        List<Train> trains = service.searchTrains("kolkata", "chennai");
        assertFalse("Should find at least one train from kolkata to chennai", trains.isEmpty());
        boolean found = trains.stream().anyMatch(t -> t.getTrainId().equalsIgnoreCase("kolche"));
        assertTrue("kolche train should be found", found);
    }

    @Test
    public void testSearchTrains_BangaloreToDelhi() throws IOException {
        TrainService service = new TrainService();
        List<Train> trains = service.searchTrains("bangalore", "delhi");
        assertFalse("Should find at least one train from bangalore to delhi", trains.isEmpty());
        boolean found = trains.stream().anyMatch(t -> t.getTrainId().equalsIgnoreCase("bacs"));
        assertTrue("bacs train should be found", found);
    }

    @Test
    public void testSearchTrains_NoMatch() throws IOException {
        TrainService service = new TrainService();
        List<Train> trains = service.searchTrains("kolkata", "mumbai");
        assertTrue("Should not find any train from kolkata to mumbai", trains.isEmpty());
    }
}

