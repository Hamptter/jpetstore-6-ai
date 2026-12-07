/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.jpetstore.web.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mybatis.jpetstore.domain.Cart;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

/**
 * The Class CartControllerTest.
 */
@ExtendWith(MockitoExtension.class)
class CartControllerTest {

  /** The catalog service. */
  @Mock
  private CatalogService catalogService;

  /** The cart controller. */
  @InjectMocks
  private CartController cartController;

  /**
   * View cart returns cart view.
   */
  @Test
  void viewCartReturnsCartView() {
    HttpSession session = mock(HttpSession.class);
    Cart cart = new Cart();
    when(session.getAttribute("cart")).thenReturn(cart);
    Model model = new ExtendedModelMap();

    String view = cartController.viewCart(session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(model.asMap()).containsKey("cart");
  }

  /**
   * Add item with null id returns error.
   */
  @Test
  void addItemWithNullIdReturnsError() {
    HttpSession session = mock(HttpSession.class);
    Model model = new ExtendedModelMap();

    String view = cartController.addItemToCart(null, session, model);

    assertThat(view).isEqualTo("common/Error");
    assertThat(model.asMap()).containsKey("message");
  }

  /**
   * Add item with new id fetches item from catalog and adds to cart.
   */
  @Test
  void addItemWithNewIdFetchesItemFromCatalogAndAddsToCart() {
    HttpSession session = mock(HttpSession.class);
    Model model = new ExtendedModelMap();

    Cart cart = new Cart();
    when(session.getAttribute("cart")).thenReturn(cart);

    Item item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new java.math.BigDecimal("10.00"));
    when(catalogService.isItemInStock("EST-1")).thenReturn(true);
    when(catalogService.getItem("EST-1")).thenReturn(item);

    String view = cartController.addItemToCart("EST-1", session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.containsItemId("EST-1")).isTrue();
    assertThat(cart.getCartItemList().get(0).getQuantity()).isEqualTo(1);
    assertThat(model.asMap().get("cart")).isSameAs(cart);
  }

