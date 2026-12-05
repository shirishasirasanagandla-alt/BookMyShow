package com.alpha.theaterservice.service;


	import java.util.List;

	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.http.HttpStatus;
	import org.springframework.http.ResponseEntity;
	import org.springframework.stereotype.Service;

	import com.alpha.theaterservice.Entity.Movie;
	import com.alpha.theaterservice.Repository.MovieRepository;
	import com.alpha.theaterservice.dto.CreateMovieDto;
	import com.alpha.theaterservice.dto.ResponseStructure;

	@Service
	public class AdminService {

	    @Autowired
	    private MovieRepository movieRepository;

	    // CREATE MOVIE

	    public ResponseEntity<ResponseStructure<Movie>> createMovie(
	            CreateMovieDto dto) {

	        Movie movie = new Movie();

	        movie.setTitle(dto.getTitle());
	        movie.setDescription(dto.getDescription());
	        movie.setCast(dto.getCast());
	        movie.setDuration(dto.getDuration());
	        movie.setLanguages(dto.getLanguages());

	        Movie savedMovie = movieRepository.save(movie);

	        System.out.println("MOVIE CREATED SUCCESSFULLY");
	        System.out.println("Movie ID: " + savedMovie.getId());

	        ResponseStructure<Movie> responseStructure =
	                new ResponseStructure<>();

	        responseStructure.setStatusCode(HttpStatus.CREATED.value());
	        responseStructure.setMessage("Movie created successfully");
	        responseStructure.setData(savedMovie);

	        return new ResponseEntity<>(
	                responseStructure, HttpStatus.CREATED);
	    }


	    // DELETE MOVIE BY ID

	    public ResponseEntity<ResponseStructure<String>> deleteMovie(long id) {

	        Movie movie = movieRepository.findById(id)
	                .orElseThrow(() -> new RuntimeException(
	                        "Movie not found with ID: " + id));

	        movieRepository.delete(movie);

	        System.out.println("MOVIE DELETED SUCCESSFULLY");
	        System.out.println("Deleted Movie ID: " + id);

	        ResponseStructure<String> responseStructure =
	                new ResponseStructure<>();

	        responseStructure.setStatusCode(HttpStatus.OK.value());
	        responseStructure.setMessage("Movie deleted successfully");
	        responseStructure.setData("Movie ID: " + id);

	        return new ResponseEntity<>(
	                responseStructure, HttpStatus.OK);
	    }


	    // FIND MOVIE BY ID

	    public ResponseEntity<ResponseStructure<Movie>> findMovie(long id) {

	        Movie movie = movieRepository.findById(id)
	                .orElseThrow(() -> new RuntimeException(
	                        "Movie not found with ID: " + id));

	        ResponseStructure<Movie> responseStructure =
	                new ResponseStructure<>();

	        responseStructure.setStatusCode(HttpStatus.OK.value());
	        responseStructure.setMessage("Movie found successfully");
	        responseStructure.setData(movie);

	        return new ResponseEntity<>(
	                responseStructure, HttpStatus.OK);
	    }


	    // FIND ALL MOVIES

	    public ResponseEntity<ResponseStructure<List<Movie>>> findAllMovies() {

	        List<Movie> movies = movieRepository.findAll();

	        ResponseStructure<List<Movie>> responseStructure =
	                new ResponseStructure<>();

	        responseStructure.setStatusCode(HttpStatus.OK.value());
	        responseStructure.setMessage("Movies fetched successfully");
	        responseStructure.setData(movies);

	        return new ResponseEntity<>(
	                responseStructure, HttpStatus.OK);
	    }
	    public ResponseEntity<ResponseStructure<Movie>> updateMovie(
	            long movieid, CreateMovieDto dto) {

	        Movie existingMovie = movieRepository.findById(movieid)
	                .orElseThrow(() -> new RuntimeException(
	                        "Movie not found with ID: " + movieid));

	        existingMovie.setTitle(dto.getTitle());
	        existingMovie.setDescription(dto.getDescription());
	        existingMovie.setCast(dto.getCast());
	        existingMovie.setDuration(dto.getDuration());
	        existingMovie.setLanguages(dto.getLanguages());

	        Movie savedMovie = movieRepository.save(existingMovie);

	        ResponseStructure<Movie> response = new ResponseStructure<>();

	        response.setStatusCode(HttpStatus.OK.value());
	        response.setMessage("MOVIE UPDATED SUCCESSFULLY");
	        response.setData(savedMovie);

	        return new ResponseEntity<>(response, HttpStatus.OK);
	    }
	    public ResponseEntity<ResponseStructure<List<Movie>>> searchMoviesByName(String title) {

	        List<Movie> movies = movieRepository.findByTitleContainingIgnoreCase(title);

	        if (movies.isEmpty()) {
	            throw new RuntimeException("No movies found with name: " + title);
	        }

	        ResponseStructure<List<Movie>> response = new ResponseStructure<>();

	        response.setStatusCode(HttpStatus.OK.value());
	        response.setMessage("MOVIES FOUND SUCCESSFULLY");
	        response.setData(movies);

	        return new ResponseEntity<>(response, HttpStatus.OK);
	    }
	}

