package ru.shim.FileConversionService.conversion;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import ru.shim.FileConversionService.converter.FileType;
import ru.shim.FileConversionService.storage.MinioStorage;
import ru.shim.FileConversionService.converter.Converter;
import ru.shim.FileConversionService.converter.ConverterSelector;
import ru.shim.FileConversionService.converter.FileTypeResolver;
import ru.shim.FileConversionService.storage.StorageLocation;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class ConversionService {
    private final MinioStorage storage;
    private final FileTypeResolver fileTypeResolver;
    private final ConverterSelector converterSelector;

    public void convert(@NonNull StorageLocation source, @NonNull StorageLocation destination) {
        FileType fileType = fileTypeResolver.resolve(source.key());
        Converter converter = converterSelector.select(fileType);
        byte[] sourceBytes = storage.download(source);
        byte[] pdfBytes;
        try {
            pdfBytes = converter.convert(sourceBytes);
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка конвертации для " + source, e);
        }
        storage.upload(destination, pdfBytes, "application/pdf");
    }

}
