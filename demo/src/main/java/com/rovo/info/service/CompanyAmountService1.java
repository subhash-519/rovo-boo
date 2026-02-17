//package com.rovo.info.service;
//
//import com.rovo.info.dto.CompanyAmountDTO;
//import com.rovo.info.entity.CompanyAmount;
//import com.rovo.info.mapper.CompanyAmountMapper;
//import com.rovo.info.repository.CompanyAmountRepository;
//
//import lombok.RequiredArgsConstructor;
//
//import net.sourceforge.tess4j.ITesseract;
//import net.sourceforge.tess4j.Tesseract;
//
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.File;
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//public class CompanyAmountService {
//
//    private final CompanyAmountRepository repository;
//
//
//    // Save manual entered data
//    public void saveManualData(List<CompanyAmountDTO> dtoList) {
//
//        List<CompanyAmount> entityList =
//                CompanyAmountMapper.toEntityList(dtoList);
//
//        repository.saveAll(entityList);
//    }
//
//
//    // Save scanned data using OCR
//    public void saveScanData(MultipartFile file) {
//
//        List<CompanyAmountDTO> dtoList = extractDataFromImage(file);
//
//        List<CompanyAmount> entityList =
//                CompanyAmountMapper.toEntityList(dtoList);
//
//        repository.saveAll(entityList);
//    }
//
//
//    // Get recent records ordered by date desc limited to 10
//    public List<CompanyAmountDTO> getRecentData(int limit) {
//
//        return repository
//                .findTop10ByOrderByEntryDateDescIdDesc()
//                .stream()
//                .map(CompanyAmountMapper::toDTO)
//                .toList();
//    }
//
//
//    // Get total unique companies count
//    public long getTotalCompanies() {
//
//        return repository.countDistinctCompanyName();
//    }
//
//
//    // Get total collection amount sum
//    public double getTotalCollection() {
//
//        BigDecimal total = repository.sumTotalCollection();
//
//        return total != null ? total.doubleValue() : 0.0;
//    }
//
//
//    // Get today's total collection amount
//    public double getTodayCollection() {
//
//        BigDecimal total =
//                repository.sumTodayCollection(LocalDate.now());
//
//        return total != null ? total.doubleValue() : 0.0;
//    }
//
//
//    // Get all records ordered by date desc
//    public List<CompanyAmountDTO> getAllData() {
//
//        return repository
//                .findAllByOrderByEntryDateDescIdDesc()
//                .stream()
//                .map(CompanyAmountMapper::toDTO)
//                .toList();
//    }
//
//
//    // Update existing record by UUID
//    public void updateData(UUID id, CompanyAmountDTO dto) {
//
//        CompanyAmount entity = repository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Record not found"));
//
//        entity.setCompanyName(dto.getCompanyName());
//        entity.setAmount(dto.getAmount());
//        entity.setEntryDate(dto.getEntryDate());
//        entity.setSrNo(dto.getSrNo());
//
//        repository.save(entity);
//    }
//
//
//    // Delete record by UUID
//    public void deleteData(UUID id) {
//
//        if (!repository.existsById(id))
//            throw new RuntimeException("Record not found");
//
//        repository.deleteById(id);
//    }
//
//
//    // Extract OCR text from image file
//    private List<CompanyAmountDTO> extractDataFromImage(MultipartFile file) {
//
//        try {
//
//            File convFile = File.createTempFile("scan_", ".jpg");
//            file.transferTo(convFile);
//
//            ITesseract tesseract = new Tesseract();
//
//            tesseract.setDatapath("/usr/share/tesseract-ocr/5/tessdata");
//
//            tesseract.setLanguage("eng");
//
//            String text = tesseract.doOCR(convFile);
//
////            System.out.println("OCR TEXT:\n" + text);
//
//            return parseText(text);
//
//        } catch (Exception e) {
//
//            throw new RuntimeException("OCR failed", e);
//        }
//    }
//
//
//    // Parse OCR text into DTO list
//    private List<CompanyAmountDTO> parseText(String text) {
//
//        List<CompanyAmountDTO> list = new ArrayList<>();
//
//        String[] lines = text.split("\\r?\\n");
//
//        LocalDate entryDate = null;
//
//        DateTimeFormatter formatter =
//                DateTimeFormatter.ofPattern("dd/MM/yyyy");
//
//        Pattern rowPattern =
//                Pattern.compile("^(\\d+)\\s+(.+?)\\s+(\\d+)$");
//
//        for (String line : lines) {
//
//            line = line.trim();
//
//            if (line.isEmpty()) continue;
//
//            if (line.matches("\\d{2}/\\d{2}/\\d{4}")) {
//
//                entryDate = LocalDate.parse(line, formatter);
//                continue;
//            }
//
//            Matcher matcher = rowPattern.matcher(line);
//
//            if (matcher.find()) {
//
//                Integer srNo =
//                        Integer.parseInt(matcher.group(1));
//
//                String companyName =
//                        matcher.group(2);
//
//                BigDecimal amount =
//                        new BigDecimal(matcher.group(3));
//
//                CompanyAmountDTO dto =
//                        CompanyAmountDTO.builder()
//                                .srNo(srNo)
//                                .companyName(companyName)
//                                .amount(amount)
//                                .entryDate(entryDate)
//                                .build();
//
//                list.add(dto);
//            }
//        }
//
//        return list;
//    }
//
//}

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
public class CompanyAmountService1 {

