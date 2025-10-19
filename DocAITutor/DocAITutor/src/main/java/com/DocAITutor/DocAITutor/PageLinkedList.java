package com.DocAITutor.DocAITutor;

import org.apache.pdfbox.pdmodel.PDPage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
public class PageLinkedList {
	
	private Page head = null; 
	private Page tail = null; 
	
	public PageLinkedList(Page head, Page tail) {
		this.head = head;
		this.tail = tail;
	}
	
	
	public Page traverseForward(Page current) {
		return current.getNext();
	}
	
	public Page traverseBackward(Page current) {
		return current.getPrev(); 
	}

}
