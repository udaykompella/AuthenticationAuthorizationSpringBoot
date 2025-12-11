package org.airtribe.AuthenticationAuthorization.service;

import org.airtribe.AuthenticationAuthorization.dto.UserDTO;
import org.airtribe.AuthenticationAuthorization.entity.User;
import org.airtribe.AuthenticationAuthorization.entity.VerificationToken;
import org.airtribe.AuthenticationAuthorization.repository.UserRepository;
import org.airtribe.AuthenticationAuthorization.repository.VerificationTokenRepository;
import org.airtribe.AuthenticationAuthorization.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class UserService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private VerificationTokenRepository verificationTokenRepository;

    public User registerUser(UserDTO userDTO) {
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(bCryptPasswordEncoder.encode(userDTO.getPassword()));
        user.setEnabled(false);
        user.setRole("ADMIN");
        user.setCreatedAt(new Date());
        return userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if(user == null) {
            throw new UsernameNotFoundException("User not found with username"+username);
        }
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .disabled(!user.isEnabled())
                .build();
    }

    public void saveVerificationToken(User user, String verificationToken) {
        VerificationToken token = new VerificationToken();
        token.setToken(verificationToken);
        token.setUser(user);
        token.setExpiryDate(new Date(System.currentTimeMillis() + 60 * 60 * 1000)); //60 minutes
        verificationTokenRepository.save(token);

    }

    public String verifyRegistrationToken(String token) {
        VerificationToken registeredToken = verificationTokenRepository.findByToken(token);
        if(registeredToken == null) {
            return "Invalid token. Please try again";
        }
        if(registeredToken.getExpiryDate().before(new Date())) {
            return "Token has expired. Please register again";
        }
        User user = registeredToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);
        verificationTokenRepository.delete(registeredToken);
        return "Token verification successful, user enabled, Please login to proceed";
    }
    /*
    * LoginFlow:-
    * Fetch the user by username
    * check if the user is enabled
    * Match the incoming password by hashing it and comparing with stored password
    * Token Generation
    * */
    public String loginUser(String username, String password) {
        User user = userRepository.findByUsername(username);
        if(user == null) {
            return "User not found with username"+username;
        }
        if(!user.isEnabled()) {
            return "User is not enabled. Please verify your email before logging in";
        }
        Boolean isPasswordMatch = bCryptPasswordEncoder.matches(password, user.getPassword());
        if(!isPasswordMatch) {
            return "Invalid password. Please try again";
        }
        return JwtUtil.generateToken(user);
    }
}
