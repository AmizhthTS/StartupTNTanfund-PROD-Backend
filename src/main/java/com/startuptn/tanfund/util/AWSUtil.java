package com.startuptn.tanfund.util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.amazonaws.HttpMethod;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.CopyObjectRequest;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.logging.LoggingServiceImpl;

@Component
public class AWSUtil {

	Logger logger = LoggerFactory.getLogger(LoggingServiceImpl.class);
	private final String className = "AWSUtil";
	@Autowired
	private AWSConfigUtil awsConfigUtil;

	@Value("${MaxImageSizeInMB}")
	private int MaxImageSizeInMB;

	public boolean checkFileSize(InputStream targetStream) throws Exception {
		return ((targetStream.available() / 1024.0) / 1024.0) < MaxImageSizeInMB;
	}

	public String saveFile(InputStream inputStream, String fileName, String fileFormat, long userId, String type)
			throws Exception {
		final String methodName = "saveFile";
		fileName = type + "-" + userId + "-" + new Random().nextInt(9999) + "-" + fileName + "." + fileFormat;
		String fileType = "";
		if (fileFormat.equalsIgnoreCase("html"))
			fileType = "text/html";
		else if (fileFormat.equalsIgnoreCase("png"))
			fileType = "image/png";
		else if (fileFormat.equalsIgnoreCase("jpg"))
			fileType = "image/jpg";
		else if (fileFormat.equalsIgnoreCase("jpeg"))
			fileType = "image/jpeg";
		else if (fileFormat.equalsIgnoreCase("pdf"))
			fileType = "application/pdf";
		else if (fileFormat.equalsIgnoreCase("xlsx"))
			fileType = "application/excel";
		else if (fileFormat.equalsIgnoreCase("csv"))
			fileType = "application/csv";
		else if (fileFormat.equalsIgnoreCase("doc"))
			fileType = "application/doc";
		else if (fileFormat.equalsIgnoreCase("docx"))
			fileType = "application/docx";
		BasicAWSCredentials awsCreds = new BasicAWSCredentials(awsConfigUtil.getAccessKey(),
				awsConfigUtil.getSecretKey());
		AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(awsCreds))
				.withRegion(Regions.valueOf(awsConfigUtil.getRegion())).build();

		byte[] contents = IOUtils.toByteArray(inputStream);
		InputStream stream = new ByteArrayInputStream(contents);
		ObjectMetadata meta = new ObjectMetadata();
		meta.setContentLength(contents.length);
		meta.setContentType(fileType);

