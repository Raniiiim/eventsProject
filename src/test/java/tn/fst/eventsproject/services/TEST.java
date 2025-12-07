package tn.fst.eventsproject.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import tn.fst.eventsproject.entities.Event;
import tn.fst.eventsproject.entities.Logistics;
import tn.fst.eventsproject.entities.Participant;
import tn.fst.eventsproject.entities.Tache;
import tn.fst.eventsproject.repositories.EventRepository;
import tn.fst.eventsproject.repositories.LogisticsRepository;
import tn.fst.eventsproject.repositories.ParticipantRepository;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventServicesImplTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private ParticipantRepository participantRepository;

    @Mock
    private LogisticsRepository logisticsRepository;

    @InjectMocks
    private EventServicesImpl eventServices;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAddParticipant() {
        Participant participant = new Participant();
        participant.setIdPart(1);

        when(participantRepository.save(participant)).thenReturn(participant);

        Participant result = eventServices.addParticipant(participant);
        assertEquals(participant, result);
        verify(participantRepository, times(1)).save(participant);
    }

    @Test
    void testAddAffectEvenParticipant_WithSingleParticipant() {
        Event event = new Event();
        event.setDescription("Event1");

        Participant participant = new Participant();
        participant.setIdPart(1);

        when(participantRepository.findById(1)).thenReturn(Optional.of(participant));
        when(eventRepository.save(event)).thenReturn(event);

        Event result = eventServices.addAffectEvenParticipant(event, 1);

        assertNotNull(participant.getEvents());
        assertTrue(participant.getEvents().contains(event));
        assertEquals(event, result);
    }

    @Test
    void testAddAffectEvenParticipant_WithMultipleParticipants() {
        Event event = new Event();
        event.setDescription("Event Multi");

        Participant p1 = new Participant();
        p1.setIdPart(1);
        Participant p2 = new Participant();
        p2.setIdPart(2);

        Set<Participant> participants = new HashSet<>(Arrays.asList(p1, p2));
        event.setParticipants(participants);

        when(participantRepository.findById(1)).thenReturn(Optional.of(p1));
        when(participantRepository.findById(2)).thenReturn(Optional.of(p2));
        when(eventRepository.save(event)).thenReturn(event);

        Event result = eventServices.addAffectEvenParticipant(event);

        assertTrue(p1.getEvents().contains(event));
        assertTrue(p2.getEvents().contains(event));
        assertEquals(event, result);
    }

    @Test
    void testAddAffectLog() {
        Event event = new Event();
        event.setDescription("EventLog");

        when(eventRepository.findByDescription("EventLog")).thenReturn(event);

        Logistics logistics = new Logistics();
        logistics.setPrixUnit(10f);
        logistics.setQuantite(2);
        logistics.setReserve(true);

        when(logisticsRepository.save(logistics)).thenReturn(logistics);

        Logistics result = eventServices.addAffectLog(logistics, "EventLog");

        assertTrue(event.getLogistics().contains(logistics));
        assertEquals(logistics, result);
    }


    @Test
    void testCalculCout() {
        Event event = new Event();
        event.setDescription("Event Cout");

        Logistics logistics = new Logistics();
        logistics.setPrixUnit(10f);
        logistics.setQuantite(2);
        logistics.setReserve(true);

        event.setLogistics(new HashSet<>(Collections.singletonList(logistics)));

        when(eventRepository.findByParticipants_NomAndParticipants_PrenomAndParticipants_Tache(
                "Tounsi", "Ahmed", Tache.ORGANISATEUR))
                .thenReturn(Collections.singletonList(event));

        when(eventRepository.save(event)).thenReturn(event);

        eventServices.calculCout();

        assertEquals(20f, event.getCout());
        verify(eventRepository, times(1)).save(event);
    }
}
