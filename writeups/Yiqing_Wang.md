# Individual Writeup
**Name:** Yiqing  
**Project:** Food Queue Manager
## 1. Changes from the Original Specification
Originally, customers could enter any food name, select a category, and place an order. However, we realized that this could allow invalid or malicious orders to enter the queue. Therefore, we introduced a predefined menu and restricted orders to valid menu items. We also implemented an estimated waiting time feature so customers could better understand how long they would need to wait.
## 2. Separation of Concerns

After this project, I understand separation of concerns as clearly defining the responsibilities of different components to avoid duplicated logic and potential conflicts. The View handles user input and displays information, the Model validates data and manages business logic, and the Controller coordinates communication between them. Each component should focus on its own responsibilities rather than interfering with others.

## 3. Benefits of Model-View Separation

One example is the estimated waiting time feature. Customers enter their order number through the View, the Controller passes the request to the Model, and the Model calculates the waiting time based on the current queue. The View then displays the result. This separation makes the system more organized and allows the calculation logic to be tested independently.

## 4. D4 Feature and Design Reflection

Our current waiting time calculation is based on fixed preparation times for different food categories and assumes that orders are prepared sequentially. However, in real restaurants, multiple employees may prepare several orders simultaneously. Therefore, actual waiting times could be much shorter than our estimates. If I started over, I would redesign the system to support parallel order preparation and calculate waiting times based on available employees and their workloads.

## 5. MVC Overhead

Even a simple feature sometimes required changes to the Model, View, and Controller. Some Controller methods simply called corresponding Model methods. Since I was responsible for integration, I needed to understand the changes made by each teammate and ensure that method names, parameters, and return values were compatible. I handled these challenges through timely communication, README updates, careful code integration, and JUnit testing.

## 6. Evolution of GenAI Use

At the beginning of the semester, I mainly used GenAI for debugging when I could not get my code to work. Over time, I realized that discussing potential design problems with AI before implementation could help identify weaknesses early. By Project 3, I began using GenAI as a tool for design discussion and planning, rather than only for troubleshooting. This helped me save time and effort by avoiding unnecessary implementation and rework.
