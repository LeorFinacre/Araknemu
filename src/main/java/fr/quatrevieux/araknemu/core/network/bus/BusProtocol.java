/*
 * This file is part of Araknemu.
 *
 * Araknemu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Araknemu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Araknemu.  If not, see <https://www.gnu.org/licenses/>.
 *
 * Copyright (c) 2017-2026 Leor Finacre
 */

package fr.quatrevieux.araknemu.core.network.bus;

import org.checkerframework.checker.index.qual.Positive;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Protocol of the bus between the authentication server (realm) and the game servers
 *
 * All the messages are text lines. The fields are separated by a space.
 *
 * Authentication, for each connection of a game server:
 * - realm to game: CHALLENGE [random hex]
 * - game to realm: HELLO [hex HMAC-SHA256 of the challenge with the shared key] [server id] [port] [ip]
 * - realm to game: WELCOME, or ERROR [reason] before closing the connection
 *
 * Once authenticated:
 * - game to realm: STATE [OFFLINE|ONLINE|SAVING] [1 if a player can log, else 0]
 * - realm to game: LOGIN [request id] [account id] : is the account logged in the game server ?
 * - realm to game: TOKEN [request id] [account id] : register the account and get its login token
 * - game to realm: R [request id] [response] : response to a LOGIN (1 or 0) or a TOKEN (the token) request
 */
public final class BusProtocol {
    public static final String CHALLENGE = "CHALLENGE";
    public static final String HELLO = "HELLO";
    public static final String WELCOME = "WELCOME";
    public static final String ERROR = "ERROR";
    public static final String STATE = "STATE";
    public static final String LOGIN = "LOGIN";
    public static final String TOKEN = "TOKEN";
    public static final String RESPONSE = "R";

    /**
     * Maximum length of a message
     */
    public static final @Positive int MAX_LENGTH = 1024;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int CHALLENGE_BYTES = 32;

    private BusProtocol() {
        // Utility class
    }

    /**
     * Generate a new random challenge
     */
    public static String challenge() {
        final byte[] bytes = new byte[CHALLENGE_BYTES];

        RANDOM.nextBytes(bytes);

        return hex(bytes);
    }

    /**
     * Sign a challenge with the shared key
     *
     * @param key The shared key
     * @param challenge The challenge sent by the realm
     *
     * @return The signature, as hexadecimal string
     */
    public static String sign(String key, String challenge) {
        try {
            final Mac mac = Mac.getInstance("HmacSHA256");

            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));

            return hex(mac.doFinal(challenge.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 is not available", e);
        }
    }

    /**
     * Check the signature of a challenge, in constant time
     *
     * @param key The shared key
     * @param challenge The challenge sent by the realm
     * @param signature The signature sent by the game server
     */
    public static boolean verify(String key, String challenge, String signature) {
        return MessageDigest.isEqual(
            sign(key, challenge).getBytes(StandardCharsets.UTF_8),
            signature.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String hex(byte[] bytes) {
        final StringBuilder sb = new StringBuilder(bytes.length * 2);

        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        }

        return sb.toString();
    }
}
