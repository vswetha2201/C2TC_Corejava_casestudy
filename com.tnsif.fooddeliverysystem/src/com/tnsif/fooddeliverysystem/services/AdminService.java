package com.tnsif.fooddeliverysystem.services;

import com.tnsif.fooddeliverysystem.entities.*;
import java.util.List;

/**
 * AdminService class provides all administrative operations like
 * managing restaurants, food items, delivery persons, and viewing orders.
 * It interacts with the DataStore for shared application data.
 */
public class AdminService {

    /**
     * Adds a new restaurant to the system.
     * @param id Unique restaurant ID
     * @param name Restaurant name
     */
    public static void addRestaurant(int id, String name) {
        if (name == null || name.isEmpty()) {
            System.out.println("Restaurant name cannot be empty!");
            return;
        }
        for (Restaurant r : DataStore.restaurants) {
            if (r.getId() == id) {
                System.out.println("❌ Restaurant ID already exists!");
                return;
            }
        }
        DataStore.restaurants.add(new Restaurant(id, name));
        System.out.println("✅ Restaurant added successfully!");
    }

    /**
     * Adds a food item to the specified restaurant's menu.
     * @param restaurantId Target restaurant ID
     * @param name Food item name
     * @param price Item price (must be > 0)
     * @return true if added successfully, false otherwise
     */
    public static boolean addFoodItemToRestaurant(int restaurantId, String name, double price) {
        if (name == null || name.isBlank() || price <= 0) {
            System.out.println("❌ Invalid food item details.");
            return false;
        }
        Restaurant r = findRestaurantById(restaurantId);
        if (r == null) {
            System.out.println("❌ Restaurant not found!");
            return false;
        }
        FoodItem fi = new FoodItem(DataStore.nextFoodId++, name, price);
        r.addFoodItem(fi);
        System.out.println("✅ Food item added successfully to " + r.getName());
        return true;
    }

    /**
     * Removes a food item from a restaurant.
     * @param restaurantId Restaurant ID
     * @param foodItemId Food item ID to remove
     * @return true if removed, false otherwise
     */
    public static boolean removeFoodItemFromRestaurant(int restaurantId, int foodItemId) {
        Restaurant r = findRestaurantById(restaurantId);
        if (r == null) {
            System.out.println("❌ Restaurant not found!");
            return false;
        }
        boolean removed = r.removeFoodItemById(foodItemId);
        if (removed)
            System.out.println("✅ Food item removed successfully.");
        else
            System.out.println("❌ Food item not found in this restaurant.");
        return removed;
    }

    /**
     * Finds a restaurant by ID.
     * @param id Restaurant ID
     * @return Restaurant object or null if not found
     */
    public static Restaurant findRestaurantById(int id) {
        for (Restaurant r : DataStore.restaurants) {
            if (r.getId() == id) return r;
        }
        return null;
    }

    /**
     * Displays all restaurants with their menus.
     */
    public static void viewRestaurantsAndMenus() {
        if (DataStore.restaurants.isEmpty()) {
            System.out.println("⚠️ No restaurants added yet.");
            return;
        }
        for (Restaurant r : DataStore.restaurants) {
            System.out.println(r);
        }
    }

    /**
     * Displays all customer orders in the system.
     */
    public static void viewOrders() {
        if (DataStore.orders.isEmpty()) {
            System.out.println("⚠️ No orders available.");
            return;
        }
        for (Order o : DataStore.orders) {
            System.out.println(o);
        }
    }

    /**
     * Adds a new delivery person to the system.
     * @param id Unique delivery person ID
     * @param name Name of delivery person
     * @param contactNo Contact number
     */
    public static void addDeliveryPerson(int id, String name, long contactNo) {
        for (DeliveryPerson d : DataStore.deliveryPersons) {
            if (d.getDeliveryPersonId() == id) {
                System.out.println("❌ Delivery person ID already exists!");
                return;
            }
        }
        DataStore.deliveryPersons.add(new DeliveryPerson(id, name, contactNo));
        System.out.println("✅ Delivery person added successfully!");
    }

    /**
     * Finds delivery person by ID.
     * @param id Delivery person ID
     * @return DeliveryPerson object or null
     */
    public static DeliveryPerson findDeliveryPersonById(int id) {
        for (DeliveryPerson d : DataStore.deliveryPersons) {
            if (d.getDeliveryPersonId() == id) return d;
        }
        return null;
    }

    /**
     * Assigns a delivery person to a specific order.
     * @param orderId Order ID
     * @param deliveryPersonId Delivery person ID
     * @return true if successful, false otherwise
     */
    public static boolean assignDeliveryPersonToOrder(int orderId, int deliveryPersonId) {
        Order o = findOrderById(orderId);
        DeliveryPerson d = findDeliveryPersonById(deliveryPersonId);
        if (o == null) {
            System.out.println("❌ Order not found!");
            return false;
        }
        if (d == null) {
            System.out.println("❌ Delivery person not found!");
            return false;
        }
        o.setDeliveryPerson(d);
        o.setStatus("Assigned");
        System.out.println("✅ Delivery person assigned to order successfully!");
        return true;
    }

    /**
     * Finds an order by ID.
     * @param orderId Order ID
     * @return Order object or null
     */
    public static Order findOrderById(int orderId) {
        for (Order o : DataStore.orders) {
            if (o.getOrderId() == orderId) return o;
        }
        return null;
    }

    /**
     * Adds a new customer to the system.
     * @param c Customer object
     */
    public static void addCustomer(Customer c) {
        if (findCustomerById(c.getUserId()) != null) {
            System.out.println("❌ Customer already exists!");
            return;
        }
        DataStore.customers.add(c);
    }

    /**
     * Finds a customer by ID.
     * @param id Customer ID
     * @return Customer object or null
     */
    public static Customer findCustomerById(int id) {
        for (Customer c : DataStore.customers) {
            if (c.getUserId() == id) return c;
        }
        return null;
    }

    /**
     * Creates an order from a customer's cart and adds it to the system.
     * @param customerId Customer ID
     * @param deliveryAddress Delivery address
     * @return New order ID if successful, -1 otherwise
     */
    public static int createOrderFromCart(int customerId, String deliveryAddress) {
        Customer c = findCustomerById(customerId);
        if (c == null) {
            System.out.println("❌ Customer not found!");
            return -1;
        }
        Cart cart = c.getCart();
        if (cart.getItems().isEmpty()) {
            System.out.println("⚠️ Cart is empty. Cannot place order.");
            return -1;
        }
        Order o = new Order(DataStore.nextOrderId++, c);
        for (var entry : cart.getItems().entrySet()) {
            o.addItem(entry.getKey(), entry.getValue());
        }
        o.setDeliveryAddress(deliveryAddress == null ? "Not specified" : deliveryAddress);
        o.setStatus("Placed");
        DataStore.orders.add(o);
        cart.clear();
        System.out.println("✅ Order placed successfully! Order ID: " + o.getOrderId());
        return o.getOrderId();
    }
}
