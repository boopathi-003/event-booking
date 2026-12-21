package com.booking.event_booking.venue;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// SPRING DATA JPA: we write only the interface. Spring generates the implementation at startup.
// JpaRepository<Venue, Long> already gives us findAll, findById, save, deleteById, count...
public interface VenueRepository extends JpaRepository<Venue, Long> {

    // A "derived query": Spring reads the METHOD NAME and writes the SQL:
    //   select ... from venues order by name asc
    List<Venue> findAllByOrderByNameAsc();
}
