package com.aconids.cvtheque.iam.web;
import com.aconids.cvtheque.iam.dto.UserSessionDto;
import com.aconids.cvtheque.iam.services.interfaces.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/session")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @GetMapping("/me")
    public ResponseEntity<UserSessionDto> getUserConnected() {
        return ResponseEntity.ok(sessionService.getOrLoad());
    }
}
