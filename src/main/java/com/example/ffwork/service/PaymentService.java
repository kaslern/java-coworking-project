package com.example.ffwork.service;

import com.example.ffwork.domain.booking.Booking;
import com.example.ffwork.domain.booking.BookingStatus;
import com.example.ffwork.payment.CardPayment;
import com.example.ffwork.payment.Payment;
import com.example.ffwork.repo.BookingRepository;

import java.util.Optional;

public class PaymentService {

    private final BookingRepository bookingRepository;

    public PaymentService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public Payment pay(String bookingId, String cardLast4) {
        Optional<Booking> bookingOptional = bookingRepository.findById(bookingId);

        if (!bookingOptional.isPresent()) {
            throw new IllegalArgumentException("Booking not found with ID: " + bookingId);
        }

        Booking booking = bookingOptional.get();
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException("Cannot pay for boooking in that status");
        }
        if (booking.getPayment() != null) {
            throw new IllegalArgumentException("Booking already paid");
        }
        String paymentId = "PAY-" + bookingId;
        CardPayment payment = new CardPayment(booking.getCalculatedPrice(), paymentId, cardLast4);
        payment.capture();
        booking.setPayment(payment);
        return payment;
    }


}
