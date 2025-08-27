package xyz.demorgan.productservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.service.ParsingService;
import xyz.demorgan.productservice.store.dto.NotificationMessageDto;
import xyz.demorgan.productservice.store.dto.ParsingDTO;

@RestController
@RequestMapping("/parsing")
@RequiredArgsConstructor
public class ParsingController {
    private final ParsingService parsingService;

    private final SimpMessagingTemplate messagingTemplate;


    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ParsingDTO> startParsing(@Valid @RequestBody ParsingDTO dto
    ) {
        return ResponseEntity.ok(parsingService.startParsing(dto, null));
    }


//    @PreAuthorize("isAuthenticated()")
//    @PostMapping("/{userId}")
//    public void sendUpdateNotification(
//            @PathVariable String userId,
//            @RequestBody String message
//    ) {
//        messagingTemplate.convertAndSend(
//                "/topic/updates/" + userId,
//                new NotificationMessageDto(message)
//        );
//    }
}
