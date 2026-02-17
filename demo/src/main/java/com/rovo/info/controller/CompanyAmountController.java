package com.rovo.info.controller;

import com.rovo.info.dto.CompanyAmountDTO;
import com.rovo.info.service.CompanyAmountService;
import com.rovo.info.service.CompanyAmountService1;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class CompanyAmountController {

    private final CompanyAmountService service;


    // 1. Manual entry endpoint
    @PostMapping("/manual")
    public ResponseEntity<String> saveManualData(
            @RequestBody List<CompanyAmountDTO> dtoList) {

        service.saveManualData(dtoList);

        return ResponseEntity.ok("Manual data saved successfully");
    }


    // 2. Scan entry endpoint
    @PostMapping("/scan")
    public ResponseEntity<String> scanAndSave(
            @RequestParam("file") MultipartFile file) {

        service.saveScanData(file);

        return ResponseEntity.ok("Scanned data saved successfully");
    }


    // 3. Get recent 10 records (for dashboard)
    @GetMapping("/recent")
    public ResponseEntity<List<CompanyAmountDTO>> getRecentData() {

        List<CompanyAmountDTO> data = service.getRecentData(10);

        return ResponseEntity.ok(data);
    }


    // 4. Get total companies count
    @GetMapping("/total-companies")
    public ResponseEntity<Long> getTotalCompanies() {

        long count = service.getTotalCompanies();

        return ResponseEntity.ok(count);
    }


    // 5. Get total collections amount
    @GetMapping("/total-collection")
    public ResponseEntity<Double> getTotalCollection() {

        double total = service.getTotalCollection();

        return ResponseEntity.ok(total);
    }


    // 6. Get today's collection amount
    @GetMapping("/today-collection")
    public ResponseEntity<Double> getTodayCollection() {

        double total = service.getTodayCollection();

        return ResponseEntity.ok(total);
    }


    // 7. Get all records (for accounts page)
    @GetMapping("/all")
    public ResponseEntity<List<CompanyAmountDTO>> getAllData() {

        List<CompanyAmountDTO> data = service.getAllData();

        return ResponseEntity.ok(data);
    }


    // 8. Update record
    @PutMapping("/{id}")
    public ResponseEntity<String> updateData(
            @PathVariable UUID id,
            @RequestBody CompanyAmountDTO dto) {

        service.updateData(id, dto);

        return ResponseEntity.ok("Updated successfully");
    }


    // 9. Delete record
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteData(
            @PathVariable UUID id) {

        service.deleteData(id);

        return ResponseEntity.ok("Deleted successfully");
    }

}
