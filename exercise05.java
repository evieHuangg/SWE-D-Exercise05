import java.util.Date;
import java.util.ArrayList;
import java.util.List;

enum ChannelType {
    EMAIL, SMS, PUSH
}

class DateTime {
    private Date date;
    
    public DateTime() {
        this.date = new Date();
    }
    
    @Override
    public String toString() {
        return date.toString();
    }
}

class Notification {
    private String message;
    private DateTime timestamp;

    private Notification(String message) {
        this.message = message;
        this.timestamp = new DateTime();
    }

    public static Notification generate(String siteUrl) {
        return new Notification("The monitored website [" + siteUrl + "] has been updated!");
    }

    public String getMessage() { return message; }
    public DateTime getTimestamp() { return timestamp; }
}

class CommunicationChannel {
    private ChannelType type;

    public CommunicationChannel(ChannelType type) {
        this.type = type;
    }

    public void deliver(Notification n) {
        System.out.println("[" + type + " Channel Delivered] " + n.getMessage() + " (Sent at: " + n.getTimestamp() + ")");
    }
}

// ==========================================
// Observer Pattern Interfaces (Slide 22)
// ==========================================

interface Observer {
    void update(String siteUrl); // Called when the Subject state changes
}

interface Subject {
    void attach(Observer o);
    void detach(Observer o);
    void notifyObservers();
}

// ==========================================
// Concrete Implementation Classes
// ==========================================

// Website acts as ConcreteSubject
class Website implements Subject {
    private String url;
    private Date lastUpdate;
    private List<Observer> observers; // Stores all observers subscribed to this website

    public Website(String url) {
        this.url = url;
        this.lastUpdate = new Date();
        this.observers = new ArrayList<>();
    }

    @Override
    public void attach(Observer o) {
        observers.add(o);
        System.out.println("[Subject] Added an observer for " + url);
    }

    @Override
    public void detach(Observer o) {
        observers.remove(o);
        System.out.println("[Subject] Removed an observer from " + url);
    }

    @Override
    public void notifyObservers() {
        // Loop through and notify all observers (for all o in observers -> o->update())
        for (Observer observer : observers) {
            observer.update(this.url);
        }
    }

    // Method that simulates state change
    public void checkForUpdate() {
        System.out.println("\n[Subject Check] Checking website updates for: " + url);
        // Simulates a 70% probability of finding an update
        boolean hasUpdate = Math.random() < 0.7; 
        if (hasUpdate) {
            this.lastUpdate = new Date();
            System.out.println("[Update Detected] Changes found on " + url + "! Triggering notification...");
            notifyObservers(); // State changed, notify all subscribers automatically
        } else {
            System.out.println("[Update Detected] No changes observed on " + url);
        }
    }

    public String getUrl() { return url; }
}

// User class handles user profile details
class User {
    private String name;
    private String email;

    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }
    
    public void registerUpdate() {
        System.out.println("[System] User " + name + " is registering for a new website monitor update...");
    }
    
    public void manageSubscription() {
        System.out.println("[System] User " + name + " is managing their personal subscriptions.");
    }
    
    public String getName() { return name; }
}

// Subscription acts as ConcreteObserver
class Subscription implements Observer {
    private int frequency;
    private User user;
    private CommunicationChannel channel;
    private List<Notification> notifications;

    public Subscription(int frequency, User user, CommunicationChannel channel) {
        this.frequency = frequency;
        this.user = user;
        this.channel = channel;
        this.notifications = new ArrayList<>();
    }

    // Implements the Observer update interface
    @Override
    public void update(String siteUrl) {
        Notification newNotification = Notification.generate(siteUrl);
        notifications.add(newNotification);
        
        System.out.println("[Observer Notification] " + user.getName() + "'s subscription received update event!");
        if (channel != null) {
            channel.deliver(newNotification);
        }
    }

    public void modify(int newFrequency) {
        this.frequency = newFrequency;
        System.out.println("[Subscription Status] Checking frequency modified to: " + this.frequency + " minutes.");
    }
}

// ==========================================
// Main Simulation Driver
// ==========================================
public class exercise05 {
    public static void main(String[] args) {
        System.out.println("=== Website Monitor System (Observer Pattern) ===");

        // 1. Instantiate ConcreteSubject
        Website universitySite = new Website("https://www.frankfurt-university.de");

        // 2. Instantiate User and Infrastructure Components
        User student = new User("Evie", "evie@test.edu");
        student.registerUpdate();
        CommunicationChannel emailChannel = new CommunicationChannel(ChannelType.EMAIL);

        // 3. Instantiate ConcreteObserver (Subscription)
        Subscription sub = new Subscription(30, student, emailChannel);

        // 4. Register the Observer to the Subject (Attach)
        universitySite.attach(sub);

        // 5. Run scheduler execution simulation cycles
        System.out.println("\n--- Simulating Schedule Execution (Cycle #1) ---");
        universitySite.checkForUpdate();

        System.out.println("\n--- Simulating Schedule Execution (Cycle #2) ---");
        universitySite.checkForUpdate();

        // 6. Verify remaining management activities
        System.out.println("\n--- Simulating Management Activities ---");
        student.manageSubscription();
        sub.modify(15);
        
        // Unsubscribing removes the observer (Detach)
        universitySite.detach(sub);
        
        System.out.println("\n=== Simulation Complete ===");
    }
}