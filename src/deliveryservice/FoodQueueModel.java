package deliveryservice;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;

/**
 * // -------------------------------------------------------------------------
 * /** food queue model class
 * 
 * @author annak
 * @version Nov 12, 2026
 */
public class FoodQueueModel
{
    // ~ Fields ................................................................
    private OrderQueue orderQueue;
    private ArrayList<Order> completedOrders;
    private int nextOrderNumber;
    private Map<String, String> menu;

    // ~ Constructors ..........................................................
    /**
     * constructor
     */
    public FoodQueueModel()
    {
        orderQueue = new OrderQueue();
        completedOrders = new ArrayList<>();
        nextOrderNumber = 1;
        
        menu = new LinkedHashMap<>();

        menu.put("Coffee", "drinks");
        menu.put("Tea", "drinks");
        menu.put("Pancakes", "breakfast");
        menu.put("Omelette", "breakfast");
        menu.put("Burger", "lunch");
        menu.put("Sandwich", "lunch");
        menu.put("Steak", "dinner");
        menu.put("Pasta", "dinner");
        menu.put("Cake", "dessert");
        menu.put("Ice Cream", "dessert");
    }


    // ~Public Methods ........................................................
   
    /**
     * Returns a copy of the food menu.
     * @return available food items and categories
     */
    public Map<String, String> getMenu() {
        return new LinkedHashMap<>(menu);
    }
 
    
    
    /**
     * adds order to model
     * 
     * @param foodName
     * @param category
     * @param confirmedDuplicate
     * @return order
     */
    public
        Order
        addOrder(String foodName, String category, boolean confirmedDuplicate)
    {
        if (foodName == null || foodName.trim().isEmpty())
        {
            throw new IllegalArgumentException("Food name is required.");
        }

        if (category == null || category.trim().isEmpty())
        {
            throw new IllegalArgumentException("Category is required.");
        }

        category = category.trim().toLowerCase();
        foodName = foodName.trim();

        if (!category.equals("drinks") && !category.equals("breakfast")
            && !category.equals("lunch") && !category.equals("dinner")
            && !category.equals("dessert"))
        {

            throw new IllegalArgumentException("Invalid food category.");
        }

        if (isDuplicateOrder(foodName, category) && !confirmedDuplicate)
        {
            return null;
        }

        Order newOrder = new Order(nextOrderNumber, foodName, category);
        orderQueue.enqueue(newOrder);
        nextOrderNumber++;

        return newOrder;
    }


    /**
     * @return list of orders
     */
    public ArrayList<Order> getPendingOrders()
    {
        ArrayList<Order> orders = new ArrayList<>();
        OrderQueue tempQueue = new OrderQueue();

        while (!orderQueue.isEmpty())
        {
            Order order = orderQueue.dequeue();
            orders.add(order);
            tempQueue.enqueue(order);
        }

        while (!tempQueue.isEmpty())
        {
            orderQueue.enqueue(tempQueue.dequeue());
        }

        return orders;
    }


    /**
     * @return completed next order
     */
    public Order completeNextOrder()
    {
        if (orderQueue.isEmpty())
        {
            throw new IllegalStateException("No pending orders.");
        }

        Order completedOrder = orderQueue.peek();
        if (!completedOrder.getStatus().equals("IN_PROGRESS"))
        {
            throw new IllegalStateException(
                "Order must be started before completion.");
        }

        orderQueue.dequeue();

        completedOrder.setStatus("COMPLETED");
        completedOrders.add(completedOrder);

        return completedOrder;
    }


    /**
     * @return order that is going to be started next
     */
    public Order startNextOrder()
    {
        if (orderQueue.isEmpty())
        {
            throw new IllegalStateException("No pending orders.");
        }

        Order order = orderQueue.peek();

        if (order.getStatus().equals("IN_PROGRESS"))
        {
            throw new IllegalStateException("Order is already in progress.");
        }

        order.setStatus("IN_PROGRESS");

        return order;
    }


    /**
     * @param orderNumber
     * @return order tracking information
     */
    public Order trackOrder(int orderNumber)
    {
        for (Order order : getPendingOrders())
        {
            if (order.getOrderNumber() == orderNumber)
            {
                return order;
            }
        }

        for (Order order : completedOrders)
        {
            if (order.getOrderNumber() == orderNumber)
            {
                return order;
            }
        }

        return null;
    }


    /**
     * @param orderNumber
     * @return order position
     */
    public int getOrderPosition(int orderNumber)
    {
        Order order = trackOrder(orderNumber);

        if (order == null)
        {
            return -1;
        }

        if (order.getStatus().equals("COMPLETED"))
        {
            return 0;
        }

        ArrayList<Order> orders = getPendingOrders();

        for (int i = 0; i < orders.size(); i++)
        {
            if (orders.get(i).getOrderNumber() == orderNumber)
            {
                return i + 1;
            }
        }

        return -1;
    }


    // ----------------------------------------------------------
    /**
     * @param orderNumber
     * @return amount of orders ahead
     */
    public int getOrdersAhead(int orderNumber)
    {
        int position = getOrderPosition(orderNumber);

        if (position == -1)
        {
            return -1;
        }

        if (position == 0)
        {
            return 0;
        }

        return position - 1;
    }


    /**
     * @return amount of orders waiting
     */
    public int getWaitingOrderCount()
    {
        return orderQueue.getSize();
    }


    /**
     * @param orderNumber
     * @return order category
     */
    public String getOrderCategory(int orderNumber)
    {
        Order order = trackOrder(orderNumber);

        if (order == null)
        {
            return null;
        }

        return order.getCategory();
    }


    /**
     * Place a description of your method here.
     * 
     * @param foodName
     * @param category
     * @return if dupe order or not
     */
    public boolean isDuplicateOrder(String foodName, String category)
    {
        ArrayList<Order> pendingOrders = getPendingOrders();

        for (Order order : pendingOrders)
        {
            if (order.getFoodName().equalsIgnoreCase(foodName.trim())
                && order.getCategory().equalsIgnoreCase(category.trim()))
            {
                return true;
            }
        }
        return false;
    }


    // ----------------------------------------------------------
    /**
     * returns estimated wait time for order
     * 
     * @param orderNumber
     * @return estimated wait time in minutes
     */
    public int getEstimatedWaitTime(int orderNumber)
    {
        Order targetOrder = trackOrder(orderNumber);

        // Completed or nonexistent orders do not have a waiting time.
        if (targetOrder == null || targetOrder.getStatus().equals("COMPLETED"))
        {
            return -1;
        }

        int estimatedWaitTime = 0;

        for (Order order : getPendingOrders())
        {
            estimatedWaitTime += getPreparationTime(order.getCategory());
            if (order.getOrderNumber() == orderNumber)
            {
                return estimatedWaitTime;
            }

            
        }

        return -1;

    }


    /**
     * Returns the estimated preparation time for a food category.
     *
     * @param category
     *            the food category
     * @return preparation time in minutes
     */
    private int getPreparationTime(String category)
    {
        if (category.equals("drinks"))
        {
            return 5;
        }
        else if (category.equals("breakfast"))
        {
            return 10;
        }
        else if (category.equals("lunch"))
        {
            return 15;
        }
        else if (category.equals("dinner"))
        {
            return 20;
        }
        else if (category.equals("dessert"))
        {
            return 5;
        }
        else
        {
            throw new IllegalArgumentException("Invalid food category.");
        }
    }
}
