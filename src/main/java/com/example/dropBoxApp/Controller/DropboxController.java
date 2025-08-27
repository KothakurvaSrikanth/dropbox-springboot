package com.example.dropBoxApp.Controller;


import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.dropBoxApp.Service.DropboxService;

import java.io.IOException;

@RestController
public class DropboxController {

    private final DropboxService dropboxService;

    public DropboxController(DropboxService dropboxService) {
        this.dropboxService = dropboxService;
    }

    @GetMapping("/login")
    public void login(HttpServletResponse response) throws IOException {
        response.sendRedirect(dropboxService.buildLoginUrl());
    }

    @GetMapping("/callback")
    public ResponseEntity<String> callback(@RequestParam("code") String code) {
        String token = dropboxService.exchangeCodeForToken(code);
        return ResponseEntity.ok("Access Token :\n" + token +
                "\n\nNow you can call "
                + "/dropbox/team/members "
                + "or /dropbox/team/events");
    }

    @GetMapping("/team/members")
    public ResponseEntity<String> getTeamMembers() {
        if (!dropboxService.hasAccessToken()) {
            return ResponseEntity.badRequest().body("No access token. Please login first with /login");
        }
        return ResponseEntity.ok(dropboxService.getTeamMembersList());
    }

    @GetMapping("/team/events")
    public ResponseEntity<String> getTeamEvents() {
        if (!dropboxService.hasAccessToken()) {
            return ResponseEntity.badRequest().body("No access token. Please login first with /login");
        }
        return ResponseEntity.ok(dropboxService.getTeamEvents());
    }
}
