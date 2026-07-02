package com.outsera.challenge.exception;

public class DuplicateMovieException extends RuntimeException {
    public DuplicateMovieException(Integer year, String title) {
        super("Movie already exists with title '" + title + "' and year " + year);
    }
}