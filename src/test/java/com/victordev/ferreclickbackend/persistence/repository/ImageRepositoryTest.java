package com.victordev.ferreclickbackend.persistence.repository;

import com.victordev.ferreclickbackend.persistence.entity.Image;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que la limpieza por URL afecta a todas las filas idénticas y respeta las distintas.
 */
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ImageRepositoryTest {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("deleteAllByUrl elimina todas las coincidencias exactas y conserva las demás URLs")
    void deleteAllByUrlRemovesOnlyExactMatches() {
        imageRepository.save(image("old-url"));
        imageRepository.save(image("old-url"));
        imageRepository.save(image("other-url"));
        entityManager.flush();
        entityManager.clear();

        imageRepository.deleteAllByUrl("old-url");
        entityManager.flush();
        entityManager.clear();

        assertThat(imageRepository.findAll()).extracting(Image::getUrl).containsExactly("other-url");
    }

    private Image image(String url) {
        Image image = new Image();
        image.setUrl(url);
        return image;
    }
}
