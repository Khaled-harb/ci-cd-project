package com.CICD.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/welcome")
public class Controller {

	@GetMapping
	public ResponseEntity<String> welcome (){
		
		
		return ResponseEntity.ok("Welcome to the CI / CD project . ");
 	}
	@GetMapping("update")
	public ResponseEntity<String> Update (){
		
		
		return ResponseEntity.ok("Updated for jenkins well doine !!  . ");
 	}
	@GetMapping("jenkins")
	public ResponseEntity<String> jenkins (){
		
		
		return ResponseEntity.ok(" jenkins is connected to ec2 automated well done khaaaalooooood !!!!   . ");
 	}
	
	
}
