# 🎫 Ticket Reservation System

A modern, feature-rich **Ticket Reservation System** developed using **Java Swing** with a beautiful gradient UI and integrated **Data Structures & Algorithms (DSA)** implementation. This application demonstrates practical usage of LinkedList, Stack, Queue, Binary Search Tree (BST), and Bubble Sort in a real-world ticket booking scenario with dynamic pricing based on source and destination.

---

## 🚀 Key Features

### 🎟️ Ticket Management
* **Add Tickets:** Create new tickets with passenger details, source, destination, travel date, and auto-calculated price.
* **View All Tickets:** Display all tickets in a beautifully styled, color-coded table.
* **Search Tickets (BST):** Instantly search tickets by ID using Binary Search Tree for O(log n) efficiency.
* **Cancel Tickets:** Remove tickets from the system with automatic cleanup from all data structures.
* **Book Tickets:** Confirm reservations using Stack-based booking system.

### 🧮 Data Structures Implementation
* **LinkedList:** Primary storage for all ticket records.
* **Stack:** Manages booking history (LIFO order).
* **Queue:** Maintains waiting list of passengers (FIFO order).
* **Binary Search Tree (BST):** Enables fast ticket search by ID.
* **Bubble Sort:** Sorts tickets by ID for organized viewing.

### 💰 Dynamic Pricing System
* **21 Pakistani Cities:** Pre-configured destinations with base prices.
* **3 Transport Modes:** Bike (50% of base), Car (100% of base), Airplane (250% of base).
* **Auto-Calculation:** Price updates instantly when source or destination changes.

### 🎨 Modern User Interface
* **Gradient Backgrounds:** Beautiful pink-to-blue gradient theme throughout.
* **Splash Screen:** Animated loading screen with progress bar before app starts.
* **Emoji Icons:** Visual button labels for intuitive navigation.
* **Color-Coded Table:** Alternating row colors (cream & lavender) for readability.
* **Status Bar:** Real-time feedback showing next waiting passenger and system status.
* **Responsive Design:** Maximized window layout with sidebar navigation.

---

## 🛠️ Technologies Used

| Technology | Purpose |
| :--- | :--- |
| **Java** | Core Programming Language |
| **Java Swing** | Graphical User Interface (GUI) |
| **AWT** | Graphics, Layouts, and Event Handling |
| **Java Collections** | LinkedList, Stack, Queue implementations |
| **Custom BST** | Binary Search Tree for ticket search |
| **Bubble Sort** | Sorting algorithm for ticket organization |

---

## 📂 Project Modules / Features

1. 🏠 **Splash Screen** – Animated loading screen with progress bar
2. 🎫 **Add Ticket** – Create new tickets with auto-pricing
3. 📋 **View Tickets** – Display all tickets in styled table
4. 🔍 **Search (BST)** – Fast ticket lookup by ID using Binary Search Tree
5. 🎟️ **Book Ticket** – Confirm reservation (adds to booking stack)
6. ↕️ **Sort Tickets** – Organize tickets by ID using Bubble Sort
7. 📍 **Destinations** – View cities and calculate prices before booking
8. ✖️ **Cancel Ticket** – Remove tickets from all data structures
9. 🚪 **Exit** – Safe application shutdown with confirmation

---

## 🎮 How to Use

### Main Menu Buttons
| Button | Action |
| :--- | :--- |
| **➕ Add Ticket** | Opens dialog to create a new ticket |
| **📋 View Tickets** | Refreshes and displays all tickets in table |
| **🔍 Search (BST)** | Search ticket by ID using Binary Search Tree |
| **🎫 Book Ticket** | Book a ticket by ID (adds to booking stack) |
| **↕ Sort Tickets** | Sort all tickets by ID using Bubble Sort |
| **📍 Destinations** | View cities and calculate prices before adding |
| **✖ Cancel Ticket** | Cancel a ticket by ID |
| **❌ Exit** | Exit the application |

### Transport Mode Pricing
| Mode | Price Calculation |
| :--- | :--- |
| 🏍️ **Bike** | 50% of base destination price |
| 🚗 **Car** | 100% of base destination price |
| ✈️ **Airplane** | 250% of base destination price |

### Supported Destinations (21 Cities)
Lahore, Karachi, Islamabad, Peshawar, Quetta, Multan, Faisalabad, Sialkot, Gujranwala, Bahawalpur, Sukkur, Abbottabad, Rawalpindi, Sargodha, Sahiwal, Nawabshah, Mirpurkhas, Larkana, Muzaffarabad, Gilgit, Skardu

---

## 🧠 Data Structures & Algorithms

### 🔗 LinkedList
* **Usage:** Primary storage for all ticket records
* **Operations:** Add, remove, iterate through tickets
* **Complexity:** O(1) insertion, O(n) search

### 📚 Stack
* **Usage:** Booking history management (LIFO)
* **Operations:** Push booked tickets, pop to view recent bookings
* **Complexity:** O(1) push/pop operations

### 🔄 Queue
* **Usage:** Waiting list for passengers (FIFO)
* **Operations:** Add passenger names, peek at next waiting person
* **Complexity:** O(1) enqueue/dequeue

### 🌳 Binary Search Tree (BST)
* **Usage:** Fast ticket search by ID
* **Operations:** Insert, search, rebuild tree
* **Complexity:** O(log n) average search time

### 🫧 Bubble Sort
* **Usage:** Sort tickets by ID for organized viewing
* **Algorithm:** Compare adjacent elements and swap if out of order
* **Complexity:** O(n²) time complexity

---

## ⚙️ Installation & Setup

### Prerequisites
* **Java JDK 8 or higher**
* **Java IDE** (NetBeans, IntelliJ IDEA, or Eclipse)

### Steps to Run
1. **Clone the repository:**
   git clone https://github.com/your-username/Ticket-Reservation-System.git
   cd Ticket-Reservation-System

2. **Open in IDE:**
   Import the project into your preferred Java IDE.

3. **Compile and Run:**
   Compile `TicketReservation.java` and run the main class.

4. **Enjoy the App:**
   The splash screen will appear, followed by the main interface.

---

## 🎯 Future Enhancements

* [ ] Database integration (MySQL/SQLite) for persistent storage
* [ ] User authentication and login system
* [ ] Export tickets to PDF or print functionality
* [ ] Seat selection and seat map visualization
* [ ] Payment gateway integration for online bookings
* [ ] Email/SMS notifications for booking confirmations
* [ ] Admin panel for managing routes and prices
* [ ] Advanced search filters (by date, destination, name)
* [ ] Ticket history and travel statistics dashboard
* [ ] Multi-language support (Urdu/English)

---

## 👨‍💻 Developer

Developed as an academic project using **Java Swing** to demonstrate practical implementation of **Data Structures & Algorithms** (LinkedList, Stack, Queue, BST, Bubble Sort) in a real-world ticket reservation scenario with a modern, user-friendly interface.

---

## 📜 License

This project is developed for **educational and learning purposes**. Feel free to use it for academic projects, assignments, or portfolio demonstrations. Please provide proper attribution.

---

*Made with ❤️ using Java, Swing, and DSA Concepts.*
