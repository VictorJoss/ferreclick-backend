package com.victordev.ferreclickbackend.service.impl;

import com.victordev.ferreclickbackend.DTOs.api.product.UpdateProductBody;
import com.victordev.ferreclickbackend.exceptions.files.DeleteImageException;
import com.victordev.ferreclickbackend.persistence.entity.Product;
import com.victordev.ferreclickbackend.persistence.repository.ProductRepository;
import com.victordev.ferreclickbackend.service.IEntityFinderService;
import com.victordev.ferreclickbackend.service.ImageService;
import com.victordev.ferreclickbackend.utils.DtoConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Congela el orden de borrado de A-15 y la limpieza de la URL anterior de A-14.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private IEntityFinderService entityFinderService;

    @Mock
    private DtoConverter dtoConverter;

    @Mock
    private ImageService imageService;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository, entityFinderService, dtoConverter, imageService);
    }

    @Test
    @DisplayName("Borrar un producto elimina primero la imagen remota y después la fila del producto")
    void deleteProductRemovesImageBeforeDatabaseRow() {
        when(entityFinderService.getProductById(1L)).thenReturn(productWithImage("old-url"));

        InOrder inOrder = inOrder(imageService, productRepository);
        productService.deleteProduct(1L);

        inOrder.verify(imageService).deleteImage("old-url");
        inOrder.verify(productRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Si falla el borrado de la imagen no se borra el producto")
    void deleteProductKeepsDatabaseRowWhenImageDeleteFails() {
        when(entityFinderService.getProductById(1L)).thenReturn(productWithImage("old-url"));
        doThrow(new DeleteImageException("remote failure")).when(imageService).deleteImage("old-url");

        assertThatThrownBy(() -> productService.deleteProduct(1L))
                .isInstanceOf(DeleteImageException.class);

        verify(productRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Reemplazar la imagen elimina la URL anterior antes de asignar la nueva")
    void updateProductDeletesPreviousImageUrl() {
        Product product = productWithImage("old-url");
        MultipartFile newImage = mock(MultipartFile.class);
        when(newImage.isEmpty()).thenReturn(false);
        when(entityFinderService.getProductById(1L)).thenReturn(product);
        when(imageService.uploadImage(newImage)).thenReturn("new-url");

        productService.updateProduct(updateBody(newImage));

        InOrder inOrder = inOrder(imageService);
        inOrder.verify(imageService).uploadImage(newImage);
        inOrder.verify(imageService).deleteImage("old-url");
        assertThat(product.getImage()).isEqualTo("new-url");
    }

    private Product productWithImage(String imageUrl) {
        Product product = new Product("Martillo", "Descripción", 10.0);
        product.setId(1L);
        product.setImage(imageUrl);
        product.setCategories(new ArrayList<>());
        return product;
    }

    private UpdateProductBody updateBody(MultipartFile image) {
        UpdateProductBody body = new UpdateProductBody();
        body.setId(1L);
        body.setName("Martillo nuevo");
        body.setDescription("Descripción nueva");
        body.setPrice(12.0);
        body.setCategoryIds(List.of());
        body.setImage(image);
        return body;
    }
}
