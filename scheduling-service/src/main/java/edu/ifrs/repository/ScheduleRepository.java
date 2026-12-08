package edu.ifrs.repository;

import java.time.LocalDate;
import java.util.List;

import edu.ifrs.model.Schedule;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repositorio Panache para persistencia e consultas de agendamentos.
 */
@ApplicationScoped
public class ScheduleRepository implements PanacheRepository<Schedule> {

    public List<Schedule> findByRoomId(Long roomId) {
        return list("roomId", roomId);
    }

    public List<Schedule> findByProjectId(Long projectId) {
        return list("projectId", projectId);
    }

    public boolean existsRoomSlotConflict(Long roomId, LocalDate presentationDate, String timeSlot) {
        return count("roomId = ?1 and presentationDate = ?2 and timeSlot = ?3",
                roomId, presentationDate, timeSlot) > 0;
    }
}
