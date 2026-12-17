package org.example.monitoringmanagement.controller;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.example.monitoringmanagement.dto.HourlyConsumptionDTO;
import org.example.monitoringmanagement.repository.HourlyConsumptionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {

    private final HourlyConsumptionRepository hourlyConsumptionRepository;
    private final JwtParser jwtParser;

    public MonitoringController(HourlyConsumptionRepository hourlyConsumptionRepository, @Value("${jwt.secret}") String secret) {
        this.hourlyConsumptionRepository = hourlyConsumptionRepository;
        this.jwtParser = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .build();
    }

    @GetMapping("/consumption")
    public List<HourlyConsumptionDTO> getDailyConsumption(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authorization,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        UUID userId = parseUserAuthorization(authorization);
        // if the userId passes the check => we let the CLIENT view its devices consumption
        var totalConsumption = new ArrayList<HourlyConsumptionDTO>(24);

        for (int hour = 0; hour < 24; hour++) {
            totalConsumption.add(new HourlyConsumptionDTO(hour, BigDecimal.ZERO));  // initialize each consumption from hours 0 - 24 with zero
        }

        for (var realConsumption : hourlyConsumptionRepository.findDailyTotalsForUser(userId, date)) {
            totalConsumption.set(realConsumption.hourOfDay(), realConsumption);     // populate the readings with the actual measurements
        }

        return totalConsumption;

    }

    private UUID parseUserAuthorization(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Bearer token required !");
        }

        try {
            Claims claims = jwtParser.parseSignedClaims(
                    authorization.substring(7).trim()).getPayload();
            // we extract the token from the authorization header
            // to access the logged user's ID to verify if he has permission to view the devices consumption

            if (!"CLIENT".equals(claims.get("role", String.class))) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Client role required !");
            }

            String userId = claims.get("userId", String.class);
            if (userId == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User id required !");
            }

            return UUID.fromString(userId);
        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token !");
        }

    }

}
