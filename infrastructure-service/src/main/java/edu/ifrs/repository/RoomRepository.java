package edu.ifrs.repository;

import edu.ifrs.model.Room;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repositorio Panache para persistencia de salas e espacos fisicos.
 */
@ApplicationScoped
public class RoomRepository implements PanacheRepository<Room> {
}
