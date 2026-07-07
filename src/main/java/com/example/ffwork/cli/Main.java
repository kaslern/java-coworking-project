package com.example.ffwork.cli;

import com.example.ffwork.pricing.PricingPolicy;
import com.example.ffwork.pricing.StandardPricing;
import com.example.ffwork.repo.*;
import com.example.ffwork.service.BillingService;
import com.example.ffwork.service.BookingService;
import com.example.ffwork.service.PaymentService;

public class Main {
        public static void main(String[] args) {
            // Tworze szafy na dane
            UserRepository userRepo = new InMemoryUserRepository();
            ResourceRepository resourceRepo = new InMemoryResourceRepository();
            BookingRepository bookingRepo = new InMemoryBookingRepository();

            // Ustawiam Polityke cenową
            PricingPolicy pricingPolicy = new StandardPricing();

            // tworze serwisy i daje im dostęp do szaf z danymi
            BookingService bookingService = new BookingService(userRepo, resourceRepo, bookingRepo, pricingPolicy);
            PaymentService paymentService = new PaymentService(bookingRepo);
            BillingService billingService = new BillingService();

            // tworze commandProcessor i wstrzykuje zależności
            CommandProcessor commandProcessor = new CommandProcessor(
                    bookingService,
                    paymentService,
                    billingService,
                    userRepo,
                    resourceRepo,
                    bookingRepo
            );

            commandProcessor.commandCenter();
        }
}
