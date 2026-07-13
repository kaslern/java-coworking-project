package com.example.ffwork.cli;

import com.example.ffwork.billing.Invoice;
import com.example.ffwork.domain.booking.Booking;
import com.example.ffwork.domain.resource.*;
import com.example.ffwork.domain.user.CompanyUser;
import com.example.ffwork.domain.user.IndividualUser;
import com.example.ffwork.domain.user.User;
import com.example.ffwork.money.Money;
import com.example.ffwork.payment.Payment;
import com.example.ffwork.pricing.HappyHoursPricing;
import com.example.ffwork.pricing.StandardPricing;
import com.example.ffwork.repo.BookingRepository;
import com.example.ffwork.repo.ResourceRepository;
import com.example.ffwork.repo.UserRepository;
import com.example.ffwork.service.BillingService;
import com.example.ffwork.service.BookingService;
import com.example.ffwork.service.PaymentService;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;

public class CommandProcessor {

    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final BillingService billingService;
    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;
    private final BookingRepository bookingRepository;

    public CommandProcessor(BookingService bookingService, PaymentService paymentService,
                            BillingService billingService,
                            UserRepository userRepository, ResourceRepository
                                    resourceRepository, BookingRepository bookingRepository) {
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.billingService = billingService;
        this.userRepository = userRepository;
        this.resourceRepository = resourceRepository;
        this.bookingRepository = bookingRepository;
    }

    public void commandCenter() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("Welcome at ffwork! Type HELP to see available commands or EXIT to close");

