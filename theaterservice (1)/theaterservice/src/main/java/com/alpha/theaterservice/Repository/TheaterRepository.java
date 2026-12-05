package com.alpha.theaterservice.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alpha.theaterservice.Entity.Theatre;

@Repository
public interface TheaterRepository extends JpaRepository<Theatre, Long> {

    Optional<Theatre> findByContactnumber(long contactnumber);

    List<Theatre> findDistinctByAllplyingshows_Movie_TitleContainingIgnoreCaseAndAllplyingshows_LanguageIgnoreCaseAndAllplyingshows_Date(
            String moviename, String language, LocalDate date);
    
}