    private final CompanyAmountRepository repository;


    // Save manual data
    public void saveManualData(List<CompanyAmountDTO> dtoList) {

        List<CompanyAmount> entityList =
                CompanyAmountMapper.toEntityList(dtoList);

        repository.saveAll(entityList);
    }


    // Save scanned OCR data
    public void saveScanData(MultipartFile file) {

        List<CompanyAmountDTO> dtoList =
                extractDataFromImage(file);

        if (dtoList.isEmpty())
            throw new RuntimeException("No valid data detected");

        List<CompanyAmount> entityList =
                CompanyAmountMapper.toEntityList(dtoList);

        repository.saveAll(entityList);
    }


    // Extract OCR text from image
    private List<CompanyAmountDTO> extractDataFromImage(
            MultipartFile file) {

        try {

            File original =
                    File.createTempFile("scan_", ".jpg");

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
            tesseract.setTessVariable("user_defined_dpi", "300");

            String text =
                    tesseract.doOCR(processed);

            System.out.println("OCR RESULT:\n" + text);

            return parseText(text);

        }
        catch (Exception e) {

            throw new RuntimeException(
                    "OCR failed", e);

        }
    }


    // Preprocess image using OpenCV
//    private File preprocessImage(File inputFile) throws Exception {
//
//        Mat src = Imgcodecs.imread(inputFile.getAbsolutePath());
//
//        if (src.empty())
//            throw new RuntimeException("Cannot read image");
//
//        Mat gray = new Mat();
//        Imgproc.cvtColor(src, gray, Imgproc.COLOR_BGR2GRAY);
//
//        Imgproc.GaussianBlur(gray, gray, new Size(5,5), 0);
//
//        Mat edges = new Mat();
//        Imgproc.Canny(gray, edges, 50, 150);
//
//        List<MatOfPoint> contours = new ArrayList<>();
//        Mat hierarchy = new Mat();
//
//        Imgproc.findContours(
//                edges,
//                contours,
//                hierarchy,
//                Imgproc.RETR_EXTERNAL,
//                Imgproc.CHAIN_APPROX_SIMPLE
//        );
//
//        double maxArea = 0;
//        MatOfPoint largest = null;
//
//        for (MatOfPoint contour : contours) {
//
//            double area =
//                    Imgproc.contourArea(contour);
//
//            if (area > maxArea) {
//
//                maxArea = area;
//                largest = contour;
//            }
//        }
//
//        Rect rect;
//
//        if (largest != null) {
//
//            rect =
//                    Imgproc.boundingRect(largest);
//
//        } else {
//
//            rect =
//                    new Rect(0,0,src.width(),src.height());
//        }
//
//        Mat cropped =
//                new Mat(src, rect);
//
//        Mat croppedGray =
//                new Mat();
//
//        Imgproc.cvtColor(
//                cropped,
//                croppedGray,
//                Imgproc.COLOR_BGR2GRAY);
//
//        Mat threshold =
//                new Mat();
//
//        Imgproc.adaptiveThreshold(
//                croppedGray,
//                threshold,
//                255,
//                Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C,
//                Imgproc.THRESH_BINARY,
//                31,
//                15
//        );
//
//        File output =
//                File.createTempFile(
//                        "processed_", ".jpg");
//
//        Imgcodecs.imwrite(
//                output.getAbsolutePath(),
//                threshold);
//
//        return output;
//    }