		if (type.equalsIgnoreCase("profile")) {
			try {
				s3Client.putObject(new PutObjectRequest(awsConfigUtil.getProfileBucket(), fileName, stream, meta));
			} catch (Exception ex) {
				logger.error("Exception in " + className + " :: " + methodName + " :: " + ex.getMessage());
				throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
			} finally {
				inputStream.close();
			}
		} else if (type.equalsIgnoreCase("documents")) {
			try {
				s3Client.putObject(new PutObjectRequest(awsConfigUtil.getDocumentsBucket(), fileName, stream, meta));
			} catch (Exception ex) {
				logger.error("Exception in " + className + " :: " + methodName + " :: " + ex.getMessage());
				throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
			} finally {
				inputStream.close();
			}
		} else if (type.equalsIgnoreCase("fdddocuments")) {
			try {
				s3Client.putObject(new PutObjectRequest(awsConfigUtil.getFdddocumentsBucket(), fileName, stream, meta));
			} catch (Exception ex) {
				logger.error("Exception in " + className + " :: " + methodName + " :: " + ex.getMessage());
				throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
			} finally {
				inputStream.close();
			}
		} else {
			throw new TanfundException(ErrorEnum.INVALID_TYPE);
		}
		return fileName;
	}

	public boolean copyAndTrashBucketObject(String awsS3FileName, String awsS3NewFileName, String type) {
		final String methodName = "copyAndTrashBucketObject";
		boolean status = false;
		BasicAWSCredentials awsCreds = new BasicAWSCredentials(awsConfigUtil.getAccessKey(),
				awsConfigUtil.getSecretKey());
		AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(awsCreds))
				.withRegion(Regions.valueOf(awsConfigUtil.getRegion())).build();

		CopyObjectRequest copyObjectRequest = new CopyObjectRequest();

		if (type.equalsIgnoreCase("profile")) {
			copyObjectRequest.setSourceBucketName(awsConfigUtil.getProfileBucket());
			copyObjectRequest.setSourceKey(awsS3FileName);
		} else if (type.equalsIgnoreCase("documents")) {
			copyObjectRequest.setSourceBucketName(awsConfigUtil.getDocumentsBucket());
			copyObjectRequest.setSourceKey(awsS3FileName);
		} else if (type.equalsIgnoreCase("fdddocuments")) {
			copyObjectRequest.setSourceBucketName(awsConfigUtil.getFdddocumentsBucket());
			copyObjectRequest.setSourceKey(awsS3FileName);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_TYPE);
		}

		copyObjectRequest.setDestinationBucketName(awsConfigUtil.getTrashBucket());
		copyObjectRequest.setDestinationKey(awsS3NewFileName);

		try {
			s3Client.copyObject(copyObjectRequest);
			s3Client.deleteObject(new DeleteObjectRequest(awsConfigUtil.getProfileBucket(), awsS3FileName));
			logger.info("copied and removed object :: " + awsS3FileName);
		} catch (Exception ex) {
			logger.error("Exception in " + className + " :: " + methodName + " :: " + ex.getMessage());
			throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
		}
		status = true;
		return status;
	}

	public boolean removeBucketObject(String type) {
		boolean status = false;

		BasicAWSCredentials awsCreds = new BasicAWSCredentials(awsConfigUtil.getAccessKey(),
				awsConfigUtil.getSecretKey());
		AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(awsCreds))
				.withRegion(Regions.valueOf(awsConfigUtil.getRegion())).build();
		s3Client.deleteObject(new DeleteObjectRequest(awsConfigUtil.getProfileBucket(), type));
		s3Client.deleteObject(new DeleteObjectRequest(awsConfigUtil.getFdddocumentsBucket(), type));
		status = true;

		return status;
	}

	public String getpreSignedFile(int hour, String filename) {
		String preSignedFileUrl = "";

		BasicAWSCredentials awsCreds = new BasicAWSCredentials(awsConfigUtil.getAccessKey(),
				awsConfigUtil.getSecretKey());
		AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(awsCreds))
				.withRegion(Regions.valueOf(awsConfigUtil.getRegion())).build();

		Date expiration = new Date();
		long expTimeMillis = Instant.now().toEpochMilli();
		long oneHour = 1000 * 60 * 60;
		long totalHour = oneHour * hour;
		expTimeMillis += totalHour;

		expiration.setTime(expTimeMillis);

		GeneratePresignedUrlRequest generatePresignedUrlRequest = new GeneratePresignedUrlRequest(
				awsConfigUtil.getProfileBucket(), filename).withMethod(HttpMethod.GET).withExpiration(expiration);
		URL url = s3Client.generatePresignedUrl(generatePresignedUrlRequest);
		preSignedFileUrl = url.toString();

		return preSignedFileUrl;
	}

	public byte[] getByteArrayFromImageS3Bucket(String fileName) throws IOException {
		InputStream in = getImageFromS3Bucket(awsConfigUtil.getAccessKey(), awsConfigUtil.getSecretKey(),
				awsConfigUtil.getRegion(), awsConfigUtil.getProfileBucket(), fileName).getObjectContent();
		byte[] bytes = IOUtils.toByteArray(in);
		in.close();
		return bytes;
	}

	public byte[] getByteArrayFromImageS3DifferentBucket(String fileName, String type) throws IOException {

		String buckectName = "";
		if (type.equalsIgnoreCase("profile")) {
			buckectName = awsConfigUtil.getProfileBucket();
		} else if (type.equalsIgnoreCase("documents")) {
			buckectName = awsConfigUtil.getDocumentsBucket();
		} else if (type.equalsIgnoreCase("fdddocuments")) {
			buckectName = awsConfigUtil.getFdddocumentsBucket();
		} else {
			throw new TanfundException(ErrorEnum.INVALID_TYPE);
		}

		InputStream in = getImageFromS3Bucket(awsConfigUtil.getAccessKey(), awsConfigUtil.getSecretKey(),
				awsConfigUtil.getRegion(), buckectName, fileName).getObjectContent();
		byte[] bytes = IOUtils.toByteArray(in);
		in.close();
		return bytes;
	}

	public String getpreSignedFileUsingBucket(int hour, String bucketName, String filename) {
		String preSignedFileUrl = "";

		BasicAWSCredentials awsCreds = new BasicAWSCredentials(awsConfigUtil.getAccessKey(),
				awsConfigUtil.getSecretKey());
		AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(awsCreds))
				.withRegion(Regions.valueOf(awsConfigUtil.getRegion())).build();
		Date expiration = new Date();
		long expTimeMillis = Instant.now().toEpochMilli();
		long oneHour = 1000 * 60 * 60;
		long totalHour = oneHour * hour;
		expTimeMillis += totalHour;

		expiration.setTime(expTimeMillis);
		String bucket = "";
		if (bucketName.equalsIgnoreCase("profile")) {
			bucket = awsConfigUtil.getProfileBucket();
		} else if (bucketName.equalsIgnoreCase("documents")) {
			bucket = awsConfigUtil.getDocumentsBucket();
		} else if (bucketName.equalsIgnoreCase("fdddocuments")) {
			bucket = awsConfigUtil.getFdddocumentsBucket();
		} else {
			throw new TanfundException(ErrorEnum.INVALID_TYPE);
		}

		GeneratePresignedUrlRequest generatePresignedUrlRequest = new GeneratePresignedUrlRequest(bucket, filename)
				.withMethod(HttpMethod.GET).withExpiration(expiration);
		URL url = s3Client.generatePresignedUrl(generatePresignedUrlRequest);
		preSignedFileUrl = url.toString();

		return preSignedFileUrl;
	}

