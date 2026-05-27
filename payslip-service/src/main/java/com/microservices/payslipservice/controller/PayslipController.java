package com.microservices.payslipservice.controller;

import com.microservices.payslipservice.dto.PayslipDTO;
import com.microservices.payslipservice.service.PayslipService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payslip")
public class PayslipController {

    private final PayslipService payslipService;

    public PayslipController(PayslipService payslipService) {
        this.payslipService = payslipService;
    }


    @GetMapping("/{employeeId}/month/{month}")
    public ResponseEntity<PayslipDTO> getPayslip(@PathVariable Long employeeId,
                                                   @PathVariable String month) {
        try {
            PayslipDTO payslip = payslipService.generatePayslip(employeeId, month);
            return ResponseEntity.ok(payslip);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
