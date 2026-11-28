package com.victordev.ferreclickbackend.service.impl;

import com.victordev.ferreclickbackend.exceptions.cloudinary.CloudinaryException;
import com.victordev.ferreclickbackend.exceptions.files.DeleteImageException;
import com.victordev.ferreclickbackend.persistence.repository.ImageRepository;
import com.victordev.ferreclickbackend.service.ICloudinaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Cubre la limpieza de la fila Image acordada en A-14 y el fallo remoto de A-15.
 */
@ExtendWith(MockitoExtension.class)
class ImageServiceImplTest {

    @Mock
    private ICloudinaryService cloudinaryService;

    @Mock
    private ImageRepository imageRepository;

    private ImageServiceImpl imageService;

    @BeforeEach
    void setUp() {
        imageService = new ImageServiceImpl(cloudinaryService, imageRepository);
        ReflectionTestUtils.setField(imageService, "CLOUDINARY_FOLDER", "test-folder");
    }

    @Test
    @DisplayName("Tras el borrado remoto se eliminan las filas con la URL exacta")
    void deleteImageRemovesRowsForExactUrlAfterRemoteDelete() {
        InOrder inOrder = inOrder(cloudinaryService, imageRepository);

        imageService.deleteImage("old-url");

        inOrder.verify(cloudinaryService).deleteFile("old-url", "test-folder");
        inOrder.verify(imageRepository).deleteAllByUrl("old-url");
    }

    @Test
    @DisplayName("Si Cloudinary falla no se elimina ninguna fila y se propaga DeleteImageException")
    void deleteImageDoesNotRemoveRowsWhenCloudinaryFails() {
        doThrow(new CloudinaryException("remote failure"))
                .when(cloudinaryService).deleteFile("old-url", "test-folder");

        assertThatThrownBy(() -> imageService.deleteImage("old-url"))
                .isInstanceOf(DeleteImageException.class)
                .hasMessageContaining("remote failure");

        verify(imageRepository, never()).deleteAllByUrl(anyString());
    }
}
