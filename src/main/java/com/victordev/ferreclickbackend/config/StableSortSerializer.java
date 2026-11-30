package com.victordev.ferreclickbackend.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.boot.jackson.JsonComponent;
import org.springframework.data.domain.Sort;

import java.io.IOException;

/**
 * Fija el orden de las propiedades de {@link Sort} en el contrato v1.
 *
 * <p>Sin esta definición, el orden de `empty`, `sorted` y `unsorted` depende del orden en
 * que Jackson descubre los getters durante la ejecución, lo que hace que el JSON byte a
 * byte de T-19 varíe según el orden de carga de clases de la JVM.</p>
 */
@JsonComponent
public class StableSortSerializer extends JsonSerializer<Sort> {

    @Override
    public void serialize(Sort sort, JsonGenerator generator, SerializerProvider serializers) throws IOException {
        generator.writeStartObject();
        generator.writeBooleanField("empty", sort.isEmpty());
        generator.writeBooleanField("sorted", sort.isSorted());
        generator.writeBooleanField("unsorted", sort.isUnsorted());
        generator.writeEndObject();
    }
}