  /**
   * Add item with existing id increments quantity without calling catalog.
   */
  @Test
  void addItemWithExistingIdIncrementsQuantityWithoutCallingCatalog() {
    HttpSession session = mock(HttpSession.class);
    Model model = new ExtendedModelMap();

    Cart cart = new Cart();
    Item item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new java.math.BigDecimal("10.00"));
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);

    String view = cartController.addItemToCart("EST-1", session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.getCartItemList().get(0).getQuantity()).isEqualTo(2);
    org.mockito.Mockito.verifyNoInteractions(catalogService);
  }

  /**
   * Remove item with null id returns error.
   */
  @Test
  void removeItemWithNullIdReturnsError() {
    HttpSession session = mock(HttpSession.class);
    Model model = new ExtendedModelMap();

    String view = cartController.removeItemFromCart(null, session, model);

    assertThat(view).isEqualTo("common/Error");
    assertThat(model.asMap()).containsKey("message");
  }

  /**
   * Remove item with existing id removes item from cart.
   */
  @Test
  void removeItemWithExistingIdRemovesItemFromCart() {
    HttpSession session = mock(HttpSession.class);
    Model model = new ExtendedModelMap();

    Cart cart = new Cart();
    Item item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new java.math.BigDecimal("10.00"));
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);

    String view = cartController.removeItemFromCart("EST-1", session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.containsItemId("EST-1")).isFalse();
    assertThat(model.asMap().get("cart")).isSameAs(cart);
  }

  /**
   * Remove item with non existent id returns error.
   */
  @Test
  void removeItemWithNonExistentIdReturnsError() {
    HttpSession session = mock(HttpSession.class);
    Model model = new ExtendedModelMap();

    Cart cart = new Cart();
    when(session.getAttribute("cart")).thenReturn(cart);

    String view = cartController.removeItemFromCart("NOT-THERE", session, model);

    assertThat(view).isEqualTo("common/Error");
    assertThat(model.asMap()).containsKey("message");
  }

  /**
   * Update cart quantities updates quantity.
   */
  @Test
  void updateCartQuantitiesUpdatesQuantity() {
    HttpSession session = mock(HttpSession.class);
    HttpServletRequest request = mock(HttpServletRequest.class);
    Model model = new ExtendedModelMap();

    Cart cart = new Cart();
    Item item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new java.math.BigDecimal("10.00"));
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);
    when(request.getParameter("EST-1")).thenReturn("3");

    String view = cartController.updateCartQuantities(request, session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.containsItemId("EST-1")).isTrue();
    assertThat(cart.getCartItemList().get(0).getQuantity()).isEqualTo(3);
  }

  /**
   * Update cart quantities removes item when quantity less than one.
   */
  @Test
  void updateCartQuantitiesRemovesItemWhenQuantityLessThanOne() {
    HttpSession session = mock(HttpSession.class);
    HttpServletRequest request = mock(HttpServletRequest.class);
    Model model = new ExtendedModelMap();

    Cart cart = new Cart();
    Item item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new java.math.BigDecimal("10.00"));
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);
    when(request.getParameter("EST-1")).thenReturn("0");

    String view = cartController.updateCartQuantities(request, session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.getCartItemList()).isEmpty();
    assertThat(cart.containsItemId("EST-1")).isFalse();
  }

  /**
   * Update cart quantities ignores invalid numeric input.
   */
  @Test
  void updateCartQuantitiesIgnoresInvalidNumericInput() {
    HttpSession session = mock(HttpSession.class);
    HttpServletRequest request = mock(HttpServletRequest.class);
    Model model = new ExtendedModelMap();

    Cart cart = new Cart();
    Item item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new java.math.BigDecimal("10.00"));
    cart.addItem(item, true);
    when(session.getAttribute("cart")).thenReturn(cart);
    when(request.getParameter("EST-1")).thenReturn("not-a-number");

    String view = cartController.updateCartQuantities(request, session, model);

    assertThat(view).isEqualTo("cart/Cart");
    assertThat(cart.getCartItemList().get(0).getQuantity()).isEqualTo(1);
  }

  /**
   * Check out returns checkout view with cart from session.
   */
  @Test
  void checkOutReturnsCheckoutViewWithCartFromSession() {
    HttpSession session = mock(HttpSession.class);
    Cart cart = new Cart();
    when(session.getAttribute("cart")).thenReturn(cart);
    Model model = new ExtendedModelMap();

    String view = cartController.checkOut(session, model);

    assertThat(view).isEqualTo("cart/Checkout");
    assertThat(model.asMap().get("cart")).isSameAs(cart);
  }

  /**
   * Check out with no existing cart creates new cart in session.
   */
  @Test
  void checkOutWithNoExistingCartCreatesNewCartInSession() {
    HttpSession session = mock(HttpSession.class);
    when(session.getAttribute("cart")).thenReturn(null);
    Model model = new ExtendedModelMap();

    String view = cartController.checkOut(session, model);

    assertThat(view).isEqualTo("cart/Checkout");
    assertThat(model.asMap().get("cart")).isInstanceOf(Cart.class);
    org.mockito.Mockito.verify(session).setAttribute(org.mockito.ArgumentMatchers.eq("cart"),
        org.mockito.ArgumentMatchers.any(Cart.class));
  }

  @Test
  void checkoutAppliesEditedQuantityBeforeOrderCreation() {
    var session = new org.springframework.mock.web.MockHttpSession();
    var request = new org.springframework.mock.web.MockHttpServletRequest();
    Cart cart = new Cart();
    Item item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new java.math.BigDecimal("10.00"));
    cart.addItem(item, true);
    cart.addItem(item, true);
    session.setAttribute("cart", cart);
    var account = new org.mybatis.jpetstore.domain.Account();
    account.setUsername("j2ee");
    session.setAttribute("accountBean", new AccountController.AccountSession(account, java.util.List.of(), true));
    var oldOrder = new org.mybatis.jpetstore.domain.Order();
    oldOrder.initOrder(account, cart);
    session.setAttribute("order", oldOrder);
    request.addParameter("EST-1", "1");

    assertThat(cartController.updateAndCheckout(request, session, new ExtendedModelMap()))
        .isEqualTo("redirect:/order/new");
    assertThat(session.getAttribute("order")).isNull();
    assertThat(cart.getCartItemList().get(0).getQuantity()).isEqualTo(1);
    assertThat(cart.getSubTotal()).isEqualByComparingTo("10.00");

    var model = new ExtendedModelMap();
    assertThat(new OrderController().newOrderForm(session, model)).isEqualTo("order/NewOrderForm");
    var order = (org.mybatis.jpetstore.domain.Order) model.get("order");
    assertThat(order.getLineItems().get(0).getQuantity()).isEqualTo(1);
    assertThat(order.getTotalPrice()).isEqualByComparingTo("10.00");
    assertThat(order.getPetWelcomeMessage()).isEqualTo("Your new companion is on the way to you!");
  }

  @Test
  void checkoutDoesNotProceedWithEmptyCart() {
    var session = new org.springframework.mock.web.MockHttpSession();
    var request = new org.springframework.mock.web.MockHttpServletRequest();
    Cart cart = new Cart();
    Item item = new Item();
    item.setItemId("EST-1");
    item.setListPrice(new java.math.BigDecimal("10.00"));
    cart.addItem(item, true);
    session.setAttribute("cart", cart);
    request.addParameter("EST-1", "0");

    assertThat(cartController.updateAndCheckout(request, session, new ExtendedModelMap())).isEqualTo("cart/Cart");
    assertThat(cart.getNumberOfItems()).isZero();
    assertThat(cart.containsItemId("EST-1")).isFalse();
    cart.addItem(item, true);
    assertThat(cart.getCartItemList().get(0).getQuantity()).isEqualTo(1);
  }
}
