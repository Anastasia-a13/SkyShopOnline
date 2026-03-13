package org.skypro.skyshop.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.exeption.NoSuchProductException;
import org.skypro.skyshop.model.basket.BasketItem;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.SimpleProduct;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BasketServiceTest {
    @Mock
    private ProductBasket productBasket;
    @Mock
    private StorageService storageService;
    @InjectMocks
    private BasketService basketService;

    private Product createProduct(UUID id, String name) {
        return new SimpleProduct(id, name, 1000);
    }

    @Test
    @DisplayName("Добавление несуществующего товара в корзину приводит к выбросу исключения")
    void addProduct_WhenProductDoesNotExist_ThrowsNoSuchProductException() {
        UUID invalidId = UUID.randomUUID();
        when(storageService.getProductByIdOrThrow(invalidId))
                .thenThrow(NoSuchProductException.class);
        assertThrows(NoSuchProductException.class,
                () -> basketService.addProductToBasket(invalidId));
        verify(productBasket, never()).addProduct(invalidId);
    }

    @Test
    @DisplayName("Добавление существующего товара вызывает метод добавления в корзину")
    void addProduct_WhenProductExists_CallsBasketAddProduct() {
        UUID validId = UUID.randomUUID();
        Product validProduct = createProduct(validId, "велосипед");
        when(storageService.getProductByIdOrThrow(validId)).thenReturn(validProduct);
        basketService.addProductToBasket(validId);
        verify(productBasket, times(1)).addProduct(validId);
    }

    @Test
    @DisplayName("Возврат пустой корзины")
    void getUserBasket_WhenBasketEmpty_ReturnsEmptyBasket() {
        when(productBasket.getItems()).thenReturn(Collections.emptyMap());
        UserBasket userBasket = basketService.getUserBasket();
        assertThat(userBasket.getItems()).isEmpty();
    }

    @Test
    @DisplayName("Возврат корректной корзины, если в корзине есть товары")
    void getUserBasket_WhenBasketHasItems_ReturnsCorrectBasket() {
        UUID bikeId = UUID.randomUUID();
        UUID skatesId = UUID.randomUUID();

        Map<UUID, Integer> basketItems = new HashMap<>();
        basketItems.put(bikeId, 2);
        basketItems.put(skatesId, 1);
        when(productBasket.getItems()).thenReturn(basketItems);
        Product bike = createProduct(bikeId, "велосипед");
        Product skates = createProduct(skatesId, "коньки");
        when(storageService.getProductByIdOrThrow(bikeId)).thenReturn(bike);
        when(storageService.getProductByIdOrThrow(skatesId)).thenReturn(skates);
        UserBasket userBasket = basketService.getUserBasket();
        assertThat(userBasket.getItems())
                .hasSize(2)
                .extracting(BasketItem::getProduct, BasketItem::getQuantity)
                .containsExactlyInAnyOrder(tuple(bike, 2), tuple(skates, 1));
    }
}
