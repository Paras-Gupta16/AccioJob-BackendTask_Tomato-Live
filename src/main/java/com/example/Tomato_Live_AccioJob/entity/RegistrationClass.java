package com.example.Tomato_Live_AccioJob.entity;

import java.time.Instant;

import jakarta.annotation.Generated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "registrationClass")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationClass {

    @Id
    private String id;

    private String name;
    private String password;
    private String phoneNo;
    private String email;
    private String role;
    private String status;
    private Instant timeStamp;


}
