//package com.example.demo.config;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import software.amazon.awssdk.auth.credentials.*;
//import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
//import software.amazon.awssdk.regions.Region;
//import software.amazon.awssdk.services.s3.S3Client;
//import software.amazon.awssdk.services.s3.S3Configuration;
//
//import java.net.URI;
//
//@Configuration
//public class S3Config {
//
//    @Value("${aws.s3.region}")
//    private String region;
//
//    @Value("${aws.s3.endpoint:}")
//    private String endpoint;
//
//    @Value("${aws.s3.path-style-access:false}")
//    private boolean pathStyleAccess;
//
//    @Bean
//    public S3Client s3Client() {
//        S3Client.Builder builder = S3Client.builder()
//                .region(Region.of(region))
//                .credentialsProvider(DefaultCredentialsProvider.create())
//                .httpClientBuilder(UrlConnectionHttpClient.builder());
//
//        if (endpoint != null && !endpoint.isBlank()) {
//            builder.endpointOverride(URI.create(endpoint));
//            builder.serviceConfiguration(S3Configuration.builder()
//                    .pathStyleAccessEnabled(pathStyleAccess)
//                    .build());
//        }
//
//        return builder.build();
//    }
//}