        while (running) {
            System.out.println("> ");
            String userInput = scanner.nextLine();

            // Zamiana tekstu wejściowego na pojedyńcze elementy
            // tak żeby przypisać je pod odpowiednie indeksy,
            String[] commandArgs = userInput.split(" ");
            String mainCommands = commandArgs[0].toUpperCase();

            switch (mainCommands) {
                case "ADD_USER" -> handleAddUserCommand(commandArgs);

                case "LIST_USERS" -> {
                    List<User> allUsers = userRepository.findAll();
                    System.out.println("OK: List of Users:");

                    for (User user : allUsers) {
                        System.out.println(user);
                    }
                }

                case "ADD_ROOM", "ADD_DESK", "ADD_DEVICE" -> handleAddResourceCommand(commandArgs);

                case "LIST_RESOURCES" -> {
                    List<Resource> allResource = resourceRepository.findAll();
                    System.out.println("OK: List of resources:");

                    for (Resource resource : allResource) {
                        System.out.println(resource);
                    }
                }

                case "BOOK" -> handleBookCommand(commandArgs);

                case "LIST_BOOKINGS" -> {
                    List<Booking> allBookings = bookingRepository.findAll();
                    System.out.println("OK: List of bookings:");

                    for (Booking booking : allBookings) {
                        System.out.println(booking);
                    }
                }

                case "PAY" -> handlePayCommand(commandArgs);

                case "INVOICE" -> handleInvoiceCommand(commandArgs);

                case "CONFIRM" -> handleConfirmCommand(commandArgs);

                case "CANCEL" -> handleCancelCommand(commandArgs);

                case "SET_PRICING" -> handlePricingCommand(commandArgs);

                case "HELP" -> handleHelpCommand(commandArgs);

                case "EXIT" -> running = false;

                default -> System.out.println("ERROR: Command not found, type HELP to get commands");
            }
        }
    }

    private void handleAddUserCommand(String[] commandArgs) {

        if (commandArgs.length < 2) {
            System.out.println("ERROR: unspecified user type");
            return;
        }

        String subCommands = commandArgs[1].toUpperCase();

        switch (subCommands) {
            case "INDIVIDUAL" -> {
                if (commandArgs.length < 4) {
                    System.out.println("ERROR: username or email is empty");
                    return;
                }

                String email = commandArgs[2].toLowerCase();
                StringBuilder fullNameBuilder = new StringBuilder();

                for (int i = 3; i < commandArgs.length; i++) {
                    fullNameBuilder.append(commandArgs[i]).append(" ");
                }

                String finalFullName = fullNameBuilder.toString().trim();

                userRepository.add(new IndividualUser(email, finalFullName.toString()));
                System.out.println("OK: Individual user added successfully");
            }

            case "COMPANY" -> {
                if (commandArgs.length < 5) {
                    System.out.println("ERROR: username, email or tax id is empty");
                    return;
                }

                String email = commandArgs[2].toUpperCase();
                StringBuilder companyNameBuilder = new StringBuilder();

                for (int i = 3; i < commandArgs.length - 1; i++) {
                    companyNameBuilder.append(commandArgs[i]).append(" ");
                }

                String finalCompanyName = companyNameBuilder.toString().trim().toUpperCase();

                String taxId = commandArgs[commandArgs.length - 1];

                userRepository.add(new CompanyUser(email, finalCompanyName.toString(), taxId));
                System.out.println("OK: Company user added successfully");
            }

            default -> System.out.println("ERROR: Command not found, type HELP to get commands");
        }
    }

    private void handleAddResourceCommand(String[] commandArgs) {
        String resourceType = commandArgs[0].toUpperCase();

        switch (resourceType) {
            case "ADD_ROOM" -> {
                if (commandArgs.length < 4) {
                    System.out.println("ERROR: Missing room data. Format: ADD_ROOM <name> <seats> <hourlyRate>");
                    return;
                }

                StringBuilder roomNameBuilder = new StringBuilder();
                for (int i = 1; i < commandArgs.length - 2; i++) {
                    roomNameBuilder.append(commandArgs[i]).append(" ");
                }
                String finalRoomName = roomNameBuilder.toString().trim().toUpperCase();

                String roomSeats = commandArgs[commandArgs.length - 2];
                String roomHourlyRate = commandArgs[commandArgs.length - 1];

                try {
                    resourceRepository.add(new Room(finalRoomName, Money.of(roomHourlyRate),
                            Integer.parseInt(roomSeats), Set.of()));
                    System.out.println("OK: Room added successfully");
                } catch (NumberFormatException e) {
                    System.out.println("ERROR: Seats and hourly rate must be valid numbers");
                } catch (IllegalArgumentException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }

            case "ADD_DESK" -> {
                if (commandArgs.length < 4) {
                    System.out.println("ERROR: Missing desk data. Format: ADD_DESK <name> <hot|fixed> <hourlyRate>");
                    return;
                }

                StringBuilder deskNameBuilder = new StringBuilder();
                for (int i = 1; i < commandArgs.length - 2; i++) {
                    deskNameBuilder.append(commandArgs[i]).append(" ");
                }

                String finalDeskName = deskNameBuilder.toString().trim().toUpperCase();
                String deskType = commandArgs[commandArgs.length - 2];
                String deskHourlyRate = commandArgs[commandArgs.length - 1];

                try {
                    resourceRepository.add(new Desk(finalDeskName, Money.of(deskHourlyRate),
                            DeskType.valueOf(deskType.toUpperCase())));
                    System.out.println("OK: Desk added successfully");

                } catch (NumberFormatException e) {
                    System.out.println("ERROR: Hourly rate must be valid numbers");

                } catch (IllegalArgumentException e) {

                    if (e.getMessage() != null && e.getMessage().contains("No enum constant")) {
                        System.out.println("ERROR: Invalid desk type. Must be HOT or FIXED");
                    } else {
                        System.out.println("ERROR: " + e.getMessage());
                    }
                }
            }

            case "ADD_DEVICE" -> {
                if (commandArgs.length < 4) {
                    System.out.println("ERROR: Missing device data. Format: ADD_DEVICE <name> <quantity> <hourlyRate>");
                    return;
                }

                StringBuilder deviceNameBuilder = new StringBuilder();
                for (int i = 1; i < commandArgs.length - 2; i++) {
                    deviceNameBuilder.append(commandArgs[i]).append(" ");
                }

                String finalDeviceName = deviceNameBuilder.toString().trim().toUpperCase();
                String quantity = commandArgs[commandArgs.length - 2];
                String deviceHourlyRate = commandArgs[commandArgs.length - 1];

                try {
                    resourceRepository.add(new Device(finalDeviceName, Money.of(deviceHourlyRate),
                            Integer.parseInt(quantity)));
                    System.out.println("OK: Device added successfully");

                } catch (NumberFormatException e) {
                    System.out.println("ERROR: Quantity and hourly rate must be valid numbers");

                } catch (IllegalArgumentException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
        }
    }

    private void handleBookCommand(String[] commandArgs) {
        if (commandArgs.length < 5) {
            System.out.println("ERROR: Missing booking arguments");
            return;
        }

        String email = commandArgs[1].toUpperCase();

        StringBuilder resourceNameBuilder = new StringBuilder();
        for (int i = 2; i < commandArgs.length - 2; i++) {
            resourceNameBuilder.append(commandArgs[i]).append(" ");
        }
        String finalResourceName = resourceNameBuilder.toString().trim().toUpperCase();

        Optional<User> userOpt = userRepository.findByEmail(email);
        Optional<Resource> resourceOpt = resourceRepository.findByName(finalResourceName);

        if (userOpt.isEmpty()) {
            System.out.println("ERROR: User not found");
            return;
        }

        if (resourceOpt.isEmpty()) {
            System.out.println("ERROR: Resource not found");
            return;
        }

        User user = userOpt.get();
        Resource resource = resourceOpt.get();

        String startTimeInput = commandArgs[commandArgs.length - 2];
        String endTimeOrDurationInput = commandArgs[commandArgs.length - 1];

        try {
            LocalDateTime startBookingTime = LocalDateTime.parse(startTimeInput);

            Booking newBooking;

            if (endTimeOrDurationInput.contains("T")) {
                LocalDateTime endBookingTime = LocalDateTime.parse(endTimeOrDurationInput);

                newBooking = bookingService.book(user, resource, startBookingTime, endBookingTime);
                System.out.println("OK: Booking added " + newBooking.getId());

            } else {

                int bookingEndTimeInMinutes = Integer.parseInt(endTimeOrDurationInput);

                newBooking = bookingService.book(user, resource, startBookingTime, bookingEndTimeInMinutes);
                System.out.println("OK: Booking added " + newBooking.getId());
            }
        } catch (DateTimeParseException e) {
            System.out.println("ERROR: Invalid date format. USE YYYY-MM-DDTHH:MM");
        } catch (NumberFormatException e) {
            System.out.println("ERROR: Duration must be a valid number of minutes");
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private void handleConfirmCommand(String[] commandArgs) {
        if (commandArgs.length < 2) {
            System.out.println("ERROR: Missing command arguments");
            return;
        }

        String bookingId = commandArgs[1];

        try {
            bookingService.confirm(bookingId);
            System.out.println("OK: Booking confirmed successfully");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleCancelCommand(String[] commandArgs) {
        if (commandArgs.length < 2) {
            System.out.println("ERROR: Missing command arguments");
            return;
        }

        String bookingId = commandArgs[1];

        try {
            bookingService.cancel(bookingId);
            System.out.println("OK: Booking canceled successfully");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handlePricingCommand(String[] commandArgs) {
        if (commandArgs.length < 2) {
            System.out.println("ERROR: Missing command arguments");
            return;
        }

        String policyType = commandArgs[1].toUpperCase();

        switch (policyType) {

            case "STANDARD" -> {
                bookingService.setPricingPolicy(new StandardPricing());
                System.out.println("OK: Standard pricing set");
            }

            case "HAPPY_HOURS" -> {
                bookingService.setPricingPolicy(new HappyHoursPricing());
                System.out.println("OK: Happy hours pricing set");
            }

            default -> System.out.println("ERROR: Invalid pricing policy. Use STANDARD or HAPPY_HOURS");

        }
    }

    private void handlePayCommand(String[] commandArgs) {
        if (commandArgs.length < 4) {
            System.out.println("ERROR: Missing command arguments");
            return;
        }

        String bookingId = commandArgs[1].toUpperCase();
        String paymentType = commandArgs[2].toUpperCase();
        String cardLast4Digit = commandArgs[3];


        try {
            switch (paymentType) {

                case "CARD" -> {

                    Payment newPayment;
                    newPayment = paymentService.pay(bookingId, cardLast4Digit);
                    System.out.println("OK: Payment approved. Amount: " +
                            newPayment.getAmount() + ", ID: " + newPayment.getPaymentId());
                }

                default -> System.out.println("ERROR: Invalid payment type. Use CARD");

            }
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("ERROR: " + e.getMessage());
        }


    }

    private void handleInvoiceCommand(String[] commandArgs) {
        if (commandArgs.length < 2) {
            System.out.println("ERROR: Missing command arguments");
            return;
        }

        String bookingId = commandArgs[1].toUpperCase();

        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);

        if (bookingOpt.isEmpty()) { // lub !bookingOpt.isPresent()
            System.out.println("ERROR: Booking not found"); //
            return;
        }

        Booking booking = bookingOpt.get();

        try {
            Invoice invoice = billingService.toInvoice(booking);
            System.out.println("OK: Invoice generated. Number: " + invoice.getInvoiceNumber() + ", " +
                    "Total: " + invoice.getTotal());
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private void handleHelpCommand(String[] commandArgs) {
        System.out.println("=== AVAILABLE FFWORK COMMANDS ===");
        System.out.println("1. User management:");
        System.out.println("   ADD_USER INDIVIDUAL <email> <firstName> <lastName>");
        System.out.println("   ADD_USER COMPANY <email> <companyName>");
        System.out.println();
        System.out.println("2. Resource management:");
        System.out.println("   ADD_ROOM <roomName> <capacity> <pricePerHour>");
        System.out.println("   ADD_DESK <deskName> <type> <pricePerHour>");
        System.out.println("   ADD_DEVICE <deviceName> <quantity> <pricePerHour>");
        System.out.println();
        System.out.println("3. Bookings (variant with end date or duration in minutes):");
        System.out.println("   BOOK <userEmail> <resourceName> <startIso> <endIso>");
        System.out.println("   BOOK <userEmail> <resourceName> <startIso> <durationMinutes>");
        System.out.println("   (ISO date format: YYYY-MM-DDTHH:MM, e.g., 2026-07-06T15:00)");
        System.out.println();
        System.out.println("4. Booking status management:");
        System.out.println("   CONFIRM <bookingId>");
        System.out.println("   CANCEL <bookingId>");
        System.out.println();
        System.out.println("5. System configuration:");
        System.out.println("   SET_PRICING <STANDARD|HAPPY_HOURS>");
        System.out.println();
        System.out.println("6. System commands:");
        System.out.println("   HELP - Displays this help menu");
        System.out.println("=================================");
    }
}
