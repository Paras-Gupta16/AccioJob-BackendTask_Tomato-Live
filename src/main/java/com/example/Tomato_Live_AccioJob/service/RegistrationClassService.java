package com.example.Tomato_Live_AccioJob.service;

import com.example.Tomato_Live_AccioJob.dto.RegistrationRequest;
import com.example.Tomato_Live_AccioJob.dto.RegistrationResponse;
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

    public RegistrationResponse addUser(RegistrationRequest request) throws Exception {

        if(registrationClassInterface.existsByEmail(request.getEmail())){
            throw new Exception("Email already exist");
        }

        if(registrationClassInterface.existsByPhoneNo(request.getPhoneNo())){
            throw new Exception("Phone no already exist");
        }

        RegistrationClass user = new RegistrationClass();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhoneNo(request.getPhoneNo());

        user.setStatus("Active");
        user.setRole("Customer");

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        RegistrationClass savedUser = registrationClassInterface.save(user);

        log.info("User saved:"+"User email:"+savedUser.getEmail());
        return new RegistrationResponse("User saved successful",
                savedUser.getName(),
                savedUser.getEmail());
    }

}
