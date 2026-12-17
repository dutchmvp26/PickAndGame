package org.example.pngbackend.security;

import io.jsonwebtoken.JwtException;
import org.example.pngbackend.repository.JpaParticipantRepository;
import org.example.pngbackend.service.JwtService;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class JwtStompInterceptor implements ChannelInterceptor {

    private static final Pattern ROOM_DESTINATION =
            Pattern.compile("^/topic/rooms/([A-Za-z0-9]{6})$");

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final JpaParticipantRepository participantRepository;

    public JwtStompInterceptor(
            JwtService jwtService,
            UserDetailsService userDetailsService,
            JpaParticipantRepository participantRepository
    ) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.participantRepository = participantRepository;
    }

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel
    ) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class
                );

        if (accessor == null) {
            return message;
        }

        // Step 1: Authenticate the connection.
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String header = accessor.getFirstNativeHeader(
                    HttpHeaders.AUTHORIZATION
            );

            if (header == null || !header.startsWith("Bearer ")) {
                throw new BadCredentialsException(
                        "Missing WebSocket authentication token."
                );
            }

            String token = header.substring(7);

            try {
                String username = jwtService.extractUsername(token);

                UserDetails user =
                        userDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication =
                        UsernamePasswordAuthenticationToken.authenticated(
                                user,
                                null,
                                user.getAuthorities()
                        );

                accessor.setUser(authentication);

            } catch (
                    JwtException |
                    IllegalArgumentException |
                    UsernameNotFoundException ex
            ) {
                throw new BadCredentialsException(
                        "Invalid WebSocket authentication token.",
                        ex
                );
            }
        }

        // Step 2: Check room membership before subscribing.
        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {

            Principal principal = accessor.getUser();

            if (principal == null) {
                throw new AccessDeniedException(
                        "You must be authenticated to subscribe."
                );
            }

            String destination = accessor.getDestination();

            if (destination == null) {
                throw new AccessDeniedException(
                        "Missing subscription destination."
                );
            }

            Matcher matcher = ROOM_DESTINATION.matcher(destination);

            if (!matcher.matches()) {
                throw new AccessDeniedException(
                        "You cannot subscribe to this destination."
                );
            }

            String roomCode = matcher.group(1).toUpperCase();
            String username = principal.getName();

            boolean isParticipant =
                    participantRepository
                            .existsByRoom_RoomCodeAndUser_Username(
                                    roomCode,
                                    username
                            );

            if (!isParticipant) {
                throw new AccessDeniedException(
                        "You are not a participant in this room."
                );
            }
        }

        return message;
    }
}
