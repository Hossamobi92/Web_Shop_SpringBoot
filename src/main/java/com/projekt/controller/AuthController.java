package com.projekt.controller;


import com.projekt.model.User;
import com.projekt.repository.UserRepository;
import com.projekt.security.jwt.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController                 // das diese Klasse Http-Anfragen empfängt
@RequestMapping("/api")         // alle Endpunkten starten mit api


// Hauptklasse für Login
public class AuthController {

    // von Spring für Login-Prüfung
    @Autowired
    private AuthenticationManager authenticationManager;

    // Eigene Klasse um ein JWT Token zu erzeugen
    @Autowired
    private JwtUtil jwtUtil;

    // Zugriff auf deine User- Datenbank
    @Autowired
    private UserRepository userRepository;


    @PostMapping
    public ResponseEntity<?> login (@RequestBody User loginRequest){
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        String token = jwtUtil.generateToken(userDetails.getUsername(), userDetails.getAuthorities().toString());
        return ResponseEntity.ok(token);
    }









}
