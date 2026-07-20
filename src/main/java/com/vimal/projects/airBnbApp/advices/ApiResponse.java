package com.vimal.projects.airBnbApp.advices;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApiResponse<T> {

    //    @JsonFormat(pattern = "hh:mm:ss dd-MM-yyyy")
    private LocalDateTime timeStamp;
    private T data;
    private ApiError error;

    public ApiResponse() {
        this.timeStamp = LocalDateTime.now();
    }

    public ApiResponse(T data) {
        this();
        this.data = data;
    }

    public ApiResponse(ApiError error) {
        this();
        this.error = error;
    }
}

//this() calls another constructor of the same class.
//Here it calls the default constructor to initialize the timestamp before setting the data, avoiding code duplication.
//Without this(), Then timeStamp would not be initialized automatically.
//You would have to repeat code:
//
//public ApiResponse(T data) {
//    this.timeStamp = LocalDateTime.now();
//    this.data = data;
//}