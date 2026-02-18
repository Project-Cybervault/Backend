//package com.example.demo.service;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import software.amazon.awssdk.core.ResponseBytes;
//import software.amazon.awssdk.core.sync.RequestBody;
//import software.amazon.awssdk.services.s3.model.*;
//import software.amazon.awssdk.services.s3.S3Client;
//
//import java.util.Objects;
//
//@Service
//@RequiredArgsConstructor
//public class S3StorageService {
//
//    private final S3Client s3Client;
//
//    @Value("${aws.s3.bucket}")
//    private String bucket;
//
//    /**
//     * Upload a byte[] to S3 with the given key.
//     */
//    public void uploadFile(byte[] bytes, String key) throws Exception {
//        PutObjectRequest putReq = PutObjectRequest.builder()
//                .bucket(bucket)
//                .key(key)
//                .acl(ObjectCannedACL.PRIVATE)
//                .build();
//
//        s3Client.putObject(putReq, RequestBody.fromBytes(bytes));
//    }
//
//    /**
//     * Download bytes from S3 by key.
//     */
//    public byte[] downloadFile(String key) throws Exception {
//        GetObjectRequest getReq = GetObjectRequest.builder()
//                .bucket(bucket)
//                .key(key)
//                .build();
//
//        ResponseBytes<GetObjectResponse> resp = s3Client.getObjectAsBytes(getReq);
//        return resp.asByteArray();
//    }
//
//    /**
//     * Delete object from S3.
//     */
//    public void deleteFile(String key) throws Exception {
//        DeleteObjectRequest delReq = DeleteObjectRequest.builder()
//                .bucket(bucket)
//                .key(key)
//                .build();
//        s3Client.deleteObject(delReq);
//    }
//
//    /**
//     * Optional: check if object exists
//     */
//    public boolean exists(String key) {
//        try {
//            HeadObjectRequest head = HeadObjectRequest.builder()
//                    .bucket(bucket)
//                    .key(key)
//                    .build();
//            s3Client.headObject(head);
//            return true;
//        } catch (NoSuchKeyException | S3Exception e) {
//            return false;
//        }
//    }
//
//}
