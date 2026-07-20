package com.vimal.projects.airBnbApp.service;

import com.vimal.projects.airBnbApp.entity.Booking;

public interface CheckoutService {

    String getCheckoutSession(Booking booking, String successUrl, String failureUrl);
}
