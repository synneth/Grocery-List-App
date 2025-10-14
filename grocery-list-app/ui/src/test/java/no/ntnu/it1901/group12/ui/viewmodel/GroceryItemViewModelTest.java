package no.ntnu.it1901.group12.ui.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.restserver.service.AppStateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for GroceryItemViewModel.
 *
 */
class GroceryItemViewModelTest {

  private AppStateService mockAppStateService;
  private GroceryItem item;
  private GroceryItemViewModel viewModel;

  @BeforeEach
  void setUp() {
    mockAppStateService = mock(AppStateService.class);
    item = new GroceryItem("Milk", "2L", false);
    viewModel = new GroceryItemViewModel(item, mockAppStateService);
  }

  // ===== Constructor Tests =====

  @Test
  void testConstructor_initializesPropertiesFromItem() {
    assertEquals("Milk", viewModel.getName());
    assertEquals("2L", viewModel.getQuantity());
    assertFalse(viewModel.isChecked());
  }

  @Test
  void testConstructor_nullItem_throwsException() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new GroceryItemViewModel(null, mockAppStateService));
  }

  @Test
  void testConstructor_nullAppStateService_throwsException() {
    assertThrows(IllegalArgumentException.class, () -> new GroceryItemViewModel(item, null));
  }

  @Test
  void testConstructor_itemWithNullQuantity() {
    GroceryItem itemWithoutQuantity = new GroceryItem("Bread");
    GroceryItemViewModel vm = new GroceryItemViewModel(itemWithoutQuantity, mockAppStateService);

    assertEquals("Bread", vm.getName());
    assertEquals(null, vm.getQuantity());
    assertFalse(vm.isChecked());
  }

  // ===== Property Access Tests =====

  @Test
  void testNameProperty_returnsNonNull() {
    assertNotNull(viewModel.nameProperty());
  }

  @Test
  void testQuantityProperty_returnsNonNull() {
    assertNotNull(viewModel.quantityProperty());
  }

  @Test
  void testCheckedProperty_returnsNonNull() {
    assertNotNull(viewModel.checkedProperty());
  }

  @Test
  void testGetItem_returnsSameInstance() {
    assertSame(item, viewModel.getItem());
  }

  // ===== Name Property Synchronization Tests =====

  @Test
  void testNameProperty_validChange_updatesDomainModel() {
    viewModel.nameProperty().set("Bread");

    assertEquals("Bread", item.getName());
    assertEquals("Bread", viewModel.getName());
  }

  @Test
  void testNameProperty_validChange_triggersSave() {
    viewModel.nameProperty().set("Bread");

    verify(mockAppStateService, times(1)).saveCurrentState();
  }

  @Test
  void testNameProperty_multipleValidChanges_triggersSaveEachTime() {
    viewModel.nameProperty().set("Bread");
    viewModel.nameProperty().set("Eggs");
    viewModel.nameProperty().set("Cheese");

    verify(mockAppStateService, times(3)).saveCurrentState();
    assertEquals("Cheese", item.getName());
  }

  @Test
  void testNameProperty_emptyString_doesNotUpdate() {
    String originalName = item.getName();
    viewModel.nameProperty().set("");

    assertEquals(originalName, item.getName()); // Domain model unchanged
    verify(mockAppStateService, never()).saveCurrentState();
  }

  @Test
  void testNameProperty_whitespaceOnly_doesNotUpdate() {
    String originalName = item.getName();
    viewModel.nameProperty().set("   ");

    assertEquals(originalName, item.getName());
    verify(mockAppStateService, never()).saveCurrentState();
  }

  @Test
  void testNameProperty_null_doesNotUpdate() {
    String originalName = item.getName();
    viewModel.nameProperty().set(null);

    assertEquals(originalName, item.getName());
    verify(mockAppStateService, never()).saveCurrentState();
  }

  @Test
  void testNameProperty_exceedsMaxLength_doesNotUpdate() {
    String originalName = item.getName();
    String tooLongName = "a".repeat(81); // 81 characters, exceeds limit of 80

    viewModel.nameProperty().set(tooLongName);

    assertEquals(originalName, item.getName());
    verify(mockAppStateService, never()).saveCurrentState();
  }

  @Test
  void testNameProperty_exactlyMaxLength_updates() {
    String maxLengthName = "a".repeat(80); // Exactly 80 characters

    viewModel.nameProperty().set(maxLengthName);

    assertEquals(maxLengthName, item.getName());
    verify(mockAppStateService, times(1)).saveCurrentState();
  }

  @Test
  void testNameProperty_singleCharacter_updates() {
    viewModel.nameProperty().set("X");

    assertEquals("X", item.getName());
    verify(mockAppStateService, times(1)).saveCurrentState();
  }

  // ===== Quantity Property Synchronization Tests =====

  @Test
  void testQuantityProperty_change_updatesDomainModel() {
    viewModel.quantityProperty().set("3 bottles");

    assertEquals("3 bottles", item.getQuantity());
    assertEquals("3 bottles", viewModel.getQuantity());
  }

  @Test
  void testQuantityProperty_change_triggersSave() {
    viewModel.quantityProperty().set("1kg");

    verify(mockAppStateService, times(1)).saveCurrentState();
  }

  @Test
  void testQuantityProperty_null_updatesAndSaves() {
    viewModel.quantityProperty().set(null);

    assertEquals(null, item.getQuantity());
    verify(mockAppStateService, times(1)).saveCurrentState();
  }

  @Test
  void testQuantityProperty_emptyString_updatesAndSaves() {
    viewModel.quantityProperty().set("");

    assertEquals("", item.getQuantity());
    verify(mockAppStateService, times(1)).saveCurrentState();
  }

  @Test
  void testQuantityProperty_multipleChanges_triggersSaveEachTime() {
    viewModel.quantityProperty().set("2");
    viewModel.quantityProperty().set("3");
    viewModel.quantityProperty().set("5");

    verify(mockAppStateService, times(3)).saveCurrentState();
    assertEquals("5", item.getQuantity());
  }

  // ===== Checked Property Synchronization Tests =====

  @Test
  void testCheckedProperty_setToTrue_updatesDomainModel() {
    viewModel.checkedProperty().set(true);

    assertTrue(item.isChecked());
    assertTrue(viewModel.isChecked());
  }

  @Test
  void testCheckedProperty_setToTrue_triggersSave() {
    viewModel.checkedProperty().set(true);

    verify(mockAppStateService, times(1)).saveCurrentState();
  }

  @Test
  void testCheckedProperty_setToFalse_updatesDomainModel() {
    item.setChecked(true); // Start as checked
    GroceryItemViewModel vm = new GroceryItemViewModel(item, mockAppStateService);

    vm.checkedProperty().set(false);

    assertFalse(item.isChecked());
    assertFalse(vm.isChecked());
  }

  @Test
  void testCheckedProperty_toggle_triggersSaveEachTime() {
    viewModel.checkedProperty().set(true);
    viewModel.checkedProperty().set(false);
    viewModel.checkedProperty().set(true);

    verify(mockAppStateService, times(3)).saveCurrentState();
    assertTrue(item.isChecked());
  }

  // ===== Integration Tests - Multiple Property Changes =====

  @Test
  void testMultiplePropertyChanges_allSync() {
    viewModel.nameProperty().set("Cheese");
    viewModel.quantityProperty().set("200g");
    viewModel.checkedProperty().set(true);

    assertEquals("Cheese", item.getName());
    assertEquals("200g", item.getQuantity());
    assertTrue(item.isChecked());
    verify(mockAppStateService, times(3)).saveCurrentState();
  }

  @Test
  void testMixedValidAndInvalidChanges() {
    // Valid change
    viewModel.nameProperty().set("Butter");
    verify(mockAppStateService, times(1)).saveCurrentState();

    // Invalid change (empty)
    viewModel.nameProperty().set("");
    verify(mockAppStateService, times(1)).saveCurrentState(); // Still only 1 save

    // Another valid change
    viewModel.nameProperty().set("Jam");
    verify(mockAppStateService, times(2)).saveCurrentState();

    assertEquals("Jam", item.getName());
  }

  // ===== Edge Cases =====

  @Test
  void testViewModel_itemStartsChecked() {
    GroceryItem checkedItem = new GroceryItem("Eggs", "12", true);
    GroceryItemViewModel vm = new GroceryItemViewModel(checkedItem, mockAppStateService);

    assertTrue(vm.isChecked());
    assertEquals("Eggs", vm.getName());
    assertEquals("12", vm.getQuantity());
  }

  @Test
  void testViewModel_itemWithoutQuantity() {
    GroceryItem simpleItem = new GroceryItem("Salt");
    GroceryItemViewModel vm = new GroceryItemViewModel(simpleItem, mockAppStateService);

    assertEquals("Salt", vm.getName());
    assertEquals(null, vm.getQuantity());
    assertFalse(vm.isChecked());
  }

  @Test
  void testViewModel_rapidPropertyChanges() {
    // Simulate rapid user input
    for (int i = 0; i < 10; i++) {
      viewModel.nameProperty().set("Item" + i);
    }

    assertEquals("Item9", item.getName());
    verify(mockAppStateService, times(10)).saveCurrentState();
  }
}
