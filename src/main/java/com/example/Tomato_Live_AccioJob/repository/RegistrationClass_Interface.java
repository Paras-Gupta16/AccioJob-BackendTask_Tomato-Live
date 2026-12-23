package com.example.Tomato_Live_AccioJob.repository;

import com.example.Tomato_Live_AccioJob.entity.RegistrationClass;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface RegistrationClass_Interface extends MongoRepository<RegistrationClass,String> {

    boolean existsByEmail(String email);

    boolean existsByPhoneNo(String phoneNo);

    RegistrationClass findByEmail(String email);

    boolean existsByRole(String role);
}
