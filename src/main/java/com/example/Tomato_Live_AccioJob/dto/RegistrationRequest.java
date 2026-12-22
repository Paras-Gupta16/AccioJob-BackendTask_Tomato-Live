package com.example.Tomato_Live_AccioJob.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationRequest {

    @NotBlank(message = "Name is Required")
    private String name;

    @NotBlank(message = "Email is Required")
    @Email(message = "Enter a valid Email")
    private String email;

    @NotBlank(message = "PhoneNo is Required")
    private String phoneNo;

    @NotBlank(message = "Password is Required")
    @Size(min = 8,message = "Password must contains 8 character")
    private String password;

}
