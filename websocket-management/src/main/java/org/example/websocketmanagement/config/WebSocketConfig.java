package org.example.websocketmanagement.config;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.example.websocketmanagement.security.SessionUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

// STOMP OVER WEBSOCKET
// the browser first opens the WebSocket and sends a STOMP CONNECT frame which contains the JWT
// Spring associates the verified user with the session => so we can send directly an alert
// to the user ID from RabbitMq without asking the browser which alert expects

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtParser jwtParser;
    private final String allowedOrigin;
    private static final String ALERT_SUBSCRIPTION = "/user/queue/alerts";
    private static final String CHAT_SUBSCRIPTION = "/user/queue/customer-support-replies"; // here the websocket receives
    // the replies from customer support
    // service and send them to the
    // frontend
    private static final String HUMAN_CHAT_SEND = "/app/support/chat";
    private static final String HUMAN_CHAT_SUBSCRIPTION = "/user/queue/support-chat";

    private static final String CHAT_SEND_DESTINATION = "/app/support/question";    // here the user sends a question

    // through websocket to the customer support
    public WebSocketConfig(@Value("${jwt.secret}") String secret,
                           @Value("${websocket.allowed-origin}") String allowedOrigin) {
        this.jwtParser = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .build();
        this.allowedOrigin = allowedOrigin;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/websocket").setAllowedOrigins(allowedOrigin);
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/queue");
        registry.setUserDestinationPrefix("/user");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                var headers = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                if (headers == null || headers.getCommand() == null) {
                    return message;
                }

                switch (headers.getCommand()) {
                    case CONNECT, STOMP -> authenticate(headers);
                    case SUBSCRIBE -> {
                        String destination = headers.getDestination();
                        if (headers.getUser() == null
                                || (!ALERT_SUBSCRIPTION.equals(destination)
                                && !HUMAN_CHAT_SUBSCRIPTION.equals(destination)
                                && !CHAT_SUBSCRIPTION.equals(destination))) {
                            throw new IllegalArgumentException("Subscription denied !");
                        }
                    }
                    case SEND -> {
                        String destination = headers.getDestination();
                        if (headers.getUser() == null
                                || (!CHAT_SEND_DESTINATION.equals(destination))
                                && !HUMAN_CHAT_SEND.equals(destination)) {
                            throw new IllegalArgumentException("Sending denied !");
                        }
                    }
                    default -> {
                    }
                }

                return message;
            }
        });
    }

    private void authenticate(StompHeaderAccessor headers) {
        String authorization = headers.getFirstNativeHeader("Authorization");
        // we are parsing the JWT
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing bearer token !");
        }

        try {
            var claims = jwtParser.parseSignedClaims(authorization.substring(7)).getPayload();
            String userId = claims.get("userId", String.class);
            if (userId == null) {
                throw new IllegalArgumentException("Missing userId !");
            }
            String role = claims.get("role", String.class);
            if (!"CLIENT".equals(role) && !"ADMIN".equals(role)) {
                throw new IllegalArgumentException("Invalid user role !");
            }
            headers.setUser(new SessionUser(UUID.fromString(userId), role));   // set the User field in the headers to contain the userId from the JWT
            // because that s what Monitoring Management puts in the alert + the user's role for the client-admin chat
        } catch (JwtException | IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid bearer token !");
        }
    }

    // the parser checks the JWT => every browser subscribes to the same path '/user/queue/alerts' and
    // Spring resolves it to that session s private destination
    // the SEND restriction keeps this checkpoint receive-only


}
