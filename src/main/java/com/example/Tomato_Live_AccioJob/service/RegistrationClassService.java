package com.example.Tomato_Live_AccioJob.service;

import java.util.List;

import com.example.Tomato_Live_AccioJob.dto.RegistrationRequest;
import com.example.Tomato_Live_AccioJob.dto.RegistrationResponse;
import com.example.Tomato_Live_AccioJob.entity.RegistrationClass;
import com.example.Tomato_Live_AccioJob.entity.Role;
import com.example.Tomato_Live_AccioJob.exception.DuplicateUserException;
import com.example.Tomato_Live_AccioJob.repository.RegistrationClass_Interface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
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

    public RegistrationResponse addUser(RegistrationRequest request, Role role) {

        if(registrationClassInterface.existsByEmail(request.getEmail())){
            throw new DuplicateUserException("Email already exist");
        }

        if(registrationClassInterface.existsByPhoneNo(request.getPhoneNo())){
            throw new DuplicateUserException("Phone no already exist");
        }

        if(role == Role.ADMIN
                && (registrationClassInterface.existsByRole("ROLE_ADMIN")
                || registrationClassInterface.existsByRole("ADMIN"))){
            throw new DuplicateUserException("Admin already exists");
        }

        RegistrationClass user = new RegistrationClass();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhoneNo(request.getPhoneNo());

        user.setStatus("Active");
        user.setRole("ROLE_" + role.name());

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        RegistrationClass savedUser = registrationClassInterface.save(user);

        log.info("User saved:"+"User email:"+savedUser.getEmail());
        return new RegistrationResponse("User saved successful",
                savedUser.getName(),
                savedUser.getEmail());
    }

    public UserDetails loadUser(String email){
        RegistrationClass userDetail = registrationClassInterface.findByEmail(email);
        if(userDetail == null){
            throw new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found");
        }
        String authority = normalizeAuthorityFromRole(userDetail.getRole());
        List<GrantedAuthority> grantedAuthorities = List.of(new SimpleGrantedAuthority(authority));
        return new User(userDetail.getEmail(), userDetail.getPassword(), grantedAuthorities);
    }

    private String normalizeAuthorityFromRole(String role) {
        if(role == null || role.isBlank()){
            throw new IllegalStateException("User has no role");
        }
        String normalized = role.trim().toUpperCase().replace('-', '_');
        return normalized.startsWith("ROLE_") ? normalized : "ROLE_" + normalized;
    }

}
