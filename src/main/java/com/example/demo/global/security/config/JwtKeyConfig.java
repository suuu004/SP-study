package com.example.demo.global.security.config;

import com.example.demo.global.security.jwt.JwtProperties;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JwtKeyConfig {
    private static final String KEY_ID = "goodscope-rsa-key-1";

    @Bean
    public JwtEncoder jwtEncoder(JwtProperties jwtProperties) {
        RSAPublicKey publicKey = readPublicKey(jwtProperties.publicKeyPath());
        RSAPrivateKey privateKey = readPrivateKey(jwtProperties.privateKeyPath());
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(KEY_ID)
                .algorithm(JWSAlgorithm.RS256)
                .build();
        ImmutableJWKSet<SecurityContext> jwkSet = new ImmutableJWKSet<>(new JWKSet(rsaKey));

        return new NimbusJwtEncoder(jwkSet);
    }

    @Bean
    public JwtDecoder jwtDecoder(JwtProperties jwtProperties) {
        RSAPublicKey publicKey = readPublicKey(jwtProperties.publicKeyPath());

        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withPublicKey(publicKey).build();
        jwtDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(jwtProperties.issuer()));

        return jwtDecoder;
    }

    private RSAPublicKey readPublicKey(String publicKeyPath) {
        try {
            String key = Files.readString(Path.of(publicKeyPath), StandardCharsets.UTF_8);

            String normalizedKey = key
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] keyBytes = Base64.getDecoder().decode(normalizedKey);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);

            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(keySpec);
        } catch (Exception ex){
            throw new IllegalArgumentException("JWT 공개 키를 읽을 수 없습니다.",ex);
        }
    }

    private RSAPrivateKey readPrivateKey(String privateKeyPath) {
        try{
            String key = Files.readString(Path.of(privateKeyPath), StandardCharsets.UTF_8);

            String normalizedKey = key
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] keyBytes = Base64.getDecoder().decode(normalizedKey);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);

            return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(keySpec);
        }catch (Exception ex){
            throw new IllegalArgumentException("JWT 개인 키를 읽을 수 없습니다.", ex);
        }
    }
}
