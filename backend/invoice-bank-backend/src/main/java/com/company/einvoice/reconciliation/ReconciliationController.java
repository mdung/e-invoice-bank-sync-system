package com.company.einvoice.reconciliation;

import com.company.einvoice.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reconciliation")
@RequiredArgsConstructor
public class ReconciliationController {
    
    private final ReconciliationService reconciliationService;
    
    @PostMapping("/auto-match")
    public ResponseEntity<ApiResponse<List<ReconciliationService.MatchResult>>> autoMatch() {
        List<ReconciliationService.MatchResult> results = reconciliationService.autoMatch();
        return ResponseEntity.ok(ApiResponse.success("Auto-match completed", results));
    }
    
    @PostMapping("/manual-match")
    public ResponseEntity<ApiResponse<Void>> manualMatch(
            @RequestParam Long transactionId,
            @RequestParam Long invoiceId) {
        reconciliationService.manualMatch(transactionId, invoiceId);
        return ResponseEntity.ok(ApiResponse.success("Transaction matched successfully", null));
    }
    
    @PostMapping("/ignore")
    public ResponseEntity<ApiResponse<Void>> ignoreTransaction(@RequestParam Long transactionId) {
        reconciliationService.ignoreTransaction(transactionId);
        return ResponseEntity.ok(ApiResponse.success("Transaction ignored", null));
    }
}

