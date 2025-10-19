package com.DocAITutor.DocAITutor.PDFService;

import java.io.ByteArrayInputStream;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessRead;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.DocAITutor.DocAITutor.Page;
import com.DocAITutor.DocAITutor.PageLinkedList;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import dev.langchain4j.model.ollama.*;

@Service
public class PDFService {
	
	/*
	 * this method allows us to add Text to a pdf
	 * pdfBytes -> The original PDF as raw bytes
	 * text -> string we want to enter
	 * x, y -> the coordinates of where the text should go(measured in PDF points, 0,0 is bottom left)
	 * Returns byte[] modified pdf
	 */ 
	
	public static Map<String, PageLinkedList> pdfDocTracker = new HashMap<>();
	public static HashMap<String, PDDocument> pdfTracker = new HashMap<>();
	public static TreeMap<String, TreeMap<Integer, String>> encodedPages = new TreeMap<>();
	public static Page head = null;
	public static Page prev = null;
 	public static Map<String, Integer> pdfMeta = new HashMap<>();
 	
 	
	public static String setPDF(byte[] pdf) throws IOException{
		System.out.print("PDF Received in service");
		String id = UUID.randomUUID().toString(); //Generate an specific id
		PDDocument doc = Loader.loadPDF(pdf);
        int numberOfPages = doc.getNumberOfPages();
        TreeMap<Integer, String> base64Pages = new TreeMap<>();
        
    		
    	for (int i = 0; i < numberOfPages; ++i) {
    		int pageNum = i + 1; 
    		PDPage page = doc.getPage(i);

    		PDDocument singlePageDoc = new PDDocument();
    		singlePageDoc.addPage(page);

    		ByteArrayOutputStream OS = new ByteArrayOutputStream();
    		singlePageDoc.save(OS);
    		singlePageDoc.close();

    		byte[] pageBytes = OS.toByteArray();
    		String base64 = Base64.getEncoder().encodeToString(pageBytes);
    		base64Pages.put(pageNum, base64);

    		Page pageNode = new Page(pageNum, page, base64, null, prev);

    		if (prev != null) {
    		   prev.setNext(pageNode);
    		} 
    		else {
    		   head = pageNode; 
    		}

    		    prev = pageNode; 

    	}
    	
        PageLinkedList pageList = new PageLinkedList(head, prev);

    	pdfDocTracker.put(id, pageList);///Use id as key
    	encodedPages.put(id, base64Pages);
    	pdfMeta.put(id,numberOfPages);
		

		return id; 
	}
	
	

	public static String returnPagebyId(String id) {
		return pdfDocTracker.get(id).getHead().base64();
	}
	
	public static int returnMeta(String id) {
		return pdfMeta.get(id).intValue();
	}
	@Bean
	public OllamaLanguageModel ollamaModel() {
	    return OllamaLanguageModel.builder()
	            .baseUrl("http://localhost:11434") // Ollama default port
	            .modelName("llama3")
	            .build();
	}

	public String summerizePdf(String id) {
		// TODO Auto-generated method stub
		return null;
	}

	public String askQuestion(String id, String question) {
		// TODO Auto-generated method stub
		return null;
	}
	
	


}