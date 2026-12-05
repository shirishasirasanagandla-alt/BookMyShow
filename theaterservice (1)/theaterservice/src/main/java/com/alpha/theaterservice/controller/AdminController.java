package com.alpha.theaterservice.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.theaterservice.Entity.Movie;
import com.alpha.theaterservice.dto.CreateMovieDto;
import com.alpha.theaterservice.dto.ResponseStructure;
import com.alpha.theaterservice.service.AdminService;


@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService  adminService;

    // CREATE MOVIE

    @PostMapping("/createMovie")
    public ResponseEntity<ResponseStructure<Movie>> createMovie(
            @RequestBody CreateMovieDto dto) {

        return adminService.createMovie(dto);
    }

    // DELETE MOVIE BY ID

    @DeleteMapping("/deleteMovie/{id}")
    public ResponseEntity<ResponseStructure<String>> deleteMovie(
            @PathVariable long id) {

        return adminService.deleteMovie(id);
    }

    // FIND MOVIE BY ID

    @GetMapping("/findMovie/{id}")
    public ResponseEntity<ResponseStructure<Movie>> findMovie(
            @PathVariable long id) {

        return adminService.findMovie(id);
    }

    // FIND ALL MOVIES

    @GetMapping("/allMovies")
    public ResponseEntity<ResponseStructure<List<Movie>>> findAllMovies() {

        return adminService.findAllMovies();
        
    }
    @PutMapping("/movie/update")
    public ResponseEntity<ResponseStructure<Movie>> updateMovie(
            @RequestParam long movieid,
            @RequestBody CreateMovieDto dto) {

        return adminService.updateMovie(movieid, dto);
    }
    @GetMapping("/movie/search")
    public ResponseEntity<ResponseStructure<List<Movie>>> searchMoviesByName(
            @RequestParam String title) {

        return adminService.searchMoviesByName(title);
    }
}

