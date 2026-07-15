package flight.crudapi.Service;

import flight.crudapi.entities.User;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class ExcelService {
	public Map<String, Object> processExcelFile(MultipartFile file) throws Exception {
        Map<String, Object> response = new HashMap<>();
        List<User> validUser = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        if (!file.getOriginalFilename().endsWith(".xlsx")) {
            response.put("status", "error");
            response.put("message", "Invalid file type. Only .xlsx is allowed.");
            return response;
        }

        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String firstName = getCellValue(row.getCell(0));
                String lastName = getCellValue(row.getCell(1));
                String gender = getCellValue(row.getCell(2));
                String date = getCellValue(row.getCell(3));
                String nationality = getCellValue(row.getCell(4));

                List<String> rowErrors = new ArrayList<>();
                
                if (!Pattern.matches("^[A-Za-z]{1,20}$", firstName)) rowErrors.add("First name");
                if (!Pattern.matches("^[A-Za-z]{1,20}$", lastName)) rowErrors.add("Last name");

                if (!gender.equals("Male") && !gender.equals("Female") && !gender.equals("Unknown")) {
                    rowErrors.add("Gender");
                }
                
                if (!isValidDate(date)) {
                    rowErrors.add("Date of birth");
                }

                if (!Pattern.matches("^[A-Z]{3}$", nationality)) {
                    rowErrors.add("Nationality");
                }

                if (!rowErrors.isEmpty()) {
                    String errorStr = "Row " + (i + 1) + " Invalid " + String.join(", ", rowErrors);
                    errorMessages.add(errorStr);
                } else {
                    validUser.add(new User(firstName, lastName, gender, date , nationality));
                }
            }
        }

        if (!errorMessages.isEmpty()) {
            response.put("status", "error");
            response.put("errors", errorMessages);
        } else {
            response.put("status", "success");
            response.put("data", validUser);
        }

        return response;
    }
	
	public byte[] exportUsersToExcel(List<User> users) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); 
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            Sheet sheet = workbook.createSheet("Passengers");

            Row headerRow = sheet.createRow(0);
            String[] columns = {"First Name", "Last Name", "Gender", "Date of Birth", "Nationality"};
            
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (User user : users) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(user.getFirstName());
                row.createCell(1).setCellValue(user.getLastName());
                row.createCell(2).setCellValue(user.getGender());
                row.createCell(3).setCellValue(user.getDate()); 
                row.createCell(4).setCellValue(user.getNationality());
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
	

	private String getCellValue(Cell cell) {
	    if (cell == null) return "";
	    
	    if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
	        java.util.Date date = cell.getDateCellValue();
	        LocalDate localDate = date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
	        return localDate.format(java.time.format.DateTimeFormatter.ofPattern("M/d/y"));
	    }
	    
	    DataFormatter formatter = new DataFormatter();
	    return formatter.formatCellValue(cell).trim();
	}
    
    private boolean isValidDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return false;

        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern("M/d/")
                .appendValueReduced(ChronoField.YEAR, 2, 4, 1920) 
                .toFormatter()
                .withResolverStyle(java.time.format.ResolverStyle.STRICT);

        try {
            LocalDate dob = LocalDate.parse(dateStr, formatter);
            
            return !dob.isAfter(LocalDate.now());
        } catch (java.time.DateTimeException e) {
            return false;
        }
    }
}
