package com.alpha.theaterservice.Repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alpha.theaterservice.Entity.Movie;
@Repository
public interface MovieRepository extends JpaRepository<Movie, Long>{
	Optional<Movie> findByTitle(String title);
	List<Movie> findByTitleContainingIgnoreCase(String title);

}
