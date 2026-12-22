package com.example.Tomato_Live_AccioJob.controller;

import java.time.Instant;

import com.example.Tomato_Live_AccioJob.entity.RegistrationClass;
import com.example.Tomato_Live_AccioJob.service.RegistrationClassService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/app")
public class RegistrationController {

    private final RegistrationClassService registrationClassService;

    public RegistrationController(RegistrationClassService registrationClassService) {
        this.registrationClassService = registrationClassService;
    }

    private static final Logger log = LoggerFactory.getLogger(RegistrationController.class);

    @PostMapping("/register")
    public ResponseEntity<String> registerClassController(@RequestBody RegistrationClass registrationClassData){
        try{
            if(registrationClassData.getTimeStamp()==null){
                registrationClassData.setTimeStamp(Instant.now());
            }
            registrationClassService.addUser(registrationClassData);
            log.info("User added: "+registrationClassData.getName()+" "+registrationClassData.getTimeStamp());
            return ResponseEntity.status(HttpStatus.CREATED).body("User created");
        }catch (Exception e){
            log.error(e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Some Error Occurred");
        }
    }
}
