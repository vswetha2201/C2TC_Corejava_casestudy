package com.tnsif.fooddeliverysystem.services;



import com.tnsif.fooddeliverysystem.entities.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DataStore is a centralized storage class that holds
 * all in-memory data such as restaurants, customers,
 * delivery persons, and orders.
 * It separates data from service logic for cleaner architecture.
 */
public class DataStore {
    public static List<Restaurant> restaurants = new ArrayList<>();
    public static List<Customer> customers = new ArrayList<>();
    public static List<DeliveryPerson> deliveryPersons = new ArrayList<>();
    public static List<Order> orders = new ArrayList<>();

    public static int nextFoodId = 1;
    public static int nextOrderId = 1;
}
