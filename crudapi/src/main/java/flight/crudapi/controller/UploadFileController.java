package flight.crudapi.controller;

import flight.crudapi.Service.*;
import flight.crudapi.entities.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api")
public class UploadFileController {
	
	@Autowired
    private ExcelService excelService;
	
	@PostMapping("/upload")
    public ResponseEntity<Object> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> result = excelService.processExcelFile(file);

            if ("error".equals(result.get("status"))) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
            }

            return ResponseEntity.ok(result);

        } catch (Exception e) {
        	e.printStackTrace(); 
            
            System.out.println("Error details: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("message", "An error occurred while processing the file."));
        }
    }
	
	@PostMapping("/export")
	public ResponseEntity<byte[]> exportExcel(@RequestBody List<User> editedUsers) {
        try {
            byte[] excelContent = excelService.exportUsersToExcel(editedUsers);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "Edited_Passengers.xlsx"); 

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelContent);
                    
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
