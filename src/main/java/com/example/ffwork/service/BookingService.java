package com.example.ffwork.service;

import com.example.ffwork.domain.booking.Booking;
import com.example.ffwork.domain.booking.BookingStatus;
import com.example.ffwork.domain.resource.Device;
import com.example.ffwork.domain.resource.Resource;
import com.example.ffwork.domain.user.User;
import com.example.ffwork.pricing.PricingPolicy;
import com.example.ffwork.repo.BookingRepository;
import com.example.ffwork.repo.ResourceRepository;
import com.example.ffwork.repo.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingService {

    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;
    private final BookingRepository bookingRepository;
    private PricingPolicy pricingPolicy;

    public BookingService(UserRepository ur, ResourceRepository rr, BookingRepository br, PricingPolicy pp) {
        this.userRepository = ur;
        this.resourceRepository = rr;
        this.bookingRepository = br;
        this.pricingPolicy = pp;
    }

    public void setPricingPolicy(PricingPolicy pricingPolicy) {
        this.pricingPolicy = pricingPolicy;
    }

    public Booking book(User user, Resource resource, LocalDateTime start, LocalDateTime end) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("End cannot be before start");
        }
        int deviceCounter = 0;
        for (Booking existingBooking : bookingRepository.findAll()) {
            if (hasCollision(existingBooking, resource, start, end)) {
                if (resource instanceof Device) {
                    deviceCounter++;
                } else {
                    throw new IllegalArgumentException("Resource already taken");
                }
            }
        }

        if (resource instanceof Device && !hasFreeDevice(deviceCounter, (Device) resource)) {
            throw new IllegalArgumentException("All devices are already taken");
        }

        int idCounter = 0;
        String targetDate = start.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));

        for (Booking b : bookingRepository.findAll()) {
            if (b.getStart().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")).equals(targetDate)) {
                idCounter++;
            }
        }

        Booking newBooking = new Booking(user, resource, start, end);
        String bookingId = "BK-" + targetDate + "-" + (idCounter + 1);
        newBooking.setId(bookingId);

        newBooking.setCalculatedPrice(pricingPolicy.price(newBooking));

        bookingRepository.add(newBooking);

        return newBooking;
    }

    private boolean hasFreeDevice(int deviceCounter, Device device) {
        return deviceCounter < device.getQuantity();
    }

    private boolean hasCollision(Booking existingBooking, Resource resource, LocalDateTime start, LocalDateTime end) {
        if (!existingBooking.getResource().equals(resource)) {
            return false;
        }

        if (existingBooking.getStatus() != BookingStatus.PENDING && existingBooking.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }

        if (start.isBefore(existingBooking.getEnd()) && end.isAfter(existingBooking.getStart())) {
            return true;
        }

        return false;
    }

    public Booking book(User user, Resource resource, LocalDateTime start, int durationMinutes) {
        LocalDateTime end = start.plusMinutes(durationMinutes);
        return book(user, resource, start, end);
    }

    public void confirm(String bookingId) {
        Optional<Booking> bookingOptional = bookingRepository.findById(bookingId);

        if (!bookingOptional.isPresent()) {
            throw new IllegalArgumentException("Booking not found with ID: " + bookingId);
        }
        Booking booking = bookingOptional.get();
        booking.confirm();
    }

    public void cancel(String bookingId) {
        Optional<Booking> bookingOptional = bookingRepository.findById(bookingId);

        if (!bookingOptional.isPresent()) {
            throw new IllegalArgumentException("Booking not found with ID: " + bookingId);
        }
        Booking booking = bookingOptional.get();
        booking.cancel();
    }

    public void complete(String bookingId) {
        Optional<Booking> bookingOptional = bookingRepository.findById(bookingId);

        if (!bookingOptional.isPresent()) {
            throw new IllegalArgumentException("Booking not found with ID: " + bookingId);
        }
        Booking booking = bookingOptional.get();
        booking.complete();
    }
}
