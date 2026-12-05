package com.alpha.theaterservice.Repository;

import java.sql.Time;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alpha.theaterservice.Entity.Show;
import com.alpha.theaterservice.Entity.Theatre;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {

    Optional<Show> findByDateAndTimeAndScreennumberAndTheatre(
            LocalDate date, Time time, int screennumber, Theatre theatre);

    List<Show> findByTheatre(Theatre theatre);

    List<Show> findByTheatre_Id(long id);

    boolean existsByDateAndTimeAndScreennumberAndTheatreAndIdNot(
            LocalDate date,
            Time time,
            int screennumber,
            Theatre theatre,
            long id);

    // FIND SHOWS BY DATE, LANGUAGE AND MOVIE NAME
    List<Show> findByDateAndLanguageIgnoreCaseAndMovie_TitleContainingIgnoreCase(
            LocalDate date,
            String language,
            String moviename);

	List<Show> findByTheatre_IdAndDate(long theaterid, LocalDate date);

	List<Show> findByTheatre_IdAndScreennumber(long theaterid, int screennumber);
}