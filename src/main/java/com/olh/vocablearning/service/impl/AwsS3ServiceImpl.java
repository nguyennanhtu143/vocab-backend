package com.olh.vocablearning.service.impl;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.olh.vocablearning.service.AwsS3Service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Slf4j
public class AwsS3ServiceImpl implements AwsS3Service {

  private final AmazonS3 s3Client;
  private final String bucketName;

  public AwsS3ServiceImpl(
        @Value("${aws.s3.access-key}") String accessKey,
        @Value("${aws.s3.secret-key}") String secretKey,
        @Value("${aws.s3.region}") String region,
        @Value("${aws.s3.bucket-name}") String bucketName) {

    BasicAWSCredentials credentials = new BasicAWSCredentials(accessKey, secretKey);
    this.s3Client = AmazonS3ClientBuilder.standard()
          .withCredentials(new AWSStaticCredentialsProvider(credentials))
          .withRegion(region)
          .build();
    this.bucketName = bucketName;
  }

  @Override
  public String uploadFile(MultipartFile file, String directory) {
    try {
      String originalFilename = file.getOriginalFilename();
      String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
      String filename = UUID.randomUUID().toString() + extension;
      String key = directory + "/" + filename;

      ObjectMetadata metadata = new ObjectMetadata();
      metadata.setContentType(file.getContentType());
      metadata.setContentLength(file.getSize());

      PutObjectRequest putObjectRequest = new PutObjectRequest(
            bucketName,
            key,
            file.getInputStream(),
            metadata
      );

      s3Client.putObject(putObjectRequest);

      // Return the URL of the uploaded file
      return s3Client.getUrl(bucketName, key).toString();
    } catch (IOException e) {
      log.error("Error uploading file to S3", e);
      throw new RuntimeException("Could not upload file to S3", e);
    }
  }

  @Override
  public void deleteFile(String directory) {
    s3Client.deleteObject(new DeleteObjectRequest(bucketName, directory));
  }
}