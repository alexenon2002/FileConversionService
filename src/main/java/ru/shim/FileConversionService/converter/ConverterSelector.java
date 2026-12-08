package ru.shim.FileConversionService.converter;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ConverterSelector {

    private final List<Converter> converters;

    public ConverterSelector(List<Converter> converters) {
        this.converters = converters;
    }

    public Converter select(FileType fileType) {
        return converters.stream()
                .filter(converter -> converter.supports(fileType))
                .findFirst()
                .orElseThrow(()
                        -> new UnsupportedFileTypeException("Нет конвертера для формата " + fileType));
    }
}
