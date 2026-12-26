package com.thiago.fintrack.controller.transaction.report;

import com.thiago.fintrack.dto.response.transaction.report.ReportResponse;
import com.thiago.fintrack.dto.response.transaction.report.ReportTotalResponse;
import com.thiago.fintrack.enums.TransactionType;
import com.thiago.fintrack.security.AuthPrincipal;
import com.thiago.fintrack.service.transaction.ReportService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public ResponseEntity<ReportResponse> report(@AuthenticationPrincipal AuthPrincipal principal,
                                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end){
        return ResponseEntity.ok(reportService.report(principal.userId(), start, end));
    }

    @GetMapping("/total")
    public ResponseEntity<List<ReportTotalResponse>> reportTotal(@AuthenticationPrincipal AuthPrincipal principal,
                                                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                                                 @RequestParam TransactionType type){
        return ResponseEntity.ok(reportService.reportTotal(principal.userId(), start, end, type));
    }
}
