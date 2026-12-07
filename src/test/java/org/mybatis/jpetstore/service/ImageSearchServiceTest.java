package org.mybatis.jpetstore.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;

class ImageSearchServiceTest {
  @Test
  void supportedHamsterMatchesExcludeTheVisuallySimilarDog() {
    var result = ImageSearchService
        .rank(List.of(item("SMP-01-01", "SMP-01", "SMALLPETS", 0.84), item("SMP-01-02", "SMP-01", "SMALLPETS", 0.80),
            item("DOG-01-01", "DOG-01", "DOGS", 0.77), item("SMP-04-01", "SMP-04", "SMALLPETS", 0.74)));

    assertThat(result.exact()).extracting(Item::getItemId).containsExactly("SMP-01-01", "SMP-01-02");
    assertThat(result.related()).extracting(Item::getItemId).containsExactly("SMP-04-01");
  }

  @Test
  void anInterleavedCrossCategoryPhotoDoesNotBreakProductAgreement() {
    var result = ImageSearchService.rank(List.of(item("SMP-01-01", "SMP-01", "SMALLPETS", 0.68),
        item("CAT-04-01", "CAT-04", "CATS", 0.66), item("SMP-01-02", "SMP-01", "SMALLPETS", 0.64)));

    assertThat(result.exact()).isEmpty();
    assertThat(result.related()).extracting(Item::getItemId).containsExactly("SMP-01-01", "SMP-01-02");
  }

  @Test
  void ambiguousPhotosRetainPlausibleItemsWithoutClaimingIdentification() {
    var result = ImageSearchService.rank(List.of(item("RPT-04-01", "RPT-04", "REPTILES", 0.63),
        item("FSH-02-01", "FSH-02", "FISH", 0.65), item("DOG-01-01", "DOG-01", "DOGS", 0.46)));

    assertThat(result.exact()).isEmpty();
    assertThat(result.related()).extracting(Item::getItemId).containsExactly("FSH-02-01", "RPT-04-01");
  }

  @Test
  void separatedCatalogReferenceKeepsUncertainResultsInItsCategory() {
    var result = ImageSearchService.rank(List.of(item("SMP-04-01", "SMP-04", "SMALLPETS", 0.65),
        item("SMP-04-02", "SMP-04", "SMALLPETS", 0.67), item("CAT-04-01", "CAT-04", "CATS", 0.69)),
        Map.of("SMP-04", 0.77, "CAT-04", 0.60));

    assertThat(result.exact()).isEmpty();
    assertThat(result.related()).extracting(Item::getItemId).containsExactly("SMP-04-02", "SMP-04-01");
  }

  @Test
  void representativePhotosRecoverProductsWithoutItemEmbeddings() {
    var result = ImageSearchService.rank(
        List.of(item("SMP-08-01", "SMP-08", "SMALLPETS", -1), item("DOG-01-01", "DOG-01", "DOGS", 0.78)),
        Map.of("SMP-08", 0.99));

    assertThat(result.exact()).extracting(Item::getItemId).containsExactly("SMP-08-01");
    assertThat(result.related()).isEmpty();
  }

  @Test
  void aNearDuplicatePhotoCanIdentifyAProductWithOneCatalogImage() {
    var result = ImageSearchService.rank(List.of(item("CAT-02-01", "CAT-02", "CATS", 0.99),
        item("CAT-05-01", "CAT-05", "CATS", 0.89), item("DOG-01-01", "DOG-01", "DOGS", 0.90)));

    assertThat(result.exact()).extracting(Item::getItemId).containsExactly("CAT-02-01");
    assertThat(result.related()).extracting(Item::getItemId).containsExactly("CAT-05-01");
  }

  private static Item item(String id, String productId, String category, double score) {
    var product = new Product();
    product.setProductId(productId);
    product.setCategoryId(category);
    var item = new Item();
    item.setItemId(id);
    item.setProduct(product);
    item.setImageSimilarity(score);
    return item;
  }
}
