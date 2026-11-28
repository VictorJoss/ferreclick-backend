package com.victordev.ferreclickbackend.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.victordev.ferreclickbackend.exceptions.files.DeleteImageException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Congela el public ID enviado a Cloudinary para los formatos de URL acordados en A-16.
 */
@ExtendWith(MockitoExtension.class)
class CloudinayServiceImplTest {

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    private CloudinayServiceImpl cloudinaryService;

    @BeforeEach
    void setUp() {
        cloudinaryService = new CloudinayServiceImpl();
        ReflectionTestUtils.setField(cloudinaryService, "cloudinary", cloudinary);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "https://res.cloudinary.com/test-cloud/image/upload/test-folder/sample",
            "https://res.cloudinary.com/test-cloud/image/upload/v1/test-folder/sample",
            "https://res.cloudinary.com/test-cloud/image/upload/v1/test-folder/sample.jpg?_a=DAGAACfvlZAA0",
            "https://res.cloudinary.com/test-cloud/image/upload/c_fill,h_200,w_100/v1/test-folder/sample",
            "https://res.cloudinary.com/test-cloud/image/upload/s--tcUXYIZg--/c_fill,w_100/v1/test-folder/sample",
            "https://res.cloudinary.com/test-cloud/image/upload/v1/test-folder/nested/sample"
    })
    @DisplayName("Extrae el public ID relativo a la carpeta en URLs canónicas, con versión, transformación y firma")
    void deleteFileUsesFolderRelativePublicId(String url) throws IOException {
        stubSuccessfulDelete();
        String expectedPublicId = url.contains("nested/") ? "nested/sample" : "sample";

        cloudinaryService.deleteFile(url, "test-folder");

        ArgumentCaptor<Map> options = ArgumentCaptor.forClass(Map.class);
        verify(uploader).destroy(eq(expectedPublicId), options.capture());
        assertThat(options.getValue()).containsEntry("folder", "test-folder");
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "https://res.cloudinary.com/test-cloud/image/upload/sample",
            "https://res.cloudinary.com/test-cloud/image/upload/test-folder",
            "https://example.com/no-upload"
    })
    @DisplayName("Una URL que no permite derivar el public ID falla explícitamente sin llamar a Cloudinary")
    void deleteFileFailsWhenUrlCannotBeParsed(String url) {
        assertThatThrownBy(() -> cloudinaryService.deleteFile(url, "test-folder"))
                .isInstanceOf(DeleteImageException.class);

        verifyNoInteractions(uploader);
    }

    @Test
    @DisplayName("Una carpeta vacía impide derivar un public ID seguro")
    void deleteFileFailsWhenFolderIsBlank() {
        assertThatThrownBy(() -> cloudinaryService.deleteFile(
                "https://res.cloudinary.com/test-cloud/image/upload/v1/test-folder/sample", "  "))
                .isInstanceOf(DeleteImageException.class);

        verifyNoInteractions(uploader);
    }

    private void stubSuccessfulDelete() throws IOException {
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.destroy(anyString(), anyMap())).thenReturn(Map.of("result", "ok"));
    }
}
