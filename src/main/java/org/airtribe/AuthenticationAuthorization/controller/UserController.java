package org.airtribe.AuthenticationAuthorization.controller;

import org.airtribe.AuthenticationAuthorization.dto.UserDTO;
import org.airtribe.AuthenticationAuthorization.entity.User;
import org.airtribe.AuthenticationAuthorization.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public User register(@RequestBody UserDTO userDTO) {
       User user = userService.registerUser(userDTO);
       String verificationToken = UUID.randomUUID().toString();
       String VerificationTokenUrl = "http://localhost:3000/verifyRegistrationToken?token=" + verificationToken;
       System.out.println("Please verify your registration by clicking on the following link:" +VerificationTokenUrl);
       userService.saveVerificationToken(user,verificationToken);
       return user;
    }
    @PostMapping("/verifyRegistrationToken")
    public String verifyRegistrationToken(@RequestParam String token) {
        return userService.verifyRegistrationToken(token);
    }
    @PostMapping("/signin")
    public String loginUser(@RequestParam String username, @RequestParam String password) {
        return userService.loginUser(username,password);
    }
    @GetMapping("/test")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public String test() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String username = authentication != null ? authentication.getName() : "Anonymous";
//        System.out.println("Authenticated user:"+ username);
//        authentication.getAuthorities().forEach(authority -> {
//            System.out.println("User Authority:"+authority.getAuthority());
//        });
//        if(authentication == null || authentication.getAuthorities().isEmpty()) {
//            return "No authorities found for user:" + username;
//        }
//        if(authentication.getAuthorities().toString().contains("ROLE_ADMIN")) {
//            return "Hello Admin"+username + ", you have access to admin resources";
//        }
        return "Test end point is working";

    }
}
