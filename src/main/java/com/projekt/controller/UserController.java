package com.projekt.controller;

// damit User Registerieren kann


import com.projekt.repository.UserRepository;
import com.projekt.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api")


public class UserController {
//Spring sucht automatisch nach einer passenden Klasse und gibt sie dir (UserRepository) in diesem Fall
// Gib mir eine Instanz von UserRepository, damit ich  arbeiten kann.

    @Autowired
    private UserRepository userRepository;   // um Nutzer zu speichern oder zu finden.

    @PostMapping("/register") // Diese Methode wird aufgerufen, wenn jemand einen HTTP-POST an /api/register sendet.

    // @RequestBody:  Nimm das JSON aus der Anfrage und wandle es in ein User-Objekt um
    // ResponseEntity<String> : Wir geben eine Antwort mit Text zurück (z. B. „OK“ oder „Fehler“)
    public ResponseEntity<String> register(@RequestBody User user){
        Optional<User> existingUser  = userRepository.findByUsername(user.getUsername());

        if(existingUser.isPresent()){
            return ResponseEntity.badRequest().body("Username bereits vorhanden ");

        }
        userRepository.save(user);
        return ResponseEntity.ok("Registrierung erfolgreich ");
    }
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody User loginUser){
        Optional<User> user = userRepository.findByUsername(loginUser.getUsername());

        if(user.isEmpty()){
            return ResponseEntity.status(401).body("Benutzer nicht gefunden");

        }
        if(!user.get().getPassword().equals(loginUser.getPassword())){
            return ResponseEntity.status(401).body("Falsches Password ");

        }

        return ResponseEntity.ok("Login erfolgreich -Rolle: "+ user.get().getRole());

    }






}
