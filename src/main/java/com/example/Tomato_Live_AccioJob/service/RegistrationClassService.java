package com.example.Tomato_Live_AccioJob.service;

import com.example.Tomato_Live_AccioJob.entity.RegistrationClass;
import com.example.Tomato_Live_AccioJob.repository.RegistrationClass_Interface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationClassService {
    private final PasswordEncoder passwordEncoder;
    private  final RegistrationClass_Interface registrationClassInterface;

    public RegistrationClassService(PasswordEncoder passwordEncoder, RegistrationClass_Interface registrationClassInterface) {
        this.passwordEncoder = passwordEncoder;
        this.registrationClassInterface = registrationClassInterface;
    }

    private static final Logger log = LoggerFactory.getLogger(RegistrationClassService.class);

    public String addUser(RegistrationClass userDetails) throws Exception {
        if(userDetails==null){
            throw new Exception("Data can't be null");
        }
        String hashedPassword  = passwordEncoder.encode(userDetails.getPassword());
        userDetails.setPassword(hashedPassword);
        log.info("User added: "+userDetails.getName()+" "+userDetails.getTimeStamp());
        registrationClassInterface.save(userDetails);
        return "User saved Successfully";
    }
}