//	public Map<String, String> getPreSignedFilesUsingBucket(int hour, String bucketName, Map<String, > filenames) {
//
//		// AWS Credentials
//		BasicAWSCredentials awsCreds = new BasicAWSCredentials(awsConfigUtil.getAccessKey(),
//				awsConfigUtil.getSecretKey());
//		AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(awsCreds))
//				.withRegion(Regions.valueOf(awsConfigUtil.getRegion())).build();
//
//		// Expiration Time Calculation
//		long expTimeMillis = Instant.now().toEpochMilli() + (hour * 60 * 60 * 1000);
//		Date expiration = new Date(expTimeMillis);
//
//		// Determine the bucket
//		String bucket;
//		switch (bucketName.toLowerCase()) {
//		case "profile":
//			bucket = awsConfigUtil.getProfileBucket();
//			break;
//		case "documents":
//			bucket = awsConfigUtil.getDocumentsBucket();
//			break;
//		case "fdddocuments":
//			bucket = awsConfigUtil.getFdddocumentsBucket();
//			break;
//		default:
//			throw new TanfundException(ErrorEnum.INVALID_TYPE);
//		}
//
//		// Generate Pre-Signed URLs for each file
//		Map<String, String> filenameAndLink = filenames.stream()
//				.collect(
//						Collectors
//								.toMap(filename -> filename,
//										filename -> s3Client
//												.generatePresignedUrl(new GeneratePresignedUrlRequest(bucket, filename)
//														.withMethod(HttpMethod.GET).withExpiration(expiration))
//												.toString()));
//
//		return filenameAndLink;
//	}

	public Map<String, String> getPreSignedFilesUsingBucket(int hour, String bucketName,
			Map<String, String> fileNameMap) {
		// AWS Credentials
		BasicAWSCredentials awsCreds = new BasicAWSCredentials(awsConfigUtil.getAccessKey(),
				awsConfigUtil.getSecretKey());
		AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(awsCreds))
				.withRegion(Regions.valueOf(awsConfigUtil.getRegion())).build();

		// Expiration Time Calculation
		long expTimeMillis = Instant.now().toEpochMilli() + (hour * 60 * 60 * 1000);
		Date expiration = new Date(expTimeMillis);

		// Determine the bucket
		String bucket;
		switch (bucketName.toLowerCase()) {
		case "profile":
			bucket = awsConfigUtil.getProfileBucket();
			break;
		case "documents":
			bucket = awsConfigUtil.getDocumentsBucket();
			break;
		case "fdddocuments":
			bucket = awsConfigUtil.getFdddocumentsBucket();
			break;
		default:
			throw new TanfundException(ErrorEnum.INVALID_TYPE);
		}

		// Generate Pre-Signed URLs for each valid file
		return fileNameMap.entrySet().stream()
				.collect(
						Collectors
								.toMap(Map.Entry::getKey,
										entry -> s3Client
												.generatePresignedUrl(
														new GeneratePresignedUrlRequest(bucket, entry.getValue())
																.withMethod(HttpMethod.GET).withExpiration(expiration))
												.toString()));
	}

	private S3Object getImageFromS3Bucket(String awsAccessKeyId, String awsSecretKeyId, String awsRegion,
			String awsS3BucketName, String fileName) {
		BasicAWSCredentials awsCreds = new BasicAWSCredentials(awsAccessKeyId, awsSecretKeyId);
		AmazonS3 s3Client = AmazonS3ClientBuilder.standard().withCredentials(new AWSStaticCredentialsProvider(awsCreds))
				.withRegion(Regions.valueOf(awsRegion)).build();
		S3Object object = s3Client.getObject(new GetObjectRequest(awsS3BucketName, fileName));
		return object;
	}
}