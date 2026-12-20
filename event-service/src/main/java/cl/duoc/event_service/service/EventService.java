package cl.duoc.event_service.service;

import cl.duoc.event_service.entity.Event;
import cl.duoc.event_service.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    // Obtener todos los eventos activos
    public List<Event> getAllEvents() {
        return eventRepository.findByActiveTrue();
    }

    // Obtener evento por ID
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado: " + id));
    }

    // Crear evento
    public Event createEvent(Event event) {
        event.setId(null);
        event.setActive(true);
        return eventRepository.save(event);
    }

    // Actualizar evento
    public Event updateEvent(Long id, Event event) {
        Event existingEvent = getEventById(id);

        existingEvent.setName(event.getName());
        existingEvent.setEventDate(event.getEventDate());
        existingEvent.setPrice(event.getPrice());
        existingEvent.setDescription(event.getDescription());

        return eventRepository.save(existingEvent);
    }

    // Eliminar evento (borrado lógico)
    public void deleteEvent(Long id) {
        Event event = getEventById(id);
        event.setActive(false);
        eventRepository.save(event);
    }
}