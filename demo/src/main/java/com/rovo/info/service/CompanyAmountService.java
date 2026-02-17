package com.rovo.info.service;

import com.rovo.info.dto.CompanyAmountDTO;
import com.rovo.info.entity.CompanyAmount;
import com.rovo.info.mapper.CompanyAmountMapper;
import com.rovo.info.repository.CompanyAmountRepository;

import lombok.RequiredArgsConstructor;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyAmountService {

    private final CompanyAmountRepository repository;

    // ===============================
    // SAVE MANUAL DATA
    // ===============================
    public void saveManualData(List<CompanyAmountDTO> dtoList) {

        List<CompanyAmount> entityList =
                CompanyAmountMapper.toEntityList(dtoList);

        repository.saveAll(entityList);
    }


    // ===============================
    // SAVE OCR DATA
    // ===============================
    public void saveScanData(MultipartFile file) {

        List<CompanyAmountDTO> dtoList =
                extractDataFromImage(file);

        if(dtoList.isEmpty()) {

            System.out.println("No valid OCR data detected.");
            return;
        }

        List<CompanyAmount> entityList =
                CompanyAmountMapper.toEntityList(dtoList);

        repository.saveAll(entityList);
    }


    // ===============================
    // OCR EXTRACTION
    // ===============================
    private List<CompanyAmountDTO> extractDataFromImage(
            MultipartFile file) {

        try {

            File original =
                    File.createTempFile("scan_", ".png");

            file.transferTo(original);

            File processed =
                    preprocessImage(original);

            ITesseract tesseract =
                    new Tesseract();

            tesseract.setDatapath(
                    "/usr/share/tesseract-ocr/5/tessdata");

            tesseract.setLanguage("eng");

            tesseract.setPageSegMode(6);

            tesseract.setOcrEngineMode(1);

            tesseract.setTessVariable(
                    "user_defined_dpi", "300");

            tesseract.setTessVariable(
                    "tessedit_char_whitelist",
                    "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz/ ");

            String text =
                    tesseract.doOCR(processed);

            System.out.println("====== OCR RAW TEXT ======");
            System.out.println(text);
            System.out.println("==========================");

            return parseText(text);
        }
        catch(Exception e) {

            throw new RuntimeException(
                    "OCR failed", e);
        }
    }


    // ===============================
    // IMAGE PREPROCESSING
    // ===============================
    private File preprocessImage(File inputFile)
            throws Exception {

        Mat src =
                Imgcodecs.imread(
                        inputFile.getAbsolutePath());

        if(src.empty())
            throw new RuntimeException(
                    "Cannot read image");

        Mat gray =
                new Mat();

        Imgproc.cvtColor(
                src,
                gray,
                Imgproc.COLOR_BGR2GRAY);

        // Remove noise
        Imgproc.medianBlur(
                gray,
                gray,
                3);

        // Adaptive threshold
        Mat thresh =
                new Mat();

        Imgproc.adaptiveThreshold(
                gray,
                thresh,
                255,
                Imgproc.ADAPTIVE_THRESH_MEAN_C,
                Imgproc.THRESH_BINARY,
                31,
                10
        );

        File output =
                File.createTempFile(
                        "processed_", ".png");

        Imgcodecs.imwrite(
                output.getAbsolutePath(),
                thresh);

        return output;
    }


    // ===============================
    // SAFE PARSER
    // ===============================
    private List<CompanyAmountDTO> parseText(
            String text) {

        List<CompanyAmountDTO> list =
                new ArrayList<>();

        if(text == null || text.isEmpty())
            return list;

        // Fix OCR mistakes
        text = text.replaceAll("[Oo]", "0");

        String[] lines =
                text.split("\\r?\\n");

        LocalDate entryDate =
                LocalDate.now();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy");

        Pattern datePattern =
                Pattern.compile(
                        "\\d{2}/\\d{2}/\\d{4}");

        Pattern amountPattern =
                Pattern.compile("(\\d{4,})");

        int srNo = 1;

        for(String line : lines) {

            line = line.trim();

            if(line.isEmpty())
                continue;

            String lower =
                    line.toLowerCase();

            // Ignore headers
            if(lower.contains("sr") ||
                    lower.contains("company") ||
                    lower.contains("amount"))
                continue;

            // Detect date
            Matcher dateMatcher =
                    datePattern.matcher(line);

            if(dateMatcher.find()) {

                entryDate =
                        LocalDate.parse(
                                dateMatcher.group(),
                                formatter);

                continue;
            }

            // Detect amount
            Matcher amountMatcher =
                    amountPattern.matcher(line);

            if(amountMatcher.find()) {

                String amountStr =
                        amountMatcher.group();

                BigDecimal amount =
                        new BigDecimal(amountStr);

                // Reject invalid amount
                if(amount.compareTo(
                        new BigDecimal("1000")) < 0)
                    continue;

                String company =
                        line.replace(amountStr, "")
                                .replaceAll(
                                        "[^A-Za-z ]", "")
                                .trim();

                // Reject invalid names
                if(company.length() < 3)
                    continue;

                CompanyAmountDTO dto =
                        CompanyAmountDTO.builder()
                                .srNo(srNo++)
                                .companyName(company)
                                .amount(amount)
                                .entryDate(entryDate)
                                .build();

                list.add(dto);

                System.out.println(
                        "VALID: "
                                + company
                                + " "
                                + amount);
            }
        }

        return list;
    }


    // ===============================
    // GET RECENT DATA
    // ===============================
    public List<CompanyAmountDTO>
    getRecentData(int limit) {

        return repository
                .findTop10ByOrderByEntryDateDescIdDesc()
                .stream()
                .map(
                        CompanyAmountMapper::toDTO)
                .toList();
    }


    // ===============================
    // TOTAL COMPANIES
    // ===============================
    public long getTotalCompanies() {

        return repository
                .countDistinctCompanyName();
    }


    // ===============================
    // TOTAL COLLECTION
    // ===============================
    public double getTotalCollection() {

        BigDecimal total =
                repository.sumTotalCollection();

        return total != null ?
                total.doubleValue() : 0;
    }


    // ===============================
    // TODAY COLLECTION
    // ===============================
    public double getTodayCollection() {

        BigDecimal total =
                repository.sumTodayCollection(
                        LocalDate.now());

        return total != null ?
                total.doubleValue() : 0;
    }


    // ===============================
    // GET ALL DATA
    // ===============================
    public List<CompanyAmountDTO>
    getAllData() {

        return repository
                .findAllByOrderByEntryDateDescIdDesc()
                .stream()
                .map(
                        CompanyAmountMapper::toDTO)
                .toList();
    }


    // ===============================
    // UPDATE
    // ===============================
    public void updateData(
            UUID id,
            CompanyAmountDTO dto) {

        CompanyAmount entity =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Record not found"));

        entity.setCompanyName(
                dto.getCompanyName());

        entity.setAmount(
                dto.getAmount());

        entity.setEntryDate(
                dto.getEntryDate());

        entity.setSrNo(
                dto.getSrNo());

        repository.save(entity);
    }


    // ===============================
    // DELETE
    // ===============================
    public void deleteData(UUID id) {

        if(!repository.existsById(id))
            throw new RuntimeException(
                    "Record not found");

        repository.deleteById(id);
    }
}
