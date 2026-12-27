package com.example.orders.controller;

import java.time.LocalDate;

import com.example.orders.domain.DailySales;
import com.example.orders.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService service;

    @GetMapping("/daily-sales")
    public DailySales dailySales(@RequestParam LocalDate date) {
        return service.dailySales(date);
    }
}
