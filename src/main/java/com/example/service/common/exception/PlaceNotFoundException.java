package com.example.service.common.exception;

public class PlaceNotFoundException extends RuntimeException {
    public PlaceNotFoundException(String regionCode, String placeCode) {
        super("not found place: regionCode=" + regionCode + ", placeCode=" + placeCode);
    }
}
