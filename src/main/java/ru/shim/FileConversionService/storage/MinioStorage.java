package ru.shim.FileConversionService.storage;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import ru.shim.FileConversionService.storage.exception.PermanentStorageException;
import ru.shim.FileConversionService.storage.exception.TransientStorageException;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Service
public class MinioStorage {

    private final MinioClient minioClient;

    public MinioStorage(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    public byte[] download(StorageLocation location) {
        try (var stream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(location.bucket())
                .object(location.key())
                .build())) {
            return stream.readAllBytes();
        } catch (ErrorResponseException e) {
            String code = e.errorResponse().code();
            if ("NoSuchKey".equals(code) || "NoSuchBucket".equals(code)) {
                throw new PermanentStorageException("Файл или бакет не найден " + location, e);
            }
            throw new TransientStorageException("Не удалось скачать " + location, e);
        } catch (MinioException | IOException | IllegalStateException e) {
            throw new TransientStorageException("Не удалось скачать " + location, e);
        }
    }

    public void upload(@NonNull StorageLocation location, byte @NonNull [] data, String contentType) {
        try (var stream = new ByteArrayInputStream(data)) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(location.bucket())
                    .object(location.key())
                    .contentType(contentType)
                    .stream(stream, (long) data.length, (long) -1)
                    .build());
        } catch (MinioException | IOException | IllegalStateException e) {
            throw new TransientStorageException("Не удалось загрузить результат " + location, e);
        }
    }
}