    private File preprocessImage(File inputFile) throws Exception {

        Mat src = Imgcodecs.imread(inputFile.getAbsolutePath());

        if (src.empty())
            throw new RuntimeException("Cannot read image");

        // Convert to grayscale
        Mat gray = new Mat();
        Imgproc.cvtColor(src, gray, Imgproc.COLOR_BGR2GRAY);

        // Increase contrast
        Mat enhanced = new Mat();
        gray.convertTo(enhanced, -1, 1.5, 0);

        // Apply Otsu threshold (better for documents)
        Mat threshold = new Mat();
        Imgproc.threshold(
                enhanced,
                threshold,
                0,
                255,
                Imgproc.THRESH_BINARY + Imgproc.THRESH_OTSU
        );

        File output = File.createTempFile("processed_", ".png");

        Imgcodecs.imwrite(
                output.getAbsolutePath(),
                threshold
        );

        return output;
    }


    // Parse OCR text into DTO list
    private List<CompanyAmountDTO> parseText(String text) {

        List<CompanyAmountDTO> list = new ArrayList<>();

        String[] lines = text.split("\\r?\\n");

        LocalDate entryDate = LocalDate.now();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");

        Pattern datePattern =
                Pattern.compile("\\d{2}/\\d{2}/\\d{4}");

        Pattern rowPattern =
                Pattern.compile("(\\d+)\\s+([A-Za-z .]+?)\\s+(\\d+)");

        for (String line : lines) {

            line = line.trim();

            if (line.isEmpty())
                continue;

            // detect date
            Matcher dateMatcher =
                    datePattern.matcher(line);

            if (dateMatcher.find()) {

                try {

                    entryDate =
                            LocalDate.parse(
                                    dateMatcher.group(),
                                    formatter);

                } catch (Exception ignored) {}

                continue;
            }

            // detect row
            Matcher rowMatcher =
                    rowPattern.matcher(line);

            if (rowMatcher.find()) {

                String srNoStr =
                        rowMatcher.group(1);

                Integer srNo =
                        srNoStr != null ?
                                Integer.parseInt(srNoStr)
                                : list.size() + 1;

                String company =
                        rowMatcher.group(2)
                                .replaceAll("[^A-Za-z ]", "")
                                .trim();

                String amountStr =
                        rowMatcher.group(3)
                                .replaceAll("[^0-9]", "");

                if (amountStr.isEmpty())
                    continue;

                BigDecimal amount =
                        new BigDecimal(amountStr);

                CompanyAmountDTO dto =
                        CompanyAmountDTO.builder()
                                .srNo(srNo)
                                .companyName(company)
                                .amount(amount)
                                .entryDate(entryDate)
                                .build();

                list.add(dto);

                System.out.println("Parsed: "
                        + company + " " + amount);
            }
        }

        return list;
    }


    // Get recent data
    public List<CompanyAmountDTO> getRecentData(int limit) {

        return repository
                .findTop10ByOrderByEntryDateDescIdDesc()
                .stream()
                .map(CompanyAmountMapper::toDTO)
                .toList();
    }


    // Get total companies count
    public long getTotalCompanies() {

        return repository.countDistinctCompanyName();
    }


    // Get total collection amount
    public double getTotalCollection() {

        BigDecimal total =
                repository.sumTotalCollection();

        return total != null ?
                total.doubleValue() : 0.0;
    }


    // Get today's collection
    public double getTodayCollection() {

        BigDecimal total =
                repository.sumTodayCollection(
                        LocalDate.now());

        return total != null ?
                total.doubleValue() : 0.0;
    }


    // Get all records
    public List<CompanyAmountDTO> getAllData() {

        return repository
                .findAllByOrderByEntryDateDescIdDesc()
                .stream()
                .map(CompanyAmountMapper::toDTO)
                .toList();
    }


    // Update record
    public void updateData(UUID id,
                           CompanyAmountDTO dto) {

        CompanyAmount entity =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Record not found"));

        entity.setCompanyName(dto.getCompanyName());

        entity.setAmount(dto.getAmount());

        entity.setEntryDate(dto.getEntryDate());

        entity.setSrNo(dto.getSrNo());

        repository.save(entity);
    }


    // Delete record
    public void deleteData(UUID id) {

        if (!repository.existsById(id))
            throw new RuntimeException("Record not found");

        repository.deleteById(id);
    }

}
