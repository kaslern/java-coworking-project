package com.example.ffwork.service;

import com.example.ffwork.billing.Billable;
import com.example.ffwork.billing.Invoice;
import com.example.ffwork.domain.booking.Booking;
import com.example.ffwork.money.Money;

import java.time.LocalDateTime;

public class BillingService implements Billable {
    private int invoiceCounter = 0;

    @Override
    public Invoice toInvoice(Booking booking) {
        invoiceCounter++;

        LocalDateTime invoiceIssueDate = LocalDateTime.now();
        String invoiceDateToText = invoiceIssueDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));

        String invoiceNumber = "INV-" + invoiceDateToText + "-" + invoiceCounter;

        Invoice invoice = new Invoice(
                invoiceNumber,
                invoiceIssueDate,
                booking.getUser(),
                booking.getCalculatedPrice(),
                booking.getResource().describe());

        return invoice;
    }
}
