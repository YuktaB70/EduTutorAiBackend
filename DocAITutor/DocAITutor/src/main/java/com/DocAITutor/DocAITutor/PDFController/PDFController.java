package com.DocAITutor.DocAITutor.PDFController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;
import java.util.Map.Entry;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.DocAITutor.DocAITutor.PDFService.PDFService;

@CrossOrigin(origins = {"http://localhost:5173"})
@RestController
@RequestMapping("/pdf")
public class PDFController {
	
	
	@PostMapping("/uploadpdf")
	public ResponseEntity<Map<String, String>> uploadPDF(@RequestParam("file") MultipartFile file) throws IOException {
		PDFService.pdfDocTracker = new HashMap<>();
		PDFService.encodedPages = new TreeMap<>();
		PDFService.pdfTracker = new HashMap<>();
		PDFService.pdfMeta =  new HashMap<>();
		PDFService.head = null;
		PDFService.prev = null;
		System.out.print("PDF Received in service");

		try {
		String filename = file.getOriginalFilename() + "_" + System.currentTimeMillis();
		
		String id = PDFService.setPDF(file.getBytes());
		
		
		Map<String, String> response = new HashMap<>();
		response.put("fileName", filename);
		response.put("fileId", id);
		response.put("message", "File uploaded successfully");
		System.out.print("file recieved " + LocalDate.now() + "with id: " + id + "/n");
		return ResponseEntity.ok(response);
		}
		catch(Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("Error", "Upload Failed"));
			
			
		}
	}
	
	
	@GetMapping("/{id}")
	public ResponseEntity<String> getPDF(@PathVariable String id ) throws IOException {
		try {
			String page = PDFService.returnPagebyId(id);
			if (page == null) {
				return ResponseEntity.notFound().build();
			}
			
			return ResponseEntity.ok()
					.header("Content-Type", "application/json")
					.body(page);
			

		} catch (Exception e) {
			e.printStackTrace();
	        return ResponseEntity.internalServerError().build();

		}
		
				
				
		
	}
	@GetMapping("/{id}/metadata")
	public ResponseEntity<Integer> getMeta(@PathVariable String id ) throws IOException {
		try {
			int pageNum = PDFService.returnMeta(id);
					
			return ResponseEntity.ok()
					.header("Content-Type", "application/json")
					.body(pageNum);
			

		} catch (Exception e) {
			e.printStackTrace();
	        return ResponseEntity.internalServerError().build();

		}
		
				
				
		
	}

}
